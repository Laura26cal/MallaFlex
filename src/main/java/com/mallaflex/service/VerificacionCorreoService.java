package com.mallaflex.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.CodigoVerificacion;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.CodigoVerificacionRepository;
import com.mallaflex.repository.UsuarioRepository;

@Service
public class VerificacionCorreoService {

    private static final int MAX_INTENTOS = 5;

    private final CodigoVerificacionRepository codigoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CorreoService correoService;

    private final SecureRandom random = new SecureRandom();

    @Value("${app.verificacion.hmac-secret}")
    private String claveHmac;

    public VerificacionCorreoService(
            CodigoVerificacionRepository codigoRepository,
            UsuarioRepository usuarioRepository,
            CorreoService correoService) {

        this.codigoRepository = codigoRepository;
        this.usuarioRepository = usuarioRepository;
        this.correoService = correoService;
    }

    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void generarYEnviar(Long usuarioId, String correo) {

        codigoRepository.marcarPendientesComoUsados(usuarioId);

        String codigo = String.format("%06d", random.nextInt(1_000_000));

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime expiracion = ahora.plusMinutes(5);

        String hash = generarHash(codigo);

        CodigoVerificacion nuevoCodigo = new CodigoVerificacion(
            null,
            usuarioId,
            hash,
            ahora,
            expiracion,
            false,
            0
        );

        codigoRepository.save(nuevoCodigo);

        try {
            correoService.enviarCodigo(correo, codigo);
        } catch (IllegalStateException e) {
            codigoRepository.marcarPendientesComoUsados(usuarioId);
            throw new ReglaNegocioException(
                "No fue posible enviar el correo de verificación en este momento. Por favor, solicita un nuevo código."
            );
        }
    }

    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void verificarCodigo(String correo, String codigoIngresado) {

        var usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() ->
                new ReglaNegocioException("No se encontró el usuario.")
            );

        var codigoGuardado = codigoRepository
            .findPendienteByUsuarioId(usuario.id())
            .orElseThrow(() ->
                new ReglaNegocioException("No hay un código pendiente de verificación. Solicita uno nuevo.")
            );

        LocalDateTime ahora = LocalDateTime.now();

        if (codigoGuardado.usado()) {
            throw new ReglaNegocioException("Este código ya fue utilizado.");
        }

        if (!ahora.isBefore(codigoGuardado.fechaExpiracion())) {
            codigoRepository.marcarComoUsado(codigoGuardado.id());
            throw new ReglaNegocioException("El código ha expirado. Solicita uno nuevo.");
        }

        if (codigoGuardado.intentos() >= MAX_INTENTOS) {
            codigoRepository.marcarComoUsado(codigoGuardado.id());
            throw new ReglaNegocioException("Has superado el límite de intentos permitidos. Solicita un nuevo código.");
        }

        if (codigoIngresado == null || !codigoIngresado.matches("\\d{6}")) {
            registrarFalloYValidarLimite(codigoGuardado, "Debes ingresar un código válido de seis dígitos.");
        }

        String hashIngresado = generarHash(codigoIngresado);

        if (!MessageDigest.isEqual(
                hashIngresado.getBytes(StandardCharsets.UTF_8),
                codigoGuardado.codigoHash().getBytes(StandardCharsets.UTF_8))) {

            registrarFalloYValidarLimite(codigoGuardado, "El código ingresado es incorrecto.");
        }

        codigoRepository.marcarComoUsado(codigoGuardado.id());
        usuarioRepository.marcarCorreoVerificado(usuario.id());
    }

    private void registrarFalloYValidarLimite(CodigoVerificacion codigoGuardado, String mensajeError) {
        codigoRepository.registrarIntentoFallido(codigoGuardado.id());
        int intentosActuales = codigoGuardado.intentos() + 1;

        if (intentosActuales >= MAX_INTENTOS) {
            codigoRepository.marcarComoUsado(codigoGuardado.id());
            throw new ReglaNegocioException(
                "Has alcanzado el máximo de 5 intentos fallidos. El código fue invalidado; solicita uno nuevo."
            );
        }

        int restantes = MAX_INTENTOS - intentosActuales;
        throw new ReglaNegocioException(
            mensajeError + " Te quedan " + restantes + (restantes == 1 ? " intento." : " intentos.")
        );
    }

    private String generarHash(String codigo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                claveHmac.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] resultado = mac.doFinal(
                codigo.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(resultado);

        } catch (Exception e) {
            throw new IllegalStateException(
                "No fue posible proteger el código de verificación.", e
            );
        }
    }
}