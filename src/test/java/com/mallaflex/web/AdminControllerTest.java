package com.mallaflex.web;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.ICatalogoAdmin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.mallaflex.service.EstadisticasService;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminControllerTest {

    private static final String CARRERA = "2879";
    private ICatalogoAdmin admin;
    private CatalogoConsultaService consulta;
    private EstadisticasService estadisticas;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        admin = mock(ICatalogoAdmin.class);
        consulta = mock(CatalogoConsultaService.class);
        estadisticas = mock(EstadisticasService.class);
        AdminController controller = new AdminController(admin, consulta, estadisticas);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    

    }

    private MockHttpSession sesionAdmin() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuario", new Usuario(1L, "Admin", "admin@unal.edu.co", "hash", "ADMIN", null, true));
        return session;
    }

    private MockHttpSession sesionEstudiante() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuario", new Usuario(2L, "Ana", "ana@unal.edu.co", "hash", "ESTUDIANTE", CARRERA, true));
        return session;
    }

    private Carrera carrera() {
        return new Carrera(CARRERA, "Sistemas", "2008", 165, 10, 30);
    }

    // Control de acceso y raiz
    @Test
    @DisplayName("raiz redirige a mallas y rutas protegidas redirigen a inicio sin sesion admin")
    void controlAccesoYRaiz() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/mallas"));

        mockMvc.perform(get("/admin/mallas"))
            .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/admin/mallas").session(sesionEstudiante()))
            .andExpect(redirectedUrl("/"));

        mockMvc.perform(post("/admin/mallas").session(sesionEstudiante())
                .param("codigo", "2880").param("nombre", "Industrial").param("plan", "2008")
                .param("creditosTotales", "160").param("numSemestres", "10"))
            .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/admin/estadisticas").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-estadisticas"))
            .andExpect(model().attribute("esAdmin", true));
    }

    // Listado y creacion de mallas

    @Test
    @DisplayName("listaMallas filtra carreras por codigo o nombre sin importar tildes")
    void listaMallasYBusqueda() throws Exception {
        Carrera c1 = new Carrera("2879", "Ingenieria de Sistemas", "2008", 165, 10, 30);
        Carrera c2 = new Carrera("2880", "Ingenieria Quimica", "2008", 160, 10, 20);
        when(consulta.listarCarreras()).thenReturn(List.of(c1, c2));
        when(consulta.contarMateriasPorCarrera()).thenReturn(Map.of("2879", 40, "2880", 35));

        mockMvc.perform(get("/admin/mallas").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-mallas"))
            .andExpect(model().attribute("carreras", List.of(c1, c2)));

        mockMvc.perform(get("/admin/mallas").session(sesionAdmin()).param("q", "quimica"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("carreras", List.of(c2)));
    }

    @Test
    @DisplayName("nuevaMalla y crearMalla muestran formulario, crean carrera o reportan errores")
    void nuevaYCrearMalla() throws Exception {
        mockMvc.perform(get("/admin/mallas/nueva").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-malla"))
            .andExpect(model().attribute("nueva", true));

        mockMvc.perform(post("/admin/mallas").session(sesionAdmin())
                .param("codigo", " 2880 ").param("nombre", "Industrial").param("plan", "2008")
                .param("creditosTotales", "160").param("numSemestres", "10").param("creditosLibreEleccion", "25"))
            .andExpect(redirectedUrl("/admin/mallas/2880"))
            .andExpect(flash().attributeExists("ok"));

        doThrow(new ReglaNegocioException("Codigo duplicado")).when(admin).crearCarrera(any());
        mockMvc.perform(post("/admin/mallas").session(sesionAdmin())
                .param("codigo", "2880").param("nombre", "Industrial").param("plan", "2008")
                .param("creditosTotales", "160").param("numSemestres", "10"))
            .andExpect(redirectedUrl("/admin/mallas/nueva"))
            .andExpect(flash().attribute("error", "Codigo duplicado"));
    }

    // Edicion y eliminacion de malla

    @Test
    @DisplayName("editarMalla carga detalle y busca materias existentes fuera de la malla")
    void editarMallaYBuscarMaterias() throws Exception {
        MateriaDetalle enMalla = new MateriaDetalle("1000004", "Calculo", 4, "B", 1, false, List.of(), List.of());
        MallaCarrera malla = new MallaCarrera(carrera(), 4, List.of(new MallaSemestre(1, 4, List.of(enMalla))));
        Materia disponible = new Materia("2015734", "Programacion", 3);

        when(consulta.obtenerMalla(CARRERA)).thenReturn(malla);
        when(consulta.listarMaterias()).thenReturn(List.of(new Materia("1000004", "Calculo", 4), disponible));

        mockMvc.perform(get("/admin/mallas/" + CARRERA).session(sesionAdmin()).param("q", "prog"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-malla"))
            .andExpect(model().attribute("nueva", false))
            .andExpect(model().attribute("resultados", List.of(disponible)));
    }

    @Test
    @DisplayName("guardarDatos y eliminarMalla actualizan o manejan integridad referencial")
    void guardarDatosYEliminarMalla() throws Exception {
        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/datos").session(sesionAdmin())
                .param("nombre", "Sistemas Nuevo").param("plan", "2020")
                .param("creditosTotales", "170").param("numSemestres", "10"))
            .andExpect(redirectedUrl("/admin/mallas/" + CARRERA))
            .andExpect(flash().attributeExists("ok"));

        doThrow(new DataIntegrityViolationException("FK")).when(admin).eliminarCarrera(CARRERA);
        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/eliminar").session(sesionAdmin()))
            .andExpect(redirectedUrl("/admin/mallas"))
            .andExpect(flash().attributeExists("error"));
    }

    // Gestion de materias dentro de la malla

    @Test
    @DisplayName("agregarExistente y quitarMateria gestionan materias en la malla")
    void agregarYQuitarMateria() throws Exception {
        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/materias/agregar").session(sesionAdmin())
                .param("materiaCodigo", "2015734").param("semestre", "2").param("tipologia", "  "))
            .andExpect(redirectedUrl("/admin/mallas/" + CARRERA))
            .andExpect(flash().attributeExists("ok"));
        verify(admin).asignarMateriaACarrera(CARRERA, "2015734", null, 2, false);

        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/materias/2015734/quitar").session(sesionAdmin()))
            .andExpect(redirectedUrl("/admin/mallas/" + CARRERA))
            .andExpect(flash().attributeExists("ok"));
        verify(admin).quitarMateriaDeCarrera(CARRERA, "2015734");
    }

    @Test
    @DisplayName("formularios y guardado de materia nueva y existente")
    void crearYEditarMateriaEnMalla() throws Exception {
        when(consulta.obtenerCarrera(CARRERA)).thenReturn(carrera());
        when(consulta.listarMaterias()).thenReturn(List.of(new Materia("1000004", "Calculo", 4)));

        mockMvc.perform(get("/admin/mallas/" + CARRERA + "/materias/nueva").session(sesionAdmin())
                .param("semestre", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-materia"))
            .andExpect(model().attribute("nueva", true));

        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/materias/nueva").session(sesionAdmin())
                .param("codigoMateria", "2015734").param("nombre", "Programacion")
                .param("creditos", "3").param("semestre", "2").param("tipologia", "C"))
            .andExpect(redirectedUrl("/admin/mallas/" + CARRERA))
            .andExpect(flash().attributeExists("ok"));

        MateriaDetalle detalle = new MateriaDetalle("2015734", "Programacion", 3, null, 2, false, List.of("1000004"), List.of());
        when(consulta.obtenerMateria(CARRERA, "2015734")).thenReturn(detalle);

        mockMvc.perform(get("/admin/mallas/" + CARRERA + "/materias/2015734").session(sesionAdmin()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-materia"))
            .andExpect(model().attribute("nueva", false))
            .andExpect(model().attribute("tipologia", ""));

        mockMvc.perform(post("/admin/mallas/" + CARRERA + "/materias/2015734").session(sesionAdmin())
                .param("nombre", "Programacion II").param("creditos", "4")
                .param("semestre", "3").param("tipologia", "C").param("requiereMallaCompleta", "true"))
            .andExpect(redirectedUrl("/admin/mallas/" + CARRERA))
            .andExpect(flash().attributeExists("ok"));
    }
}
