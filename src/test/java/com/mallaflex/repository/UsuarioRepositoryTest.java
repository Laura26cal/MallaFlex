package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;

import com.mallaflex.entity.Usuario;

class UsuarioRepositoryTest extends RepositorioTestBase {

    @Autowired
    UsuarioRepository repo;

    private Usuario estudiante(String correo, String carrera) {
        return new Usuario(null, "Ana", correo, "hash", "ESTUDIANTE", carrera, false);
    }

    @Test
    void saveDevuelveElIdGeneradoYElUsuarioSePuedeLeer() {
        Long id = repo.save(estudiante("ana@test.com", "2A74"));

        assertThat(id).isPositive();
        Usuario guardado = repo.findById(id).orElseThrow();
        assertThat(guardado.nombre()).isEqualTo("Ana");
        assertThat(guardado.correo()).isEqualTo("ana@test.com");
        assertThat(guardado.rol()).isEqualTo("ESTUDIANTE");
        assertThat(guardado.carreraCodigo()).isEqualTo("2A74");
        assertThat(guardado.correoVerificado()).isFalse();
    }

    @Test
    void findByCorreoEncuentraAlUsuario() {
        Long id = repo.save(estudiante("buscar@test.com", "2A74"));

        assertThat(repo.findByCorreo("buscar@test.com")).get()
                .extracting(Usuario::id).isEqualTo(id);
    }

    @Test
    void findByCorreoYFindByIdDevuelvenVacioSiNoExiste() {
        assertThat(repo.findByCorreo("nadie@test.com")).isEmpty();
        assertThat(repo.findById(-1L)).isEmpty();
    }

    @Test
    void unCorreoRepetidoSeRechaza() {
        // admin@mallaflex.com ya existe en las migraciones
        assertThatThrownBy(() -> repo.save(estudiante("admin@mallaflex.com", null)))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unRolInvalidoSeRechaza() {
        Usuario raro = new Usuario(null, "Raro", "raro@test.com", "hash", "SUPERUSUARIO", null, false);
        assertThatThrownBy(() -> repo.save(raro)).isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaCarreraInexistenteSeRechazaAlGuardar() {
        assertThatThrownBy(() -> repo.save(estudiante("fk@test.com", "NOEXISTE")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void updateCarreraCambiaLaCarreraDelUsuario() {
        insertarCarrera("TC01");
        Long id = repo.save(estudiante("cambio@test.com", "2A74"));

        assertThat(repo.updateCarrera(id, "TC01")).isTrue();
        assertThat(repo.findById(id).orElseThrow().carreraCodigo()).isEqualTo("TC01");
    }

    @Test
    void updateCarreraAdmiteNull() {
        Long id = repo.save(estudiante("sincarrera@test.com", "2A74"));

        assertThat(repo.updateCarrera(id, null)).isTrue();
        assertThat(repo.findById(id).orElseThrow().carreraCodigo()).isNull();
    }

    @Test
    void updateCarreraDevuelveFalseSiElUsuarioNoExiste() {
        assertThat(repo.updateCarrera(-1L, "2A74")).isFalse();
    }

    @Test
    void updateCarreraConCarreraInexistenteSeRechaza() {
        Long id = repo.save(estudiante("fk2@test.com", "2A74"));

        assertThatThrownBy(() -> repo.updateCarrera(id, "NOEXISTE"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void lasCuentasSubenAlGuardarUsuarios() {
        insertarCarrera("TC01");
        long total = repo.count();
        long estudiantes = repo.countByRol("ESTUDIANTE");
        long admins = repo.countByRol("ADMIN");

        repo.save(estudiante("c1@test.com", "TC01"));
        repo.save(estudiante("c2@test.com", "TC01"));

        assertThat(repo.count()).isEqualTo(total + 2);
        assertThat(repo.countByRol("ESTUDIANTE")).isEqualTo(estudiantes + 2);
        assertThat(repo.countByRol("ADMIN")).isEqualTo(admins);
        assertThat(repo.countByCarrera("TC01")).isEqualTo(2);
    }

    @Test
    void countByCarreraEsCeroSiNadieLaTiene() {
        insertarCarrera("TC02");
        assertThat(repo.countByCarrera("TC02")).isZero();
    }

    @Test
    void elCorreoSeMarcaComoVerificado() {
        Long id = repo.save(estudiante("verif@test.com", "2A74"));
        assertThat(repo.estaCorreoVerificado(id)).isFalse();

        assertThat(repo.marcarCorreoVerificado(id)).isTrue();

        assertThat(repo.estaCorreoVerificado(id)).isTrue();
        assertThat(repo.findById(id).orElseThrow().correoVerificado()).isTrue();
    }

    @Test
    void marcarCorreoVerificadoDevuelveFalseSiElUsuarioNoExiste() {
        assertThat(repo.marcarCorreoVerificado(-1L)).isFalse();
    }

    @Test
    void estaCorreoVerificadoLanzaExcepcionSiElUsuarioNoExiste() {
        // Documenta el comportamiento actual: no devuelve false, lanza excepción.
        assertThatThrownBy(() -> repo.estaCorreoVerificado(-1L))
                .isInstanceOf(EmptyResultDataAccessException.class);
    }

    @Test
    void saveRespetaUnCorreoYaVerificado() {
        Long id = repo.save(new Usuario(null, "Ana", "yaverificado@test.com", "hash", "ESTUDIANTE", "2A74", true));

        assertThat(repo.estaCorreoVerificado(id)).isTrue();
    }
}
