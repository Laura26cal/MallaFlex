
package com.mallaflex.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mallaflex.entity.NivelacionRequerida;

@Repository
public class NivelacionRequeridaRepository {

    private final JdbcTemplate jdbcTemplate;

    public NivelacionRequeridaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<NivelacionRequerida> rowMapper = (rs, rowNum) ->
        new NivelacionRequerida(
            rs.getLong("usuario_id"),
            rs.getString("materia_codigo"),
            rs.getString("estado")
        );

    public List<NivelacionRequerida> findByUsuarioId(Long usuarioId) {
        String sql = "SELECT usuario_id, materia_codigo, estado " +
                     "FROM nivelacion_requerida WHERE usuario_id = ?";
        return jdbcTemplate.query(sql, rowMapper, usuarioId);
    }

    public List<String> findMateriasByUsuarioId(Long usuarioId) {
        String sql = "SELECT materia_codigo FROM nivelacion_requerida WHERE usuario_id = ?";
        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getString("materia_codigo"),
            usuarioId
        );
    }

    public List<String> findMateriasByUsuarioIdAndEstado(Long usuarioId, String estado) {
        String sql = "SELECT materia_codigo FROM nivelacion_requerida " +
                     "WHERE usuario_id = ? AND estado = ?";
        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getString("materia_codigo"),
            usuarioId,
            estado
        );
    }

    public void save(NivelacionRequerida nivelacion) {
        String sql = "INSERT INTO nivelacion_requerida " +
                     "(usuario_id, materia_codigo, estado) VALUES (?, ?, ?)";

        jdbcTemplate.update(
            sql,
            nivelacion.usuarioId(),
            nivelacion.materiaCodigo(),
            nivelacion.estado()
        );
    }

    public boolean updateEstado(Long usuarioId, String materiaCodigo, String estado) {
        String sql = "UPDATE nivelacion_requerida SET estado = ? " +
                     "WHERE usuario_id = ? AND materia_codigo = ?";

        return jdbcTemplate.update(sql, estado, usuarioId, materiaCodigo) > 0;
    }

    public boolean delete(Long usuarioId, String materiaCodigo) {
        String sql = "DELETE FROM nivelacion_requerida " +
                     "WHERE usuario_id = ? AND materia_codigo = ?";

        return jdbcTemplate.update(sql, usuarioId, materiaCodigo) > 0;
    }
}
