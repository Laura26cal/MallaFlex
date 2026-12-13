package com.mallaflex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.repository.MateriaRepository;

class CambioCarreraServiceTest {

    private static final Long USUARIO_ID = 1L;
    private static final String NUEVA = "2880";

    private HistoriaAcademicaRepository historiaRepo;
    private MateriaRepository materiaRepo;
    private MallaRepository mallaRepo;
    private MateriaOpcionRepository opcionRepo;
    private CambioCarreraService service;

    @BeforeEach
    void preparar() {
        historiaRepo = mock(HistoriaAcademicaRepository.class);
        materiaRepo = mock(MateriaRepository.class);
        mallaRepo = mock(MallaRepository.class);
        opcionRepo = mock(MateriaOpcionRepository.class);
        service = new CambioCarreraService(historiaRepo, materiaRepo, mallaRepo, opcionRepo);
    }

    private HistoriaAcademica intento(String codigo, int matricula) {
        return new HistoriaAcademica(null, USUARIO_ID, codigo, matricula, 4.0, "APROBADA");
    }

    @Test
    @DisplayName("convierte en libre elección las materias que no están en la nueva malla")
    void convierteLasQueNoEstanEnLaMalla() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(intento("1000004", 1), intento("1000004", 2)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "1000004")).thenReturn(false);
        when(opcionRepo.findMateriasByOpcion("1000004")).thenReturn(List.of());
        when(materiaRepo.findById("1000004")).thenReturn(Optional.of(new Materia("1000004", "Cálculo diferencial", 4)));
        when(materiaRepo.existsByCodigo("LE-1000004")).thenReturn(false);

        assertEquals(1, service.convertirALibreEleccion(USUARIO_ID, NUEVA));

        verify(materiaRepo).save(new Materia("LE-1000004", "Cálculo diferencial", 4));
        verify(historiaRepo).cambiarMateria(USUARIO_ID, "1000004", "LE-1000004");
    }

    @Test
    @DisplayName("no toca las materias que están en la nueva malla ni las que ya son libres")
    void noTocaLasDeLaMallaNiLasLibres() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(intento("1000003", 1), intento("LE-1000012-B", 2)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "1000003")).thenReturn(true);

        assertEquals(0, service.convertirALibreEleccion(USUARIO_ID, NUEVA));

        verify(historiaRepo, never()).cambiarMateria(any(), any(), any());
        verify(materiaRepo, never()).save(any());
    }

    @Test
    @DisplayName("no convierte una materia que es opción de una materia de la nueva malla")
    void noConvierteOpcionesDeLaMalla() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(intento("2016377", 1)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "2016377")).thenReturn(false);
        when(opcionRepo.findMateriasByOpcion("2016377")).thenReturn(List.of(new Materia("1000004", "Cálculo diferencial", 4)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "1000004")).thenReturn(true);

        assertEquals(0, service.convertirALibreEleccion(USUARIO_ID, NUEVA));

        verify(historiaRepo, never()).cambiarMateria(any(), any(), any());
    }

    @Test
    @DisplayName("reutiliza la materia LE- si ya existe")
    void reutilizaLaMateriaLibreExistente() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(intento("1000004", 1)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "1000004")).thenReturn(false);
        when(opcionRepo.findMateriasByOpcion("1000004")).thenReturn(List.of());
        when(materiaRepo.findById("1000004")).thenReturn(Optional.of(new Materia("1000004", "Cálculo diferencial", 4)));
        when(materiaRepo.existsByCodigo("LE-1000004")).thenReturn(true);

        assertEquals(1, service.convertirALibreEleccion(USUARIO_ID, NUEVA));

        verify(materiaRepo, never()).save(any());
        verify(historiaRepo).cambiarMateria(USUARIO_ID, "1000004", "LE-1000004");
    }
}