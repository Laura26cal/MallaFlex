package com.mallaflex.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.repository.MateriaRepository;

@Service
@Transactional
public class CambioCarreraService {

    private static final String PREFIJO_LIBRE = "LE-";
    private static final String TIPOLOGIA_LIBRE = "L";

    /** Materia aprobada que no está en la nueva malla y que el estudiante puede homologar como libre elección. */
    public record Candidata(String codigo, String nombre, int creditos, int matricula, Double nota) {}

    /** Las materias que se pueden homologar y los créditos de libre elección que aún caben en la nueva carrera. */
    public record Propuesta(List<Candidata> candidatas, int cupo) {}

    private final HistoriaAcademicaRepository historiaRepo;
    private final MateriaRepository materiaRepo;
    private final MallaRepository mallaRepo;
    private final MateriaOpcionRepository opcionRepo;
    private final CatalogoConsultaService catalogo;

    public CambioCarreraService(HistoriaAcademicaRepository historiaRepo,
                                MateriaRepository materiaRepo,
                                MallaRepository mallaRepo,
                                MateriaOpcionRepository opcionRepo,
                                CatalogoConsultaService catalogo) {
        this.historiaRepo = historiaRepo;
        this.materiaRepo = materiaRepo;
        this.mallaRepo = mallaRepo;
        this.opcionRepo = opcionRepo;
        this.catalogo = catalogo;
    }

    /**
     * Qué materias aprobadas se podrían homologar al pasar a la nueva carrera y cuántos créditos de
     * libre elección caben. Van ordenadas por el semestre en que se aprobaron (las primeras primero).
     */
    @Transactional(readOnly = true)
    public Propuesta proponer(Long usuarioId, String nuevaCarreraCodigo) {
        List<HistoriaAcademica> historia = historiaRepo.findByUsuarioId(usuarioId);
        return new Propuesta(candidatas(historia, nuevaCarreraCodigo), cupoLibre(historia, nuevaCarreraCodigo));
    }

    /**
     * Homologa como libre elección solo las materias elegidas: se crea la materia LE-<codigo> (mismo
     * nombre y créditos) y todos sus intentos se mueven a ella, conservando semestre, nota y estado.
     * Las que no se eligen se quedan en la historia con su código, sin contar en el PAPA ni en el avance.
     * Devuelve cuántas materias se homologaron.
     */
    public int homologar(Long usuarioId, String nuevaCarreraCodigo, List<String> seleccionadas) {
        revertirHomologadas(usuarioId, nuevaCarreraCodigo);
        Propuesta propuesta = proponer(usuarioId, nuevaCarreraCodigo);
        Map<String, Candidata> porCodigo = propuesta.candidatas().stream()
                .collect(Collectors.toMap(Candidata::codigo, c -> c));

        Set<String> elegidas = new LinkedHashSet<>(seleccionadas == null ? List.<String>of() : seleccionadas);
        int creditos = 0;
        for (String codigo : elegidas) {
            Candidata c = porCodigo.get(codigo);
            if (c == null) {
                throw new ReglaNegocioException("La materia " + codigo + " no se puede homologar como libre elección.");
            }
            creditos += c.creditos();
        }
        if (creditos > propuesta.cupo()) {
            throw new ReglaNegocioException("Seleccionaste " + creditos + " créditos y el cupo de libre elección "
                    + "disponible en la nueva carrera es de " + propuesta.cupo() + ".");
        }

        for (String codigo : elegidas) {
            Candidata c = porCodigo.get(codigo);
            String codigoLibre = PREFIJO_LIBRE + codigo;
            if (!materiaRepo.existsByCodigo(codigoLibre)) {
                materiaRepo.save(new Materia(codigoLibre, c.nombre(), c.creditos()));
            }
            historiaRepo.cambiarMateria(usuarioId, codigo, codigoLibre);
        }
        return elegidas.size();
    }

    /**
     * Si el estudiante vuelve a una carrera donde la materia original sí está en la malla (o es opción de
     * una de sus materias), la homologación anterior ya no aplica: LE-<codigo> vuelve a <codigo>.
     * Devuelve cuántas materias se revirtieron.
     */
    private int revertirHomologadas(Long usuarioId, String carreraCodigo) {
        List<HistoriaAcademica> historia = historiaRepo.findByUsuarioId(usuarioId);
        List<String> codigos = historia.stream()
                .map(HistoriaAcademica::materiaCodigo)
                .filter(c -> seRevierte(c, carreraCodigo))
                .distinct()
                .toList();
        for (String codigoLibre : codigos) {
            historiaRepo.cambiarMateria(usuarioId, codigoLibre, codigoLibre.substring(PREFIJO_LIBRE.length()));
        }
        return codigos.size();
    }

