package com.mallaflex.web;

import com.mallaflex.entity.Usuario;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.NivelacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NivelacionControllerTest {

    private NivelacionService nivelacion;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        nivelacion = mock(NivelacionService.class);
        CatalogoConsultaService consulta = mock(CatalogoConsultaService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new NivelacionController(nivelacion, consulta))
                .build();
    }

    private MockHttpSession sesion(String rol) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuario",
                new Usuario(2L, "Ana", "ana@unal.edu.co", "hash", rol, "2879", true));
        return session;
    }

    @Test
    @DisplayName("Sin sesion, /nivelacion redirige al login")
    void sinSesionRedirigeAlLogin() throws Exception {
        mockMvc.perform(get("/nivelacion"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("El administrador no responde la nivelacion")
    void administradorVaAlInicio() throws Exception {
        mockMvc.perform(get("/nivelacion").session(sesion("ADMIN")))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Guarda cada materia marcada y vuelve al inicio")
    void guardaLasMateriasMarcadas() throws Exception {
        mockMvc.perform(post("/nivelacion").session(sesion("ESTUDIANTE"))
                        .param("materias", "A1", "B2"))
                .andExpect(redirectedUrl("/"));

        verify(nivelacion).registrarRequerida(2L, "A1");
        verify(nivelacion).registrarRequerida(2L, "B2");
    }

    @Test
    @DisplayName("Si no marca materias, no guarda nada")
    void sinMateriasNoGuarda() throws Exception {
        mockMvc.perform(post("/nivelacion").session(sesion("ESTUDIANTE")))
                .andExpect(redirectedUrl("/"));

        verifyNoInteractions(nivelacion);
    }
}
