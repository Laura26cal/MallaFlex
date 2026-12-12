package com.mallaflex.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaRepository;
import com.mallaflex.repository.UsuarioRepository;

@Service
@Transactional
public class HistoriaService {

    private final HistoriaAcademicaRepository repo;
    private final MateriaRepository materiaRepository;
    private final CatalogoConsultaService consulta;
    private final UsuarioRepository usuarioRepository;
    private final MallaRepository mallaRepository;

    public HistoriaService(HistoriaAcademicaRepository repo,
                           MateriaRepository materiaRepository,
                           CatalogoConsultaService consulta,
                           UsuarioRepository usuarioRepository,
                           MallaRepository mallaRepository) {
        this.repo = repo;
        this.materiaRepository = materiaRepository;
        this.consulta = consulta;
        this.usuarioRepository = usuarioRepository;
        this.mallaRepository = mallaRepository;
    }

    @Transactional(readOnly = true)
    public List<HistoriaAcademica> listarHistoria(Long usuarioId) {
        validarUsuario(usuarioId);
        return repo.findByUsuarioId(usuarioId);
    }

    // Crea la asignatura como tipo "L" (prefijo LE-) y la registra en historia_academica
    public void registrarLibreEleccion(Long usuarioId, String codigoMateria, String nombre, Integer creditos, Integer matricula, Double nota, String estado) {
        Usuario usuario = validarUsuario(usuarioId);
        if (usuario.carreraCodigo() == null || usuario.carreraCodigo().isBlank()) {
            throw new ReglaNegocioException("El estudiante no tiene una carrera asignada.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre de la asignatura es obligatorio.");
        }
        if (creditos == null || creditos < 1 || creditos > 12) {
            throw new ReglaNegocioException("Los créditos deben estar entre 1 y 12.");
        }
        validarMatricula(matricula);
        validarNota(nota);
        if (codigoMateria == null || codigoMateria.isBlank()) {
            throw new ReglaNegocioException("El código de la asignatura es obligatorio.");
        }
        String codigo = "LE-" + codigoMateria.trim();
        if (!materiaRepository.existsByCodigo(codigo)) {
            materiaRepository.save(new Materia(codigo, nombre.trim(), creditos));
        }
        registrarMateria(usuarioId, codigo, matricula, nota, estado);
    
    }

    // Sobrecarga de compatibilidad cuando no se envía estado explícito
    public void registrarMateria(Long usuarioId, String materiaCodigo, Integer matricula, Double nota) {
        registrarMateria(usuarioId, materiaCodigo, matricula, nota, null);
    }

    public void registrarMateria(Long usuarioId, String materiaCodigo, Integer matricula, Double nota, String estado) {
        Usuario usuario = validarUsuario(usuarioId);
        Materia materia = consulta.obtenerMateriaBasica(materiaCodigo);   // valida que la materia exista
        validarCarrera(usuario, materia);
        validarMatricula(matricula);
        validarNota(nota);

        if (repo.existsByUsuarioMateriaMatricula(usuarioId, materiaCodigo, matricula)) {
            throw new ReglaNegocioException("Ya registraste " + materia.nombre()
                    + " en el semestre " + matricula + ".");
        }

        if (repo.existsAprobada(usuarioId, materiaCodigo)) {
            throw new ReglaNegocioException("Ya aprobaste " + materia.nombre() + ". No puedes registrarla nuevamente.");
        }

        List<HistoriaAcademica> intentosPrevios = obtenerIntentosMateria(usuarioId, materiaCodigo);
        validarNuevoIntento(materia, matricula, intentosPrevios);

        String estadoFinal = resolverEstado(nota, estado);
        repo.save(new HistoriaAcademica(null, usuarioId, materiaCodigo, matricula, nota, estadoFinal));
    }

    // Sobrecarga de compatibilidad cuando no se envía estado explícito
    public void actualizarRegistro(Long usuarioId, String materiaCodigo, Integer matricula, Double nota) {
        actualizarRegistro(usuarioId, materiaCodigo, matricula, nota, null);
    }

