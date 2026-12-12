package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.Carrera;

class CarreraRepositoryTest extends RepositorioTestBase {

    @Autowired
    CarreraRepository repo;

    private Carrera carrera(String codigo, String nombre) {
        return new Carrera(codigo, nombre, codigo, 160, 10, 30);
    }

    @Test
    void saveYFindByIdGuardanYDevuelvenLaCarrera() {
        repo.save(carrera("TC09", "Carrera Nueva"));

        Carrera c = repo.findById("TC09").orElseThrow();

        assertThat(c.nombre()).isEqualTo("Carrera Nueva");
        assertThat(c.plan()).isEqualTo("TC09");
        assertThat(c.creditosTotales()).isEqualTo(160);
        assertThat(c.numSemestres()).isEqualTo(10);
        assertThat(c.creditosLibreEleccion()).isEqualTo(30);
        assertThat(repo.existsByCodigo("TC09")).isTrue();
    }

    @Test
    void findByIdYExistsDevuelvenVacioOFalseSiNoExiste() {
        assertThat(repo.findById("NOEXISTE")).isEmpty();
        assertThat(repo.existsByCodigo("NOEXISTE")).isFalse();
    }

    @Test
    void findAllIncluyeLasCarrerasDeLasMigraciones() {
        assertThat(repo.findAll()).extracting(Carrera::codigo).contains("2A74", "2547", "2548");
    }

    @Test
    void updateCambiaLosDatosDeLaCarrera() {
        repo.save(carrera("TC09", "Carrera Nueva"));

        boolean actualizada = repo.update(new Carrera("TC09", "Carrera Renombrada", "PLAN2", 170, 11, 20));

        assertThat(actualizada).isTrue();
        Carrera c = repo.findById("TC09").orElseThrow();
        assertThat(c.nombre()).isEqualTo("Carrera Renombrada");
        assertThat(c.plan()).isEqualTo("PLAN2");
        assertThat(c.creditosTotales()).isEqualTo(170);
        assertThat(c.numSemestres()).isEqualTo(11);
        assertThat(c.creditosLibreEleccion()).isEqualTo(20);
    }

    @Test
    void updateYDeleteDevuelvenFalseSiNoExiste() {
        assertThat(repo.update(carrera("NOEXISTE", "X"))).isFalse();
        assertThat(repo.delete("NOEXISTE")).isFalse();
    }

    @Test
    void deleteBorraLaCarrera() {
        repo.save(carrera("TC09", "Carrera Nueva"));

        assertThat(repo.delete("TC09")).isTrue();
        assertThat(repo.existsByCodigo("TC09")).isFalse();
    }

    @Test
    void unCodigoRepetidoSeRechaza() {
        assertThatThrownBy(() -> repo.save(carrera("2A74", "Otro nombre")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unNombreRepetidoSeRechaza() {
        repo.save(carrera("TC09", "Carrera Nueva"));

        assertThatThrownBy(() -> repo.save(carrera("TC10", "Carrera Nueva")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaCarreraSinCreditosSeRechaza() {
        assertThatThrownBy(() -> repo.save(new Carrera("TC09", "Carrera Nueva", "TC09", 0, 10, 30)))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void noSePuedeBorrarUnaCarreraQueTieneUsuarios() {
        insertarCarrera("TC01");
        insertarUsuario("estudiante-tc01@test.com", "TC01");

        assertThatThrownBy(() -> repo.delete("TC01")).isInstanceOf(DataAccessException.class);
    }
}
