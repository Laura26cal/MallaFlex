package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.HistoriaAcademica;

class HistoriaAcademicaRepositoryTest extends RepositorioTestBase {

    @Autowired
    HistoriaAcademicaRepository repo;

    private Long usuarioId;

    @BeforeEach
    void preparar() {
        insertarMateria("TST001");
        insertarMateria("TST002");
        insertarMateria("TST003");
        usuarioId = insertarUsuario("historia@test.com", "2A74");
    }

    private void guardar(String materia, int matricula, Double nota, String estado) {
        repo.save(new HistoriaAcademica(null, usuarioId, materia, matricula, nota, estado));
    }

    @Test
    void saveYFindByUsuarioIdGuardanYDevuelvenLosRegistros() {
        guardar("TST001", 1, 4.2, "APROBADA");
        guardar("TST002", 1, null, "EN_CURSO");

        List<HistoriaAcademica> historia = repo.findByUsuarioId(usuarioId);

        assertThat(historia).hasSize(2);
        HistoriaAcademica aprobada = historia.stream()
                .filter(h -> h.materiaCodigo().equals("TST001")).findFirst().orElseThrow();
        assertThat(aprobada.nota()).isEqualTo(4.2);
        assertThat(aprobada.estado()).isEqualTo("APROBADA");
        assertThat(aprobada.numeroMatricula()).isEqualTo(1);
        HistoriaAcademica enCurso = historia.stream()
                .filter(h -> h.materiaCodigo().equals("TST002")).findFirst().orElseThrow();
        assertThat(enCurso.nota()).isNull();
    }

    @Test
    void findByUsuarioIdSoloDevuelveLaHistoriaDeEseUsuario() {
        Long otro = insertarUsuario("otro-historia@test.com", "2A74");
        guardar("TST001", 1, 4.0, "APROBADA");

        assertThat(repo.findByUsuarioId(otro)).isEmpty();
    }

    @Test
    void existsByUsuarioMateriaMatriculaDistingueLosIntentos() {
        guardar("TST001", 1, 2.0, "PERDIDA");

        assertThat(repo.existsByUsuarioMateriaMatricula(usuarioId, "TST001", 1)).isTrue();
        assertThat(repo.existsByUsuarioMateriaMatricula(usuarioId, "TST001", 2)).isFalse();
        assertThat(repo.existsByUsuarioMateriaMatricula(usuarioId, "TST002", 1)).isFalse();
    }

    @Test
    void updateCorrigeNotaYEstadoDeUnIntento() {
        guardar("TST001", 1, null, "EN_CURSO");

        assertThat(repo.update(usuarioId, "TST001", 1, 3.5, "APROBADA")).isTrue();

        HistoriaAcademica h = repo.findByUsuarioId(usuarioId).get(0);
        assertThat(h.nota()).isEqualTo(3.5);
        assertThat(h.estado()).isEqualTo("APROBADA");
    }

    @Test
    void updateDevuelveFalseSiElIntentoNoExiste() {
        assertThat(repo.update(usuarioId, "TST001", 1, 3.5, "APROBADA")).isFalse();
    }

    @Test
    void deleteUltimoIntentoBorraSoloElDeMayorMatricula() {
        guardar("TST001", 1, 2.0, "PERDIDA");
        guardar("TST001", 2, null, "EN_CURSO");

        assertThat(repo.deleteUltimoIntento(usuarioId, "TST001")).isTrue();

        List<HistoriaAcademica> quedan = repo.findByUsuarioId(usuarioId);
        assertThat(quedan).hasSize(1);
        assertThat(quedan.get(0).numeroMatricula()).isEqualTo(1);

        assertThat(repo.deleteUltimoIntento(usuarioId, "TST001")).isTrue();
        assertThat(repo.deleteUltimoIntento(usuarioId, "TST001")).isFalse();
    }

    @Test
    void existsAprobadaSoloEsTrueSiHayUnIntentoAprobado() {
        guardar("TST001", 1, 2.0, "PERDIDA");
        guardar("TST002", 1, 4.0, "APROBADA");

        assertThat(repo.existsAprobada(usuarioId, "TST001")).isFalse();
        assertThat(repo.existsAprobada(usuarioId, "TST002")).isTrue();
        assertThat(repo.existsAprobada(usuarioId, "TST003")).isFalse();
    }

    @Test
    void existsByMateriaDetectaSiAlguienLaHaRegistrado() {
        assertThat(repo.existsByMateria("TST001")).isFalse();
        guardar("TST001", 1, 4.0, "APROBADA");
        assertThat(repo.existsByMateria("TST001")).isTrue();
    }

    @Test
    void lasEstadisticasCuentanMateriasDistintas() {
        guardar("TST001", 1, 2.0, "PERDIDA");
        guardar("TST001", 2, 3.5, "APROBADA");
        guardar("TST002", 1, 4.0, "APROBADA");
        guardar("TST003", 1, null, "EN_CURSO");

        assertThat(repo.countMateriasAprobadas(usuarioId)).isEqualTo(2);
        assertThat(repo.countMateriasPorEstado(usuarioId, "PERDIDA")).isEqualTo(1);
        assertThat(repo.countMateriasPorEstado(usuarioId, "EN_CURSO")).isEqualTo(1);
        assertThat(repo.countIntentos(usuarioId)).isEqualTo(4);
    }

    @Test
    void lasEstadisticasSonCeroSinHistoria() {
        assertThat(repo.countMateriasAprobadas(usuarioId)).isZero();
        assertThat(repo.countIntentos(usuarioId)).isZero();
    }

    @Test
    void calcularPromedioIgnoraLasNotasNulas() {
        guardar("TST001", 1, 4.0, "APROBADA");
        guardar("TST002", 1, 2.0, "PERDIDA");
        guardar("TST003", 1, null, "EN_CURSO");

        assertThat(repo.calcularPromedio(usuarioId)).isCloseTo(3.0, within(0.0001));
    }

    @Test
    void calcularPromedioEsNullSinNotas() {
        guardar("TST001", 1, null, "EN_CURSO");

        assertThat(repo.calcularPromedio(usuarioId)).isNull();
    }

    @Test
    void unIntentoRepetidoSeRechaza() {
        guardar("TST001", 1, 4.0, "APROBADA");

        assertThatThrownBy(() -> guardar("TST001", 1, 3.0, "APROBADA"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaNotaFueraDeRangoSeRechaza() {
        assertThatThrownBy(() -> guardar("TST001", 1, 5.5, "APROBADA"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaMateriaInexistenteSeRechaza() {
        assertThatThrownBy(() -> guardar("NOEXISTE", 1, 4.0, "APROBADA"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void alBorrarElUsuarioSeBorraSuHistoria() {
        guardar("TST001", 1, 4.0, "APROBADA");

        jdbc.update("DELETE FROM usuario WHERE id = ?", usuarioId);

        assertThat(repo.findByUsuarioId(usuarioId)).isEmpty();
    }
}
