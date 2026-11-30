package com.mallaflex.repository;

import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mallaflex.entity.CodigoVerificacion;

@Repository
public class CodigoVerificacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public CodigoVerificacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<CodigoVerificacion> rowMapper =
        (ResultSet rs, int rowNum) -> new CodigoVerificacion(
            rs.getLong("id"),
            rs.getLong("usuario_id"),
            rs.getString("codigo_hash"),
            LocalDateTime.parse(rs.getString("fecha_creacion")),
            LocalDateTime.parse(rs.getString("fecha_expiracion")),
            rs.getInt("usado") == 1,
            rs.getInt("intentos")
        );

    public void save(CodigoVerificacion codigo) {
        String sql = """
            INSERT INTO codigo_verificacion
            (usuario_id, codigo_hash, fecha_creacion, fecha_expiracion, usado, intentos)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            codigo.usuarioId(),
            codigo.codigoHash(),
            codigo.fechaCreacion().toString(),
            codigo.fechaExpiracion().toString(),
            codigo.usado() ? 1 : 0,
            codigo.intentos()
        );
    }

    public Optional<CodigoVerificacion> findPendienteByUsuarioId(Long usuarioId) {
        String sql = """
            SELECT *
            FROM codigo_verificacion
            WHERE usuario_id = ? AND usado = 0
            ORDER BY id DESC
            LIMIT 1
            """;

        return jdbcTemplate.query(sql, rowMapper, usuarioId)
            .stream()
            .findFirst();
    }

    public void registrarIntentoFallido(Long id) {
        String sql = """
            UPDATE codigo_verificacion
            SET intentos = intentos + 1
            WHERE id = ? AND usado = 0
            """;

        jdbcTemplate.update(sql, id);
    }

    public void marcarComoUsado(Long id) {
        String sql = """
            UPDATE codigo_verificacion
            SET usado = 1
            WHERE id = ? AND usado = 0
            """;

        jdbcTemplate.update(sql, id);
    }

    public void marcarPendientesComoUsados(Long usuarioId) {
        String sql = """
            UPDATE codigo_verificacion
            SET usado = 1
            WHERE usuario_id = ? AND usado = 0
            """;

        jdbcTemplate.update(sql, usuarioId);
    }

    public void deleteExpirados(LocalDateTime ahora) {
        String sql = """
            DELETE FROM codigo_verificacion
            WHERE fecha_expiracion <= ?
            """;

        jdbcTemplate.update(sql, ahora.toString());
    }
}