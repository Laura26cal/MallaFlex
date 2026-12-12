package com.mallaflex.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Base de las pruebas de repositorios.
 *
 * - Usa SQLite de verdad (un archivo temporal nuevo en cada corrida), NO H2.
 * - Flyway aplica V1..VN igual que en la app, así que se prueba el esquema real.
 * - Cada prueba corre dentro de una transacción que se revierte al terminar:
 *   las pruebas no se ensucian entre sí ni tocan mallaflex.db.
 */
@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
@Import({
    CarreraRepository.class,
    CodigoVerificacionRepository.class,
    HistoriaAcademicaRepository.class,
    LibreEleccionRepository.class,
    MallaRepository.class,
    MateriaOpcionRepository.class,
    MateriaRepository.class,
    NivelacionRequeridaRepository.class,
    ParametroRepository.class,
    UsuarioRepository.class
})
abstract class RepositorioTestBase {

    private static final Path BD_TEMPORAL = crearBdTemporal();

    private static Path crearBdTemporal() {
        try {
            Path archivo = Files.createTempFile("mallaflex-test-", ".db");
            archivo.toFile().deleteOnExit();
            return archivo;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void propiedadesDeLaBd(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + BD_TEMPORAL.toAbsolutePath() + "?foreign_keys=true");
        registry.add("spring.datasource.driver-class-name", () -> "org.sqlite.JDBC");
        registry.add("spring.datasource.hikari.maximum-pool-size", () -> "1");
    }

    @Autowired
    protected JdbcTemplate jdbc;

    // ---- datos de apoyo (SQL directo, para no depender del repositorio que se está probando) ----

    protected void insertarCarrera(String codigo) {
        jdbc.update("INSERT INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, "
                + "creditos_libre_eleccion) VALUES (?, ?, ?, 160, 10, 30)",
                codigo, "Carrera de prueba " + codigo, codigo);
    }

    protected void insertarMateria(String codigo) {
        jdbc.update("INSERT INTO materia (codigo, nombre, creditos) VALUES (?, ?, 3)",
                codigo, "Materia de prueba " + codigo);
    }

    protected Long insertarUsuario(String correo, String carreraCodigo) {
        jdbc.update("INSERT INTO usuario (nombre, correo, password, rol, carrera_codigo, correo_verificado) "
                + "VALUES ('Usuario de prueba', ?, 'hash', 'ESTUDIANTE', ?, 0)", correo, carreraCodigo);
        return jdbc.queryForObject("SELECT id FROM usuario WHERE correo = ?", Long.class, correo);
    }
}
