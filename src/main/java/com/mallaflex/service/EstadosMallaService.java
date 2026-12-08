package com.mallaflex.service;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EstadosMallaService {

    private final CatalogoConsultaService catalogo;
    private final HistoriaAcademicaRepository historiaRepo;
    private final MateriaOpcionRepository opcionRepo;

    public EstadosMallaService(CatalogoConsultaService catalogo,
                               HistoriaAcademicaRepository historiaRepo,
                               MateriaOpcionRepository opcionRepo) {
        this.catalogo = catalogo;
        this.historiaRepo = historiaRepo;
        this.opcionRepo = opcionRepo;
    }

    public Map<String, String> estadosMalla(Long usuarioId, String carreraCodigo) {
        MallaCarrera malla = catalogo.obtenerMalla(carreraCodigo);   // valida la carrera
        Map<String, String> estadoHistoria = estadoPorMateria(usuarioId);

        Map<String, MateriaDetalle> materias = new LinkedHashMap<>();
        for (MallaSemestre semestre : malla.semestres()) {
            for (MateriaDetalle m : semestre.materias()) {
                materias.put(m.codigo(), m);
            }
        }

        Set<String> aprobadas = aprobadas(estadoHistoria);
        Set<String> enCursoPorOpcion = enCursoPorOpcion(estadoHistoria);

        Map<String, String> resultado = new LinkedHashMap<>();
        for (MateriaDetalle m : materias.values()) {
            String estado = estadoHistoria.get(m.codigo());
            if (aprobadas.contains(m.codigo())) {
                estado = "APROBADA";
            } else if (enCursoPorOpcion.contains(m.codigo())) {
                estado = "EN_CURSO";
            } else if (estado == null) {
                estado = puedeCursarse(m, materias, aprobadas) ? "DESBLOQUEADA" : "BLOQUEADA";
            }
            resultado.put(m.codigo(), estado);
        }
        return resultado;
    }

    // las aprobadas en la historia y las materias que se aprueban con una de sus opciones
    private Set<String> aprobadas(Map<String, String> estadoHistoria) {
        Set<String> aprobadas = new HashSet<>();
        for (Map.Entry<String, String> e : estadoHistoria.entrySet()) {
            if (e.getValue().equals("APROBADA")) {
                aprobadas.add(e.getKey());
                for (Materia m : opcionRepo.findMateriasByOpcion(e.getKey())) {
                    aprobadas.add(m.codigo());
                }
            }
        }
        return aprobadas;
    }

    // las materias que se estan cursando con una de sus opciones
    private Set<String> enCursoPorOpcion(Map<String, String> estadoHistoria) {
        Set<String> enCurso = new HashSet<>();
        for (Map.Entry<String, String> e : estadoHistoria.entrySet()) {
            if (e.getValue().equals("EN_CURSO")) {
                for (Materia m : opcionRepo.findMateriasByOpcion(e.getKey())) {
                    enCurso.add(m.codigo());
                }
            }
        }
        return enCurso;
    }

    private boolean puedeCursarse(MateriaDetalle m, Map<String, MateriaDetalle> materias, Set<String> aprobadas) {
        if (!aprobadas.containsAll(delaMalla(m.prerrequisitos(), materias))) {
            return false;
        }

        // correquisito aprobado, o con sus prerrequisitos aprobados para cursarlo junto
        for (String codigo : m.correquisitos()) {
            MateriaDetalle correquisito = materias.get(codigo);
            if (aprobadas.contains(codigo) || correquisito == null) {
                continue;
            }
            if (!aprobadas.containsAll(delaMalla(correquisito.prerrequisitos(), materias))) {
                return false;
            }
        }

        // necesita las demas materias de la malla aprobadas (menos las que tambien lo necesitan)
        if (m.requiereMallaCompleta()) {
            for (MateriaDetalle otra : materias.values()) {
                if (!otra.requiereMallaCompleta() && !aprobadas.contains(otra.codigo())) {
                    return false;
                }
            }
        }
        return true;
    }

    // los prerrequisitos que no son de esta malla no aplican
    private List<String> delaMalla(List<String> codigos, Map<String, MateriaDetalle> materias) {
        List<String> dentro = new ArrayList<>();
        for (String codigo : codigos) {
            if (materias.containsKey(codigo)) {
                dentro.add(codigo);
            }
        }
        return dentro;
    }

    private Map<String, String> estadoPorMateria(Long usuarioId) {
        Map<String, List<HistoriaAcademica>> porMateria =
            historiaRepo.findByUsuarioId(usuarioId).stream()
                .collect(Collectors.groupingBy(HistoriaAcademica::materiaCodigo));

        Map<String, String> resultado = new HashMap<>();
        porMateria.forEach((codigo, registros) -> {
            if (tiene(registros, "APROBADA")) {
                resultado.put(codigo, "APROBADA");
            } else if (tiene(registros, "EN_CURSO")) {
                resultado.put(codigo, "EN_CURSO");
            } else {
                resultado.put(codigo, "PERDIDA");
            }
        });
        return resultado;
    }

    private boolean tiene(List<HistoriaAcademica> registros, String estado) {
        return registros.stream().anyMatch(r -> estado.equalsIgnoreCase(r.estado()));
    }
}
