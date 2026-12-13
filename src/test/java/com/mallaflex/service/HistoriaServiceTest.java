package com.mallaflex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaRepository;
import com.mallaflex.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("HistoriaService - Pruebas unitarias completas")
class HistoriaServiceTest {

    @Mock
    private HistoriaAcademicaRepository repo;

    @Mock
    private MateriaRepository materiaRepository;

    @Mock
    private CatalogoConsultaService consulta;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MallaRepository mallaRepository;

    private HistoriaService service;

    @BeforeEach
    void setUp() {
        service = new HistoriaService(
                repo,
                materiaRepository,
                consulta,
                usuarioRepository,
                mallaRepository
        );
    }

    private Usuario usuarioConCarrera() {
        return new Usuario(1L, "Erik", "erik@unal.edu.co", "hash", "ESTUDIANTE", "2A74", true);
    }

    private Usuario usuarioSinCarrera() {
        return new Usuario(2L, "Sin Carrera", "sin@unal.edu.co", "hash", "ESTUDIANTE", null, true);
    }

    private Materia materiaProgramacion() {
        return new Materia("2015734", "Programación", 3);
    }

    @Nested
    @DisplayName("Consulta de historia académica")
    class ListarHistoriaTests {

        @Test
        @DisplayName("listarHistoria retorna lista del repositorio cuando el usuario existe")
        void listarHistoriaExito() {
            List<HistoriaAcademica> esperada = List.of(
                    new HistoriaAcademica(10L, 1L, "2015734", 1, 4.2, "APROBADA")
            );
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(repo.findByUsuarioId(1L)).thenReturn(esperada);

            assertEquals(esperada, service.listarHistoria(1L));
        }

        @Test
        @DisplayName("listarHistoria falla si usuarioId es nulo o no existe")
        void listarHistoriaUsuarioInvalido() {
            assertThrows(ReglaNegocioException.class, () -> service.listarHistoria(null));

            when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
            assertThrows(RecursoNoEncontradoException.class, () -> service.listarHistoria(99L));
        }
    }
    
    @Nested
    @DisplayName("Registro de libre eleccion")
    class LibreEleccionTests {

        @Test
        @DisplayName("registrarLibreEleccion crea materia con prefijo LE- cuando no existe y guarda registro")
        void registrarLibreEleccionExito() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(materiaRepository.existsByCodigo("LE-9001")).thenReturn(false);
            when(consulta.obtenerMateriaBasica("LE-9001")).thenReturn(new Materia("LE-9001", "Deporte Formativo", 2));
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarLibreEleccion(1L, "  9001  ", "  Deporte Formativo  ", 2, 3, 4.5, null);

            ArgumentCaptor<Materia> materiaCaptor = ArgumentCaptor.forClass(Materia.class);
            verify(materiaRepository).save(materiaCaptor.capture());
            Materia materiaGuardada = materiaCaptor.getValue();
            assertEquals("LE-9001", materiaGuardada.codigo());
            assertEquals("Deporte Formativo", materiaGuardada.nombre());
            assertEquals(2, materiaGuardada.creditos());

            ArgumentCaptor<HistoriaAcademica> histCaptor = ArgumentCaptor.forClass(HistoriaAcademica.class);
            verify(repo).save(histCaptor.capture());
            assertEquals("APROBADA", histCaptor.getValue().estado());
            assertEquals("LE-9001", histCaptor.getValue().materiaCodigo());
        }

        @Test
        @DisplayName("registrarLibreEleccion reutiliza materia si el codigo ya existe")
        void registrarLibreEleccionMateriaExistente() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(materiaRepository.existsByCodigo("LE-9001")).thenReturn(true);
            when(consulta.obtenerMateriaBasica("LE-9001")).thenReturn(new Materia("LE-9001", "Deporte Formativo", 2));
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarLibreEleccion(1L, "9001", "Deporte Formativo", 2, 1, 4.0, null);

