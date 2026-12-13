package com.mallaflex.service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.LibreEleccion;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.LibreEleccionRepository;
import com.mallaflex.repository.UsuarioRepository;
import com.mallaflex.service.LibreEleccionService.CumplimientoLibreEleccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LibreEleccionServiceTest {

    private static final Long USUARIO_ID = 1L;
    private static final String CARRERA = "2879";

    private LibreEleccionRepository repo;
    private UsuarioRepository usuarioRepo;
    private CatalogoConsultaService catalogo;
    private LibreEleccionService service;

    @BeforeEach
    void preparar() {
        repo = mock(LibreEleccionRepository.class);
        usuarioRepo = mock(UsuarioRepository.class);
        catalogo = mock(CatalogoConsultaService.class);

        service = new LibreEleccionService(repo, usuarioRepo, catalogo);
    }

    private Usuario usuario(String carreraCodigo) {
        return new Usuario(USUARIO_ID, "Ana", "ana@unal.edu.co", "hash", "ESTUDIANTE", carreraCodigo, true);
    }

    private Carrera carrera(Integer creditosLibre) {
        return new Carrera(CARRERA, "Sistemas", "2008", 165, 10, creditosLibre);
    }

    // Create, Read, Update, Delete de libre eleccion
    @Test
    @DisplayName("listar retorna las materias registradas del usuario")
    void listarMaterias() {
        List<LibreEleccion> lista = List.of(
            new LibreEleccion(1L, USUARIO_ID, "Deporte", 3, 1, 4.5, "APROBADA")
        );
        when(repo.findByUsuarioId(USUARIO_ID)).thenReturn(lista);

        assertEquals(lista, service.listar(USUARIO_ID));
    }

    @Test
    @DisplayName("registrar guarda la materia recortando nombre y calculando estado segun la nota")
    void registrarCalculaEstados() {
        service.registrar(USUARIO_ID, "  Deporte  ", 3, 1, null);
        service.registrar(USUARIO_ID, "Musica", 2, 1, 3.0);
        service.registrar(USUARIO_ID, "Teatro", 2, 2, 2.9);

        ArgumentCaptor<LibreEleccion> captor = ArgumentCaptor.forClass(LibreEleccion.class);
        verify(repo, times(3)).save(captor.capture());

        List<LibreEleccion> guardados = captor.getAllValues();
        assertEquals(new LibreEleccion(null, USUARIO_ID, "Deporte", 3, 1, null, "EN_CURSO"), guardados.get(0));
        assertEquals(new LibreEleccion(null, USUARIO_ID, "Musica", 2, 1, 3.0, "APROBADA"), guardados.get(1));
        assertEquals(new LibreEleccion(null, USUARIO_ID, "Teatro", 2, 2, 2.9, "PERDIDA"), guardados.get(2));
    }

    @Test
    @DisplayName("registrar valida nombre, creditos, matricula y rango de nota")
    void registrarValidaciones() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, null, 3, 1, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "   ", 3, 1, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", null, 1, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", 0, 1, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", 3, null, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", 3, 0, 4.0));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", 3, 1, -0.1));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(USUARIO_ID, "Deporte", 3, 1, 5.1));

        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("actualizar modifica la materia existente o lanza RecursoNoEncontradoException")
    void actualizarExitoYError() {
        LibreEleccion esperada = new LibreEleccion(10L, USUARIO_ID, "Danza", 3, 1, 4.2, "APROBADA");
        when(repo.update(esperada)).thenReturn(true);

        service.actualizar(USUARIO_ID, 10L, "  Danza  ", 3, 1, 4.2);
        verify(repo).update(esperada);

        LibreEleccion inexistente = new LibreEleccion(99L, USUARIO_ID, "Danza", 3, 1, 4.2, "APROBADA");
        when(repo.update(inexistente)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class,
            () -> service.actualizar(USUARIO_ID, 99L, "Danza", 3, 1, 4.2));
    }

    @Test
    @DisplayName("eliminar borra la materia existente o lanza RecursoNoEncontradoException")
    void eliminarExitoYError() {
        when(repo.delete(10L, USUARIO_ID)).thenReturn(true);
        when(repo.delete(99L, USUARIO_ID)).thenReturn(false);

        service.eliminar(USUARIO_ID, 10L);
        verify(repo).delete(10L, USUARIO_ID);

        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(USUARIO_ID, 99L));
    }

    // Creditos aprobados y cumplimiento

    @Test
    @DisplayName("creditosAprobados suma solo los creditos de materias en estado APROBADA")
    void creditosAprobadosSumaSoloAprobadas() {
        when(repo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
            new LibreEleccion(1L, USUARIO_ID, "Deporte", 3, 1, 4.5, "APROBADA"),
            new LibreEleccion(2L, USUARIO_ID, "Musica", 2, 1, 3.8, "APROBADA"),
            new LibreEleccion(3L, USUARIO_ID, "Teatro", 4, 1, null, "EN_CURSO"),
            new LibreEleccion(4L, USUARIO_ID, "Pintura", 3, 1, 2.0, "PERDIDA")
        ));

        assertEquals(5, service.creditosAprobados(USUARIO_ID));
    }

    @Test
    @DisplayName("validarCumplimiento valida usuario, carrera asignada y calcula creditos faltantes")
    void validarCumplimientoCasos() {
        when(usuarioRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.validarCumplimiento(99L));

        when(usuarioRepo.findById(USUARIO_ID)).thenReturn(Optional.of(usuario(null)));
        assertThrows(ReglaNegocioException.class, () -> service.validarCumplimiento(USUARIO_ID));

        when(usuarioRepo.findById(USUARIO_ID)).thenReturn(Optional.of(usuario(CARRERA)));
        when(catalogo.obtenerCarrera(CARRERA)).thenReturn(carrera(10));
        when(repo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
            new LibreEleccion(1L, USUARIO_ID, "Deporte", 4, 1, 4.0, "APROBADA")
        ));

        CumplimientoLibreEleccion parcial = service.validarCumplimiento(USUARIO_ID);
        assertEquals(new CumplimientoLibreEleccion(10, 4, 6, false), parcial);

        when(repo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
            new LibreEleccion(1L, USUARIO_ID, "Deporte", 12, 1, 4.0, "APROBADA")
        ));
        CumplimientoLibreEleccion cumplido = service.validarCumplimiento(USUARIO_ID);
        assertEquals(new CumplimientoLibreEleccion(10, 12, 0, true), cumplido);

        when(catalogo.obtenerCarrera(CARRERA)).thenReturn(carrera(null));
        CumplimientoLibreEleccion sinRequisito = service.validarCumplimiento(USUARIO_ID);
        assertEquals(new CumplimientoLibreEleccion(0, 12, 0, true), sinRequisito);
    }
}
