package com.mallaflex.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.UsuarioService;
import com.mallaflex.service.VerificacionCorreoService;
import com.mallaflex.service.HistoriaService;
import com.mallaflex.service.NivelacionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private static final String SESION_CORREO_VERIFICACION = "correoPendienteVerificacion";

    private final UsuarioService usuarioService;
    private final CatalogoConsultaService consulta;
    private final VerificacionCorreoService verificacionCorreoService;
    private final NivelacionService nivelacionService;
    private final HistoriaService historiaService;

    public AuthController(UsuarioService usuarioService,
                          CatalogoConsultaService consulta,
                          VerificacionCorreoService verificacionCorreoService,
                          NivelacionService nivelacionService,
                          HistoriaService historiaService) {
        this.usuarioService = usuarioService;
        this.consulta = consulta;
        this.verificacionCorreoService = verificacionCorreoService;
        this.nivelacionService = nivelacionService;
        this.historiaService = historiaService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String iniciar(@RequestParam String correo,
                          @RequestParam String password,
                          HttpSession session, Model model) {
        try {
            Usuario usuario = usuarioService.autenticar(correo, password);
            session.removeAttribute(SESION_CORREO_VERIFICACION);
            session.setAttribute("usuario", usuario);

            // Primer ingreso: preguntar por las nivelaciones
            if ("ESTUDIANTE".equals(usuario.rol())
                    && nivelacionService.listarRequeridas(usuario.id()).isEmpty()
                    && historiaService.listarHistoria(usuario.id()).isEmpty()) {
                return "redirect:/nivelacion";
            }

            return "redirect:/";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("verificar tu correo") && correo != null) {
                String correoLimpio = correo.trim();
                session.setAttribute(SESION_CORREO_VERIFICACION, correoLimpio);
                model.addAttribute("correoPendiente", correoLimpio);
            }
            return "login";
        }
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("carreras", consulta.listarCarreras());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nombre,
                            @RequestParam String correo,
                            @RequestParam String password,
                            @RequestParam String carrera,
                            HttpSession session,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        String correoLimpio = correo != null ? correo.trim() : "";
        try {
            usuarioService.registrar(new Usuario(null, nombre, correoLimpio, password, null, carrera));
            session.setAttribute(SESION_CORREO_VERIFICACION, correoLimpio);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Te enviamos un código de 6 dígitos a " + correoLimpio + ". Tienes 5 minutos para ingresarlo.");
            return "redirect:/verificar-correo";
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            // Si la cuenta se creó pero falló el envío de correo SMTP, redirigimos a verificación para permitir reenvío
            if (e.getMessage() != null && e.getMessage().contains("No fue posible enviar el correo")) {
                session.setAttribute(SESION_CORREO_VERIFICACION, correoLimpio);
                redirectAttributes.addFlashAttribute("error",
                        "Tu cuenta fue creada, pero hubo un problema enviando el correo. Presiona \"Reenviar código\" para intentarlo de nuevo.");
                return "redirect:/verificar-correo";
            }
            model.addAttribute("error", e.getMessage());
            model.addAttribute("carreras", consulta.listarCarreras());
            return "registro";
        }
    }

    @GetMapping("/verificar-correo")
    public String mostrarVerificacion(@RequestParam(required = false) String correo,
                                      HttpSession session,
                                      Model model) {
        String correoDestino = (correo != null && !correo.isBlank())
                ? correo.trim()
                : (String) session.getAttribute(SESION_CORREO_VERIFICACION);

        if (correoDestino == null || correoDestino.isBlank()) {
            return "redirect:/login";
        }

        session.setAttribute(SESION_CORREO_VERIFICACION, correoDestino);
        model.addAttribute("correo", correoDestino);
        return "verificar-correo";
    }

    @PostMapping("/verificar-correo")
    public String confirmarCodigo(@RequestParam(required = false) String correo,
                                  @RequestParam String codigo,
                                  HttpSession session,
                                  Model model) {
        String correoDestino = (correo != null && !correo.isBlank())
                ? correo.trim()
                : (String) session.getAttribute(SESION_CORREO_VERIFICACION);

        if (correoDestino == null || correoDestino.isBlank()) {
            return "redirect:/login";
        }

        try {
            verificacionCorreoService.verificarCodigo(correoDestino, codigo != null ? codigo.trim() : "");
            session.removeAttribute(SESION_CORREO_VERIFICACION);
            return "redirect:/login?verificado";
        } catch (ReglaNegocioException e) {
            model.addAttribute("correo", correoDestino);
            model.addAttribute("error", e.getMessage());
            return "verificar-correo";
        }
    }

    @PostMapping("/reenviar-codigo")
    public String reenviarCodigo(@RequestParam(required = false) String correo,
                                 HttpSession session,
                                 Model model) {
        String correoDestino = (correo != null && !correo.isBlank())
                ? correo.trim()
                : (String) session.getAttribute(SESION_CORREO_VERIFICACION);

        if (correoDestino == null || correoDestino.isBlank()) {
            return "redirect:/login";
        }

        try {
            usuarioService.reenviarCodigoVerificacion(correoDestino);
            model.addAttribute("correo", correoDestino);
            model.addAttribute("mensaje",
                    "Hemos enviado un nuevo código de verificación a " + correoDestino + ". Tiene vigencia de 5 minutos.");
            return "verificar-correo";
        } catch (ReglaNegocioException e) {
            model.addAttribute("correo", correoDestino);
            model.addAttribute("error", e.getMessage());
            return "verificar-correo";
        }
    }

    @PostMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}