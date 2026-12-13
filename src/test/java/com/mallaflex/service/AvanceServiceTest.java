package com.mallaflex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.ResumenAcademico;
import com.mallaflex.entity.ResumenTipologia;
import com.mallaflex.entity.RutaSugerida;
import com.mallaflex.repository.HistoriaAcademicaRepository;

class AvanceServiceTest {

    private static final Long USUARIO = 1L;
    private static final String CARRERA = "2879";

    private CatalogoConsultaService catalogo;
    private EstadosMallaService estadosService;
    private HistoriaAcademicaRepository historiaRepo;
    private RutaService rutaService;
    private AvanceService service;

    // estado simulado del estudiante para cada escenario
    private final Map<String, String> estados = new HashMap<>();
    private final List<HistoriaAcademica> historial = new ArrayList<>();
    private int creditosTotalesCarrera = 20;
    private Integer creditosLibreMax = 4;

    @BeforeEach
    void preparar() {
        catalogo = mock(CatalogoConsultaService.class);
        estadosService = mock(EstadosMallaService.class);
        historiaRepo = mock(HistoriaAcademicaRepository.class);
        rutaService = mock(RutaService.class);

        service = new AvanceService(catalogo, estadosService, historiaRepo, rutaService);

        when(historiaRepo.findByUsuarioId(USUARIO)).thenReturn(historial);
        when(rutaService.calcularRuta(USUARIO, CARRERA))
            .thenReturn(new RutaSugerida(List.of(), null, List.of()));
    }

    // ayudas para armar cada escenario

    private MateriaDetalle materia(String codigo, String nombre, int creditos, String tipologia) {
        return new MateriaDetalle(codigo, nombre, creditos, tipologia, 1, false, List.of(), List.of());
    }

    private void malla(MateriaDetalle... materias) {
        Carrera carrera = new Carrera(CARRERA, "Sistemas", "2008", creditosTotalesCarrera, 10, creditosLibreMax);
        MallaCarrera malla = new MallaCarrera(carrera, 140, List.of(new MallaSemestre(1, 0, List.of(materias))));
        when(catalogo.obtenerMalla(CARRERA)).thenReturn(malla);
        when(estadosService.estadosMalla(USUARIO, CARRERA)).thenReturn(estados);
    }

    /**
     * Las libres de elección se registran en la historia académica con código "LE-...".
     * Sus créditos se consultan al catálogo con obtenerMateriaBasica.
     */
    private void libre(String codigo, String nombre, Integer creditos, Double nota, String estado) {
        historial.add(new HistoriaAcademica((long) (historial.size() + 1), USUARIO, codigo, 1, nota, estado));
        when(catalogo.obtenerMateriaBasica(codigo)).thenReturn(new Materia(codigo, nombre, creditos));
    }

