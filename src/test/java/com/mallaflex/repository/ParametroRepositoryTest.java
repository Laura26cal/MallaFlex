package com.mallaflex.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.mallaflex.entity.Parametro;

class ParametroRepositoryTest extends RepositorioTestBase {

    @Autowired
    ParametroRepository repo;

    @Test
    void findValorByClaveDevuelveLosParametrosDeCreditos() {
        int minimo = repo.findValorByClave("creditos_minimos").orElseThrow();
        int sobrecarga = repo.findValorByClave("creditos_sobrecarga").orElseThrow();

        assertThat(minimo).isPositive();
        assertThat(sobrecarga).isGreaterThan(minimo);
    }

    @Test
    void findValorByClaveEsVacioSiLaClaveNoExiste() {
        assertThat(repo.findValorByClave("no_existe")).isEmpty();
    }

    @Test
    void findAllDevuelveTodosLosParametros() {
        assertThat(repo.findAll()).extracting(Parametro::clave)
                .contains("creditos_minimos", "creditos_sobrecarga");
    }
}
