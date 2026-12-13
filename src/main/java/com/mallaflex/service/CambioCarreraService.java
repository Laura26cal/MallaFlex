package com.mallaflex.service;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.repository.MateriaRepository;

@Service
@Transactional
public class CambioCarreraService {

    private static final String PREFIJO_LIBRE = "LE-";

    private final HistoriaAcademicaRepository historiaRepo;
    private final MateriaRepository materiaRepo;
    private final MallaRepository mallaRepo;
    private final MateriaOpcionRepository opcionRepo;

    public CambioCarreraService(HistoriaAcademicaRepository historiaRepo,
                                MateriaRepository materiaRepo,
                                MallaRepository mallaRepo,
                                MateriaOpcionRepository opcionRepo) {
        this.historiaRepo = historiaRepo;
        this.materiaRepo = materiaRepo;
        this.mallaRepo = mallaRepo;
        this.opcionRepo = opcionRepo;
    }

    /**
     * Las materias de la historia que no están en la malla de la nueva carrera pasan a libre elección:
     * se crea la materia LE-<codigo> (mismo nombre y créditos) y todos sus intentos se mueven a ella,
     * así conservan el semestre, la nota y el estado. Devuelve cuántas materias se convirtieron.
     */
    public int convertirALibreEleccion(Long usuarioId, String nuevaCarreraCodigo) {
        Set<String> codigos = historiaRepo.findByUsuarioId(usuarioId).stream()
                .map(HistoriaAcademica::materiaCodigo)
                .filter(c -> c != null && !c.startsWith(PREFIJO_LIBRE))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        int convertidas = 0;
        for (String codigo : codigos) {
            if (mallaRepo.existsMateriaEnCarrera(nuevaCarreraCodigo, codigo)
                    || esOpcionDeMateriaDeLaMalla(codigo, nuevaCarreraCodigo)) {
                continue;
            }
            Materia original = materiaRepo.findById(codigo).orElse(null);
            if (original == null) {
                continue;
            }
            String codigoLibre = PREFIJO_LIBRE + codigo;
            if (!materiaRepo.existsByCodigo(codigoLibre)) {
                materiaRepo.save(new Materia(codigoLibre, original.nombre(), original.creditos()));
            }
            historiaRepo.cambiarMateria(usuarioId, codigo, codigoLibre);
            convertidas++;
        }
        return convertidas;
    }

    // una materia que se aprueba como opción de una materia de la nueva malla sigue sirviendo, no es libre
    private boolean esOpcionDeMateriaDeLaMalla(String codigo, String carreraCodigo) {
        return opcionRepo.findMateriasByOpcion(codigo).stream()
                .anyMatch(m -> mallaRepo.existsMateriaEnCarrera(carreraCodigo, m.codigo()));
    }
}