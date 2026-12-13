package com.mallaflex.web;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.ICatalogoAdmin;

class AdminMateriasControllerTest {

    private static final String CARRERA = "2A74";

    private final Materia calculo = new Materia("1000004", "Calculo", 4);
    private final Materia algebra = new Materia("1000003", "Álgebra", 4);
    private final Materia suelta = new Materia("999", "Taller", 2);
    private final Carrera sistemas = new Carrera(CARRERA, "Sistemas", "2A74", 165, 10, 33);

    private ICatalogoAdmin admin;
    private CatalogoConsultaService consulta;
    private MateriaOpcionRepository opcionRepo;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        admin = mock(ICatalogoAdmin.class);
        consulta = mock(CatalogoConsultaService.class);
        opcionRepo = mock(MateriaOpcionRepository.class);
        mockMvc = MockMvcBuilders
            .standaloneSetup(new AdminMateriasController(admin, consulta, opcionRepo))
            .setControllerAdvice(new ManejadorErrores())
            .build();

        // una malla con Calculo y Algebra; "Taller" no esta en ninguna
        MallaCarrera malla = new MallaCarrera(sistemas, 8,
            List.of(new MallaSemestre(1, 8, List.of(detalle(calculo), detalle(algebra)))));
        when(consulta.listarCarreras()).thenReturn(List.of(sistemas));
        when(consulta.obtenerMalla(CARRERA)).thenReturn(malla);
        when(consulta.listarMaterias()).thenReturn(List.of(suelta, calculo, algebra));
    }

    private MateriaDetalle detalle(Materia m) {
        return new MateriaDetalle(m.codigo(), m.nombre(), m.creditos(), "B", 1, false, List.of(), List.of());
    }

    private MockHttpSession sesion(String rol) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuario", new Usuario(1L, "U", "u@unal.edu.co", "hash", rol, null, true));
        return session;
    }

    private MockHttpSession sesionAdmin() {
        return sesion("ADMIN");
    }

    // Control de acceso

    @Test
    @DisplayName("Sin sesion de administrador todas las rutas redirigen al inicio")
    void sinSesionAdmin() throws Exception {
        mockMvc.perform(get("/admin/materias")).andExpect(redirectedUrl("/"));
        mockMvc.perform(get("/admin/materias/nueva")).andExpect(redirectedUrl("/"));
        mockMvc.perform(get("/admin/materias/999")).andExpect(redirectedUrl("/"));
        mockMvc.perform(post("/admin/materias")
                .param("codigo", "1").param("nombre", "X").param("creditos", "3"))
            .andExpect(redirectedUrl("/"));
        mockMvc.perform(post("/admin/materias/999").session(sesion("ESTUDIANTE"))
                .param("nombre", "X").param("creditos", "3"))
            .andExpect(redirectedUrl("/"));
        mockMvc.perform(post("/admin/materias/999/eliminar").session(sesion("ESTUDIANTE")))
            .andExpect(redirectedUrl("/"));

        verifyNoInteractions(admin);
    }

    // Lista y filtros

    @Test
    @DisplayName("La lista muestra todas las materias ordenadas por nombre")
    void listaCompleta() throws Exception {
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("q", " ").param("malla", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-materias"))
            .andExpect(model().attribute("esAdmin", true))
            .andExpect(model().attribute("totalFiltradas", 3))
            // "Álgebra" queda al final porque la comparacion no ignora tildes
            .andExpect(model().attribute("materias", List.of(calculo, suelta, algebra)));
    }

    @Test
    @DisplayName("La busqueda ignora tildes y mayusculas, por nombre o codigo")
    void busqueda() throws Exception {
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("q", "ALGEBRA"))
            .andExpect(model().attribute("materias", List.of(algebra)));
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("q", "99"))
            .andExpect(model().attribute("materias", List.of(suelta)));
    }

    @Test
    @DisplayName("El filtro por malla muestra las de la malla o las que no estan en ninguna")
    void filtroPorMalla() throws Exception {
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("malla", CARRERA))
            .andExpect(model().attribute("materias", List.of(calculo, algebra)));
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("malla", "ninguna"))
            .andExpect(model().attribute("materias", List.of(suelta)));
        mockMvc.perform(get("/admin/materias").session(sesionAdmin()).param("malla", "OTRA"))
            .andExpect(model().attribute("materias", List.of()));
    }

    @Test
    @DisplayName("La lista muestra maximo 200 materias pero informa el total")
    void listaLimitada() throws Exception {
        when(consulta.listarMaterias()).thenReturn(IntStream.range(0, 201)
            .mapToObj(i -> new Materia("M" + i, "Materia " + i, 3))
            .toList());

        mockMvc.perform(get("/admin/materias").session(sesionAdmin()))
            .andExpect(model().attribute("totalFiltradas", 201))
            .andExpect(model().attribute("materias", hasSize(200)));
    }

    // Crear

    @Test
    @DisplayName("El formulario de materia nueva se muestra vacio")
    void formularioNueva() throws Exception {
        mockMvc.perform(get("/admin/materias/nueva").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-materia-catalogo"))
            .andExpect(model().attribute("nueva", true))
            .andExpect(model().attribute("codigoMateria", ""))
            .andExpect(model().attribute("opciones", List.of()));
    }

    @Test
    @DisplayName("Crear sin malla solo crea la materia en el catalogo")
    void crearSinMalla() throws Exception {
        mockMvc.perform(post("/admin/materias").session(sesionAdmin())
                .param("codigo", " 123 ").param("nombre", "Nueva").param("creditos", "3").param("malla", " "))
            .andExpect(redirectedUrl("/admin/materias"))
            .andExpect(flash().attribute("ok", "Materia 123 creada."));

        verify(admin).crearMateria(new Materia("123", "Nueva", 3));
        verify(admin, never()).reemplazarOpciones(any(), any());
    }

    @Test
    @DisplayName("Crear con malla y opciones la agrega a la malla y guarda las opciones")
    void crearEnMallaConOpciones() throws Exception {
        mockMvc.perform(post("/admin/materias").session(sesionAdmin())
                .param("codigo", "123").param("nombre", "Nueva").param("creditos", "3")
                .param("malla", CARRERA).param("semestre", "2").param("tipologia", " C ")
                .param("requiereMallaCompleta", "true")
                .param("prerrequisitos", "1000004").param("correquisitos", "1000003")
                .param("opciones", "999"))
            .andExpect(redirectedUrl("/admin/materias"))
            .andExpect(flash().attribute("ok", "Materia 123 creada y agregada a la malla 2A74."));

        verify(admin).crearMateriaEnMalla(CARRERA, new Materia("123", "Nueva", 3),
            List.of("1000004"), List.of("1000003"), "C", 2, true);
        verify(admin).reemplazarOpciones("123", List.of("999"));
    }

    @Test
    @DisplayName("Una tipologia en blanco se guarda como nula")
    void tipologiaEnBlanco() throws Exception {
        mockMvc.perform(post("/admin/materias").session(sesionAdmin())
                .param("codigo", "123").param("nombre", "Nueva").param("creditos", "3")
                .param("malla", CARRERA).param("tipologia", "  "))
            .andExpect(redirectedUrl("/admin/materias"));

        verify(admin).crearMateriaEnMalla(CARRERA, new Materia("123", "Nueva", 3),
            null, null, null, null, false);
    }

    @Test
    @DisplayName("Si no se puede crear, vuelve al formulario con el error")
    void crearConError() throws Exception {
        doThrow(new ReglaNegocioException("Codigo duplicado")).when(admin).crearMateria(any());

        mockMvc.perform(post("/admin/materias").session(sesionAdmin())
                .param("codigo", "123").param("nombre", "Nueva").param("creditos", "3"))
            .andExpect(redirectedUrl("/admin/materias/nueva"))
            .andExpect(flash().attribute("error", "Codigo duplicado"));
    }

    // Editar

    @Test
    @DisplayName("El formulario de edicion carga la materia, sus opciones y sus mallas")
    void formularioEditar() throws Exception {
        when(consulta.obtenerMateriaBasica("1000004")).thenReturn(calculo);
        when(opcionRepo.findOpcionesByMateria("1000004")).thenReturn(List.of(suelta));

        mockMvc.perform(get("/admin/materias/1000004").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-materia-catalogo"))
            .andExpect(model().attribute("nueva", false))
            .andExpect(model().attribute("nombre", "Calculo"))
            .andExpect(model().attribute("creditos", 4))
            .andExpect(model().attribute("opciones", List.of("999")))
            .andExpect(model().attribute("mallasDeMateria", List.of(sistemas)));
    }

    @Test
    @DisplayName("Editar una materia que no existe responde 404")
    void editarInexistente() throws Exception {
        when(consulta.obtenerMateriaBasica("NO")).thenThrow(new RecursoNoEncontradoException("No existe"));

        mockMvc.perform(get("/admin/materias/NO").session(sesionAdmin()))
            .andExpect(status().isNotFound())
            .andExpect(view().name("error-recurso"));
    }

    @Test
    @DisplayName("Guardar actualiza la materia y reemplaza sus opciones")
    void guardar() throws Exception {
        mockMvc.perform(post("/admin/materias/123").session(sesionAdmin())
                .param("nombre", "Editada").param("creditos", "4").param("opciones", "999"))
            .andExpect(redirectedUrl("/admin/materias"))
            .andExpect(flash().attribute("ok", "Materia 123 guardada."));

        verify(admin).actualizarMateria(new Materia("123", "Editada", 4));
        verify(admin).reemplazarOpciones("123", List.of("999"));
    }

    @Test
    @DisplayName("Guardar sin opciones las deja vacias")
    void guardarSinOpciones() throws Exception {
        mockMvc.perform(post("/admin/materias/123").session(sesionAdmin())
                .param("nombre", "Editada").param("creditos", "4"))
            .andExpect(redirectedUrl("/admin/materias"));

        verify(admin).reemplazarOpciones("123", List.of());
    }

    @Test
    @DisplayName("Si no se puede guardar, vuelve a la materia con el error")
    void guardarConError() throws Exception {
        doThrow(new RecursoNoEncontradoException("No existe")).when(admin).actualizarMateria(any());

        mockMvc.perform(post("/admin/materias/123").session(sesionAdmin())
                .param("nombre", "Editada").param("creditos", "4"))
            .andExpect(redirectedUrl("/admin/materias/123"))
            .andExpect(flash().attribute("error", "No existe"));
    }

    // Eliminar

    @Test
    @DisplayName("Eliminar borra la materia")
    void eliminar() throws Exception {
        mockMvc.perform(post("/admin/materias/123/eliminar").session(sesionAdmin()))
            .andExpect(redirectedUrl("/admin/materias"))
            .andExpect(flash().attribute("ok", "Materia 123 eliminada."));

        verify(admin).eliminarMateria("123");
    }

    @Test
    @DisplayName("Si otros datos dependen de la materia, muestra un error")
    void eliminarConDependencias() throws Exception {
        doThrow(new DataIntegrityViolationException("FK")).when(admin).eliminarMateria("123");

        mockMvc.perform(post("/admin/materias/123/eliminar").session(sesionAdmin()))
            .andExpect(redirectedUrl("/admin/materias"))
            .andExpect(flash().attribute("error",
                "No se pudo completar: hay datos que dependen de esta materia."));
    }
}