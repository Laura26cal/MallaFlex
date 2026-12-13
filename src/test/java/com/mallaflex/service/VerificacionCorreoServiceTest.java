package com.mallaflex.service;

import com.mallaflex.entity.CodigoVerificacion;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.CodigoVerificacionRepository;
import com.mallaflex.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class VerificacionCorreoServiceTest {

    private static final Long USUARIO_ID = 1L;
    private static final String CORREO = "ana@unal.edu.co";
    private static final String CLAVE_HMAC = "secreto-pruebas-hmac-256-bits-seguro";

    private CodigoVerificacionRepository codigoRepository;
    private UsuarioRepository usuarioRepository;
    private CorreoService correoService;
    private VerificacionCorreoService service;

    @BeforeEach
    void preparar() {
        codigoRepository = mock(CodigoVerificacionRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        correoService = mock(CorreoService.class);

        service = new VerificacionCorreoService(codigoRepository, usuarioRepository, correoService);
        ReflectionTestUtils.setField(service, "claveHmac", CLAVE_HMAC);

        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(
            Optional.of(new Usuario(USUARIO_ID, "Ana", CORREO, "hash", "ESTUDIANTE", "2879", false))
        );
    }

    private CodigoVerificacion codigoPendiente(boolean usado, LocalDateTime expiracion, int intentos, String hash) {
        return new CodigoVerificacion(10L, USUARIO_ID, hash, LocalDateTime.now().minusMinutes(1), expiracion, usado, intentos);
    }

    // Envio de codigo

    @Test
    @DisplayName("generarYEnviar invalida codigos previos, guarda hash de 6 digitos y envia el correo")
    void generarYEnviarExito() {
        service.generarYEnviar(USUARIO_ID, CORREO);

        verify(codigoRepository).marcarPendientesComoUsados(USUARIO_ID);

        ArgumentCaptor<CodigoVerificacion> codigoCaptor = ArgumentCaptor.forClass(CodigoVerificacion.class);
        verify(codigoRepository).save(codigoCaptor.capture());
        CodigoVerificacion guardado = codigoCaptor.getValue();

        assertEquals(USUARIO_ID, guardado.usuarioId());
        assertFalse(guardado.usado());
        assertEquals(0, guardado.intentos());
        assertNotNull(guardado.codigoHash());
        assertEquals(64, guardado.codigoHash().length());

        ArgumentCaptor<String> textoCodigoCaptor = ArgumentCaptor.forClass(String.class);
        verify(correoService).enviarCodigo(eq(CORREO), textoCodigoCaptor.capture());
        assertTrue(textoCodigoCaptor.getValue().matches("\\d{6}"));
    }

    @Test
    @DisplayName("generarYEnviar marca pendientes como usados y lanza ReglaNegocioException si falla el envio")
    void generarYEnviarFallaEnvio() {
        doThrow(new IllegalStateException("SMTP caido")).when(correoService).enviarCodigo(eq(CORREO), any());

        assertThrows(ReglaNegocioException.class, () -> service.generarYEnviar(USUARIO_ID, CORREO));

        verify(codigoRepository, times(2)).marcarPendientesComoUsados(USUARIO_ID);
    }

    @Test
    @DisplayName("generarYEnviar lanza IllegalStateException si la clave HMAC es invalida")
    void generarYEnviarFallaHmac() {
        ReflectionTestUtils.setField(service, "claveHmac", null);

        assertThrows(IllegalStateException.class, () -> service.generarYEnviar(USUARIO_ID, CORREO));
        verify(codigoRepository, never()).save(any());
    }

    // Validacion y verificacion de codigo

    @Test
    @DisplayName("verificarCodigo valida usuario inexistente, sin codigo pendiente, ya usado, expirado o limite previo")
    void verificarCodigoValidacionesPrevias() {
        when(usuarioRepository.findByCorreo("noexiste@unal.edu.co")).thenReturn(Optional.empty());
        assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo("noexiste@unal.edu.co", "123456"));

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(Optional.empty());
        assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "123456"));

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(true, LocalDateTime.now().plusMinutes(3), 0, "hash"))
        );
        assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "123456"));

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(false, LocalDateTime.now().minusSeconds(1), 0, "hash"))
        );
        assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "123456"));
        verify(codigoRepository).marcarComoUsado(10L);

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(false, LocalDateTime.now().plusMinutes(3), 5, "hash"))
        );
        assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "123456"));
        verify(codigoRepository, times(2)).marcarComoUsado(10L);
    }

    @Test
    @DisplayName("verificarCodigo registra intento fallido en formato invalido o codigo incorrecto e invalida al 5to fallo")
    void verificarCodigoIntentosFallidos() {
        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(false, LocalDateTime.now().plusMinutes(3), 0, "hash"))
        );
        ReglaNegocioException ex1 = assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, null));
        assertTrue(ex1.getMessage().contains("4 intentos."));

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(false, LocalDateTime.now().plusMinutes(3), 3, "hash"))
        );
        ReglaNegocioException ex2 = assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "abc"));
        assertTrue(ex2.getMessage().contains("1 intento."));

        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(
            Optional.of(codigoPendiente(false, LocalDateTime.now().plusMinutes(3), 4, "0".repeat(64)))
        );
        ReglaNegocioException ex3 = assertThrows(ReglaNegocioException.class, () -> service.verificarCodigo(CORREO, "999999"));
        assertTrue(ex3.getMessage().contains("5 intentos"));
        verify(codigoRepository).marcarComoUsado(10L);
    }

    @Test
    @DisplayName("verificarCodigo verifica el correo cuando el codigo coincide dentro del tiempo vigente")
    void verificarCodigoExito() {
        service.generarYEnviar(USUARIO_ID, CORREO);

        ArgumentCaptor<CodigoVerificacion> guardadoCaptor = ArgumentCaptor.forClass(CodigoVerificacion.class);
        verify(codigoRepository).save(guardadoCaptor.capture());

        ArgumentCaptor<String> codigoTextoCaptor = ArgumentCaptor.forClass(String.class);
        verify(correoService).enviarCodigo(eq(CORREO), codigoTextoCaptor.capture());

        CodigoVerificacion pendiente = new CodigoVerificacion(
            10L, USUARIO_ID, guardadoCaptor.getValue().codigoHash(),
            LocalDateTime.now(), LocalDateTime.now().plusMinutes(5), false, 0
        );
        when(codigoRepository.findPendienteByUsuarioId(USUARIO_ID)).thenReturn(Optional.of(pendiente));

        service.verificarCodigo(CORREO, codigoTextoCaptor.getValue());

        verify(codigoRepository).marcarComoUsado(10L);
        verify(usuarioRepository).marcarCorreoVerificado(USUARIO_ID);
    }
}
