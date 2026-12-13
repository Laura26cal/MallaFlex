package com.mallaflex.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.NivelacionRequerida;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.NivelacionRequeridaRepository;

@Service
@Transactional
public class NivelacionService {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String CUMPLIDA = "CUMPLIDA";

    private final NivelacionRequeridaRepository repo;
    private final CatalogoConsultaService catalogo;

    public NivelacionService(NivelacionRequeridaRepository repo, CatalogoConsultaService catalogo) {
        this.repo = repo;
        this.catalogo = catalogo;
    }

    /** Todas las nivelaciones que el estudiante debe cursar, con su estado. */
    @Transactional(readOnly = true)
    public List<NivelacionRequerida> listarRequeridas(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId);
    }

    /** Códigos de las materias de nivelación aún pendientes. */
    @Transactional(readOnly = true)
    public List<String> listarPendientes(Long usuarioId) {
        return repo.findMateriasByUsuarioIdAndEstado(usuarioId, PENDIENTE);
    }

    /** Códigos de las materias de nivelación ya cumplidas. */
    @Transactional(readOnly = true)
    public List<String> listarCumplidas(Long usuarioId) {
        return repo.findMateriasByUsuarioIdAndEstado(usuarioId, CUMPLIDA);
    }

    /** Marca una materia como nivelación requerida (queda PENDIENTE). */
    public void registrarRequerida(Long usuarioId, String materiaCodigo) {
        catalogo.obtenerMateriaBasica(materiaCodigo);   // valida que la materia exista
        boolean yaRegistrada = repo.findMateriasByUsuarioId(usuarioId).contains(materiaCodigo);
        if (yaRegistrada) {
            throw new ReglaNegocioException("La nivelación " + materiaCodigo + " ya está registrada.");
        }
        repo.save(new NivelacionRequerida(usuarioId, materiaCodigo, PENDIENTE));
    }

    /**
     * Deja las nivelaciones del estudiante iguales a la selección: agrega las nuevas (PENDIENTE) y
     * quita las pendientes que ya no están marcadas. Las CUMPLIDA no se quitan.
     */
    public void actualizarRequeridas(Long usuarioId, String carreraCodigo, List<String> seleccionadas) {
        if (carreraCodigo == null || carreraCodigo.isBlank()) {
            throw new ReglaNegocioException("El estudiante no tiene una carrera asignada.");
        }
        Set<String> permitidas = catalogo.obtenerMalla(carreraCodigo).semestres().stream()
                .flatMap(sem -> sem.materias().stream())
                .filter(m -> "P".equals(m.tipologia()))
                .map(MateriaDetalle::codigo)
                .collect(Collectors.toSet());

        Set<String> elegidas = new HashSet<>(seleccionadas == null ? List.of() : seleccionadas);
        for (String codigo : elegidas) {
            if (!permitidas.contains(codigo)) {
                throw new ReglaNegocioException("La materia " + codigo + " no es una nivelación de tu carrera.");
            }
        }

        Map<String, String> actuales = repo.findByUsuarioId(usuarioId).stream()
                .collect(Collectors.toMap(NivelacionRequerida::materiaCodigo, NivelacionRequerida::estado));

        for (String codigo : elegidas) {
            if (!actuales.containsKey(codigo)) {
                repo.save(new NivelacionRequerida(usuarioId, codigo, PENDIENTE));
            }
        }
        actuales.forEach((codigo, estado) -> {
            if (PENDIENTE.equals(estado) && !elegidas.contains(codigo)) {
                repo.delete(usuarioId, codigo);
            }
        });
    }

    /** Registra o corrige el cumplimiento: estado debe ser PENDIENTE o CUMPLIDA. */
    public void actualizarCumplimiento(Long usuarioId, String materiaCodigo, String estado) {
        if (!PENDIENTE.equals(estado) && !CUMPLIDA.equals(estado)) {
            throw new ReglaNegocioException("El estado debe ser PENDIENTE o CUMPLIDA.");
        }
        if (!repo.updateEstado(usuarioId, materiaCodigo, estado)) {
            throw new RecursoNoEncontradoException(
                    "No hay una nivelación requerida para la materia " + materiaCodigo + ".");
        }
    }

    public void marcarCumplida(Long usuarioId, String materiaCodigo) {
        actualizarCumplimiento(usuarioId, materiaCodigo, CUMPLIDA);
    }

    /** True si no tiene ninguna nivelación pendiente. */
    @Transactional(readOnly = true)
    public boolean tieneTodasCumplidas(Long usuarioId) {
        return listarPendientes(usuarioId).isEmpty();
    }
}