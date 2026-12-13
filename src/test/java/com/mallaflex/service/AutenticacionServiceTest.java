package com.mallaflex.service;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutenticacionServiceTest {

    private static final String CORREO = "ana@unal.edu.co";

    private UsuarioRepository usuarioRepo;
    private AutenticacionService service;

    @BeforeEach
    void preparar() {
        usuarioRepo = mock(UsuarioRepository.class);
        service = new AutenticacionService(usuarioRepo);
    }

    private Usuario usuario(String passwordHash, boolean verificado) {
        return new Usuario(1L, "Ana", CORREO, passwordHash, "ESTUDIANTE", "2879", verificado);
    }

    // Validacion de datos de entrada

    @Test
    @DisplayName("iniciarSesion rechaza correo o password nulos o vacios")
    void iniciarSesionDatosVacios() {
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(null, "123"));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion("   ", "123"));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, null));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, ""));

        verifyNoInteractions(usuarioRepo);
    }

    // Credenciales y formatos de hash

    @Test
    @DisplayName("iniciarSesion lanza ReglaNegocioException cuando el usuario no existe o la clave no coincide")
    void iniciarSesionCredencialesIncorrectas() {
        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.empty());
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion("  " + CORREO + "  ", "clave123"));

        String hashValido = AutenticacionService.hashear("claveCorrecta");
        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario(hashValido, true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "claveErronea"));
    }

    @Test
    @DisplayName("iniciarSesion rechaza hashes almacenados nulos, mal formados o corruptos")
    void iniciarSesionHashesInvalidos() {
        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario(null, true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "123"));

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario("solo$dos", true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "123"));

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario("bcrypt$10$salt$hash", true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "123"));

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario("pbkdf2$noNumero$salt$hash", true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "123"));

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario("pbkdf2$1000$@@@invalido@@@$hash", true)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "123"));
    }

    // Verificacion de correo e inicio exitoso

    @Test
    @DisplayName("iniciarSesion exige correo verificado y retorna usuario sin password cuando todo es valido")
    void iniciarSesionVerificacionYExito() {
        String hash = AutenticacionService.hashear("miClaveSegura");

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario(hash, false)));
        assertThrows(ReglaNegocioException.class, () -> service.iniciarSesion(CORREO, "miClaveSegura"));

        when(usuarioRepo.findByCorreo(CORREO)).thenReturn(Optional.of(usuario(hash, true)));
        Usuario autenticado = service.iniciarSesion("  " + CORREO + "  ", "miClaveSegura");

        assertEquals(1L, autenticado.id());
        assertEquals("Ana", autenticado.nombre());
        assertEquals(CORREO, autenticado.correo());
        assertNull(autenticado.password());
        assertEquals("ESTUDIANTE", autenticado.rol());
        assertEquals("2879", autenticado.carreraCodigo());
        assertTrue(autenticado.correoVerificado());
    }
}
