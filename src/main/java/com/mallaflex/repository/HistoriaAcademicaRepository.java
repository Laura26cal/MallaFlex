package com.mallaflex.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mallaflex.entity.HistoriaAcademica;

@Repository
public class HistoriaAcademicaRepository {

    private final JdbcTemplate jdbcTemplate;

    public HistoriaAcademicaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<HistoriaAcademica> rowMapper = (rs, rowNum) -> new HistoriaAcademica(
            rs.getLong("id"),
            rs.getLong("usuario_id"),
            rs.getString("materia_codigo"),
            rs.getInt("numero_matricula"),
           
            rs.getObject("nota") != null ? rs.getDouble("nota") : null,
            rs.getString("estado")
    );

    public List<HistoriaAcademica> findByUsuarioId(Long usuarioId) {
        String sql = "SELECT id, usuario_id, materia_codigo, numero_matricula, nota, estado FROM historia_academica WHERE usuario_id = ?";
        return jdbcTemplate.query(sql, rowMapper, usuarioId);
    }

    public void save(HistoriaAcademica historia) {
        String sql = "INSERT INTO historia_academica (usuario_id, materia_codigo, numero_matricula, nota, estado) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                historia.usuarioId(),
                historia.materiaCodigo(),
                historia.numeroMatricula(),
                historia.nota(),
                historia.estado()
        );
    }

    public boolean existsByUsuarioMateriaMatricula(Long usuarioId, String materiaCodigo, Integer matricula) {
        String sql = "SELECT 1 FROM historia_academica WHERE usuario_id = ? AND materia_codigo = ? AND numero_matricula = ? LIMIT 1";
        return !jdbcTemplate.query(sql, (rs, rowNum) -> 1, usuarioId, materiaCodigo, matricula).isEmpty();
    }

    // corregir un intento
    public boolean update(Long usuarioId, String materiaCodigo, Integer matricula, Double nota, String estado) {
        String sql = "UPDATE historia_academica SET nota = ?, estado = ? WHERE usuario_id = ? AND materia_codigo = ? AND numero_matricula = ?";
        return jdbcTemplate.update(sql, nota, estado, usuarioId, materiaCodigo, matricula) > 0;
    }

    // pasar todos los intentos de una materia a otro codigo (ej: al convertirla en libre eleccion)
    public int cambiarMateria(Long usuarioId, String codigoActual, String codigoNuevo) {
        String sql = "UPDATE historia_academica SET materia_codigo = ? WHERE usuario_id = ? AND materia_codigo = ?";
        return jdbcTemplate.update(sql, codigoNuevo, usuarioId, codigoActual);
    }

    // borrar el ultimo intento
    public boolean deleteUltimoIntento(Long usuarioId, String materiaCodigo) {
        String sql = "DELETE FROM historia_academica WHERE id = (SELECT id FROM historia_academica WHERE usuario_id = ? AND materia_codigo = ? ORDER BY numero_matricula DESC LIMIT 1)";
        return jdbcTemplate.update(sql, usuarioId, materiaCodigo) > 0;
    }

    public boolean existsByMateria(String materiaCodigo) {
        String sql = "SELECT 1 FROM historia_academica WHERE materia_codigo = ? LIMIT 1";
        return !jdbcTemplate.query(sql, (rs, rowNum) -> 1, materiaCodigo).isEmpty();
    }

    public boolean existsAprobada(Long usuarioId, String materiaCodigo) {
        String sql = "SELECT EXISTS (SELECT 1 FROM historia_academica WHERE usuario_id = ? AND materia_codigo = ? AND estado = 'APROBADA')";
        Boolean resultado = jdbcTemplate.queryForObject(sql, Boolean.class, usuarioId, materiaCodigo);
        return Boolean.TRUE.equals(resultado);
    }

    // CONSULTAS ESTADISTICAS
    public int countMateriasAprobadas(Long usuarioId) {
        String sql = "SELECT COUNT(DISTINCT materia_codigo) FROM historia_academica WHERE usuario_id = ? AND estado = 'APROBADA'";
        return jdbcTemplate.queryForObject(sql, Integer.class, usuarioId);
    }

    public int countMateriasPorEstado(Long usuarioId, String estado) {
        String sql = "SELECT COUNT(DISTINCT materia_codigo) FROM historia_academica WHERE usuario_id = ? AND estado = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, usuarioId, estado);
    }

    public int countIntentos(Long usuarioId) {
        String sql = "SELECT COUNT(*) FROM historia_academica WHERE usuario_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, usuarioId);
    }

    public Double calcularPromedio(Long usuarioId) {
        String sql = "SELECT AVG(nota) FROM historia_academica WHERE usuario_id = ? AND nota IS NOT NULL";
        return jdbcTemplate.queryForObject(sql, Double.class, usuarioId);
    }
}