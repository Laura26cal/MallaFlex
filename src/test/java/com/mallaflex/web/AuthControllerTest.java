package com.mallaflex.web;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.HistoriaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.UsuarioService;
import com.mallaflex.service.VerificacionCorreoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private UsuarioService usuarios;
    private VerificacionCorreoService verificacion;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioService.class);
        verificacion = mock(VerificacionCorreoService.class);
        mockMvc = montar(new AuthController(usuarios, mock(CatalogoConsultaService.class), verificacion,
                mock(NivelacionService.class), mock(HistoriaService.class)));
    }

    private void autenticaComo(String rol) {
        when(usuarios.autenticar("ana@unal.edu.co", "clave"))
                .thenReturn(new Usuario(2L, "Ana", "ana@unal.edu.co", "hash", rol, "2879", true));
    }

    private MockMvc montar(Object controller) {
        // Vista falsa: evita que Spring confunda la vista con la misma URL
        InternalResourceViewResolver vistas = new InternalResourceViewResolver("/vistas/", ".html");
        return MockMvcBuilders.standaloneSetup(controller).setViewResolvers(vistas).build();
    }


    @Test
    @DisplayName("En el primer ingreso pregunta por la nivelacion")
    void primerIngreso() throws Exception {
        autenticaComo("ESTUDIANTE");

        mockMvc.perform(post("/login").param("correo", "ana@unal.edu.co").param("password", "clave"))
                .andExpect(redirectedUrl("/nivelacion"));
    }

    @Test
    @DisplayName("El administrador entra directo al inicio")
    void ingresoAdmin() throws Exception {
        autenticaComo("ADMIN");

        mockMvc.perform(post("/login").param("correo", "ana@unal.edu.co").param("password", "clave"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Con credenciales malas vuelve al login con el error")
    void credencialesMalas() throws Exception {
        when(usuarios.autenticar("ana@unal.edu.co", "clave"))
                .thenThrow(new ReglaNegocioException("Credenciales incorrectas"));

        mockMvc.perform(post("/login").param("correo", "ana@unal.edu.co").param("password", "clave"))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", "Credenciales incorrectas"));
    }

    @Test
    @DisplayName("Un codigo correcto verifica la cuenta")
    void codigoCorrecto() throws Exception {
        mockMvc.perform(post("/verificar-correo").param("correo", "ana@unal.edu.co").param("codigo", "123456"))
                .andExpect(redirectedUrl("/login?verificado"));

        verify(verificacion).verificarCodigo("ana@unal.edu.co", "123456");
    }

    @Test
    @DisplayName("Cerrar sesion lleva al login")
    void cerrarSesion() throws Exception {
        mockMvc.perform(post("/logout")).andExpect(redirectedUrl("/login"));
    }
}
