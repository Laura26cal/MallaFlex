package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.MateriaMalla;

class MallaRepositoryTest extends RepositorioTestBase {

    @Autowired
    MallaRepository repo;

    @BeforeEach
    void preparar() {
        insertarCarrera("TC01");
        insertarCarrera("TC02");
        insertarMateria("TSTA");
        insertarMateria("TSTB");
    }

    private void prerrequisito(String carrera, String materia, String requisito) {
        jdbc.update("INSERT INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES (?, ?, ?)",
                carrera, materia, requisito);
    }

    private void correquisito(String carrera, String materia, String correquisito) {
        jdbc.update("INSERT INTO correquisito (carrera_codigo, materia_codigo, correquisito_codigo) VALUES (?, ?, ?)",
                carrera, materia, correquisito);
    }

    // ---------------------------------------------------------------
    // carrera_materia
    // ---------------------------------------------------------------

    @Test
    void addMateriaYFindMateriasByCarreraDevuelvenLosDatosDeLaMalla() {
        repo.addMateria("TC01", "TSTA", "Disciplinar obligatoria", 3, true);

        MateriaMalla m = repo.findMateriasByCarrera("TC01").get(0);

        assertThat(m.codigo()).isEqualTo("TSTA");
        assertThat(m.nombre()).isEqualTo("Materia de prueba TSTA");
        assertThat(m.creditos()).isEqualTo(3);
        assertThat(m.tipologia()).isEqualTo("Disciplinar obligatoria");
        assertThat(m.semestreSugerido()).isEqualTo(3);
        assertThat(m.requiereMallaCompleta()).isTrue();
    }

    @Test
    void elSemestreSugeridoPuedeSerNulo() {
        repo.addMateria("TC01", "TSTA", "Libre", null, false);

        MateriaMalla m = repo.findMateriasByCarrera("TC01").get(0);

        assertThat(m.semestreSugerido()).isNull();
        assertThat(m.requiereMallaCompleta()).isFalse();
    }

    @Test
    void findMateriasByCarreraSoloDevuelveLasDeEsaCarrera() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);
        repo.addMateria("TC02", "TSTB", "Obligatoria", 1, false);

        assertThat(repo.findMateriasByCarrera("TC01")).extracting(MateriaMalla::codigo).containsExactly("TSTA");
        assertThat(repo.findMateriasByCarrera("TC02")).extracting(MateriaMalla::codigo).containsExactly("TSTB");
    }

    @Test
    void existsMateriaEnCarreraDistingueCarreras() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);

        assertThat(repo.existsMateriaEnCarrera("TC01", "TSTA")).isTrue();
        assertThat(repo.existsMateriaEnCarrera("TC02", "TSTA")).isFalse();
        assertThat(repo.existsMateriaEnCarrera("TC01", "TSTB")).isFalse();
    }

    @Test
    void unaMateriaCompartidaApareceEnTodasSusCarreras() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);
        repo.addMateria("TC02", "TSTA", "Electiva", 5, false);

        assertThat(repo.findCarrerasByMateria("TSTA")).extracting(Carrera::codigo)
                .containsExactlyInAnyOrder("TC01", "TC02");
        assertThat(repo.findCarrerasByMateria("TSTB")).isEmpty();
    }

    @Test
    void updateMateriaCambiaLosDatosSoloEnEsaCarrera() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);
        repo.addMateria("TC02", "TSTA", "Obligatoria", 1, false);

        assertThat(repo.updateMateria("TC01", "TSTA", "Electiva", 6, true)).isTrue();

        MateriaMalla enTc01 = repo.findMateriasByCarrera("TC01").get(0);
        assertThat(enTc01.tipologia()).isEqualTo("Electiva");
        assertThat(enTc01.semestreSugerido()).isEqualTo(6);
        assertThat(enTc01.requiereMallaCompleta()).isTrue();
        MateriaMalla enTc02 = repo.findMateriasByCarrera("TC02").get(0);
        assertThat(enTc02.tipologia()).isEqualTo("Obligatoria");
        assertThat(enTc02.semestreSugerido()).isEqualTo(1);
    }

    @Test
    void updateMateriaDevuelveFalseSiLaMateriaNoEstaEnLaCarrera() {
        assertThat(repo.updateMateria("TC01", "TSTA", "Electiva", 6, false)).isFalse();
    }

    @Test
    void removeMateriaLaSacaDeLaMallaPeroNoDelCatalogo() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);

        assertThat(repo.removeMateria("TC01", "TSTA")).isTrue();
        assertThat(repo.removeMateria("TC01", "TSTA")).isFalse();

        assertThat(repo.findMateriasByCarrera("TC01")).isEmpty();
        Integer enCatalogo = jdbc.queryForObject("SELECT COUNT(*) FROM materia WHERE codigo = 'TSTA'", Integer.class);
        assertThat(enCatalogo).isEqualTo(1);
    }

    @Test
    void laMismaMateriaNoSePuedeAgregarDosVecesALaMismaCarrera() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);

        assertThatThrownBy(() -> repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaMateriaInexistenteSeRechazaAlAgregarla() {
        assertThatThrownBy(() -> repo.addMateria("TC01", "NOEXISTE", "Obligatoria", 1, false))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unSemestreSugeridoCeroSeRechaza() {
        assertThatThrownBy(() -> repo.addMateria("TC01", "TSTA", "Obligatoria", 0, false))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void alBorrarLaCarreraSeBorraSuMalla() {
        repo.addMateria("TC01", "TSTA", "Obligatoria", 1, false);

        jdbc.update("DELETE FROM carrera WHERE codigo = 'TC01'");

        assertThat(repo.findMateriasByCarrera("TC01")).isEmpty();
    }

    // ---------------------------------------------------------------
    // Requisitos dentro de una carrera (los usa HistoriaService)
    // ---------------------------------------------------------------

    @Test
    void cadaCarreraVeSusPropiosPrerrequisitos() {
        prerrequisito("TC01", "TSTA", "TSTB");   // en TC01, A exige B
        // en TC02, A no exige nada

        assertThat(repo.findPrerrequisitosByMateria("TC01", "TSTA")).containsExactly("TSTB");
        assertThat(repo.findPrerrequisitosByMateria("TC02", "TSTA")).isEmpty();
    }

    @Test
    void cadaCarreraVeSusPropiosCorrequisitos() {
        correquisito("TC01", "TSTA", "TSTB");

        assertThat(repo.findCorrequisitosByMateria("TC01", "TSTA")).containsExactly("TSTB");
        assertThat(repo.findCorrequisitosByMateria("TC02", "TSTA")).isEmpty();
    }
}
