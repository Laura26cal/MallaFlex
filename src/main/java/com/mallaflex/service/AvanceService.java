package com.mallaflex.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.ResumenAcademico;
import com.mallaflex.entity.ResumenTipologia;
import com.mallaflex.repository.HistoriaAcademicaRepository;

@Service
public class AvanceService {

    /** Tipología de las materias de nivelación (igual que en PaginasController y RutaService). */
    private static final String TIPOLOGIA_NIVELACION = "P";
    private static final String TIPOLOGIA_LIBRE = "L";

    /** Las libres que se registran en Historia académica se guardan con este prefijo en el código. */
    private static final String PREFIJO_LIBRE = "LE-";

    /**
     * Nivelaciones que SÍ cuentan para el PAPA: Matemáticas básicas (1000001) y
     * Lecto-escritura (1000002). El resto de la nivelación (Inglés I-IV) no entra.
     */
    private static final Set<String> NIVELACION_CON_PAPA = Set.of("1000001", "1000002");

    private final CatalogoConsultaService catalogo;
    private final EstadosMallaService estadosService;
    private final HistoriaAcademicaRepository historiaRepo;
    private final RutaService rutaService;

    public AvanceService(CatalogoConsultaService catalogo,
                         EstadosMallaService estadosService,
                         HistoriaAcademicaRepository historiaRepo,
                         RutaService rutaService) {
        this.catalogo = catalogo;
        this.estadosService = estadosService;
        this.historiaRepo = historiaRepo;
        this.rutaService = rutaService;
    }

    public ResumenAcademico obtenerResumen(Long usuarioId, String carreraCodigo) {
        MallaCarrera malla = catalogo.obtenerMalla(carreraCodigo);
        Carrera carrera = malla.carrera();

        Map<String, String> estados = estadosService.estadosMalla(usuarioId, carreraCodigo);
        List<HistoriaAcademica> historia = historiaRepo.findByUsuarioId(usuarioId);

        List<MateriaDetalle> todasLasMaterias = malla.semestres().stream()
            .flatMap(s -> s.materias().stream())
            .toList();

        // Avance: sin nivelación
        List<MateriaDetalle> materias = todasLasMaterias.stream()
            .filter(m -> !esNivelacion(m.tipologia()))
            .toList();

        // PAPA: materias normales + solo la nivelación que sí cuenta
        List<MateriaDetalle> materiasPapa = todasLasMaterias.stream()
            .filter(m -> !esNivelacion(m.tipologia()) || NIVELACION_CON_PAPA.contains(m.codigo()))
            .toList();

        int aprobadas = 0, cursando = 0, perdidas = 0;
        int creditosAprobados = 0;                              // sin libre elección
        int creditosLibreAprobados = 0, creditosLibreCursando = 0;

        // Materias de la malla (la Cátedra de inducción es tipología L y comparte el tope de libre elección)
        for (MateriaDetalle m : materias) {
            boolean esLibre = TIPOLOGIA_LIBRE.equals(tipologiaDe(m));
            String e = estados.get(m.codigo());
            if ("APROBADA".equals(e)) {
                aprobadas++;
                if (esLibre) creditosLibreAprobados += m.creditos();
                else creditosAprobados += m.creditos();
            } else if ("EN_CURSO".equals(e)) {
                cursando++;
                if (esLibre) creditosLibreCursando += m.creditos();
            } else if ("PERDIDA".equals(e)) {
                perdidas++;
            }
        }

        // Libres registradas en la historia académica (códigos LE-...)
        Map<String, List<HistoriaAcademica>> libresPorCodigo = historia.stream()
            .filter(h -> h.materiaCodigo() != null && h.materiaCodigo().startsWith(PREFIJO_LIBRE))
            .collect(Collectors.groupingBy(HistoriaAcademica::materiaCodigo));

        Map<String, Integer> creditosLibres = new HashMap<>();
        for (Map.Entry<String, List<HistoriaAcademica>> entrada : libresPorCodigo.entrySet()) {
            Integer cr = catalogo.obtenerMateriaBasica(entrada.getKey()).creditos();
            int creditos = cr == null ? 0 : cr;
            creditosLibres.put(entrada.getKey(), creditos);

            String e = estadoFinal(entrada.getValue());
            if ("APROBADA".equals(e)) {
                aprobadas++;
                creditosLibreAprobados += creditos;
            } else if ("EN_CURSO".equals(e)) {
                cursando++;
                creditosLibreCursando += creditos;
            } else {
                perdidas++;
            }
        }

        // Tope de créditos de libre elección que cuentan para el grado
        int topeLibre = carrera.creditosLibreEleccion() == null ? 0 : carrera.creditosLibreEleccion();
        creditosAprobados += Math.min(creditosLibreAprobados, topeLibre);

        double progreso = carrera.creditosTotales() > 0
            ? Math.min(100.0, creditosAprobados * 100.0 / carrera.creditosTotales()) : 0.0;

        Integer semestreGraduacion = rutaService.calcularRuta(usuarioId, carreraCodigo).semestreGraduacion();

        return new ResumenAcademico(
            calcularPapa(historia, materiasPapa, creditosLibres),
            aprobadas, cursando, perdidas, creditosAprobados,
            progreso,
            semestreGraduacion,
            resumenPorTipologia(materias, estados, topeLibre, creditosLibreAprobados, creditosLibreCursando));
    }

