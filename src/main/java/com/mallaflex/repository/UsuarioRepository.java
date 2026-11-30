package com.mallaflex.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mallaflex.entity.Usuario;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Usuario> rowMapper = (rs, rowNum) -> new Usuario(
            rs.getLong("id"),
            rs.getString("nombre"),
            rs.getString("correo"),
            rs.getString("password"),
            rs.getString("rol"),
            rs.getString("carrera_codigo"),
            rs.getInt("correo_verificado") == 1
    );

    public Optional<Usuario> findByCorreo(String correo) {
        String sql = "SELECT id, nombre, correo, password, rol, carrera_codigo, correo_verificado FROM usuario WHERE correo = ?";
        List<Usuario> resultados = jdbcTemplate.query(sql, rowMapper, correo);
        return resultados.stream().findFirst();
    }

    public Long save(Usuario usuario) {
        String sql = """
            INSERT INTO usuario
            (nombre, correo, password, rol, carrera_codigo, correo_verificado)
            VALUES (?, ?, ?, ?, ?, ?)
            RETURNING id
            """;

        return jdbcTemplate.queryForObject(
            sql,
            Long.class,
            usuario.nombre(),
            usuario.correo(),
            usuario.password(),
            usuario.rol(),
            usuario.carreraCodigo(),
            usuario.correoVerificado() ? 1 : 0
        );
    }

    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT id, nombre, correo, password, rol, carrera_codigo, correo_verificado FROM usuario WHERE id = ?";
        return jdbcTemplate.query(sql, rowMapper, id).stream().findFirst();
    }

    public boolean updateCarrera(Long usuarioId, String carreraCodigo) {
        String sql = "UPDATE usuario SET carrera_codigo = ? WHERE id = ?";
        return jdbcTemplate.update(sql, carreraCodigo, usuarioId) > 0;
    }

    public long count() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM usuario", Long.class);
    }

    public long countByRol(String rol) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM usuario WHERE rol = ?", Long.class, rol);
    }

    public long countByCarrera(String carreraCodigo) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE carrera_codigo = ?", Long.class, carreraCodigo);
    }

    public boolean marcarCorreoVerificado(Long usuarioId) {
        String sql = "UPDATE usuario SET correo_verificado = 1 WHERE id = ?";
        return jdbcTemplate.update(sql, usuarioId) > 0;
    }

    public boolean estaCorreoVerificado(Long usuarioId) {
        String sql = "SELECT correo_verificado FROM usuario WHERE id = ?";

        Integer verificado = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            usuarioId
        );

        return Integer.valueOf(1).equals(verificado);
    }
}