package com.mallaflex.web;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.entity.RutaSugerida;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.service.AvanceService;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.EstadosMallaService;
import com.mallaflex.service.HistoriaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.RutaService;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PaginasControllerTest {

    private HistoriaService historia;
    private NivelacionService nivelacion;
    private RutaService ruta;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        historia = mock(HistoriaService.class);
        nivelacion = mock(NivelacionService.class);
        ruta = mock(RutaService.class);
        mockMvc = montar(new PaginasController(mock(CatalogoConsultaService.class), historia, nivelacion,
                mock(EstadosMallaService.class), mock(AvanceService.class), ruta,
                mock(MateriaOpcionRepository.class)));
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
    @DisplayName("Sin sesion, las paginas redirigen al login")
    void sinSesionRedirige() throws Exception {
        for (String url : new String[]{"/", "/malla", "/historia", "/ruta"}) {
            mockMvc.perform(get(url)).andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    @DisplayName("El administrador no entra a la ruta")
    void adminNoVeRuta() throws Exception {
        mockMvc.perform(get("/ruta").session(sesion("ADMIN")))
                .andExpect(redirectedUrl("/admin/mallas"));
    }

    @Test
    @DisplayName("Sin filtros muestra la ruta base")
    void rutaSinFiltros() throws Exception {
        when(ruta.calcularRuta(2L, "2879")).thenReturn(new RutaSugerida(List.of(), null, List.of()));

        mockMvc.perform(get("/ruta").session(sesion("ESTUDIANTE")))
                .andExpect(view().name("ruta"))
                .andExpect(model().attribute("hayFiltros", false));
    }

    @Test
    @DisplayName("Con creditos minimos recalcula la ruta con el filtro")
    void rutaConFiltro() throws Exception {
        RutaSugerida vacia = new RutaSugerida(List.of(), null, List.of());
        when(ruta.calcularRuta(2L, "2879")).thenReturn(vacia);
        when(ruta.calcularRuta(2L, "2879", 12, null, Set.of())).thenReturn(vacia);

        mockMvc.perform(get("/ruta").param("minimo", "12").session(sesion("ESTUDIANTE")))
                .andExpect(model().attribute("hayFiltros", true))
                .andExpect(model().attribute("filtroMin", 12));

        verify(ruta).calcularRuta(2L, "2879", 12, null, Set.of());
    }

    @Test
    @DisplayName("Una materia aprobada se guarda y cumple la nivelacion")
    void aprobadaCumpleNivelacion() throws Exception {
        mockMvc.perform(post("/historia").session(sesion("ESTUDIANTE"))
                        .param("materiaCodigo", "A1").param("matricula", "1").param("nota", "4.0"))
                .andExpect(redirectedUrl("/historia"))
                .andExpect(flash().attribute("ok", "Materia registrada."));

        verify(historia).registrarMateria(2L, "A1", 1, 4.0, null);
        verify(nivelacion).marcarCumplida(2L, "A1");
    }

    @Test
    @DisplayName("Una materia perdida no cumple la nivelacion")
    void perdidaNoCumple() throws Exception {
        mockMvc.perform(post("/historia").session(sesion("ESTUDIANTE"))
                        .param("materiaCodigo", "A1").param("matricula", "1").param("nota", "2.0"))
                .andExpect(redirectedUrl("/historia"));

        verify(nivelacion, never()).marcarCumplida(anyLong(), anyString());
    }

    @Test
    @DisplayName("Si la regla de negocio falla, muestra el error")
    void errorAlEliminar() throws Exception {
        doThrow(new ReglaNegocioException("No se puede"))
                .when(historia).eliminarRegistro(2L, "A1");

        mockMvc.perform(post("/historia/eliminar").session(sesion("ESTUDIANTE")).param("materiaCodigo", "A1"))
                .andExpect(flash().attribute("error", "No se puede"));
    }
}
