package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Valida que las migraciones de Flyway (V1..VN) se aplican completas sobre una BD limpia
 * y que la conexión usa las reglas de SQLite que el resto de pruebas asumen.
 */
class MigracionesTest extends RepositorioTestBase {

    @Test
    void todasLasMigracionesSeAplicaronSinErrores() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM flyway_schema_history", Integer.class);
        Integer fallidas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = 0", Integer.class);

        assertThat(total).isPositive();
        assertThat(fallidas).isZero();
    }

    @Test
    void lasClavesForaneasEstanActivasEnLaConexion() {
        Integer activas = jdbc.queryForObject("PRAGMA foreign_keys", Integer.class);

        assertThat(activas).isEqualTo(1);
    }

    @Test
    void mecanicaYMecatronicaSonCarrerasDistintas() {
        // Regresión: Mecatrónica llegó a quedar con el código de Mecánica y las dos se fundían.
        List<String> nombres = jdbc.queryForList(
                "SELECT nombre FROM carrera WHERE codigo IN ('2547', '2548')", String.class);

        assertThat(nombres).hasSize(2).doesNotHaveDuplicates();
    }

    @Test
    void todosLosPrerrequisitosPertenecenAUnaCarreraExistente() {
        Integer huerfanos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM prerrequisito p "
                + "WHERE NOT EXISTS (SELECT 1 FROM carrera c WHERE c.codigo = p.carrera_codigo)",
                Integer.class);

        assertThat(huerfanos).isZero();
    }

    @Test
    void existenLasNueveMallasCargadasPorMigracion() {
        List<String> codigos = jdbc.queryForList("SELECT codigo FROM carrera", String.class);

        assertThat(codigos).contains("2A74", "2541", "2542", "2544", "2545", "2546", "2547", "2548", "2549");
    }
}
