package com.mallaflex.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.Materia;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.CarreraRepository;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.repository.MateriaRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogoAdminService - Pruebas unitarias completas")
class CatalogoAdminServiceTest {

    @Mock
    private CarreraRepository carreraRepository;

    @Mock
    private MateriaRepository materiaRepository;

    @Mock
    private MallaRepository mallaRepository;

    @Mock
    private MateriaOpcionRepository materiaOpcionRepository;

    @Mock
    private HistoriaAcademicaRepository historiaAcademicaRepository;

    private CatalogoAdminService service;

    @BeforeEach
    void setUp() {
        service = new CatalogoAdminService(
                carreraRepository,
                materiaRepository,
                mallaRepository,
                materiaOpcionRepository,
                historiaAcademicaRepository
        );
    }

    private Carrera carreraValida() {
        return new Carrera("2A74", "Ingeniería de Sistemas", "2020", 160, 10, 32);
    }

    private Materia materiaValida() {
        return new Materia("2015734", "Programación de Computadores", 3);
    }

    @Nested
    @DisplayName("CRUD de Carreras")
    class CarrerasTests {

        @Test
        @DisplayName("crearCarrera recorta espacios, aplica libre elección por defecto y guarda")
        void crearCarreraExito() {
            Carrera entrada = new Carrera(" 2A74 ", " Sistemas ", " 2020 ", 160, 10, null);
            when(carreraRepository.existsByCodigo("2A74")).thenReturn(false);

            Carrera resultado = service.crearCarrera(entrada);

            assertEquals("2A74", resultado.codigo());
            assertEquals("Sistemas", resultado.nombre());
            assertEquals("2020", resultado.plan());
            assertEquals(0, resultado.creditosLibreEleccion());
            verify(carreraRepository).save(resultado);
        }

        @Test
        @DisplayName("crearCarrera valida campos obligatorios y rangos numéricos")
        void crearCarreraValidaciones() {
            assertThrows(ReglaNegocioException.class, () -> service.crearCarrera(null));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("  ", "Sistemas", "2020", 160, 10, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", null, "2020", 160, 10, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "", 160, 10, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "2020", 0, 10, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "2020", null, 10, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "2020", 160, 0, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "2020", 160, null, 32)));
            assertThrows(ReglaNegocioException.class,
                    () -> service.crearCarrera(new Carrera("2A74", "Sistemas", "2020", 160, 10, -1)));
        }

        @Test
        @DisplayName("crearCarrera falla si el código ya existe")
        void crearCarreraDuplicada() {
            when(carreraRepository.existsByCodigo("2A74")).thenReturn(true);

            assertThrows(ReglaNegocioException.class, () -> service.crearCarrera(carreraValida()));
            verify(carreraRepository, never()).save(any());
        }

        @Test
        @DisplayName("actualizarCarrera actualiza cuando la carrera existe")
        void actualizarCarreraExito() {
            Carrera entrada = new Carrera("2A74", " Sistemas Actualizado ", "2020", 165, 10, 30);
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));

            Carrera resultado = service.actualizarCarrera(entrada);

            assertEquals("Sistemas Actualizado", resultado.nombre());
            verify(carreraRepository).update(resultado);
        }

