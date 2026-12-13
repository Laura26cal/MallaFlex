package com.mallaflex.web;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.repository.MateriaOpcionRepository;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.ICatalogoAdmin;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/materias")
public class AdminMateriasController {

    private static final int MAXIMO_EN_LISTA = 200;

    private final ICatalogoAdmin admin;
    private final CatalogoConsultaService consulta;
    private final MateriaOpcionRepository opcionRepo;

    public AdminMateriasController(ICatalogoAdmin admin,
                                   CatalogoConsultaService consulta,
                                   MateriaOpcionRepository opcionRepo) {
        this.admin = admin;
        this.consulta = consulta;
        this.opcionRepo = opcionRepo;
    }

    // ---------- lista ----------

    @GetMapping
    public String lista(@RequestParam(required = false) String q,
                        @RequestParam(required = false) String malla,
                        HttpSession session, Model model) {
        Usuario u = adminEnSesion(session);
        if (u == null) return "redirect:/";
        datosSesion(model, u);

        List<Carrera> carreras = consulta.listarCarreras();

        // en qué mallas está cada materia
        Map<String, List<String>> mallasPorMateria = new HashMap<>();
        for (Carrera c : carreras) {
            consulta.obtenerMalla(c.codigo()).semestres().stream()
                    .flatMap(s -> s.materias().stream())
                    .forEach(m -> mallasPorMateria
                            .computeIfAbsent(m.codigo(), k -> new ArrayList<>())
                            .add(c.codigo()));
        }

        List<Materia> filtradas = consulta.listarMaterias().stream()
                .filter(m -> coincide(q, m.codigo(), m.nombre()))
                .filter(m -> estaEnMalla(malla, mallasPorMateria.get(m.codigo())))
                .sorted(Comparator.comparing(Materia::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        model.addAttribute("q", q);
        model.addAttribute("mallaSel", malla);
        model.addAttribute("carreras", carreras);
        model.addAttribute("totalFiltradas", filtradas.size());
        model.addAttribute("materias", filtradas.stream().limit(MAXIMO_EN_LISTA).toList());
        model.addAttribute("mallasPorMateria", mallasPorMateria);
        return "admin-materias";
    }

    // ---------- crear ----------

    @GetMapping("/nueva")
    public String nueva(HttpSession session, Model model) {
        Usuario u = adminEnSesion(session);
        if (u == null) return "redirect:/";
        cargarFormulario(model, u, true, "", "", null, List.of());
        return "admin-materia-catalogo";
    }

    @PostMapping
    public String crear(@RequestParam String codigo,
                        @RequestParam String nombre,
                        @RequestParam Integer creditos,
                        @RequestParam(required = false) String malla,
                        @RequestParam(required = false) Integer semestre,
                        @RequestParam(required = false) String tipologia,
                        @RequestParam(defaultValue = "false") boolean requiereMallaCompleta,
                        @RequestParam(required = false) List<String> prerrequisitos,
                        @RequestParam(required = false) List<String> correquisitos,
                        @RequestParam(required = false) List<String> opciones,
                        HttpSession session, RedirectAttributes flash) {
        if (adminEnSesion(session) == null) return "redirect:/";
        String cod = codigo.trim();
        boolean conMalla = malla != null && !malla.isBlank();
        String mensaje = "Materia " + cod + " creada"
                + (conMalla ? " y agregada a la malla " + malla + "." : ".");

        return ejecutar(flash, mensaje, "/admin/materias", "/admin/materias/nueva", () -> {
            if (conMalla) {
                admin.crearMateriaEnMalla(malla, new Materia(cod, nombre, creditos),
                        prerrequisitos, correquisitos, vacioANulo(tipologia), semestre,
                        requiereMallaCompleta);
            } else {
                admin.crearMateria(new Materia(cod, nombre, creditos));
            }
            if (opciones != null && !opciones.isEmpty()) {
                admin.reemplazarOpciones(cod, opciones);
            }
        });
    }

    // ---------- editar ----------

    @GetMapping("/{codigo}")
    public String editar(@PathVariable String codigo, HttpSession session, Model model) {
        Usuario u = adminEnSesion(session);
        if (u == null) return "redirect:/";
        Materia m = consulta.obtenerMateriaBasica(codigo);
        List<String> opciones = opcionRepo.findOpcionesByMateria(codigo).stream()
                .map(Materia::codigo).toList();
        cargarFormulario(model, u, false, m.codigo(), m.nombre(), m.creditos(), opciones);

        // mallas donde está la materia (para ir a editar sus datos por malla)
        List<Carrera> mallasDeMateria = consulta.listarCarreras().stream()
                .filter(c -> consulta.obtenerMalla(c.codigo()).semestres().stream()
                        .flatMap(s -> s.materias().stream())
                        .anyMatch(x -> x.codigo().equals(codigo)))
                .toList();
        model.addAttribute("mallasDeMateria", mallasDeMateria);
        return "admin-materia-catalogo";
    }

    @PostMapping("/{codigo}")
    public String guardar(@PathVariable String codigo,
                          @RequestParam String nombre,
                          @RequestParam Integer creditos,
                          @RequestParam(required = false) List<String> opciones,
                          HttpSession session, RedirectAttributes flash) {
        if (adminEnSesion(session) == null) return "redirect:/";
        return ejecutar(flash, "Materia " + codigo + " guardada.",
                "/admin/materias", "/admin/materias/" + codigo, () -> {
                    admin.actualizarMateria(new Materia(codigo, nombre, creditos));
                    admin.reemplazarOpciones(codigo, opciones == null ? List.of() : opciones);
                });
    }

    // ---------- eliminar ----------

    @PostMapping("/{codigo}/eliminar")
    public String eliminar(@PathVariable String codigo,
                           HttpSession session, RedirectAttributes flash) {
        if (adminEnSesion(session) == null) return "redirect:/";
        return ejecutar(flash, "Materia " + codigo + " eliminada.",
                "/admin/materias", "/admin/materias",
                () -> admin.eliminarMateria(codigo));
    }

    // ---------- auxiliares ----------

    private void cargarFormulario(Model model, Usuario u, boolean nueva, String codigo,
                                  String nombre, Integer creditos, List<String> opciones) {
        List<Materia> todas = consulta.listarMaterias();
        datosSesion(model, u);
        model.addAttribute("nueva", nueva);
        model.addAttribute("codigoMateria", codigo);
        model.addAttribute("nombre", nombre);
        model.addAttribute("creditos", creditos);
        model.addAttribute("opciones", opciones);
        model.addAttribute("carreras", consulta.listarCarreras());
        model.addAttribute("materias", todas);
        model.addAttribute("nombres", todas.stream()
                .collect(Collectors.toMap(Materia::codigo, Materia::nombre, (a, b) -> a)));
    }

    // filtro por malla: vacío = todas, "ninguna" = materias que no están en ninguna malla
    private boolean estaEnMalla(String malla, List<String> mallasDeLaMateria) {
        if (malla == null || malla.isBlank()) return true;
        if ("ninguna".equals(malla)) return mallasDeLaMateria == null || mallasDeLaMateria.isEmpty();
        return mallasDeLaMateria != null && mallasDeLaMateria.contains(malla);
    }

    private String ejecutar(RedirectAttributes flash, String mensajeOk, String destinoOk,
                            String destinoError, Runnable accion) {
        try {
            accion.run();
            flash.addFlashAttribute("ok", mensajeOk);
            return "redirect:" + destinoOk;
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("error", "No se pudo completar: hay datos que dependen de esta materia.");
        }
        return "redirect:" + destinoError;
    }

    private void datosSesion(Model model, Usuario u) {
        model.addAttribute("usuario", u);
        model.addAttribute("esAdmin", true);
    }

    private Usuario adminEnSesion(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        return (u != null && "ADMIN".equals(u.rol())) ? u : null;
    }

    private String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private boolean coincide(String q, String... campos) {
        if (q == null || q.isBlank()) return true;
        String buscado = normalizar(q);
        for (String campo : campos) {
            if (campo != null && normalizar(campo).contains(buscado)) return true;
        }
        return false;
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}