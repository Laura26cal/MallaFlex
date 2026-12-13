package com.mallaflex.service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.MateriaMalla;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.repository.CarreraRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CatalogoConsultaServiceTest {

    private static final String CARRERA = "2879";

    private CarreraRepository carreraRepo;
    private MateriaRepository materiaRepo;
    private MallaRepository mallaRepo;
    private CatalogoConsultaService service;

    @BeforeEach
    void preparar() {
        carreraRepo = mock(CarreraRepository.class);
        materiaRepo = mock(MateriaRepository.class);
        mallaRepo = mock(MallaRepository.class);
        service = new CatalogoConsultaService(carreraRepo, materiaRepo, mallaRepo);
    }

    private Carrera carrera(String codigo, String nombre) {
        return new Carrera(codigo, nombre, "2008", 165, 10, 30);
    }

    private MateriaMalla materiaMalla(String codigo, String nombre, int creditos, Integer semestre) {
        return new MateriaMalla(codigo, nombre, creditos, "B", semestre, false);
    }

    // Consultas de carreras
    @Test
    @DisplayName("listarCarreras y contarMateriasPorCarrera retornan la lista y conteo por codigo")
    void listarYContarCarreras() {
        Carrera c1 = carrera("2879", "Sistemas");
        Carrera c2 = carrera("2880", "Industrial");
        when(carreraRepo.findAll()).thenReturn(List.of(c1, c2));
        when(mallaRepo.findMateriasByCarrera("2879")).thenReturn(List.of(
                materiaMalla("1000004", "Calculo", 4, 1),
                materiaMalla("2015734", "Programacion", 3, 1)
        ));
        when(mallaRepo.findMateriasByCarrera("2880")).thenReturn(List.of());

        assertEquals(List.of(c1, c2), service.listarCarreras());
        Map<String, Integer> conteo = service.contarMateriasPorCarrera();
        assertEquals(2, conteo.get("2879"));
        assertEquals(0, conteo.get("2880"));
    }

    @Test
    @DisplayName("obtenerCarrera retorna la carrera existente o lanza RecursoNoEncontradoException")
    void obtenerCarreraExitoYError() {
        Carrera c = carrera(CARRERA, "Sistemas");
        when(carreraRepo.findById(CARRERA)).thenReturn(Optional.of(c));
        when(carreraRepo.findById("9999")).thenReturn(Optional.empty());

        assertEquals(c, service.obtenerCarrera(CARRERA));
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerCarrera("9999"));
    }

    // Consultas de materias y requisitos
    @Test
    @DisplayName("listarMaterias y obtenerMateriaBasica retornan datos o lanzan RecursoNoEncontradoException")
    void listarYObtenerMateriaBasica() {
        Materia m = new Materia("1000004", "Calculo Diferencial", 4);
        when(materiaRepo.findAll()).thenReturn(List.of(m));
        when(materiaRepo.findById("1000004")).thenReturn(Optional.of(m));
        when(materiaRepo.findById("0000000")).thenReturn(Optional.empty());

        assertEquals(List.of(m), service.listarMaterias());
        assertEquals(m, service.obtenerMateriaBasica("1000004"));
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerMateriaBasica("0000000"));
    }

    @Test
    @DisplayName("obtenerPrerrequisitos y obtenerCorrequisitos validan existencia y retornan codigos")
    void obtenerPrerrequisitosYCorrequisitos() {
        Materia m = new Materia("2015734", "Programacion", 3);
        when(materiaRepo.findById("2015734")).thenReturn(Optional.of(m));
        when(materiaRepo.findPrerrequisitosByMateria(CARRERA, "2015734")).thenReturn(List.of("1000004"));
        when(materiaRepo.findCorrequisitosByMateria(CARRERA, "2015734")).thenReturn(List.of("2015735"));

        assertEquals(List.of("1000004"), service.obtenerPrerrequisitos(CARRERA, "2015734"));
        assertEquals(List.of("2015735"), service.obtenerCorrequisitos(CARRERA, "2015734"));

        when(materiaRepo.findById("9999999")).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPrerrequisitos(CARRERA, "9999999"));
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerCorrequisitos(CARRERA, "9999999"));
    }

    // Construccion de malla y detalle de materia
    @Test
    @DisplayName("obtenerMalla agrupa por semestre ordenado, asigna 0 a semestre null y suma creditos")
    void obtenerMallaAgrupaYSumaCreditos() {
        when(carreraRepo.findById(CARRERA)).thenReturn(Optional.of(carrera(CARRERA, "Sistemas")));
        when(mallaRepo.findMateriasByCarrera(CARRERA)).thenReturn(List.of(
                materiaMalla("2015734", "Programacion", 3, 2),
                materiaMalla("1000004", "Calculo", 4, 1),
                materiaMalla("9000001", "Electiva sin semestre", 2, null)
        ));
        when(materiaRepo.findPrerrequisitosByMateria(CARRERA, "2015734")).thenReturn(List.of("1000004"));
        when(materiaRepo.findCorrequisitosByMateria(anyString(), anyString())).thenReturn(List.of());

        MallaCarrera malla = service.obtenerMalla(CARRERA);
        assertEquals(9, malla.creditosMalla());
        assertEquals(3, malla.semestres().size());
        assertEquals(0, malla.semestres().get(0).semestre());
        assertEquals(2, malla.semestres().get(0).creditos());
        assertEquals(1, malla.semestres().get(1).semestre());
        assertEquals(4, malla.semestres().get(1).creditos());
        assertEquals(2, malla.semestres().get(2).semestre());
        assertEquals(3, malla.semestres().get(2).creditos());
        assertEquals(List.of("1000004"), malla.semestres().get(2).materias().get(0).prerrequisitos());
    }

    @Test
    @DisplayName("obtenerMateria retorna detalle si pertenece a la carrera o lanza RecursoNoEncontradoException")
    void obtenerMateriaEnCarrera() {
        when(carreraRepo.findById(CARRERA)).thenReturn(Optional.of(carrera(CARRERA, "Sistemas")));
        when(mallaRepo.findMateriasByCarrera(CARRERA)).thenReturn(List.of(
                materiaMalla("1000004", "Calculo", 4, 1)
        ));
        when(materiaRepo.findPrerrequisitosByMateria(CARRERA, "1000004")).thenReturn(List.of());
        when(materiaRepo.findCorrequisitosByMateria(CARRERA, "1000004")).thenReturn(List.of("1000005"));

        MateriaDetalle detalle = service.obtenerMateria(CARRERA, "1000004");
        assertEquals("1000004", detalle.codigo());
        assertEquals(List.of("1000005"), detalle.correquisitos());
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerMateria(CARRERA, "9999999"));
    }
}
