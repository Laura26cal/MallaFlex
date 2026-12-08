package com.mallaflex.service;

import java.util.Map;


public record ResumenEstadisticas(
        long totalUsuarios,
        long totalEstudiantes,
        long totalAdministradores,
        int totalCarreras,
        int totalMaterias,
        Map<String, Long> estudiantesPorCarrera,
        Map<String, Integer> materiasPorCarrera
) {}