        @Test
        @DisplayName("actualizarCarrera falla si la carrera no existe")
        void actualizarCarreraNoExiste() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.empty());

            assertThrows(RecursoNoEncontradoException.class, () -> service.actualizarCarrera(carreraValida()));
        }

        @Test
        @DisplayName("eliminarCarrera elimina cuando existe")
        void eliminarCarreraExito() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));

            service.eliminarCarrera("2A74");

            verify(carreraRepository).delete("2A74");
        }

        @Test
        @DisplayName("eliminarCarrera falla si no existe")
        void eliminarCarreraNoExiste() {
            when(carreraRepository.findById("9999")).thenReturn(Optional.empty());

            assertThrows(RecursoNoEncontradoException.class, () -> service.eliminarCarrera("9999"));
        }
    }

    @Nested
    @DisplayName("CRUD de Materias")
    class MateriasTests {

        @Test
        @DisplayName("crearMateria normaliza espacios y guarda")
        void crearMateriaExito() {
            Materia entrada = new Materia(" 2015734 ", " Programación ", 3);
            when(materiaRepository.existsByCodigo("2015734")).thenReturn(false);

            Materia resultado = service.crearMateria(entrada);

            assertEquals("2015734", resultado.codigo());
            assertEquals("Programación", resultado.nombre());
            verify(materiaRepository).save(resultado);
        }

        @Test
        @DisplayName("crearMateria valida campos obligatorios y créditos")
        void crearMateriaValidaciones() {
            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(null));
            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(new Materia("", "Nombre", 3)));
            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(new Materia("123", " ", 3)));
            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(new Materia("123", "Nombre", 0)));
            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(new Materia("123", "Nombre", null)));
        }

        @Test
        @DisplayName("crearMateria falla si ya existe el código")
        void crearMateriaDuplicada() {
            when(materiaRepository.existsByCodigo("2015734")).thenReturn(true);

            assertThrows(ReglaNegocioException.class, () -> service.crearMateria(materiaValida()));
        }

        @Test
        @DisplayName("actualizarMateria actualiza cuando existe")
        void actualizarMateriaExito() {
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));

            Materia resultado = service.actualizarMateria(new Materia("2015734", "Nuevo Nombre", 4));

            assertEquals("Nuevo Nombre", resultado.nombre());
            assertEquals(4, resultado.creditos());
            verify(materiaRepository).update(resultado);
        }

        @Test
        @DisplayName("eliminarMateria elimina cuando no tiene dependencias, mallas ni historia")
        void eliminarMateriaExito() {
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(materiaRepository.findMateriasQueRequieren("2015734")).thenReturn(List.of());
            when(mallaRepository.findCarrerasByMateria("2015734")).thenReturn(List.of());
            when(historiaAcademicaRepository.existsByMateria("2015734")).thenReturn(false);

            service.eliminarMateria("2015734");

            verify(materiaRepository).delete("2015734");
        }

        @Test
        @DisplayName("eliminarMateria falla si es prerrequisito de otra materia")
        void eliminarMateriaConDependientes() {
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(materiaRepository.findMateriasQueRequieren("2015734")).thenReturn(List.of("2016375"));
            when(materiaRepository.findById("2016375")).thenReturn(Optional.of(new Materia("2016375", "POO", 3)));

            ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                    () -> service.eliminarMateria("2015734"));
            assertTrue(ex.getMessage().contains("prerrequisito"));
            verify(materiaRepository, never()).delete(anyString());
        }

        @Test
        @DisplayName("eliminarMateria falla si pertenece a alguna malla")
        void eliminarMateriaEnMalla() {
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(materiaRepository.findMateriasQueRequieren("2015734")).thenReturn(List.of());
            when(mallaRepository.findCarrerasByMateria("2015734")).thenReturn(List.of(carreraValida()));

            ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                    () -> service.eliminarMateria("2015734"));
            assertTrue(ex.getMessage().contains("malla"));
        }

        @Test
        @DisplayName("eliminarMateria falla si está en historia académica")
        void eliminarMateriaConHistoria() {
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(materiaRepository.findMateriasQueRequieren("2015734")).thenReturn(List.of());
            when(mallaRepository.findCarrerasByMateria("2015734")).thenReturn(List.of());
            when(historiaAcademicaRepository.existsByMateria("2015734")).thenReturn(true);

            ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                    () -> service.eliminarMateria("2015734"));
            assertTrue(ex.getMessage().contains("historia académica"));
        }
    }

    @Nested
    @DisplayName("Prerrequisitos, Correquisitos y Opciones")
    class RelacionesMateriasTests {

        @Test
        @DisplayName("reemplazarPrerrequisitos normaliza lista y guarda cuando no hay ciclos")
        void reemplazarPrerrequisitosExito() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2016375")).thenReturn(Optional.of(new Materia("2016375", "POO", 3)));
            when(materiaRepository.existsByCodigo("2015734")).thenReturn(true);
            when(materiaRepository.findGrafoPrerrequisitos("2A74")).thenReturn(Map.of());

            service.reemplazarPrerrequisitos("2A74", "2016375", Arrays.asList(" 2015734 ", "2015734", " ", null));

            verify(materiaRepository).replacePrerrequisitos("2A74", "2016375", List.of("2015734"));
        }

        @Test
        @DisplayName("reemplazarPrerrequisitos maneja lista nula y detecta auto-prerrequisito o inexistente")
        void reemplazarPrerrequisitosValidaciones() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2016375")).thenReturn(Optional.of(new Materia("2016375", "POO", 3)));
            when(materiaRepository.findGrafoPrerrequisitos("2A74")).thenReturn(Map.of());

            service.reemplazarPrerrequisitos("2A74", "2016375", null);
            verify(materiaRepository).replacePrerrequisitos("2A74", "2016375", List.of());

            assertThrows(ReglaNegocioException.class,
                    () -> service.reemplazarPrerrequisitos("2A74", "2016375", List.of("2016375")));

            when(materiaRepository.existsByCodigo("NOEXISTE")).thenReturn(false);
            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.reemplazarPrerrequisitos("2A74", "2016375", List.of("NOEXISTE")));
        }

        @Test
        @DisplayName("reemplazarPrerrequisitos detecta dependencia circular en el grafo")
        void reemplazarPrerrequisitosConCiclo() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("A")).thenReturn(Optional.of(new Materia("A", "Mat A", 3)));
            when(materiaRepository.findById("B")).thenReturn(Optional.of(new Materia("B", "Mat B", 3)));
            when(materiaRepository.existsByCodigo("B")).thenReturn(true);
            when(materiaRepository.findGrafoPrerrequisitos("2A74")).thenReturn(Map.of("B", List.of("A")));

            ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                    () -> service.reemplazarPrerrequisitos("2A74", "A", List.of("B")));
            assertTrue(ex.getMessage().contains("dependencia circular"));
        }

        @Test
        @DisplayName("reemplazarCorrequisitos valida y guarda")
        void reemplazarCorrequisitosTests() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("M1")).thenReturn(Optional.of(new Materia("M1", "Mat 1", 3)));
            when(materiaRepository.existsByCodigo("M2")).thenReturn(true);

            service.reemplazarCorrequisitos("2A74", "M1", List.of("M2"));
            verify(materiaRepository).replaceCorrequisitos("2A74", "M1", List.of("M2"));

            assertThrows(ReglaNegocioException.class,
                    () -> service.reemplazarCorrequisitos("2A74", "M1", List.of("M1")));

            when(materiaRepository.existsByCodigo("M3")).thenReturn(false);
            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.reemplazarCorrequisitos("2A74", "M1", List.of("M3")));
        }

        @Test
        @DisplayName("reemplazarOpciones valida auto-opción, existencia y guarda")
        void reemplazarOpcionesTests() {
            when(materiaRepository.findById("M1")).thenReturn(Optional.of(new Materia("M1", "Mat 1", 3)));
            when(materiaRepository.existsByCodigo("OP1")).thenReturn(true);

            service.reemplazarOpciones("M1", List.of("OP1"));
            verify(materiaOpcionRepository).replaceOpciones("M1", List.of("OP1"));

            assertThrows(ReglaNegocioException.class,
                    () -> service.reemplazarOpciones("M1", List.of("M1")));

            when(materiaRepository.existsByCodigo("OP2")).thenReturn(false);
            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.reemplazarOpciones("M1", List.of("OP2")));
        }
    }

    @Nested
    @DisplayName("Gestión de Malla por Carrera")
    class MallaCarreraTests {

        @Test
        @DisplayName("asignarMateriaACarrera asigna cuando no existe y semestre es válido o nulo")
        void asignarMateriaExito() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(false);

            service.asignarMateriaACarrera("2A74", "2015734", "FUNDAMENTACION", 2, false);
            verify(mallaRepository).addMateria("2A74", "2015734", "FUNDAMENTACION", 2, false);

            service.asignarMateriaACarrera("2A74", "2015734", "NIVELACION", null, true);
            verify(mallaRepository).addMateria("2A74", "2015734", "NIVELACION", null, true);
        }

        @Test
        @DisplayName("asignarMateriaACarrera falla si ya está asignada o el semestre está fuera de rango")
        void asignarMateriaErrores() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);

            assertThrows(ReglaNegocioException.class,
                    () -> service.asignarMateriaACarrera("2A74", "2015734", "DISCIPLINAR", 3, false));

            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(false);
            assertThrows(ReglaNegocioException.class,
                    () -> service.asignarMateriaACarrera("2A74", "2015734", "DISCIPLINAR", 0, false));
            assertThrows(ReglaNegocioException.class,
                    () -> service.asignarMateriaACarrera("2A74", "2015734", "DISCIPLINAR", 11, false));
        }

        @Test
        @DisplayName("quitarMateriaDeCarrera quita materia y limpia prerrequisitos y correquisitos")
        void quitarMateriaExito() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(materiaRepository.findMateriasQueRequieren("2A74", "2015734")).thenReturn(List.of());

            service.quitarMateriaDeCarrera("2A74", "2015734");

            verify(mallaRepository).removeMateria("2A74", "2015734");
            verify(materiaRepository).replacePrerrequisitos("2A74", "2015734", List.of());
            verify(materiaRepository).replaceCorrequisitos("2A74", "2015734", List.of());
        }

        @Test
        @DisplayName("quitarMateriaDeCarrera falla si no está en la malla o es prerrequisito en esa carrera")
        void quitarMateriaErrores() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(false);

            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.quitarMateriaDeCarrera("2A74", "2015734"));

            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(materiaRepository.findMateriasQueRequieren("2A74", "2015734")).thenReturn(List.of("2016375"));
            assertThrows(ReglaNegocioException.class,
                    () -> service.quitarMateriaDeCarrera("2A74", "2015734"));
        }

        @Test
        @DisplayName("actualizarMateriaEnCarrera valida existencia en malla, semestre y actualiza")
        void actualizarMateriaEnCarreraTests() {
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(materiaValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(false);

            assertThrows(RecursoNoEncontradoException.class,
                    () -> service.actualizarMateriaEnCarrera("2A74", "2015734", "DISCIPLINAR", 4, false));

            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            assertThrows(ReglaNegocioException.class,
                    () -> service.actualizarMateriaEnCarrera("2A74", "2015734", "DISCIPLINAR", 15, false));

            service.actualizarMateriaEnCarrera("2A74", "2015734", "DISCIPLINAR", 4, true);
            verify(mallaRepository).updateMateria("2A74", "2015734", "DISCIPLINAR", 4, true);
        }

        @Test
        @DisplayName("crearMateriaEnMalla ejecuta flujo completo de creación, asignación y relaciones")
        void crearMateriaEnMallaExito() {
            Materia nueva = new Materia("2099999", "Nueva Materia", 4);
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(materiaRepository.existsByCodigo("2099999")).thenReturn(false);
            when(materiaRepository.existsByCodigo("2015734")).thenReturn(true);
            when(materiaRepository.existsByCodigo("2016375")).thenReturn(true);
            when(materiaRepository.findGrafoPrerrequisitos("2A74")).thenReturn(Map.of());
            when(materiaRepository.findById("2099999")).thenReturn(Optional.of(nueva));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2099999")).thenReturn(false);

            service.crearMateriaEnMalla("2A74", nueva, List.of("2015734"), List.of("2016375"),
                    "DISCIPLINAR", 5, false);

            verify(materiaRepository).save(nueva);
            verify(mallaRepository).addMateria("2A74", "2099999", "DISCIPLINAR", 5, false);
            verify(materiaRepository).replacePrerrequisitos("2A74", "2099999", List.of("2015734"));
            verify(materiaRepository).replaceCorrequisitos("2A74", "2099999", List.of("2016375"));
        }

        @Test
        @DisplayName("guardarMateriaEnMalla actualiza materia, malla, prerrequisitos y correquisitos")
        void guardarMateriaEnMallaExito() {
            Materia editada = new Materia("2015734", "Programación II", 4);
            when(materiaRepository.findById("2015734")).thenReturn(Optional.of(editada));
            when(carreraRepository.findById("2A74")).thenReturn(Optional.of(carreraValida()));
            when(mallaRepository.existsMateriaEnCarrera("2A74", "2015734")).thenReturn(true);
            when(materiaRepository.existsByCodigo("1000004")).thenReturn(true);
            when(materiaRepository.findGrafoPrerrequisitos("2A74")).thenReturn(Map.of());

            service.guardarMateriaEnMalla("2A74", editada, "FUNDAMENTACION", 2, false,
                    List.of("1000004"), List.of());

            verify(materiaRepository).update(editada);
            verify(mallaRepository).updateMateria("2A74", "2015734", "FUNDAMENTACION", 2, false);
            verify(materiaRepository).replacePrerrequisitos("2A74", "2015734", List.of("1000004"));
            verify(materiaRepository).replaceCorrequisitos("2A74", "2015734", List.of());
        }
    }
}
