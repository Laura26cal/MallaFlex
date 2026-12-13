package com.mallaflex.service;

import com.mallaflex.entity.Materia;
import com.mallaflex.entity.NivelacionRequerida;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.NivelacionRequeridaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NivelacionServiceTest {

    private static final Long USUARIO_ID = 1L;
    private static final String MATERIA = "1000001";

    private NivelacionRequeridaRepository repo;
    private CatalogoConsultaService catalogo;
    private NivelacionService service;

    @BeforeEach
    void preparar() {
        repo = mock(NivelacionRequeridaRepository.class);
        catalogo = mock(CatalogoConsultaService.class);
        service = new NivelacionService(repo, catalogo);
    }

    // Consultas de nivelaciones

    @Test
    @DisplayName("listarRequeridas, listarPendientes, listarCumplidas y tieneTodasCumplidas consultan el repositorio")
    void consultasDeNivelaciones() {
        NivelacionRequerida req = new NivelacionRequerida(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE);
        when(repo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(req));
        when(repo.findMateriasByUsuarioIdAndEstado(USUARIO_ID, NivelacionService.PENDIENTE)).thenReturn(List.of(MATERIA));
        when(repo.findMateriasByUsuarioIdAndEstado(USUARIO_ID, NivelacionService.CUMPLIDA)).thenReturn(List.of("1000002"));

        assertEquals(List.of(req), service.listarRequeridas(USUARIO_ID));
        assertEquals(List.of(MATERIA), service.listarPendientes(USUARIO_ID));
        assertEquals(List.of("1000002"), service.listarCumplidas(USUARIO_ID));
        assertFalse(service.tieneTodasCumplidas(USUARIO_ID));

        when(repo.findMateriasByUsuarioIdAndEstado(USUARIO_ID, NivelacionService.PENDIENTE)).thenReturn(List.of());
        assertTrue(service.tieneTodasCumplidas(USUARIO_ID));
    }

    // Registro de nivelacion requerida

    @Test
    @DisplayName("registrarRequerida valida existencia de materia, evita duplicados y guarda como PENDIENTE")
    void registrarRequeridaExitoYError() {
        when(catalogo.obtenerMateriaBasica("9999999")).thenThrow(new RecursoNoEncontradoException("No existe"));
        assertThrows(RecursoNoEncontradoException.class, () -> service.registrarRequerida(USUARIO_ID, "9999999"));

        when(catalogo.obtenerMateriaBasica(MATERIA)).thenReturn(new Materia(MATERIA, "Matematicas Basicas", 4));
        when(repo.findMateriasByUsuarioId(USUARIO_ID)).thenReturn(List.of(MATERIA));
        assertThrows(ReglaNegocioException.class, () -> service.registrarRequerida(USUARIO_ID, MATERIA));

        when(repo.findMateriasByUsuarioId(USUARIO_ID)).thenReturn(List.of());
        service.registrarRequerida(USUARIO_ID, MATERIA);
        verify(repo).save(new NivelacionRequerida(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE));
    }

    // Actualizacion de cumplimiento

    @Test
    @DisplayName("actualizarCumplimiento y marcarCumplida validan estado, existencia y actualizan el registro")
    void actualizarYMarcarCumplida() {
        assertThrows(ReglaNegocioException.class,
            () -> service.actualizarCumplimiento(USUARIO_ID, MATERIA, "APROBADA"));
        verifyNoInteractions(repo);

        when(repo.updateEstado(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE)).thenReturn(false);
        assertThrows(RecursoNoEncontradoException.class,
            () -> service.actualizarCumplimiento(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE));

        when(repo.updateEstado(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE)).thenReturn(true);
        service.actualizarCumplimiento(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE);
        verify(repo, times(2)).updateEstado(USUARIO_ID, MATERIA, NivelacionService.PENDIENTE);

        when(repo.updateEstado(USUARIO_ID, MATERIA, NivelacionService.CUMPLIDA)).thenReturn(true);
        service.marcarCumplida(USUARIO_ID, MATERIA);
        verify(repo).updateEstado(USUARIO_ID, MATERIA, NivelacionService.CUMPLIDA);
    }
}