    @Test
    @DisplayName("obtenerResumen calcula conteos, tope de libre elección, progreso, PAPA y tipologías")
    void obtenerResumenCompletoConLibreEleccion() {
        malla(
            materia("1000004", "Cálculo Diferencial", 4, "B"),
            materia("2015734", "Programación", 3, "C"),
            materia("2016375", "Bases de Datos", 3, "C"),
            materia("2016696", "Algoritmos", 3, "C")
        );
        estados.put("1000004", "APROBADA");
        estados.put("2015734", "EN_CURSO");
        estados.put("2016375", "PERDIDA");
        // 2016696 queda sin estado -> PENDIENTE

        // 6 créditos aprobados en libre elección, pero el tope de la carrera es 4
        libre("LE-1", "Deporte", 3, 4.5, "APROBADA");
        libre("LE-2", "Música", 3, 4.0, "APROBADA");
        libre("LE-3", "Teatro", 2, null, "EN_CURSO");
        libre("LE-4", "Pintura", 2, 2.0, "PERDIDA");

        // (4*4.0 + 3*2.0 + 3*4.5 + 3*4.0 + 2*2.0) / 15 = 51.5 / 15
        historial.add(new HistoriaAcademica(10L, USUARIO, "1000004", 1, 4.0, "APROBADA"));
        historial.add(new HistoriaAcademica(11L, USUARIO, "2016375", 1, 2.0, "PERDIDA"));

        when(rutaService.calcularRuta(USUARIO, CARRERA)).thenReturn(
            new RutaSugerida(List.of(new MallaSemestre(1, 12, List.of())), 3, List.of())
        );

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(51.5 / 15.0, res.papa(), 1e-6);
        assertEquals(3, res.materiasAprobadas());      // 1 malla + 2 libres
        assertEquals(2, res.materiasCursando());       // 1 malla + 1 libre
        assertEquals(2, res.materiasPerdidas());       // 1 malla + 1 libre
        assertEquals(8, res.creditosAprobados());      // 4 malla + 4 tope libre
        assertEquals(40.0, res.porcentajeProgreso());  // 8 / 20 * 100
        assertEquals(3, res.semestreEstimadoGraduacion());

        // El resumen por tipología va en CRÉDITOS: (tipología, total, aprobados, pendientes, cursando)
        assertEquals(3, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 4, 4, 0, 0), res.porTipologia().get(0));
        assertEquals(new ResumenTipologia("C", 9, 0, 6, 3), res.porTipologia().get(1));
        // Libre: total = max(tope 4, 6 aprobados + 2 cursando) = 8
        assertEquals(new ResumenTipologia("L", 8, 6, 0, 2), res.porTipologia().get(2));
    }

    @Test
    @DisplayName("obtenerResumen excluye nivelación de conteos y tipologías pero la incluye en PAPA")
    void obtenerResumenExcluyeNivelacionDeAvancePeroNoDePapa() {
        creditosLibreMax = 0; // sin tope de libre elección: no aparece la fila "L"
        malla(
            materia("1000001", "Matemáticas Básicas", 4, "P"),
            materia("1000002", "Lectoescritura", 4, "P"),
            materia("1000004", "Cálculo", 4, "B")
        );
        estados.put("1000001", "APROBADA");
        estados.put("1000002", "EN_CURSO");
        estados.put("1000004", "APROBADA");

        // 1000001 es nivelación pero igual entra al cálculo del PAPA
        historial.add(new HistoriaAcademica(1L, USUARIO, "1000001", 1, 5.0, "APROBADA"));
        historial.add(new HistoriaAcademica(2L, USUARIO, "1000004", 1, 3.0, "APROBADA"));

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(1, res.materiasAprobadas());
        assertEquals(0, res.materiasCursando());
        assertEquals(4, res.creditosAprobados());
        assertEquals(4.0, res.papa(), 1e-6);           // (4*5.0 + 4*3.0) / 8
        assertEquals(1, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 4, 4, 0, 0), res.porTipologia().get(0));
    }

    @Test
    @DisplayName("obtenerResumen maneja creditosLibreEleccion null, tipología null y progreso limitado al 100%")
    void obtenerResumenTopeCeroTipologiaNullYProgresoMaximo() {
        creditosTotalesCarrera = 4;
        creditosLibreMax = null;    // tope libre = 0
        malla(materia("1000004", "Cátedra Especial", 6, null));
        estados.put("1000004", "APROBADA");

        libre("LE-1", "Deporte", 3, 4.5, "APROBADA");

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(6, res.creditosAprobados());      // 6 malla + 0 tope libre
        assertEquals(100.0, res.porcentajeProgreso()); // 6/4 = 150%, topado a 100.0

        // Las tipologías salen ordenadas por nombre: "L" antes que "SIN_TIPOLOGIA"
        assertEquals(2, res.porTipologia().size());
        assertEquals(new ResumenTipologia("L", 3, 3, 0, 0), res.porTipologia().get(0));
        assertEquals(new ResumenTipologia("SIN_TIPOLOGIA", 6, 6, 0, 0), res.porTipologia().get(1));
    }

    @Test
    @DisplayName("obtenerResumen devuelve progreso 0.0 cuando creditosTotales es 0 y PAPA null sin notas válidas")
    void obtenerResumenCreditosCeroYSinNotasValidas() {
        creditosTotalesCarrera = 0;
        creditosLibreMax = 0;       // sin tope: no aparece la fila "L"
        malla(
            materia("1000004", "Cálculo", 4, "B"),
            materia("1000005", "Taller sin créditos", 0, "B")
        );

        // registros ignorados en calcularPapa: nota null, fuera de malla, y materia con 0 créditos
        historial.add(new HistoriaAcademica(1L, USUARIO, "1000004", 1, null, "EN_CURSO"));
        historial.add(new HistoriaAcademica(2L, USUARIO, "9999999", 1, 5.0, "APROBADA"));
        historial.add(new HistoriaAcademica(3L, USUARIO, "1000005", 1, 5.0, "APROBADA"));

        // libres ignoradas en calcularPapa: créditos null y créditos 0 (cuentan como materia, pero con 0 créditos)
        libre("LE-1", "Danza", null, 5.0, "APROBADA");
        libre("LE-2", "Coro", 0, 5.0, "EN_CURSO");

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertNull(res.papa());
        assertEquals(0.0, res.porcentajeProgreso());
        assertNull(res.semestreEstimadoGraduacion());
        assertEquals(0, res.creditosAprobados());
        assertEquals(1, res.materiasAprobadas());      // LE-1 (0 créditos)
        assertEquals(1, res.materiasCursando());       // LE-2 (0 créditos)
        // sin créditos de libre elección ni tope -> no aparece tipología L
        assertEquals(1, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 4, 0, 4, 0), res.porTipologia().get(0));
    }

    @Test
    @DisplayName("obtenerResumen incluye tipología L cuando solo hay libre elección en curso")
    void obtenerResumenLibreEleccionSoloEnCurso() {
        malla(materia("1000004", "Cálculo", 4, "B"));
        libre("LE-1", "Ajedrez", 3, null, "EN_CURSO");

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(2, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 4, 0, 4, 0), res.porTipologia().get(0));
        // Libre: total = max(tope 4, 3 cursando) = 4 -> 3 cursando, 1 pendiente
        assertEquals(new ResumenTipologia("L", 4, 0, 1, 3), res.porTipologia().get(1));
    }
}