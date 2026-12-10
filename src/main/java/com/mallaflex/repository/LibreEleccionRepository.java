package com.mallaflex.repository;

import com.mallaflex.entity.LibreEleccion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
public class LibreEleccionRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<LibreEleccion> MAPPER = (rs, rowNum) -> {
        double notaVal = rs.getDouble("nota");
        Double nota = rs.wasNull() ? null : notaVal;
        return new LibreEleccion(
            rs.getLong("id"),
            rs.getLong("usuario_id"),
            rs.getString("nombre"),
            rs.getInt("creditos"),
            rs.getInt("numero_matricula"),
            nota,
            rs.getString("estado")
        );
    };

    public LibreEleccionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LibreEleccion> findByUsuarioId(Long usuarioId) {
        return jdbc.query(
            "SELECT id, usuario_id, nombre, creditos, numero_matricula, nota, estado " +
            "FROM libre_eleccion WHERE usuario_id = ? ORDER BY numero_matricula, id",
            MAPPER, usuarioId
        );
    }

    public void save(LibreEleccion le) {
        jdbc.update(
            "INSERT INTO libre_eleccion (usuario_id, nombre, creditos, numero_matricula, nota, estado) " +
            "VALUES (?, ?, ?, ?, ?, ?)",
            new Object[]{le.usuarioId(), le.nombre(), le.creditos(), le.numeroMatricula(), le.nota(), le.estado()},
            new int[]{Types.INTEGER, Types.VARCHAR, Types.INTEGER, Types.INTEGER, Types.REAL, Types.VARCHAR}
        );
    }

    public boolean update(LibreEleccion le) {
        int filas = jdbc.update(
            "UPDATE libre_eleccion SET nombre = ?, creditos = ?, numero_matricula = ?, nota = ?, estado = ? " +
            "WHERE id = ? AND usuario_id = ?",
            new Object[]{le.nombre(), le.creditos(), le.numeroMatricula(), le.nota(), le.estado(), le.id(), le.usuarioId()},
            new int[]{Types.VARCHAR, Types.INTEGER, Types.INTEGER, Types.REAL, Types.VARCHAR, Types.INTEGER, Types.INTEGER}
        );
        return filas > 0;
    }

    public boolean delete(Long id, Long usuarioId) {
        return jdbc.update(
            "DELETE FROM libre_eleccion WHERE id = ? AND usuario_id = ?",
            id, usuarioId
        ) > 0;
    }
}