            verify(materiaRepository, never()).save(any(Materia.class));
            verify(repo).save(any(HistoriaAcademica.class));
        }

        @Test
        @DisplayName("registrarLibreEleccion valida carrera, codigo, nombre, creditos, matricula y nota")
        void registrarLibreEleccionValidaciones() {
            when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioSinCarrera()));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(2L, "9001", "Taller", 2, 1, 4.0, null));

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "  ", "Taller", 2, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, null, "Taller", 2, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "  ", 2, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", null, 2, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 0, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 13, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", null, 1, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 2, 0, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 2, null, 4.0, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 2, 1, -0.5, null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarLibreEleccion(1L, "9001", "Taller", 2, 1, 5.1, null));
        }
    }


    @Nested
    @DisplayName("Registro de materias regulares y resolución de estados")
    class RegistrarMateriaTests {

        @Test
        @DisplayName("registrarMateria con nota >= 3.0 guarda estado APROBADA")
        void registrarMateriaAprobadaPorNota() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(repo.existsByUsuarioMateriaMatricula(1L, "2015734", 1)).thenReturn(false);
            when(repo.existsAprobada(1L, "2015734")).thenReturn(false);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarMateria(1L, "2015734", 1, 3.0);

            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 1, 3.0, "APROBADA"));
        }

        @Test
        @DisplayName("registrarMateria con nota < 3.0 guarda estado PERDIDA")
        void registrarMateriaPerdidaPorNota() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarMateria(1L, "2015734", 1, 2.9);

            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 1, 2.9, "PERDIDA"));
        }

        @Test
        @DisplayName("registrarMateria sin nota resuelve estados AP, NP, EN_CURSO y vacío")
        void registrarMateriaSinNotaEstadosExplicitos() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarMateria(1L, "2015734", 1, null, null);
            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 1, null, "EN_CURSO"));

            service.registrarMateria(1L, "2015734", 2, null, "ap");
            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 2, null, "APROBADA"));

            service.registrarMateria(1L, "2015734", 3, null, "NP");
            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 3, null, "PERDIDA"));

            service.registrarMateria(1L, "2015734", 4, null, "EN_CURSO");
            verify(repo).save(new HistoriaAcademica(null, 1L, "2015734", 4, null, "EN_CURSO"));
        }

        @Test
        @DisplayName("registrarMateria con estado inválido lanza ReglaNegocioException")
        void registrarMateriaEstadoInvalido() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(1L, "2015734", 1, null, "CANCELADA"));
        }

        @Test
        @DisplayName("registrarMateria permite materia con prefijo LE- sin validar malla")
        void registrarMateriaPrefijoLibreEleccion() {
            Materia le = new Materia("LE-12345", "Electiva", 3);
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("LE-12345")).thenReturn(le);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            service.registrarMateria(1L, "LE-12345", 2, 4.0);

            verify(mallaRepository, never()).existsMateriaEnCarrera(anyString(), anyString());
            verify(repo).save(new HistoriaAcademica(null, 1L, "LE-12345", 2, 4.0, "APROBADA"));
        }

        @Test
        @DisplayName("registrarMateria falla si estudiante no tiene carrera o materia no pertenece a su malla")
        void registrarMateriaErroresCarreraYMalla() {
            when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioSinCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(2L, "2015734", 1, 4.0));

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(false);
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(1L, "2015734", 1, 4.0));
        }

        @Test
        @DisplayName("registrarMateria falla si ya existe matrícula, ya fue aprobada o hay intento en curso")
        void registrarMateriaDuplicadosYEnCurso() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);

            when(repo.existsByUsuarioMateriaMatricula(1L, "2015734", 1)).thenReturn(true);
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(1L, "2015734", 1, 4.0));

            when(repo.existsByUsuarioMateriaMatricula(1L, "2015734", 2)).thenReturn(false);
            when(repo.existsAprobada(1L, "2015734")).thenReturn(true);
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(1L, "2015734", 2, 4.0));

            when(repo.existsAprobada(1L, "2015734")).thenReturn(false);
            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, null, "EN_CURSO")
            ));
            assertThrows(ReglaNegocioException.class,
                    () -> service.registrarMateria(1L, "2015734", 2, 4.0));
        }
    }

    @Nested
    @DisplayName("Actualización y eliminación de registros")
    class ActualizarYEliminarTests {

        @Test
        @DisplayName("actualizarRegistro actualiza nota y estado cuando no rompe prerrequisitos")
        void actualizarRegistroExito() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, null, "EN_CURSO")
            ));
            when(repo.update(1L, "2015734", 1, 4.1, "APROBADA")).thenReturn(true);

            service.actualizarRegistro(1L, "2015734", 1, 4.1);

            verify(repo).update(1L, "2015734", 1, 4.1, "APROBADA");
        }

        @Test
        @DisplayName("actualizarRegistro falla si no existe la matrícula o si update retorna false")
        void actualizarRegistroNoEncontrado() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.actualizarRegistro(1L, "2015734", 1, 4.0));

            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, 2.0, "PERDIDA")
            ));
            when(repo.update(1L, "2015734", 1, 4.0, "APROBADA")).thenReturn(false);

            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.actualizarRegistro(1L, "2015734", 1, 4.0));
        }

        @Test
        @DisplayName("actualizarRegistro de APROBADA a PERDIDA bloquea si otra materia en historia depende de ella")
        void actualizarRegistroBloqueadoPorDependencia() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(consulta.obtenerMateriaBasica("2016375")).thenReturn(new Materia("2016375", "POO", 3));
            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, 4.0, "APROBADA"),
                    new HistoriaAcademica(6L, 1L, "2016375", 2, null, "EN_CURSO")
            ));
            when(mallaRepository.findPrerrequisitosByMateria("2A74", "2016375"))
                    .thenReturn(List.of("2015734"));

            ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                    () -> service.actualizarRegistro(1L, "2015734", 1, 2.0));
            assertTrue(ex.getMessage().contains("POO"));
            verify(repo, never()).update(anyLong(), anyString(), anyInt(), anyDouble(), anyString());
        }

        @Test
        @DisplayName("eliminarRegistro elimina el último intento cuando no hay dependencias")
        void eliminarRegistroExito() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, 2.0, "PERDIDA"),
                    new HistoriaAcademica(6L, 1L, "2015734", 2, 4.0, "APROBADA")
            ));
           
            when(repo.deleteUltimoIntento(1L, "2015734")).thenReturn(true);

            service.eliminarRegistro(1L, "2015734");

            verify(repo).deleteUltimoIntento(1L, "2015734");
        }

        @Test
        @DisplayName("eliminarRegistro falla si no hay intentos, si rompe prerrequisito o si delete retorna false")
        void eliminarRegistroErrores() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioConCarrera()));
            when(consulta.obtenerMateriaBasica("2015734")).thenReturn(materiaProgramacion());
            when(repo.findByUsuarioId(1L)).thenReturn(List.of());

            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.eliminarRegistro(1L, "2015734"));

            when(repo.findByUsuarioId(1L)).thenReturn(List.of(
                    new HistoriaAcademica(5L, 1L, "2015734", 1, 4.0, "APROBADA"),
                    new HistoriaAcademica(6L, 1L, "2016375", 2, 3.5, "APROBADA")
            ));
            when(mallaRepository.findPrerrequisitosByMateria("2A74", "2016375"))
                    .thenReturn(List.of("2015734"));
            when(consulta.obtenerMateriaBasica("2016375")).thenReturn(new Materia("2016375", "POO", 3));

            assertThrows(ReglaNegocioException.class,
                    () -> service.eliminarRegistro(1L, "2015734"));

            when(mallaRepository.findPrerrequisitosByMateria("2A74", "2016375")).thenReturn(List.of());
            when(repo.deleteUltimoIntento(1L, "2015734")).thenReturn(false);
            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.eliminarRegistro(1L, "2015734"));
        }
    }
}
