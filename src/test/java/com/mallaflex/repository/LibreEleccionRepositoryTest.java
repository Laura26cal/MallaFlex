package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.LibreEleccion;

class LibreEleccionRepositoryTest extends RepositorioTestBase {

    @Autowired
    LibreEleccionRepository repo;

    private Long usuarioId;

    @BeforeEach
    void preparar() {
        usuarioId = insertarUsuario("libre@test.com", "2A74");
    }

    private LibreEleccion nueva(String nombre, int matricula, Double nota, String estado) {
        return new LibreEleccion(null, usuarioId, nombre, 3, matricula, nota, estado);
    }

    @Test
    void saveYFindByUsuarioIdDevuelvenLasMateriasOrdenadasPorMatricula() {
        repo.save(nueva("Yoga", 2, null, "EN_CURSO"));
        repo.save(nueva("Cine", 1, 4.0, "APROBADA"));

        List<LibreEleccion> lista = repo.findByUsuarioId(usuarioId);

        assertThat(lista).extracting(LibreEleccion::nombre).containsExactly("Cine", "Yoga");
        assertThat(lista.get(0).id()).isNotNull();
        assertThat(lista.get(0).nota()).isEqualTo(4.0);
        assertThat(lista.get(0).creditos()).isEqualTo(3);
    }

    @Test
    void laNotaNulaSeConservaComoNula() {
        repo.save(nueva("Yoga", 1, null, "EN_CURSO"));

        assertThat(repo.findByUsuarioId(usuarioId).get(0).nota()).isNull();
    }

    @Test
    void updateCambiaTodosLosCampos() {
        repo.save(nueva("Yoga", 1, null, "EN_CURSO"));
        Long id = repo.findByUsuarioId(usuarioId).get(0).id();

        boolean actualizada = repo.update(new LibreEleccion(id, usuarioId, "Yoga avanzado", 4, 1, 4.5, "APROBADA"));

        assertThat(actualizada).isTrue();
        LibreEleccion le = repo.findByUsuarioId(usuarioId).get(0);
        assertThat(le.nombre()).isEqualTo("Yoga avanzado");
        assertThat(le.creditos()).isEqualTo(4);
        assertThat(le.nota()).isEqualTo(4.5);
        assertThat(le.estado()).isEqualTo("APROBADA");
    }

    @Test
    void updateNoTocaLasMateriasDeOtroUsuario() {
        repo.save(nueva("Yoga", 1, null, "EN_CURSO"));
        Long id = repo.findByUsuarioId(usuarioId).get(0).id();
        Long intruso = insertarUsuario("intruso@test.com", "2A74");

        boolean actualizada = repo.update(new LibreEleccion(id, intruso, "Hackeada", 3, 1, 5.0, "APROBADA"));

        assertThat(actualizada).isFalse();
        assertThat(repo.findByUsuarioId(usuarioId).get(0).nombre()).isEqualTo("Yoga");
    }

    @Test
    void deleteBorraLaMateriaDelUsuario() {
        repo.save(nueva("Yoga", 1, null, "EN_CURSO"));
        Long id = repo.findByUsuarioId(usuarioId).get(0).id();

        assertThat(repo.delete(id, usuarioId)).isTrue();
        assertThat(repo.findByUsuarioId(usuarioId)).isEmpty();
    }

    @Test
    void deleteNoBorraLaMateriaDeOtroUsuario() {
        repo.save(nueva("Yoga", 1, null, "EN_CURSO"));
        Long id = repo.findByUsuarioId(usuarioId).get(0).id();
        Long intruso = insertarUsuario("intruso2@test.com", "2A74");

        assertThat(repo.delete(id, intruso)).isFalse();
        assertThat(repo.findByUsuarioId(usuarioId)).hasSize(1);
    }

    @Test
    void deleteDevuelveFalseSiNoExiste() {
        assertThat(repo.delete(-1L, usuarioId)).isFalse();
    }

    @Test
    void unaMateriaConCeroCreditosSeRechaza() {
        assertThatThrownBy(() -> repo.save(new LibreEleccion(null, usuarioId, "Rara", 0, 1, null, "EN_CURSO")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unEstadoInvalidoSeRechaza() {
        assertThatThrownBy(() -> repo.save(nueva("Rara", 1, null, "QUIEN_SABE")))
                .isInstanceOf(DataAccessException.class);
    }
}
