package com.mallaflex.service;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.CarreraRepository;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private static final Long USUARIO_ID = 1L;
    private static final String CORREO = "ana@unal.edu.co";
    private static final String CARRERA = "2879";

    private UsuarioRepository usuarioRepository;
    private CarreraRepository carreraRepository;
    private AutenticacionService autenticacionService;
    private VerificacionCorreoService verificacionCorreoService;
    private HistoriaAcademicaRepository historiaAcademicaRepository;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        carreraRepository = mock(CarreraRepository.class);
        autenticacionService = mock(AutenticacionService.class);
        verificacionCorreoService = mock(VerificacionCorreoService.class);
        historiaAcademicaRepository = mock(HistoriaAcademicaRepository.class);

        service = new UsuarioService(
            usuarioRepository,
            carreraRepository,
            autenticacionService,
            verificacionCorreoService,
            historiaAcademicaRepository
        );
    }

    // ayudas para armar cada escenario

    private Usuario usuarioValido() {
        return new Usuario(null, "  Ana Perez  ", "  " + CORREO + "  ", "clave123", "ESTUDIANTE", " 2879 ", false);
    }

    private Usuario usuarioExistente(String rol, String carrera, boolean verificado) {
        return new Usuario(USUARIO_ID, "Ana Perez", CORREO, "hash", rol, carrera, verificado);
    }
    @Test
    @DisplayName("autenticar delega en AutenticacionService.iniciarSesion")
    void autenticarDelegaEnServicio() {
        Usuario esperado = usuarioExistente("ESTUDIANTE", CARRERA, true);
        when(autenticacionService.iniciarSesion(CORREO, "clave123")).thenReturn(esperado);

        Usuario resultado = service.autenticar(CORREO, "clave123");

        assertSame(esperado, resultado);
        verify(autenticacionService).iniciarSesion(CORREO, "clave123");
    }

    @Test
    @DisplayName("registrar valida campos obligatorios (usuario, nombre, correo y contrasena)")
    void registrarValidaDatosObligatorios() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(null));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(new Usuario(null, "  ", CORREO, "123", null, null)));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(new Usuario(null, "Ana", null, "123", null, null)));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(new Usuario(null, "Ana", CORREO, "   ", null, null)));

        verifyNoInteractions(usuarioRepository, verificacionCorreoService);
    }

    @Test
    @DisplayName("registrar rechaza correo duplicado o carrera inexistente")
    void registrarRechazaDuplicadoOCarreraInexistente() {
        Usuario u = usuarioValido();
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuarioExistente("ESTUDIANTE", CARRERA, true)));

        assertThrows(ReglaNegocioException.class, () -> service.registrar(u));

        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());
        when(carreraRepository.existsByCodigo(CARRERA)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(u));
    }

    @Test
    @DisplayName("registrar limpia datos, hashea contrasena, guarda usuario y envia codigo de verificacion")
    void registrarExitoConCarreraYRol() {
        Usuario u = usuarioValido();
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());
        when(carreraRepository.existsByCodigo(CARRERA)).thenReturn(true);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(10L);

        service.registrar(u);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario guardado = captor.getValue();

        assertNull(guardado.id());
        assertEquals("Ana Perez", guardado.nombre());
        assertEquals(CORREO, guardado.correo());
        assertNotEquals("clave123", guardado.password());
        assertTrue(guardado.password().startsWith("pbkdf2$"));
        assertEquals("ESTUDIANTE", guardado.rol());
        assertEquals(CARRERA, guardado.carreraCodigo());
        assertFalse(guardado.correoVerificado());

        verify(verificacionCorreoService).generarYEnviar(10L, CORREO);
    }

    @Test
    @DisplayName("registrar asigna rol ESTUDIANTE y carrera null cuando vienen vacios")
    void registrarAsignaValoresPorDefecto() {
        Usuario sinRolNiCarrera = new Usuario(null, "Carlos", CORREO, "secreto", "  ", null, false);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(15L);

        service.registrar(sinRolNiCarrera);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario guardado = captor.getValue();

        assertEquals("ESTUDIANTE", guardado.rol());
        assertNull(guardado.carreraCodigo());
        verifyNoInteractions(carreraRepository);
        verify(verificacionCorreoService).generarYEnviar(15L, CORREO);
    }

    @Test
    @DisplayName("reenviarCodigoVerificacion valida correo vacio, inexistente o ya verificado")
    void reenviarCodigoErrores() {
        assertThrows(ReglaNegocioException.class, () -> service.reenviarCodigoVerificacion(null));
        assertThrows(ReglaNegocioException.class, () -> service.reenviarCodigoVerificacion("   "));

        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());
        assertThrows(ReglaNegocioException.class, () -> service.reenviarCodigoVerificacion(" " + CORREO + " "));

        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuarioExistente("ESTUDIANTE", CARRERA, true)));
        assertThrows(ReglaNegocioException.class, () -> service.reenviarCodigoVerificacion(CORREO));

        verifyNoInteractions(verificacionCorreoService);
    }

    @Test
    @DisplayName("reenviarCodigoVerificacion envia nuevo codigo cuando el correo no esta verificado")
    void reenviarCodigoExito() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuarioExistente("ESTUDIANTE", CARRERA, false)));

        service.reenviarCodigoVerificacion("  " + CORREO + "  ");

        verify(verificacionCorreoService).generarYEnviar(USUARIO_ID, CORREO);
    }

    @Test
    @DisplayName("cambiarCarrera valida ID, codigo vacio, usuario inexistente y rol ADMIN")
    void cambiarCarreraValidacionesIniciales() {
        assertThrows(ReglaNegocioException.class, () -> service.cambiarCarrera(null, "2880"));
        assertThrows(ReglaNegocioException.class, () -> service.cambiarCarrera(USUARIO_ID, "  "));

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.cambiarCarrera(USUARIO_ID, "2880"));

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuarioExistente("ADMIN", null, true)));
        assertThrows(ReglaNegocioException.class, () -> service.cambiarCarrera(USUARIO_ID, "2880"));
    }
    @Test
    @DisplayName("cambiarCarrera valida carrera inexistente, carrera repetida y materias en curso")
    void cambiarCarreraValidacionesAcademicas() {
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuarioExistente("ESTUDIANTE", CARRERA, true)));

        when(carreraRepository.existsByCodigo("9999")).thenReturn(false);
        assertThrows(RecursoNoEncontradoException.class, () -> service.cambiarCarrera(USUARIO_ID, "9999"));

        when(carreraRepository.existsByCodigo(CARRERA)).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.cambiarCarrera(USUARIO_ID, " " + CARRERA + " "));

        when(carreraRepository.existsByCodigo("2880")).thenReturn(true);
        when(historiaAcademicaRepository.countMateriasPorEstado(USUARIO_ID, "EN_CURSO")).thenReturn(2);
        assertThrows(ReglaNegocioException.class, () -> service.cambiarCarrera(USUARIO_ID, "2880"));
    }

    @Test
    @DisplayName("cambiarCarrera retorna el usuario actualizado con la nueva carrera y sin contrasena")
    void cambiarCarreraExito() {
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuarioExistente("ESTUDIANTE", CARRERA, true)));
        when(carreraRepository.existsByCodigo("2880")).thenReturn(true);
        when(historiaAcademicaRepository.countMateriasPorEstado(USUARIO_ID, "EN_CURSO")).thenReturn(0);

        Usuario actualizado = service.cambiarCarrera(USUARIO_ID, "  2880  ");

        assertEquals(USUARIO_ID, actualizado.id());
        assertEquals("Ana Perez", actualizado.nombre());
        assertEquals(CORREO, actualizado.correo());
        assertNull(actualizado.password());
        assertEquals("ESTUDIANTE", actualizado.rol());
        assertEquals("2880", actualizado.carreraCodigo());
        assertTrue(actualizado.correoVerificado());
    }
}
