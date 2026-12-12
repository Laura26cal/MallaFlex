package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.NivelacionRequerida;

class NivelacionRequeridaRepositoryTest extends RepositorioTestBase {

    @Autowired
    NivelacionRequeridaRepository repo;

    private Long usuarioId;

    @BeforeEach
    void preparar() {
        insertarMateria("TST001");
        insertarMateria("TST002");
        usuarioId = insertarUsuario("nivelacion@test.com", "2A74");
    }

    @Test
    void saveYFindByUsuarioIdDevuelvenLasNivelaciones() {
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));
        repo.save(new NivelacionRequerida(usuarioId, "TST002", "CUMPLIDA"));

        assertThat(repo.findByUsuarioId(usuarioId))
                .containsExactlyInAnyOrder(
                        new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"),
                        new NivelacionRequerida(usuarioId, "TST002", "CUMPLIDA"));
        assertThat(repo.findMateriasByUsuarioId(usuarioId)).containsExactlyInAnyOrder("TST001", "TST002");
    }

    @Test
    void findPorEstadoSeparaPendientesDeCumplidas() {
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));
        repo.save(new NivelacionRequerida(usuarioId, "TST002", "CUMPLIDA"));

        assertThat(repo.findMateriasByUsuarioIdAndEstado(usuarioId, "PENDIENTE")).containsExactly("TST001");
        assertThat(repo.findMateriasByUsuarioIdAndEstado(usuarioId, "CUMPLIDA")).containsExactly("TST002");
    }

    @Test
    void lasNivelacionesDeUnUsuarioNoSeMezclanConLasDeOtro() {
        Long otro = insertarUsuario("otro-niv@test.com", "2A74");
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));

        assertThat(repo.findByUsuarioId(otro)).isEmpty();
        assertThat(repo.findMateriasByUsuarioId(otro)).isEmpty();
    }

    @Test
    void updateEstadoMarcaLaNivelacionComoCumplida() {
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));

        assertThat(repo.updateEstado(usuarioId, "TST001", "CUMPLIDA")).isTrue();

        assertThat(repo.findMateriasByUsuarioIdAndEstado(usuarioId, "CUMPLIDA")).containsExactly("TST001");
        assertThat(repo.findMateriasByUsuarioIdAndEstado(usuarioId, "PENDIENTE")).isEmpty();
    }

    @Test
    void updateEstadoDevuelveFalseSiNoExiste() {
        assertThat(repo.updateEstado(usuarioId, "TST001", "CUMPLIDA")).isFalse();
    }

    @Test
    void deleteBorraLaNivelacion() {
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));

        assertThat(repo.delete(usuarioId, "TST001")).isTrue();
        assertThat(repo.delete(usuarioId, "TST001")).isFalse();
        assertThat(repo.findByUsuarioId(usuarioId)).isEmpty();
    }

    @Test
    void unEstadoInvalidoSeRechaza() {
        assertThatThrownBy(() -> repo.save(new NivelacionRequerida(usuarioId, "TST001", "A_MEDIAS")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void laMismaNivelacionNoSePuedeRegistrarDosVeces() {
        repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE"));

        assertThatThrownBy(() -> repo.save(new NivelacionRequerida(usuarioId, "TST001", "PENDIENTE")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaMateriaInexistenteSeRechaza() {
        assertThatThrownBy(() -> repo.save(new NivelacionRequerida(usuarioId, "NOEXISTE", "PENDIENTE")))
                .isInstanceOf(DataAccessException.class);
    }
}
