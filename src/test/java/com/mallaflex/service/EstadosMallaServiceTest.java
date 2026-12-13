package com.mallaflex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import com.mallaflex.entity.*;
import com.mallaflex.repository.*;

public class EstadosMallaServiceTest {

    private List<MateriaDetalle> malla = new ArrayList<>();
    private List<HistoriaAcademica> historia = new ArrayList<>();
    private Map<String, List<Materia>> opcionPara = new HashMap<>();

    private MateriaDetalle m(String c, List<String> pre, List<String> co, boolean completa) {
        return new MateriaDetalle(c, c, 3, "T", 1, completa, pre, co);
    }

    private void hist(String c, String estado) {
        historia.add(new HistoriaAcademica(1L, 1L, c, 1, null, estado));
    }

    private class FConsulta extends CatalogoConsultaService {
        FConsulta() { super(null, null, null); }
        @Override
        public MallaCarrera obtenerMalla(String c) {
            Carrera car = new Carrera(c, "X", "p", 100, 10, 0);
            return new MallaCarrera(car, 0, List.of(new MallaSemestre(1, 0, malla)));
        }
    }

    private class FHist extends HistoriaAcademicaRepository {
        FHist() { super((JdbcTemplate) null); }
        @Override
        public List<HistoriaAcademica> findByUsuarioId(Long u) { return historia; }
    }

    private class FOpc extends MateriaOpcionRepository {
        FOpc() { super((JdbcTemplate) null); }
        @Override
        public List<Materia> findMateriasByOpcion(String o) { return opcionPara.getOrDefault(o, List.of()); }
    }

    private Map<String, String> estados() {
        return new EstadosMallaService(new FConsulta(), new FHist(), new FOpc()).estadosMalla(1L, "X");
    }

    @BeforeEach
    void reset() {
        malla.clear();
        historia.clear();
        opcionPara.clear();
    }

    @Test
    void estadosBasicosYJerarquia() {
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("B", List.of("A"), List.of(), false));
        assertEquals("DESBLOQUEADA", estados().get("A"));
        assertEquals("BLOQUEADA", estados().get("B"));

        hist("A", "APROBADA");
        assertEquals("APROBADA", estados().get("A"));
        assertEquals("DESBLOQUEADA", estados().get("B"));

        hist("B", "EN_CURSO");
        assertEquals("EN_CURSO", estados().get("B"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        hist("A", "PERDIDA");
        assertEquals("PERDIDA", estados().get("A"));
        hist("A", "EN_CURSO");
        assertEquals("EN_CURSO", estados().get("A"));
        hist("A", "APROBADA");
        assertEquals("APROBADA", estados().get("A"));
    }

    @Test
    void opcionesDeGrado() {
        malla.add(m("TG", List.of(), List.of(), false));
        malla.add(m("SIG", List.of("TG"), List.of(), false));
        opcionPara.put("OPC", List.of(new Materia("TG", "Trabajo de grado", 6)));

        assertEquals("DESBLOQUEADA", estados().get("TG"));
        assertEquals("BLOQUEADA", estados().get("SIG"));

        hist("OPC", "APROBADA");
        assertEquals("APROBADA", estados().get("TG"));
        assertEquals("DESBLOQUEADA", estados().get("SIG"));

        reset();
        malla.add(m("TG", List.of(), List.of(), false));
        opcionPara.put("OPC", List.of(new Materia("TG", "t", 6)));
        hist("OPC", "EN_CURSO");
        assertEquals("EN_CURSO", estados().get("TG"));

        hist("TG", "PERDIDA");
        assertEquals("EN_CURSO", estados().get("TG"));
        hist("OPC", "APROBADA");
        assertEquals("APROBADA", estados().get("TG"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        hist("OTRA", "EN_CURSO");
        assertEquals("DESBLOQUEADA", estados().get("A"));
    }

    @Test
    void requisitosDeMallaCompleta() {
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("B", List.of(), List.of(), false));
        malla.add(m("TG", List.of("A"), List.of(), true));
        hist("A", "APROBADA");
        assertEquals("BLOQUEADA", estados().get("TG"));

        hist("B", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("TG"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("TG", List.of(), List.of(), true));
        assertEquals("BLOQUEADA", estados().get("TG"));
        hist("TG", "EN_CURSO");
        hist("A", "APROBADA");
        assertEquals("EN_CURSO", estados().get("TG"));

        reset();
        malla.add(m("TG", List.of(), List.of(), true));
        assertEquals("DESBLOQUEADA", estados().get("TG"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("TG", List.of(), List.of(), true));
        opcionPara.put("OPC", List.of(new Materia("A", "a", 3)));
        hist("OPC", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("TG"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("TG1", List.of(), List.of(), true));
        malla.add(m("TG2", List.of(), List.of(), true));
        assertEquals("BLOQUEADA", estados().get("TG1"));
        hist("A", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("TG1"));
        assertEquals("DESBLOQUEADA", estados().get("TG2"));
    }

    @Test
    void correquisitosYMateriasExternas() {
        malla.add(m("P", List.of(), List.of(), false));
        malla.add(m("B", List.of("P"), List.of(), false));
        malla.add(m("A", List.of(), List.of("B"), false));
        assertEquals("BLOQUEADA", estados().get("A"));

        hist("P", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("A"));
        hist("B", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("A"));

        reset();
        malla.add(m("A", List.of(), List.of("FUERA"), false));
        assertEquals("DESBLOQUEADA", estados().get("A"));

        reset();
        malla.add(m("A", List.of(), List.of("B"), false));
        malla.add(m("B", List.of(), List.of("A"), false));
        assertEquals("DESBLOQUEADA", estados().get("A"));
        assertEquals("DESBLOQUEADA", estados().get("B"));

        reset();
        malla.add(m("B", List.of("FUERA"), List.of(), false));
        assertEquals("DESBLOQUEADA", estados().get("B"));

        reset();
        malla.add(m("A", List.of(), List.of(), false));
        malla.add(m("B", List.of("A", "FUERA"), List.of(), false));
        assertEquals("BLOQUEADA", estados().get("B"));
        hist("A", "APROBADA");
        assertEquals("DESBLOQUEADA", estados().get("B"));

        reset();
        malla.add(m("B", List.of("FUERA"), List.of(), false));
        malla.add(m("A", List.of(), List.of("B"), false));
        assertEquals("DESBLOQUEADA", estados().get("A"));
    }
}
