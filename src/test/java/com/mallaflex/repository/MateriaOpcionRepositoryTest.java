package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import com.mallaflex.entity.Materia;

class MateriaOpcionRepositoryTest extends RepositorioTestBase {

    @Autowired
    MateriaOpcionRepository repo;

    @BeforeEach
    void preparar() {
        insertarMateria("TSTTG");   // la materia "padre" (ej. Trabajo de grado)
        insertarMateria("TSTP1");   // opción 1
        insertarMateria("TSTP2");   // opción 2
    }

    private List<String> opcionesDe(String materia) {
        return repo.findOpcionesByMateria(materia).stream().map(Materia::codigo).toList();
    }

    @Test
    void replaceOpcionesGuardaLasOpcionesYFindOpcionesLasDevuelve() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1", "TSTP2"));

        assertThat(opcionesDe("TSTTG")).containsExactlyInAnyOrder("TSTP1", "TSTP2");
    }

    @Test
    void findOpcionesDevuelveLosDatosDeLaMateria() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1"));

        Materia opcion = repo.findOpcionesByMateria("TSTTG").get(0);
        assertThat(opcion.codigo()).isEqualTo("TSTP1");
        assertThat(opcion.nombre()).isEqualTo("Materia de prueba TSTP1");
        assertThat(opcion.creditos()).isEqualTo(3);
    }

    @Test
    void findMateriasByOpcionHaceLaConsultaInversa() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1", "TSTP2"));

        assertThat(repo.findMateriasByOpcion("TSTP1")).extracting(Materia::codigo).containsExactly("TSTTG");
        assertThat(repo.findMateriasByOpcion("TSTP2")).extracting(Materia::codigo).containsExactly("TSTTG");
        assertThat(repo.findMateriasByOpcion("TSTTG")).isEmpty();
    }

    @Test
    void replaceOpcionesReemplazaLasAnteriores() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1", "TSTP2"));

        repo.replaceOpciones("TSTTG", List.of("TSTP2"));

        assertThat(opcionesDe("TSTTG")).containsExactly("TSTP2");
        assertThat(repo.findMateriasByOpcion("TSTP1")).isEmpty();
    }

    @Test
    void replaceOpcionesConListaVaciaBorraTodas() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1", "TSTP2"));

        repo.replaceOpciones("TSTTG", List.of());

        assertThat(opcionesDe("TSTTG")).isEmpty();
    }

    @Test
    void replaceOpcionesIgnoraLosRepetidos() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1", "TSTP1"));

        assertThat(opcionesDe("TSTTG")).containsExactly("TSTP1");
    }

    @Test
    void unaOpcionInexistenteSeRechaza() {
        assertThatThrownBy(() -> repo.replaceOpciones("TSTTG", List.of("NOEXISTE")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void unaMateriaNoPuedeSerOpcionDeSiMisma() {
        assertThatThrownBy(() -> repo.replaceOpciones("TSTTG", List.of("TSTTG")))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void alBorrarLaMateriaSeBorranSusOpciones() {
        repo.replaceOpciones("TSTTG", List.of("TSTP1"));

        jdbc.update("DELETE FROM materia WHERE codigo = ?", "TSTP1");

        assertThat(opcionesDe("TSTTG")).isEmpty();
    }
}
