package com.mallaflex.web;

import com.mallaflex.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ManejadorErroresTest {

    @Test
    @DisplayName("Un recurso inexistente muestra la vista de error con su mensaje")
    void muestraVistaDeError() {
        Model model = new ConcurrentModel();

        String vista = new ManejadorErrores()
                .noEncontrado(new RecursoNoEncontradoException("No existe"), model);

        assertEquals("error-recurso", vista);
        assertEquals("No existe", model.getAttribute("mensaje"));
    }
}
