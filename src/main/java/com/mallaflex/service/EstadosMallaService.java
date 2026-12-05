package com.mallaflex.service;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import org.springframework.stereotype.Service;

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

        Set<String> aprobadas = aprobadas(estadoHistoria);

        Map<String, String> resultado = new LinkedHashMap<>();
        for (MallaSemestre semestre : malla.semestres()) {
            for (MateriaDetalle m : semestre.materias()) {
                String estado = estadoHistoria.get(m.codigo());
                if (aprobadas.contains(m.codigo())) {
                    estado = "APROBADA";
                } else if (estado == null) {
                    estado = aprobadas.containsAll(m.prerrequisitos())
                        ? "DESBLOQUEADA" : "BLOQUEADA";
                }
                resultado.put(m.codigo(), estado);
            }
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
