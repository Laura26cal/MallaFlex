package com.mallaflex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.CarreraRepository;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.UsuarioRepository;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final CarreraRepository carreraRepository;
    private final AutenticacionService autenticacionService;
    private final VerificacionCorreoService verificacionCorreoService;
    private final HistoriaAcademicaRepository historiaAcademicaRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          CarreraRepository carreraRepository,
                          AutenticacionService autenticacionService,
                          VerificacionCorreoService verificacionCorreoService,
                          HistoriaAcademicaRepository historiaAcademicaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.carreraRepository = carreraRepository;
        this.autenticacionService = autenticacionService;
        this.verificacionCorreoService = verificacionCorreoService;
        this.historiaAcademicaRepository = historiaAcademicaRepository;
    }

    @Transactional(readOnly = true)
    public Usuario autenticar(String correo, String password) {
        return autenticacionService.iniciarSesion(correo, password);
    }

    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void registrar(Usuario usuario) {
        Usuario limpio = validarDatosRegistro(usuario);

        if (usuarioRepository.findByCorreo(limpio.correo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un usuario registrado con el correo " + limpio.correo() + ".");
        }

        if (limpio.carreraCodigo() != null && !carreraRepository.existsByCodigo(limpio.carreraCodigo())) {
            throw new RecursoNoEncontradoException("La carrera " + limpio.carreraCodigo() + " no existe.");
        }

        String passwordHash = AutenticacionService.hashear(limpio.password());

        Usuario paraGuardar = new Usuario(
                null,
                limpio.nombre(),
                limpio.correo(),
                passwordHash,
                limpio.rol(),
                limpio.carreraCodigo(),
                false
        );

        Long usuarioId = usuarioRepository.save(paraGuardar);
        verificacionCorreoService.generarYEnviar(usuarioId, limpio.correo());
    }

    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void reenviarCodigoVerificacion(String correo) {
        if (esVacio(correo)) {
            throw new ReglaNegocioException("El correo es obligatorio para reenviar el código.");
        }

        String correoLimpio = correo.trim();
        Usuario usuario = usuarioRepository.findByCorreo(correoLimpio)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró una cuenta asociada a ese correo."));

        if (usuario.correoVerificado()) {
            throw new ReglaNegocioException("Este correo ya se encuentra verificado. Puedes iniciar sesión.");
        }

        verificacionCorreoService.generarYEnviar(usuario.id(), usuario.correo());
    }

    public Usuario cambiarCarrera(Long usuarioId, String nuevaCarreraCodigo) {
        
        if (usuarioId == null) {
            throw new ReglaNegocioException("El ID del usuario es obligatorio.");
        }
        if (esVacio(nuevaCarreraCodigo)) {
            throw new ReglaNegocioException("El código de la nueva carrera es obligatorio.");
        }
        String codigoLimpio = nuevaCarreraCodigo.trim();
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario no existe."));
        if ("ADMIN".equals(usuario.rol())) {
            throw new ReglaNegocioException("Los administradores no tienen carrera asignada.");
        }

        if (!carreraRepository.existsByCodigo(codigoLimpio)) {
            throw new RecursoNoEncontradoException("La carrera " + codigoLimpio + " no existe.");
        }

        if (codigoLimpio.equals(usuario.carreraCodigo())) {
            throw new ReglaNegocioException("Usted ya está inscrito en la carrera " + codigoLimpio + ".");
        }
        if(historiaAcademicaRepository.countMateriasPorEstado(usuarioId, "EN_CURSO") > 0) {
            throw new ReglaNegocioException("No se puede cambiar de carrera mientras halla materias en curso.");
        }

        return new Usuario(
                usuario.id(),
                usuario.nombre(),
                usuario.correo(),
                null,
                usuario.rol(),
                codigoLimpio,
                usuario.correoVerificado()
        );
    }

    private Usuario validarDatosRegistro(Usuario u) {
        if (u == null || esVacio(u.nombre())) {
            throw new ReglaNegocioException("El nombre del usuario es obligatorio.");
        }
        if (esVacio(u.correo())) {
            throw new ReglaNegocioException("El correo es obligatorio.");
        }
        if (esVacio(u.password())) {
            throw new ReglaNegocioException("La contraseña es obligatoria.");
        }

        String rol = esVacio(u.rol()) ? "ESTUDIANTE" : u.rol().trim();
        String carrera = esVacio(u.carreraCodigo()) ? null : u.carreraCodigo().trim();

        return new Usuario(
                u.id(),
                u.nombre().trim(),
                u.correo().trim(),
                u.password(),
                rol,
                carrera,
                u.correoVerificado()
        );
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}