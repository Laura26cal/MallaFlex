package com.mallaflex.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.mallaflex.entity.Usuario;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.NivelacionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class NivelacionController {

    private final NivelacionService nivelacion;
    private final CatalogoConsultaService consulta;

    public NivelacionController(NivelacionService nivelacion, CatalogoConsultaService consulta) {
        this.nivelacion = nivelacion;
        this.consulta = consulta;
    }

    @GetMapping("/nivelacion")
    public String preguntar(HttpSession session, Model model) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/login";
        if ("ADMIN".equals(u.rol())) return "redirect:/";

        model.addAttribute("materias", consulta.obtenerMalla(u.carreraCodigo()).semestres().stream()
                .flatMap(s -> s.materias().stream())
                .filter(m -> "P".equals(m.tipologia()))
                .toList());
        model.addAttribute("registradas", nivelacion.listarRequeridas(u.id()).stream()
                .map(n -> n.materiaCodigo())
                .toList());
        return "nivelacion";
    }

    @PostMapping("/nivelacion")
    public String guardar(@RequestParam(required = false) List<String> materias, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/login";
        if (materias != null) {
            materias.forEach(codigo -> nivelacion.registrarRequerida(u.id(), codigo));
        }
        return "redirect:/";
    }
}