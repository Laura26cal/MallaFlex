package com.mallaflex.web;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.UsuarioRepository;
import com.mallaflex.service.CambioCarreraService;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.UsuarioService;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PerfilControllerTest {

    private UsuarioService usuarios;
    private UsuarioRepository repositorio;
    private NivelacionService nivelacion;
    private CambioCarreraService cambio;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioService.class);
        repositorio = mock(UsuarioRepository.class);
        nivelacion = mock(NivelacionService.class);
        cambio = mock(CambioCarreraService.class);
        mockMvc = montar(new PerfilController(usuarios, repositorio,
                mock(CatalogoConsultaService.class), nivelacion, cambio));
    }

    private Usuario conCarrera(String carrera) {
        return new Usuario(2L, "Ana", "ana@unal.edu.co", "hash", "ESTUDIANTE", carrera, true);
    }

    private MockMvc montar(Object controller) {
        // Vista falsa: evita que Spring confunda la vista con la misma URL
        InternalResourceViewResolver vistas = new InternalResourceViewResolver("/vistas/", ".html");
        return MockMvcBuilders.standaloneSetup(controller).setViewResolvers(vistas).build();
    }

    private MockHttpSession sesion(String rol) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuario",
                new Usuario(2L, "Ana", "ana@unal.edu.co", "hash", rol, "2879", true));
        return session;
    }

    @Test
    @DisplayName("Sin sesion, el perfil redirige al login")
    void sinSesion() throws Exception {
        mockMvc.perform(get("/perfil")).andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("Cambia de carrera y actualiza la sesion")
    void cambiaCarrera() throws Exception {
        Usuario nuevo = conCarrera("2A74");
        when(usuarios.cambiarCarrera(2L, "2A74")).thenReturn(nuevo);

        mockMvc.perform(post("/perfil/carrera").session(sesion("ESTUDIANTE")).param("carrera", "2A74"))
                .andExpect(redirectedUrl("/perfil"))
                .andExpect(request().sessionAttribute("usuario", nuevo))
                .andExpect(flash().attribute("ok", "Carrera actualizada."));

        verify(repositorio).updateCarrera(2L, "2A74");
    }

    @Test
    @DisplayName("Informa cuantas materias quedaron como libre eleccion")
    void homologaMaterias() throws Exception {
        when(usuarios.cambiarCarrera(2L, "2A74")).thenReturn(conCarrera("2A74"));
        when(cambio.homologar(2L, "2A74", List.of("A1", "B2"))).thenReturn(2);

        mockMvc.perform(post("/perfil/carrera").session(sesion("ESTUDIANTE"))
                        .param("carrera", "2A74").param("homologar", "A1", "B2"))
                .andExpect(flash().attribute("ok",
                        "Carrera actualizada. 2 materias homologadas como libre elecci\u00f3n."));
    }

    @Test
    @DisplayName("Si el cambio no es valido, no guarda")
    void cambioInvalido() throws Exception {
        when(usuarios.cambiarCarrera(2L, "0000"))
                .thenThrow(new ReglaNegocioException("Carrera no valida"));

        mockMvc.perform(post("/perfil/carrera").session(sesion("ESTUDIANTE")).param("carrera", "0000"))
                .andExpect(flash().attribute("error", "Carrera no valida"));

        verifyNoInteractions(repositorio);
    }

    @Test
    @DisplayName("El estudiante actualiza su nivelacion")
    void actualizaNivelacion() throws Exception {
        mockMvc.perform(post("/perfil/nivelacion").session(sesion("ESTUDIANTE")).param("materias", "A1"))
                .andExpect(redirectedUrl("/perfil"));

        verify(nivelacion).actualizarRequeridas(2L, "2879", List.of("A1"));
    }

    @Test
    @DisplayName("El administrador no modifica nivelaciones")
    void adminNoModifica() throws Exception {
        mockMvc.perform(post("/perfil/nivelacion").session(sesion("ADMIN")).param("materias", "A1"))
                .andExpect(redirectedUrl("/perfil"));

        verifyNoInteractions(nivelacion);
    }
}
