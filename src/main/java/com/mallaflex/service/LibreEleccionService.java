package com.mallaflex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.LibreEleccion;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.LibreEleccionRepository;
import com.mallaflex.repository.UsuarioRepository;

@Service
@Transactional
public class LibreEleccionService {

    public record CumplimientoLibreEleccion(
            int creditosRequeridos,
            int creditosAprobados,
            int creditosFaltantes,
            boolean cumple
    ) {}

    private final LibreEleccionRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final CatalogoConsultaService catalogo;

    public LibreEleccionService(LibreEleccionRepository repo,
                                UsuarioRepository usuarioRepo,
                                CatalogoConsultaService catalogo) {
        this.repo = repo;
        this.usuarioRepo = usuarioRepo;
        this.catalogo = catalogo;
    }

    @Transactional(readOnly = true)
    public List<LibreEleccion> listar(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId);
    }

    public void registrar(Long usuarioId, String nombre, Integer creditos,
                          Integer matricula, Double nota) {
        validar(nombre, creditos, matricula, nota);
        repo.save(new LibreEleccion(null, usuarioId, nombre.trim(), creditos, matricula,
                nota, calcularEstado(nota)));
    }

    public void actualizar(Long usuarioId, Long id, String nombre, Integer creditos,
                           Integer matricula, Double nota) {
        validar(nombre, creditos, matricula, nota);
        boolean ok = repo.update(new LibreEleccion(id, usuarioId, nombre.trim(), creditos,
                matricula, nota, calcularEstado(nota)));
        if (!ok) {
            throw new RecursoNoEncontradoException("No existe la materia de libre elección " + id + ".");
        }
    }

    public void eliminar(Long usuarioId, Long id) {
        if (!repo.delete(id, usuarioId)) {
            throw new RecursoNoEncontradoException("No existe la materia de libre elección " + id + ".");
        }
    }


    @Transactional(readOnly = true)
    public int creditosAprobados(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId).stream()
                .filter(le -> "APROBADA".equals(le.estado()))
                .mapToInt(LibreEleccion::creditos)
                .sum();
    }

    @Transactional(readOnly = true)
    public CumplimientoLibreEleccion validarCumplimiento(Long usuarioId) {
        Usuario usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        if (usuario.carreraCodigo() == null) {
            throw new ReglaNegocioException("El usuario no tiene una carrera asignada.");
        }
        Carrera carrera = catalogo.obtenerCarrera(usuario.carreraCodigo());

        int requeridos = carrera.creditosLibreEleccion() == null ? 0 : carrera.creditosLibreEleccion();
        int aprobados = creditosAprobados(usuarioId);
        int faltantes = Math.max(0, requeridos - aprobados);
        return new CumplimientoLibreEleccion(requeridos, aprobados, faltantes, faltantes == 0);
    }

    private String calcularEstado(Double nota) {
        return nota == null ? "EN_CURSO" : (nota >= 3.0 ? "APROBADA" : "PERDIDA");
    }

    private void validar(String nombre, Integer creditos, Integer matricula, Double nota) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre de la materia es obligatorio.");
        }
        if (creditos == null || creditos <= 0) {
            throw new ReglaNegocioException("Los créditos deben ser mayores a 0.");
        }
        if (matricula == null || matricula < 1) {
            throw new ReglaNegocioException("La matrícula debe ser 1 o mayor.");
        }
        if (nota != null && (nota < 0.0 || nota > 5.0)) {
            throw new ReglaNegocioException("La nota debe estar entre 0.0 y 5.0.");
        }
    }
}