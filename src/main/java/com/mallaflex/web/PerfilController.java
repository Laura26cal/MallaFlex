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
import com.mallaflex.repository.UsuarioRepository;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.UsuarioService;
import com.mallaflex.entity.Carrera;


import jakarta.servlet.http.HttpSession;

@Controller
public class PerfilController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final CatalogoConsultaService consulta;

    public PerfilController(UsuarioService usuarioService,
                            UsuarioRepository usuarioRepository,
                            CatalogoConsultaService consulta) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.consulta = consulta;
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";

        model.addAttribute("usuario", usuario);
        model.addAttribute("esAdmin", "ADMIN".equals(usuario.rol()));
        model.addAttribute("carreras", consulta.listarCarreras());
        String nombreCarrera = consulta.listarCarreras().stream()
                .filter(c -> c.codigo().equals(usuario.carreraCodigo()))
                .map(Carrera::nombre)
                .findFirst()
                .orElse("Sin carrera asignada");
        model.addAttribute("carreraActual", nombreCarrera);
        model.addAttribute("carreraCodigoActual", usuario.carreraCodigo());
        return "perfil";
    }

    @PostMapping("/perfil/carrera")
    public String cambiarCarrera(@RequestParam String carrera,
                                 HttpSession session, RedirectAttributes ra) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";
        try {
            Usuario actualizado = usuarioService.cambiarCarrera(usuario.id(), carrera); // valida
            usuarioRepository.updateCarrera(usuario.id(), actualizado.carreraCodigo()); // guarda
            session.setAttribute("usuario", actualizado);
            ra.addFlashAttribute("ok", "Carrera actualizada.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }
}