    // una materia LE-X se revierte si X existe y en la nueva carrera sí cuenta (está en la malla o es opción de ella)
    private boolean seRevierte(String codigo, String carreraCodigo) {
        if (codigo == null || !codigo.startsWith(PREFIJO_LIBRE)) {
            return false;
        }
        String original = codigo.substring(PREFIJO_LIBRE.length());
        return materiaRepo.existsByCodigo(original)
                && (mallaRepo.existsMateriaEnCarrera(carreraCodigo, original)
                    || esOpcionDeMateriaDeLaMalla(original, carreraCodigo));
    }

    private List<Candidata> candidatas(List<HistoriaAcademica> historia, String carreraCodigo) {
        Map<String, List<HistoriaAcademica>> porCodigo = historia.stream()
                .filter(h -> h.materiaCodigo() != null && !h.materiaCodigo().startsWith(PREFIJO_LIBRE))
                .collect(Collectors.groupingBy(HistoriaAcademica::materiaCodigo, LinkedHashMap::new, Collectors.toList()));

        List<Candidata> resultado = new ArrayList<>();
        porCodigo.forEach((codigo, intentos) -> {
            HistoriaAcademica aprobada = intentos.stream()
                    .filter(h -> "APROBADA".equals(h.estado()))
                    .max(Comparator.comparingInt(HistoriaAcademica::numeroMatricula))
                    .orElse(null);
            if (aprobada == null
                    || mallaRepo.esNivelacion(codigo)          // la nivelación no se homologa como libre elección
                    || mallaRepo.existsMateriaEnCarrera(carreraCodigo, codigo)
                    || esOpcionDeMateriaDeLaMalla(codigo, carreraCodigo)) {
                return;
            }
            Materia materia = materiaRepo.findById(codigo).orElse(null);
            if (materia == null) {
                return;
            }
            int creditos = materia.creditos() == null ? 0 : materia.creditos();
            resultado.add(new Candidata(codigo, materia.nombre(), creditos, aprobada.numeroMatricula(), aprobada.nota()));
        });
        resultado.sort(Comparator.comparingInt(Candidata::matricula)
                .thenComparing(Candidata::nombre, String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    // créditos de libre elección de la nueva carrera menos los que ya ocupan las libres de la malla
    // (Cátedra de inducción) y las libres que el estudiante ya tiene en la historia (igual que la ruta)
    private int cupoLibre(List<HistoriaAcademica> historia, String carreraCodigo) {
        MallaCarrera malla = catalogo.obtenerMalla(carreraCodigo);
        Integer exigidos = malla.carrera().creditosLibreEleccion();

        int deLaMalla = malla.semestres().stream()
                .flatMap(s -> s.materias().stream())
                .filter(m -> TIPOLOGIA_LIBRE.equals(m.tipologia()))
                .mapToInt(MateriaDetalle::creditos)
                .sum();

        int registradas = historia.stream()
                .filter(h -> h.materiaCodigo() != null && h.materiaCodigo().startsWith(PREFIJO_LIBRE))
                .filter(h -> !seRevierte(h.materiaCodigo(), carreraCodigo))
                .filter(h -> "APROBADA".equals(h.estado()) || "EN_CURSO".equals(h.estado()))
                .map(HistoriaAcademica::materiaCodigo)
                .distinct()
                .mapToInt(this::creditosDe)
                .sum();

        return Math.max(0, (exigidos == null ? 0 : exigidos) - deLaMalla - registradas);
    }

    private int creditosDe(String codigo) {
        return materiaRepo.findById(codigo).map(Materia::creditos).orElse(0);
    }

    // una materia que se aprueba como opción de una materia de la nueva malla sigue sirviendo, no es libre
    private boolean esOpcionDeMateriaDeLaMalla(String codigo, String carreraCodigo) {
        return opcionRepo.findMateriasByOpcion(codigo).stream()
                .anyMatch(m -> mallaRepo.existsMateriaEnCarrera(carreraCodigo, m.codigo()));
    }
}