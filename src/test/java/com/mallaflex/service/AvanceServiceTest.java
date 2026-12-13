package com.mallaflex.service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.LibreEleccion;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.ResumenAcademico;
import com.mallaflex.entity.ResumenTipologia;
import com.mallaflex.entity.RutaSugerida;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.LibreEleccionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AvanceServiceTest {

    private static final Long USUARIO = 1L;
    private static final String CARRERA = "2879";

    private CatalogoConsultaService catalogo;
    private EstadosMallaService estadosService;
    private HistoriaAcademicaRepository historiaRepo;
    private LibreEleccionRepository libreRepo;
    private RutaService rutaService;
    private AvanceService service;

    // estado simulado del estudiante para cada escenario
    private final Map<String, String> estados = new HashMap<>();
    private final List<HistoriaAcademica> historial = new ArrayList<>();
    private final List<LibreEleccion> libres = new ArrayList<>();
    private int creditosTotalesCarrera = 20;
    private Integer creditosLibreMax = 4;

    @BeforeEach
    void preparar() {
        catalogo = mock(CatalogoConsultaService.class);
        estadosService = mock(EstadosMallaService.class);
        historiaRepo = mock(HistoriaAcademicaRepository.class);
        libreRepo = mock(LibreEleccionRepository.class);
        rutaService = mock(RutaService.class);

        service = new AvanceService(catalogo, estadosService, historiaRepo, libreRepo, rutaService);

        when(historiaRepo.findByUsuarioId(USUARIO)).thenReturn(historial);
        when(libreRepo.findByUsuarioId(USUARIO)).thenReturn(libres);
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
        libres.add(new LibreEleccion(1L, USUARIO, "Deporte", 3, 1, 4.5, "APROBADA"));
        libres.add(new LibreEleccion(2L, USUARIO, "Música", 3, 1, 4.0, "APROBADA"));
        libres.add(new LibreEleccion(3L, USUARIO, "Teatro", 2, 1, null, "EN_CURSO"));
        libres.add(new LibreEleccion(4L, USUARIO, "Pintura", 2, 1, 2.0, "PERDIDA"));

        // (4*4.0 + 3*2.0 + 3*4.5 + 3*4.0 + 2*2.0) / 15 = 51.5 / 15
        historial.add(new HistoriaAcademica(1L, USUARIO, "1000004", 1, 4.0, "APROBADA"));
        historial.add(new HistoriaAcademica(2L, USUARIO, "2016375", 1, 2.0, "PERDIDA"));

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

        assertEquals(3, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 1, 1, 0, 0), res.porTipologia().get(0));
        assertEquals(new ResumenTipologia("C", 3, 0, 2, 1), res.porTipologia().get(1));
        assertEquals(new ResumenTipologia("L", 3, 2, 0, 1), res.porTipologia().get(2));
    }

    @Test
    @DisplayName("obtenerResumen excluye nivelación de conteos y tipologías pero la incluye en PAPA")
    void obtenerResumenExcluyeNivelacionDeAvancePeroNoDePapa() {
        malla(
            materia("1000001", "Matemáticas Básicas", 4, "P"),
            materia("1000002", "Lectoescritura", 4, "Nivelación (p)"),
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
        assertEquals(new ResumenTipologia("B", 1, 1, 0, 0), res.porTipologia().get(0));
    }

        @Test
    @DisplayName("obtenerResumen maneja creditosLibreEleccion null, tipología null y progreso limitado al 100%")
    void obtenerResumenTopeCeroTipologiaNullYProgresoMaximo() {
        creditosTotalesCarrera = 4;
        creditosLibreMax = null;    // tope libre = 0
        malla(materia("1000004", "Cátedra Especial", 6, null));
        estados.put("1000004", "APROBADA");

        libres.add(new LibreEleccion(1L, USUARIO, "Deporte", 3, 1, 4.5, "APROBADA"));

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(6, res.creditosAprobados());      // 6 malla + 0 tope libre
        assertEquals(100.0, res.porcentajeProgreso()); // 6/4 = 150%, topado a 100.0
        assertEquals(2, res.porTipologia().size());
        assertEquals(new ResumenTipologia("SIN_TIPOLOGIA", 1, 1, 0, 0), res.porTipologia().get(0));
        assertEquals(new ResumenTipologia("L", 1, 1, 0, 0), res.porTipologia().get(1));
    }

    @Test
    @DisplayName("obtenerResumen devuelve progreso 0.0 cuando creditosTotales es 0 y PAPA null sin notas válidas")
    void obtenerResumenCreditosCeroYSinNotasValidas() {
        creditosTotalesCarrera = 0;
        malla(
            materia("1000004", "Cálculo", 4, "B"),
            materia("1000005", "Taller sin créditos", 0, "B")
        );

        // registros ignorados en calcularPapa: nota null, fuera de malla, y materia con 0 créditos
        historial.add(new HistoriaAcademica(1L, USUARIO, "1000004", 1, null, "EN_CURSO"));
        historial.add(new HistoriaAcademica(2L, USUARIO, "9999999", 1, 5.0, "APROBADA"));
        historial.add(new HistoriaAcademica(3L, USUARIO, "1000005", 1, 5.0, "APROBADA"));

        // libres ignoradas en calcularPapa: nota null, créditos null, créditos 0
        libres.add(new LibreEleccion(1L, USUARIO, "Club", 2, 1, null, "OTRO_ESTADO"));
        libres.add(new LibreEleccion(2L, USUARIO, "Danza", null, 1, 5.0, "OTRO_ESTADO"));
        libres.add(new LibreEleccion(3L, USUARIO, "Coro", 0, 1, 5.0, "OTRO_ESTADO"));

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertNull(res.papa());
        assertEquals(0.0, res.porcentajeProgreso());
        assertNull(res.semestreEstimadoGraduacion());
        // no hay libres aprobadas ni en curso -> no aparece tipología L
        assertEquals(1, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 2, 0, 2, 0), res.porTipologia().get(0));
    }

    @Test
    @DisplayName("obtenerResumen incluye tipología L cuando solo hay libre elección en curso")
    void obtenerResumenLibreEleccionSoloEnCurso() {
        malla(materia("1000004", "Cálculo", 4, "B"));
        libres.add(new LibreEleccion(1L, USUARIO, "Ajedrez", 3, 1, null, "EN_CURSO"));

        ResumenAcademico res = service.obtenerResumen(USUARIO, CARRERA);

        assertEquals(2, res.porTipologia().size());
        assertEquals(new ResumenTipologia("B", 1, 0, 1, 0), res.porTipologia().get(0));
        assertEquals(new ResumenTipologia("L", 1, 0, 0, 1), res.porTipologia().get(1));
    }
}
