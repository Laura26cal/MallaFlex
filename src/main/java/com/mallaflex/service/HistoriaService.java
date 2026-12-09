package com.mallaflex.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.UsuarioRepository;

@Service
@Transactional
public class HistoriaService {

    private final HistoriaAcademicaRepository repo;
    private final CatalogoConsultaService consulta;
    private final UsuarioRepository usuarioRepository;
    private final MallaRepository mallaRepository;

    public HistoriaService(HistoriaAcademicaRepository repo, CatalogoConsultaService consulta,
                          UsuarioRepository usuarioRepository, MallaRepository mallaRepository) {
        this.repo = repo;
        this.consulta = consulta;
        this.usuarioRepository = usuarioRepository;
        this.mallaRepository = mallaRepository;
    }

    @Transactional(readOnly = true)
    public List<HistoriaAcademica> listarHistoria(Long usuarioId) {
        validarUsuario(usuarioId);
        return repo.findByUsuarioId(usuarioId);
    }

    public void registrarMateria(Long usuarioId, String materiaCodigo, Integer matricula, Double nota) {
        Usuario usuario = validarUsuario(usuarioId);
        Materia materia = consulta.obtenerMateriaBasica(materiaCodigo);   // valida que la materia exista
        validarCarrera(usuario, materia);
        validarMatricula(matricula);
        validarNota(nota);

        if (repo.existsByUsuarioMateriaMatricula(usuarioId, materiaCodigo, matricula)) {
            throw new ReglaNegocioException("Ya registraste " + materia.nombre()
                    + " con la matrícula " + matricula + ".");
        }

        if (repo.existsAprobada(usuarioId, materiaCodigo)){
            throw new ReglaNegocioException("Ya aprobaste " + materia.nombre() + ". No puedes registrarla nuevamente.");
        }

        List<HistoriaAcademica> intentosPrevios = obtenerIntentosMateria(usuarioId, materiaCodigo);
        validarNuevoIntento(materia, matricula, intentosPrevios);

        repo.save(new HistoriaAcademica(null, usuarioId, materiaCodigo, matricula, nota, calcularEstado(nota)));
    }

    public void actualizarRegistro(Long usuarioId, String materiaCodigo, Integer matricula, Double nota) {
        Usuario usuario = validarUsuario(usuarioId);
        Materia materia = consulta.obtenerMateriaBasica(materiaCodigo);
        validarMatricula(matricula);
        validarNota(nota);

        List<HistoriaAcademica> intentos = obtenerIntentosMateria(usuarioId, materiaCodigo);
        HistoriaAcademica actual = intentos.stream()
                .filter(h -> h.numeroMatricula().equals(matricula))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay un registro de la materia "
                        + materiaCodigo + " con la matrícula " + matricula + "."));

        int ultimaMatricula = intentos.stream()
                .mapToInt(HistoriaAcademica::numeroMatricula)
                .max()
                .orElse(matricula);

        if (matricula < ultimaMatricula) {
            throw new ReglaNegocioException("Solo puedes actualizar el ultimo intento registrado (matricula "
                        + ultimaMatricula + ") de " + materia.nombre() + ".");
        }

        String nuevoEstado = calcularEstado(nota);
        if("APROBADA".equals(actual.estado()) && !"APROBADA".equals(nuevoEstado)) {
            validarHistoria(usuarioId, usuario.carreraCodigo(), materia);
        }

        if (!repo.update(usuarioId, materiaCodigo, matricula, nota, nuevoEstado)) {
            throw new RecursoNoEncontradoException("No hay un registro de la materia "
                    + materiaCodigo + " con la matrícula " + matricula + ".");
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
        if(usuarioId == null) {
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
        if (!mallaRepository.existsMateriaEnCarrera(carreraUsuario, materia.codigo())) {
            throw new ReglaNegocioException("La materia " + materia.nombre() + " no pertenece a la carrera del estudiante.");
        }
    }

    private void validarNuevoIntento(Materia materia, Integer matricula, List<HistoriaAcademica> intentosPrevios) {
        if (intentosPrevios.isEmpty()) {
            if(matricula != 1) {
                throw new ReglaNegocioException("El primer intento de la materia " + materia.nombre()
                        + " debe tener matrícula 1.");
            }
            return;
        }
        HistoriaAcademica ultimo = intentosPrevios.stream()
                .max(Comparator.comparingInt(HistoriaAcademica::numeroMatricula))
                .orElseThrow();
        if("EN_CURSO".equals(ultimo.estado())) {
            throw new ReglaNegocioException("No puedes registrar un nuevo intento de " + materia.nombre()
                    + " mientras tengas un intento en curso (matrícula " + ultimo.numeroMatricula() + ").");
        }
        int matriculaEsperada = ultimo.numeroMatricula() + 1;
        if (matricula != matriculaEsperada) {
            throw new ReglaNegocioException("La siguiente matrícula para " + materia.nombre()
                    + " debe ser la número " + matriculaEsperada + ".");
        }
    }

    // Revisa que ninguna materia de la historia del estudiante dependa (en SU carrera) de la que se modifica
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

    private String calcularEstado(Double nota) {
        return nota == null ? "EN_CURSO" : (nota >= 3.0 ? "APROBADA" : "PERDIDA");
    }

    private void validarNota(Double nota) {
        if (nota != null && (nota < 0.0 || nota > 5.0)) {
            throw new ReglaNegocioException("La nota debe estar entre 0.0 y 5.0.");
        }
    }

    private void validarMatricula(Integer matricula) {
        if (matricula == null || matricula < 1) {
            throw new ReglaNegocioException("La matrícula debe ser 1 o mayor.");
        }
    }
}