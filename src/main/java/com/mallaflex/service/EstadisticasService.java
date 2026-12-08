package com.mallaflex.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.repository.UsuarioRepository;

@Service
public class EstadisticasService {

    private static final String ROL_ESTUDIANTE = "ESTUDIANTE";
    private static final String ROL_ADMIN = "ADMIN";

    private final UsuarioRepository usuarioRepo;
    private final CatalogoConsultaService catalogo;

    public EstadisticasService(UsuarioRepository usuarioRepo, CatalogoConsultaService catalogo) {
        this.usuarioRepo = usuarioRepo;
        this.catalogo = catalogo;
    }

    public ResumenEstadisticas calcularResumen() {
        List<Carrera> carreras = catalogo.listarCarreras();
        Map<String, Integer> materiasPorCodigo = catalogo.contarMateriasPorCarrera();

        Map<String, Long> estudiantesPorCarrera = new LinkedHashMap<>();
        Map<String, Integer> materiasPorCarrera = new LinkedHashMap<>();
        for (Carrera c : carreras) {
            estudiantesPorCarrera.put(c.nombre(), usuarioRepo.countByCarrera(c.codigo()));
            materiasPorCarrera.put(c.nombre(), materiasPorCodigo.getOrDefault(c.codigo(), 0));
        }

        return new ResumenEstadisticas(
                usuarioRepo.count(),
                usuarioRepo.countByRol(ROL_ESTUDIANTE),
                usuarioRepo.countByRol(ROL_ADMIN),
                carreras.size(),
                catalogo.listarMaterias().size(),
                estudiantesPorCarrera,
                materiasPorCarrera);
    }
}