    /**
     * PAPA ponderado por créditos. Incluye todas las notas de la historia (también reprobadas)
     * de las materias recibidas y de las libres (LE-); no aplica el tope de libre elección.
     */
    private Double calcularPapa(List<HistoriaAcademica> historia,
                                List<MateriaDetalle> materiasPapa,
                                Map<String, Integer> creditosLibres) {
        Map<String, Integer> creditos = materiasPapa.stream()
            .filter(m -> m.creditos() > 0)
            .collect(Collectors.toMap(MateriaDetalle::codigo, MateriaDetalle::creditos, (a, b) -> a));
        creditos.putAll(creditosLibres);

        double suma = 0;
        int totalCreditos = 0;

        for (HistoriaAcademica h : historia) {
            if (h.nota() == null || !creditos.containsKey(h.materiaCodigo())) continue;
            int cr = creditos.get(h.materiaCodigo());
            if (cr <= 0) continue;
            suma += h.nota() * cr;
            totalCreditos += cr;
        }

        return totalCreditos == 0 ? null : suma / totalCreditos;
    }

    /**
     * Resumen en CRÉDITOS por tipología. La fila "L" (libre elección) tiene como total el tope
     * de créditos de la carrera; sus aprobados y cursando salen de la malla y de las libres
     * registradas, limitados por ese tope.
     */
    private List<ResumenTipologia> resumenPorTipologia(List<MateriaDetalle> materias,
                                                       Map<String, String> estados,
                                                       int topeLibre,
                                                       int creditosLibreAprobados,
                                                       int creditosLibreCursando) {
        Map<String, List<MateriaDetalle>> porTipologia = materias.stream()
            .collect(Collectors.groupingBy(
                m -> tipologiaDe(m),
                TreeMap::new, Collectors.toList()));

        if (topeLibre > 0 || creditosLibreAprobados > 0 || creditosLibreCursando > 0) {
            porTipologia.computeIfAbsent(TIPOLOGIA_LIBRE, k -> new ArrayList<>());
        }

        List<ResumenTipologia> resultado = new ArrayList<>();
        porTipologia.forEach((tip, lista) -> {
            if (TIPOLOGIA_LIBRE.equals(tip)) {
                int totalL = Math.max(topeLibre, creditosLibreAprobados + creditosLibreCursando);
                if (totalL == 0) return;
                int aprL = Math.min(creditosLibreAprobados, totalL);
                int curL = Math.min(creditosLibreCursando, totalL - aprL);
                resultado.add(new ResumenTipologia(tip, totalL, aprL, totalL - aprL - curL, curL));
                return;
            }

            int total = 0, apr = 0, cur = 0;
            for (MateriaDetalle m : lista) {
                int cr = m.creditos();
                total += cr;
                String e = estados.get(m.codigo());
                if ("APROBADA".equals(e)) apr += cr;
                else if ("EN_CURSO".equals(e)) cur += cr;
            }
            resultado.add(new ResumenTipologia(tip, total, apr, total - apr - cur, cur));
        });
        return resultado;
    }

    /** Estado de una materia con varias matrículas: aprobada si alguna lo fue, si no en curso, si no perdida. */
    private String estadoFinal(List<HistoriaAcademica> registros) {
        if (registros.stream().anyMatch(r -> "APROBADA".equalsIgnoreCase(r.estado()))) return "APROBADA";
        if (registros.stream().anyMatch(r -> "EN_CURSO".equalsIgnoreCase(r.estado()))) return "EN_CURSO";
        return "PERDIDA";
    }

    private String tipologiaDe(MateriaDetalle m) {
        if (m.tipologia() == null || m.tipologia().isBlank()) return "SIN_TIPOLOGIA";
        return m.tipologia().trim().toUpperCase(Locale.ROOT);
    }

    private boolean esNivelacion(String tipologia) {
        return tipologia != null
            && TIPOLOGIA_NIVELACION.equals(tipologia.trim().toUpperCase(Locale.ROOT));
    }
}