    public void actualizarRegistro(Long usuarioId, String materiaCodigo, Integer matricula, Double nota, String estado) {
        Usuario usuario = validarUsuario(usuarioId);
        Materia materia = consulta.obtenerMateriaBasica(materiaCodigo);
        validarMatricula(matricula);
        validarNota(nota);

        List<HistoriaAcademica> intentos = obtenerIntentosMateria(usuarioId, materiaCodigo);
        HistoriaAcademica actual = intentos.stream()
                .filter(h -> h.numeroMatricula().equals(matricula))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay un registro de la materia "
                        + materiaCodigo + " en el semestre " + matricula + "."));

        String nuevoEstado = resolverEstado(nota, estado);
        if ("APROBADA".equals(actual.estado()) && !"APROBADA".equals(nuevoEstado)) {
            validarHistoria(usuarioId, usuario.carreraCodigo(), materia);
        }

        if (!repo.update(usuarioId, materiaCodigo, matricula, nota, nuevoEstado)) {
            throw new RecursoNoEncontradoException("No hay un registro de la materia "
                    + materiaCodigo + " en el semestre " + matricula + ".");
        }
    }

    public void eliminarRegistro(Long usuarioId, String materiaCodigo) {
        Usuario usuario = validarUsuario(usuarioId);
        Materia materia = consulta.obtenerMateriaBasica(materiaCodigo);

        List<HistoriaAcademica> intentos = obtenerIntentosMateria(usuarioId, materiaCodigo);
        if (intentos.isEmpty()) {
            throw new RecursoNoEncontradoException("No hay registros de la materia "
                    + materiaCodigo + " para eliminar.");
        }

        HistoriaAcademica ultimo = intentos.stream()
                .max(Comparator.comparingInt(HistoriaAcademica::numeroMatricula))
                .orElseThrow();

        if ("APROBADA".equals(ultimo.estado())) {
            validarHistoria(usuarioId, usuario.carreraCodigo(), materia);
        }

        if (!repo.deleteUltimoIntento(usuarioId, materiaCodigo)) {
            throw new RecursoNoEncontradoException("No hay registros de la materia "
                    + materiaCodigo + " para eliminar.");
        }
    }

    private Usuario validarUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new ReglaNegocioException("El ID del usuario no puede ser nulo.");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    private void validarCarrera(Usuario usuario, Materia materia) {
        String carreraUsuario = usuario.carreraCodigo();
        if (carreraUsuario == null || carreraUsuario.isEmpty()) {
            throw new ReglaNegocioException("El estudiante no tiene una carrera asignada. No puede registrar materias.");
        }
        // Las electivas de libre elección creadas dinámicamente (prefijo LE-) son válidas en cualquier carrera
        if (materia.codigo() != null && materia.codigo().startsWith("LE-")) {
            return;
        }
        if (!mallaRepository.existsMateriaEnCarrera(carreraUsuario, materia.codigo())) {
            throw new ReglaNegocioException("La materia " + materia.nombre() + " no pertenece a la carrera del estudiante.");
        }
    }

    private void validarNuevoIntento(Materia materia, Integer matricula, List<HistoriaAcademica> intentosPrevios) {
        boolean tieneEnCurso = intentosPrevios.stream()
                .anyMatch(h -> "EN_CURSO".equals(h.estado()));
        if (tieneEnCurso) {
            throw new ReglaNegocioException("No puedes registrar otro intento de " + materia.nombre()
                    + " mientras tengas uno en curso.");
        }
    }

    private void validarHistoria(Long usuarioId, String carreraCodigo, Materia materia) {
        List<HistoriaAcademica> historia = repo.findByUsuarioId(usuarioId);
        for (HistoriaAcademica h : historia) {
            if (materia.codigo().equals(h.materiaCodigo())) {
                continue;
            }
            List<String> prerrequisitos =
                    mallaRepository.findPrerrequisitosByMateria(carreraCodigo, h.materiaCodigo());
            if (prerrequisitos.contains(materia.codigo())) {
                Materia dependiente = consulta.obtenerMateriaBasica(h.materiaCodigo());
                throw new ReglaNegocioException("No puedes modificar la historia académica de " + materia.nombre()
                        + " porque " + dependiente.nombre() + " depende de ella y aún no está aprobada.");
            }
        }
    }

    private List<HistoriaAcademica> obtenerIntentosMateria(Long usuarioId, String materiaCodigo) {
        return repo.findByUsuarioId(usuarioId).stream()
                .filter(h -> h.materiaCodigo().equals(materiaCodigo))
                .toList();
    }

    private String resolverEstado(Double nota, String estado) {
        if (nota != null) {
            return nota >= 3.0 ? "APROBADA" : "PERDIDA";
        }
        if (estado == null || estado.isBlank()) {
            return "EN_CURSO";
        }
        return switch (estado.trim().toUpperCase(Locale.ROOT)) {
            case "AP", "APROBADA" -> "APROBADA";
            case "NP", "PERDIDA"  -> "PERDIDA";
            case "EN_CURSO"       -> "EN_CURSO";
            default -> throw new ReglaNegocioException(
                    "Estado inválido: " + estado + ". Valores permitidos sin nota: EN_CURSO, AP, NP.");
        };
    }

    private void validarNota(Double nota) {
        if (nota != null && (nota < 0.0 || nota > 5.0)) {
            throw new ReglaNegocioException("La nota debe estar entre 0.0 y 5.0.");
        }
    }

    private void validarMatricula(Integer matricula) {
        if (matricula == null || matricula < 1) {
            throw new ReglaNegocioException("El semestre debe ser 1 o mayor.");
        }
    }
}