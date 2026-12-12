package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.Materia;

class MateriaRepositoryTest extends RepositorioTestBase {

    @Autowired
    MateriaRepository repo;

    @BeforeEach
    void preparar() {
        insertarCarrera("TC01");
        insertarCarrera("TC02");
        insertarMateria("TSTA");
        insertarMateria("TSTB");
        insertarMateria("TSTC");
    }

    // ---------------------------------------------------------------
    // CRUD de materias
    // ---------------------------------------------------------------

    @Test
    void saveYFindByIdGuardanYDevuelvenLaMateria() {
        repo.save(new Materia("TSTNEW", "Materia nueva", 4));

        Materia m = repo.findById("TSTNEW").orElseThrow();
        assertThat(m.nombre()).isEqualTo("Materia nueva");
        assertThat(m.creditos()).isEqualTo(4);
        assertThat(repo.existsByCodigo("TSTNEW")).isTrue();
    }

    @Test
    void findByIdYExistsDevuelvenVacioOFalseSiNoExiste() {
        assertThat(repo.findById("NOEXISTE")).isEmpty();
        assertThat(repo.existsByCodigo("NOEXISTE")).isFalse();
    }

    @Test
    void findAllIncluyeLasMateriasGuardadas() {
        assertThat(repo.findAll()).extracting(Materia::codigo).contains("TSTA", "TSTB", "TSTC");
    }

    @Test
    void updateCambiaNombreYCreditos() {
        assertThat(repo.update(new Materia("TSTA", "Nombre nuevo", 5))).isTrue();

        Materia m = repo.findById("TSTA").orElseThrow();
        assertThat(m.nombre()).isEqualTo("Nombre nuevo");
        assertThat(m.creditos()).isEqualTo(5);
    }

    @Test
    void updateYDeleteDevuelvenFalseSiNoExiste() {
        assertThat(repo.update(new Materia("NOEXISTE", "X", 3))).isFalse();
        assertThat(repo.delete("NOEXISTE")).isFalse();
    }

    @Test
    void deleteBorraLaMateria() {
        assertThat(repo.delete("TSTA")).isTrue();
        assertThat(repo.existsByCodigo("TSTA")).isFalse();
    }

    @Test
    void unCodigoRepetidoSeRechaza() {
        assertThatThrownBy(() -> repo.save(new Materia("TSTA", "Repetida", 3)))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaMateriaConCeroCreditosSeRechaza() {
        assertThatThrownBy(() -> repo.save(new Materia("TSTZ", "Sin creditos", 0)))
                .isInstanceOf(DataAccessException.class);
    }

    // ---------------------------------------------------------------
    // Requisitos POR CARRERA (el bug que tuvimos: se mezclaban entre carreras)
    // ---------------------------------------------------------------

    @Test
    void losPrerrequisitosSeGuardanYSeLeenPorCarrera() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB", "TSTC"));

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).containsExactlyInAnyOrder("TSTB", "TSTC");
    }

    @Test
    void losPrerrequisitosDeUnaCarreraNoAparecenEnOtra() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB"));

        assertThat(repo.findPrerrequisitosByMateria("TC02", "TSTA")).isEmpty();
    }

    @Test
    void reemplazarLosPrerrequisitosDeUnaCarreraNoTocaLosDeLaOtra() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB"));
        repo.replacePrerrequisitos("TC02", "TSTA", List.of("TSTC"));

        repo.replacePrerrequisitos("TC02", "TSTA", List.of());

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).containsExactly("TSTB");
        assertThat(repo.findPrerrequisitosByMateria("TC02", "TSTA")).isEmpty();
    }

    @Test
    void replacePrerrequisitosReemplazaLosAnterioresYIgnoraRepetidos() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB", "TSTC"));

        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTC", "TSTC"));

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).containsExactly("TSTC");
    }

    @Test
    void unPrerrequisitoNoPuedeSerLaMismaMateria() {
        assertThatThrownBy(() -> repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTA")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unPrerrequisitoInexistenteSeRechaza() {
        assertThatThrownBy(() -> repo.replacePrerrequisitos("TC01", "TSTA", List.of("NOEXISTE")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unPrerrequisitoParaUnaCarreraInexistenteSeRechaza() {
        assertThatThrownBy(() -> repo.replacePrerrequisitos("NOEXISTE", "TSTA", List.of("TSTB")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void losCorrequisitosTambienSeAislanPorCarrera() {
        repo.replaceCorrequisitos("TC01", "TSTA", List.of("TSTB", "TSTB"));
        repo.replaceCorrequisitos("TC02", "TSTA", List.of("TSTC"));

        assertThat(repo.findCorrequisitosByMateria("TC01", "TSTA")).containsExactly("TSTB");
        assertThat(repo.findCorrequisitosByMateria("TC02", "TSTA")).containsExactly("TSTC");

        repo.replaceCorrequisitos("TC01", "TSTA", List.of());

        assertThat(repo.findCorrequisitosByMateria("TC01", "TSTA")).isEmpty();
        assertThat(repo.findCorrequisitosByMateria("TC02", "TSTA")).containsExactly("TSTC");
    }

    @Test
    void elGrafoSoloTieneLosPrerrequisitosDeLaCarreraPedida() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB"));
        repo.replacePrerrequisitos("TC01", "TSTB", List.of("TSTC"));
        repo.replacePrerrequisitos("TC02", "TSTA", List.of("TSTC"));

        Map<String, List<String>> grafo = repo.findGrafoPrerrequisitos("TC01");

        assertThat(grafo).containsOnlyKeys("TSTA", "TSTB");
        assertThat(grafo.get("TSTA")).containsExactly("TSTB");
        assertThat(grafo.get("TSTB")).containsExactly("TSTC");
        assertThat(repo.findGrafoPrerrequisitos("TC02")).containsOnlyKeys("TSTA");
    }

    @Test
    void elGrafoDeUnaCarreraSinRequisitosEstaVacio() {
        assertThat(repo.findGrafoPrerrequisitos("TC01")).isEmpty();
    }

    @Test
    void findMateriasQueRequierenPorCarreraSoloMiraEsaCarrera() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTC"));
        repo.replacePrerrequisitos("TC02", "TSTB", List.of("TSTC"));

        assertThat(repo.findMateriasQueRequieren("TC01", "TSTC")).containsExactly("TSTA");
        assertThat(repo.findMateriasQueRequieren("TC02", "TSTC")).containsExactly("TSTB");
    }

    @Test
    void findMateriasQueRequierenGlobalMiraTodasLasCarrerasSinRepetir() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTC"));
        repo.replacePrerrequisitos("TC02", "TSTA", List.of("TSTC"));
        repo.replacePrerrequisitos("TC02", "TSTB", List.of("TSTC"));

        assertThat(repo.findMateriasQueRequieren("TSTC")).containsExactlyInAnyOrder("TSTA", "TSTB");
    }

    @Test
    void alBorrarUnaMateriaSeBorranLosRequisitosQueApuntabanAEsa() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB"));

        jdbc.update("DELETE FROM materia WHERE codigo = ?", "TSTB");

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).isEmpty();
    }

    @Test
    void alBorrarUnaCarreraSeBorranSusRequisitos() {
        repo.replacePrerrequisitos("TC01", "TSTA", List.of("TSTB"));

        jdbc.update("DELETE FROM carrera WHERE codigo = ?", "TC01");

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).isEmpty();
    }
}
