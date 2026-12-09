package com.mallaflex.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.Materia;


@Repository
public class MateriaRepository {

    private final JdbcTemplate jdbcTemplate;

    public MateriaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Materia> rowMapper = (rs, rowNum) -> new Materia(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getInt("creditos")
    );


    public List<Materia> findAll() {
        String sql = "SELECT codigo, nombre, creditos FROM materia";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Materia> findById(String codigo) {
        String sql = "SELECT codigo, nombre, creditos FROM materia WHERE codigo = ?";
        List<Materia> resultados = jdbcTemplate.query(sql, rowMapper, codigo);
        return resultados.stream().findFirst();
    }

    public boolean existsByCodigo(String codigo) {
        String sql = "SELECT 1 FROM materia WHERE codigo = ?";
        return !jdbcTemplate.query(sql, (rs, rowNum) -> 1, codigo).isEmpty();
    }

    public void save(Materia materia) {
        String sql = "INSERT INTO materia (codigo, nombre, creditos) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, materia.codigo(), materia.nombre(), materia.creditos());
    }

    public boolean update(Materia materia) {
        String sql = "UPDATE materia SET nombre = ?, creditos = ? WHERE codigo = ?";
        return jdbcTemplate.update(sql, materia.nombre(), materia.creditos(), materia.codigo()) > 0;
    }

    public boolean delete(String codigo) {
        String sql = "DELETE FROM materia WHERE codigo = ?";
        return jdbcTemplate.update(sql, codigo) > 0;
    }


    public List<String> findPrerrequisitosByMateria(String carreraCodigo, String materiaCodigo) {
        String sql = "SELECT requisito_codigo FROM prerrequisito WHERE carrera_codigo = ? AND materia_codigo = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("requisito_codigo"),
                carreraCodigo, materiaCodigo);
    }

    public List<String> findCorrequisitosByMateria(String carreraCodigo, String materiaCodigo) {
        String sql = "SELECT correquisito_codigo FROM correquisito WHERE carrera_codigo = ? AND materia_codigo = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("correquisito_codigo"),
                carreraCodigo, materiaCodigo);
    }

    @Transactional
    public void replacePrerrequisitos(String carreraCodigo, String materiaCodigo, List<String> requisitos) {
        jdbcTemplate.update("DELETE FROM prerrequisito WHERE carrera_codigo = ? AND materia_codigo = ?",
                carreraCodigo, materiaCodigo);
        List<Object[]> filas = requisitos.stream()
                .distinct()
                .map(r -> new Object[]{carreraCodigo, materiaCodigo, r})
                .toList();
        if (!filas.isEmpty()) {
            jdbcTemplate.batchUpdate(
                    "INSERT INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES (?, ?, ?)",
                    filas);
        }
    }

    @Transactional
    public void replaceCorrequisitos(String carreraCodigo, String materiaCodigo, List<String> correquisitos) {
        jdbcTemplate.update("DELETE FROM correquisito WHERE carrera_codigo = ? AND materia_codigo = ?",
                carreraCodigo, materiaCodigo);
        List<Object[]> filas = correquisitos.stream()
                .distinct()
                .map(r -> new Object[]{carreraCodigo, materiaCodigo, r})
                .toList();
        if (!filas.isEmpty()) {
            jdbcTemplate.batchUpdate(
                    "INSERT INTO correquisito (carrera_codigo, materia_codigo, correquisito_codigo) VALUES (?, ?, ?)",
                    filas);
        }
    }

    public Map<String, List<String>> findGrafoPrerrequisitos(String carreraCodigo) {
        Map<String, List<String>> grafo = new HashMap<>();
        jdbcTemplate.query("SELECT materia_codigo, requisito_codigo FROM prerrequisito WHERE carrera_codigo = ?",
                (RowCallbackHandler) rs -> grafo
                        .computeIfAbsent(rs.getString("materia_codigo"), k -> new ArrayList<>())
                        .add(rs.getString("requisito_codigo")),
                carreraCodigo);
        return grafo;
    }

    public List<String> findMateriasQueRequieren(String carreraCodigo, String requisitoCodigo) {
        String sql = "SELECT materia_codigo FROM prerrequisito WHERE carrera_codigo = ? AND requisito_codigo = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("materia_codigo"),
                carreraCodigo, requisitoCodigo);
    }

    public List<String> findMateriasQueRequieren(String requisitoCodigo) {
        String sql = "SELECT DISTINCT materia_codigo FROM prerrequisito WHERE requisito_codigo = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("materia_codigo"), requisitoCodigo);
    }
}