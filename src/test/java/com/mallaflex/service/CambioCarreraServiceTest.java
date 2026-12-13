package com.mallaflex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.exception.ReglaNegocioException;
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
    private CatalogoConsultaService catalogo;
    private CambioCarreraService service;

    @BeforeEach
    void preparar() {
        historiaRepo = mock(HistoriaAcademicaRepository.class);
        materiaRepo = mock(MateriaRepository.class);
        mallaRepo = mock(MallaRepository.class);
        opcionRepo = mock(MateriaOpcionRepository.class);
        catalogo = mock(CatalogoConsultaService.class);
        service = new CambioCarreraService(historiaRepo, materiaRepo, mallaRepo, opcionRepo, catalogo);
        malla(10, 0);
    }

    // nueva malla con `libres` créditos de libre elección exigidos y una materia tipo L de `creditosL` créditos
    private void malla(int libres, int creditosL) {
        List<MateriaDetalle> materias = creditosL > 0
                ? List.of(new MateriaDetalle("CAT", "Cátedra", creditosL, "L", 1, false, List.of(), List.of()))
                : List.of();
        when(catalogo.obtenerMalla(NUEVA)).thenReturn(new MallaCarrera(
                new Carrera(NUEVA, "Nueva", "plan", 180, 10, libres), 0, List.of(new MallaSemestre(1, 0, materias))));
    }

    private HistoriaAcademica intento(String codigo, int matricula, Double nota, String estado) {
        return new HistoriaAcademica(null, USUARIO_ID, codigo, matricula, nota, estado);
    }

    private void materia(String codigo, String nombre, int creditos) {
        when(materiaRepo.findById(codigo)).thenReturn(Optional.of(new Materia(codigo, nombre, creditos)));
    }

    @Test
    @DisplayName("proponer lista las aprobadas fuera de la malla, ordenadas por matrícula, y calcula el cupo")
    void proponerListaYCalculaCupo() {
        malla(10, 2);
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("B", 2, 4.0, "APROBADA"),
                intento("A", 1, 3.5, "APROBADA"),
                intento("LE-X", 3, 4.5, "APROBADA")));          // libre ya registrada: ocupa 3 créditos
        materia("A", "Materia A", 3);
        materia("B", "Materia B", 4);
        materia("LE-X", "Libre X", 3);
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());

        CambioCarreraService.Propuesta p = service.proponer(USUARIO_ID, NUEVA);

        assertEquals(List.of("A", "B"), p.candidatas().stream().map(CambioCarreraService.Candidata::codigo).toList());
        assertEquals(3.5, p.candidatas().get(0).nota());
        assertEquals(5, p.cupo());                               // 10 - 2 (malla) - 3 (libre registrada)
    }

    @Test
    @DisplayName("proponer ignora las de la nueva malla, las perdidas y las opciones de materias de la malla")
    void proponerIgnoraLasQueNoAplican() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("EN_MALLA", 1, 4.0, "APROBADA"),
                intento("PERDIDA", 1, 2.0, "PERDIDA"),
                intento("OPCION", 1, 4.0, "APROBADA")));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "EN_MALLA")).thenReturn(true);
        when(opcionRepo.findMateriasByOpcion("OPCION")).thenReturn(List.of(new Materia("PRINCIPAL", "Principal", 4)));
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "PRINCIPAL")).thenReturn(true);

        assertEquals(List.of(), service.proponer(USUARIO_ID, NUEVA).candidatas());
    }

    @Test
    @DisplayName("las materias de nivelación no se proponen para homologar como libre elección")
    void proponerIgnoraLaNivelacion() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("INGLES", 1, 4.0, "APROBADA"), intento("A", 1, 3.5, "APROBADA")));
        materia("INGLES", "Inglés I", 3);
        materia("A", "Materia A", 3);
        when(mallaRepo.esNivelacion("INGLES")).thenReturn(true);
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());

        assertEquals(List.of("A"), service.proponer(USUARIO_ID, NUEVA).candidatas().stream()
                .map(CambioCarreraService.Candidata::codigo).toList());
        assertThrows(ReglaNegocioException.class, () -> service.homologar(USUARIO_ID, NUEVA, List.of("INGLES")));
    }

    @Test
    @DisplayName("homologar convierte solo las elegidas y deja las demás en la historia")
    void homologarSoloLasElegidas() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("A", 1, 3.5, "APROBADA"), intento("B", 2, 4.0, "APROBADA")));
        materia("A", "Materia A", 3);
        materia("B", "Materia B", 4);
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());
        when(materiaRepo.existsByCodigo("LE-A")).thenReturn(false);

        assertEquals(1, service.homologar(USUARIO_ID, NUEVA, List.of("A")));

        verify(materiaRepo).save(new Materia("LE-A", "Materia A", 3));
        verify(historiaRepo).cambiarMateria(USUARIO_ID, "A", "LE-A");
        verify(historiaRepo, never()).cambiarMateria(USUARIO_ID, "B", "LE-B");
    }

    @Test
    @DisplayName("al volver a una carrera donde la materia sí está en la malla, la libre elección se revierte")
    void homologarRevierteLasQueVuelvenALaMalla() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("LE-A", 1, 3.5, "APROBADA"), intento("LE-B", 1, 4.0, "APROBADA")));
        materia("LE-A", "Materia A", 3);
        materia("LE-B", "Materia B", 4);
        when(materiaRepo.existsByCodigo("A")).thenReturn(true);
        when(materiaRepo.existsByCodigo("B")).thenReturn(true);
        when(mallaRepo.existsMateriaEnCarrera(NUEVA, "A")).thenReturn(true);   // A sí está en la malla
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());

        service.homologar(USUARIO_ID, NUEVA, List.of());

        verify(historiaRepo).cambiarMateria(USUARIO_ID, "LE-A", "A");
        verify(historiaRepo, never()).cambiarMateria(USUARIO_ID, "LE-B", "B");  // B sigue fuera de la malla
    }

    @Test
    @DisplayName("homologar rechaza una selección que pasa el cupo y no cambia nada")
    void homologarRechazaExcesoDeCupo() {
        malla(5, 0);
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(
                intento("A", 1, 3.5, "APROBADA"), intento("B", 2, 4.0, "APROBADA")));
        materia("A", "Materia A", 3);
        materia("B", "Materia B", 4);
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());

        assertThrows(ReglaNegocioException.class, () -> service.homologar(USUARIO_ID, NUEVA, List.of("A", "B")));

        verify(historiaRepo, never()).cambiarMateria(any(), any(), any());
        verify(materiaRepo, never()).save(any());
    }

    @Test
    @DisplayName("homologar rechaza materias que no son candidatas")
    void homologarRechazaNoCandidatas() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of());

        assertThrows(ReglaNegocioException.class, () -> service.homologar(USUARIO_ID, NUEVA, List.of("ZZZ")));
        verify(historiaRepo, never()).cambiarMateria(any(), any(), any());
    }

    @Test
    @DisplayName("homologar sin selección no convierte nada")
    void homologarSinSeleccion() {
        when(historiaRepo.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(intento("A", 1, 3.5, "APROBADA")));
        materia("A", "Materia A", 3);
        when(opcionRepo.findMateriasByOpcion(any())).thenReturn(List.of());

        assertEquals(0, service.homologar(USUARIO_ID, NUEVA, null));
        verify(historiaRepo, never()).cambiarMateria(any(), any(), any());
    }
}