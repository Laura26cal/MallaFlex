package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.CodigoVerificacion;

class CodigoVerificacionRepositoryTest extends RepositorioTestBase {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 11, 12, 0, 30);

    @Autowired
    CodigoVerificacionRepository repo;

    private Long usuarioId;

    @BeforeEach
    void preparar() {
        usuarioId = insertarUsuario("codigos@test.com", "2A74");
    }

    private CodigoVerificacion codigo(Long usuario, String hash, LocalDateTime expira) {
        return new CodigoVerificacion(null, usuario, hash, AHORA, expira, false, 0);
    }

    private int cuantosCodigos(Long usuario) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM codigo_verificacion WHERE usuario_id = ?",
                Integer.class, usuario);
    }

    @Test
    void saveYFindPendienteDevuelvenElCodigoConSusFechas() {
        LocalDateTime expira = AHORA.plusMinutes(10);
        repo.save(codigo(usuarioId, "hash-1", expira));

        CodigoVerificacion c = repo.findPendienteByUsuarioId(usuarioId).orElseThrow();

        assertThat(c.id()).isPositive();
        assertThat(c.usuarioId()).isEqualTo(usuarioId);
        assertThat(c.codigoHash()).isEqualTo("hash-1");
        assertThat(c.fechaCreacion()).isEqualTo(AHORA);
        assertThat(c.fechaExpiracion()).isEqualTo(expira);
        assertThat(c.usado()).isFalse();
        assertThat(c.intentos()).isZero();
    }

    @Test
    void lasFechasSinSegundosTambienSeLeenBien() {
        LocalDateTime redonda = LocalDateTime.of(2026, 12, 11, 12, 30);   // toString() omite los segundos
        repo.save(new CodigoVerificacion(null, usuarioId, "hash", redonda, redonda.plusMinutes(10), false, 0));

        CodigoVerificacion c = repo.findPendienteByUsuarioId(usuarioId).orElseThrow();

        assertThat(c.fechaCreacion()).isEqualTo(redonda);
        assertThat(c.fechaExpiracion()).isEqualTo(redonda.plusMinutes(10));
    }

    @Test
    void findPendienteDevuelveElMasReciente() {
        repo.save(codigo(usuarioId, "viejo", AHORA.plusMinutes(10)));
        repo.save(codigo(usuarioId, "nuevo", AHORA.plusMinutes(10)));

        assertThat(repo.findPendienteByUsuarioId(usuarioId)).get()
                .extracting(CodigoVerificacion::codigoHash).isEqualTo("nuevo");
    }

    @Test
    void findPendienteEsVacioSinCodigos() {
        assertThat(repo.findPendienteByUsuarioId(usuarioId)).isEmpty();
    }

    @Test
    void registrarIntentoFallidoSumaUnoCadaVez() {
        repo.save(codigo(usuarioId, "hash", AHORA.plusMinutes(10)));
        Long id = repo.findPendienteByUsuarioId(usuarioId).orElseThrow().id();

        repo.registrarIntentoFallido(id);
        repo.registrarIntentoFallido(id);

        assertThat(repo.findPendienteByUsuarioId(usuarioId).orElseThrow().intentos()).isEqualTo(2);
    }

    @Test
    void marcarComoUsadoLoSacaDePendientes() {
        repo.save(codigo(usuarioId, "hash", AHORA.plusMinutes(10)));
        Long id = repo.findPendienteByUsuarioId(usuarioId).orElseThrow().id();

        repo.marcarComoUsado(id);

        assertThat(repo.findPendienteByUsuarioId(usuarioId)).isEmpty();
    }

    @Test
    void unCodigoUsadoYaNoRegistraIntentos() {
        repo.save(codigo(usuarioId, "hash", AHORA.plusMinutes(10)));
        Long id = repo.findPendienteByUsuarioId(usuarioId).orElseThrow().id();
        repo.marcarComoUsado(id);

        repo.registrarIntentoFallido(id);

        Integer intentos = jdbc.queryForObject("SELECT intentos FROM codigo_verificacion WHERE id = ?",
                Integer.class, id);
        assertThat(intentos).isZero();
    }

    @Test
    void marcarPendientesComoUsadosSoloAfectaAEseUsuario() {
        Long otro = insertarUsuario("otro-codigo@test.com", "2A74");
        repo.save(codigo(usuarioId, "a", AHORA.plusMinutes(10)));
        repo.save(codigo(usuarioId, "b", AHORA.plusMinutes(10)));
        repo.save(codigo(otro, "c", AHORA.plusMinutes(10)));

        repo.marcarPendientesComoUsados(usuarioId);

        assertThat(repo.findPendienteByUsuarioId(usuarioId)).isEmpty();
        assertThat(repo.findPendienteByUsuarioId(otro)).isPresent();
    }

    @Test
    void deleteExpiradosBorraSoloLosVencidos() {
        repo.save(codigo(usuarioId, "vencido", AHORA.minusMinutes(5)));
        repo.save(codigo(usuarioId, "vigente", AHORA.plusMinutes(5)));

        repo.deleteExpirados(AHORA);

        assertThat(cuantosCodigos(usuarioId)).isEqualTo(1);
        assertThat(repo.findPendienteByUsuarioId(usuarioId)).get()
                .extracting(CodigoVerificacion::codigoHash).isEqualTo("vigente");
    }

    @Test
    void unCodigoParaUnUsuarioInexistenteSeRechaza() {
        assertThatThrownBy(() -> repo.save(codigo(-1L, "hash", AHORA.plusMinutes(10))))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void alBorrarElUsuarioSeBorranSusCodigos() {
        repo.save(codigo(usuarioId, "hash", AHORA.plusMinutes(10)));

        jdbc.update("DELETE FROM usuario WHERE id = ?", usuarioId);

        assertThat(cuantosCodigos(usuarioId)).isZero();
    }

    @Test
    void unCodigoGuardadoComoUsadoNoApareceComoPendiente() {
        repo.save(new CodigoVerificacion(null, usuarioId, "hash", AHORA, AHORA.plusMinutes(10), true, 0));

        assertThat(repo.findPendienteByUsuarioId(usuarioId)).isEmpty();
    }
}
