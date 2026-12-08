package com.mallaflex.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EstadisticasTest {

    @Autowired
    EstadisticasService service;

    @Test
    void calculaConDatosReales() {
        ResumenEstadisticas r = service.calcularResumen();
        System.out.println(r);
        assertThat(r.totalUsuarios()).isPositive();
        assertThat(r.totalCarreras()).isPositive();
    }
}
