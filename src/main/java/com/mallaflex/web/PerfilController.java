package com.mallaflex.web;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.NivelacionRequerida;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.UsuarioRepository;
import com.mallaflex.service.CambioCarreraService;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.UsuarioService;
import com.mallaflex.entity.Carrera;


import jakarta.servlet.http.HttpSession;

@Controller
public class PerfilController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final CatalogoConsultaService consulta;
    private final NivelacionService nivelacionService;
    private final CambioCarreraService cambioCarreraService;

    public PerfilController(UsuarioService usuarioService,
                            UsuarioRepository usuarioRepository,
                            CatalogoConsultaService consulta,
                            NivelacionService nivelacionService,
                            CambioCarreraService cambioCarreraService) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.consulta = consulta;
        this.nivelacionService = nivelacionService;
        this.cambioCarreraService = cambioCarreraService;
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

        // Nivelación: materias tipo P de la malla y estado (PENDIENTE/CUMPLIDA) de las que ya tiene
        boolean tieneCarrera = usuario.carreraCodigo() != null && !usuario.carreraCodigo().isBlank();
        List<MateriaDetalle> materiasNivelacion = "ADMIN".equals(usuario.rol()) || !tieneCarrera
                ? List.of()
                : consulta.obtenerMalla(usuario.carreraCodigo()).semestres().stream()
                        .flatMap(s -> s.materias().stream())
                        .filter(m -> "P".equals(m.tipologia()))
                        .toList();
        Map<String, String> nivelacionEstados = "ADMIN".equals(usuario.rol())
                ? Map.of()
                : nivelacionService.listarRequeridas(usuario.id()).stream()
                        .collect(Collectors.toMap(NivelacionRequerida::materiaCodigo, NivelacionRequerida::estado));
        model.addAttribute("materiasNivelacion", materiasNivelacion);
        model.addAttribute("nivelacionEstados", nivelacionEstados);
        return "perfil";
    }

    // Paso intermedio: antes de cambiar, el estudiante elige qué materias homologa como libre elección
    @GetMapping("/perfil/carrera/homologar")
    public String homologar(@RequestParam String carrera,
                            HttpSession session, Model model, RedirectAttributes ra) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";
        try {
            Usuario destino = usuarioService.cambiarCarrera(usuario.id(), carrera);   // solo valida, no guarda
            model.addAttribute("usuario", usuario);
            model.addAttribute("esAdmin", false);
            model.addAttribute("carreraNueva", consulta.obtenerCarrera(destino.carreraCodigo()));
            model.addAttribute("propuesta", cambioCarreraService.proponer(usuario.id(), destino.carreraCodigo()));
            return "homologar";
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/perfil";
        }
    }

    @PostMapping("/perfil/carrera")
    public String cambiarCarrera(@RequestParam String carrera,
                                 @RequestParam(required = false) List<String> homologar,
                                 HttpSession session, RedirectAttributes ra) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";
        try {
            Usuario actualizado = usuarioService.cambiarCarrera(usuario.id(), carrera); // valida
            int homologadas = cambioCarreraService.homologar(usuario.id(), actualizado.carreraCodigo(), homologar);
            usuarioRepository.updateCarrera(usuario.id(), actualizado.carreraCodigo()); // guarda
            session.setAttribute("usuario", actualizado);
            ra.addFlashAttribute("ok", homologadas == 0
                    ? "Carrera actualizada."
                    : "Carrera actualizada. " + homologadas + (homologadas == 1 ? " materia homologada" : " materias homologadas")
                        + " como libre elección.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/perfil/nivelacion")
    public String guardarNivelacion(@RequestParam(required = false) List<String> materias,
                                    HttpSession session, RedirectAttributes ra) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";
        if ("ADMIN".equals(usuario.rol())) return "redirect:/perfil";
        try {
            nivelacionService.actualizarRequeridas(usuario.id(), usuario.carreraCodigo(), materias);
            ra.addFlashAttribute("ok", "Nivelación actualizada.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }
}