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

import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.service.AvanceService;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.EstadosMallaService;
import com.mallaflex.service.HistoriaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.RutaService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PaginasController {

    private final CatalogoConsultaService consulta;
    private final HistoriaService historiaService;
    private final NivelacionService nivelacionService;
    private final EstadosMallaService estadosService;
    private final AvanceService avanceService;
    private final RutaService rutaService;

    public PaginasController(CatalogoConsultaService consulta,
                             HistoriaService historiaService,
                             NivelacionService nivelacionService,
                             EstadosMallaService estadosService,
                             AvanceService avanceService,
                             RutaService rutaService) {
        this.consulta = consulta;
        this.historiaService = historiaService;
        this.nivelacionService = nivelacionService;
        this.estadosService = estadosService;
        this.avanceService = avanceService;
        this.rutaService = rutaService;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        if (esAdmin(usuario)) return "redirect:/admin/mallas";

        String codigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("malla", consulta.obtenerMalla(codigo));
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));
        return "index";
    }

    @GetMapping("/malla")
    public String malla(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        if (esAdmin(usuario)) return "redirect:/admin/mallas";

        String codigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("malla", consulta.obtenerMalla(codigo));
        model.addAttribute("estados", estadosService.estadosMalla(usuario.id(), codigo));
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));
        model.addAttribute("nivelaciones", nivelacionService.listarRequeridas(usuario.id()).stream()
                .map(n -> n.materiaCodigo())
                .toList());
        return "malla";
    }

    @GetMapping("/historia")
    public String historia(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";

        String carreraCodigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), carreraCodigo));

        // Catálogo para el selector superior (excluye las electivas creadas dinámicamente con prefijo LE-)
        List<Materia> materiasCatalogo = consulta.listarMaterias().stream()
            .filter(m -> m.codigo() != null
                    && !m.codigo().startsWith("LE-")
                    && !"LIBRE-ELECCION".equalsIgnoreCase(m.codigo()))
            .toList();
        model.addAttribute("materias", materiasCatalogo);

        // Lista unificada: incluye materias de malla, Cátedra de Inducción (tipo L) y electivas nuevas (LE-*)
        List<HistoriaAcademica> historia = historiaService.listarHistoria(usuario.id());
        Map<String, Integer> ultimaMatricula = historia.stream().collect(
            Collectors.toMap(HistoriaAcademica::materiaCodigo, HistoriaAcademica::numeroMatricula, Math::max));

        List<FilaHistoria> filas = historia.stream()
            .map(h -> {
                Materia m = consulta.obtenerMateriaBasica(h.materiaCodigo());
                boolean ultimo = h.numeroMatricula().equals(ultimaMatricula.get(h.materiaCodigo()));
                return new FilaHistoria(m.nombre(), m.codigo(), m.creditos(),
                        h.numeroMatricula(), h.nota(), h.estado(), ultimo);
            })
            .toList();
        model.addAttribute("filas", filas);

        // Nivelaciones asignadas por el ADMIN (solo lectura para el estudiante)
        model.addAttribute("nivelacionesUsuario", nivelacionService.listarRequeridas(usuario.id()));

        return "historia";
    }

    @PostMapping("/historia")
    public String guardarHistoria(@RequestParam String materiaCodigo,
                                  @RequestParam(required = false) Double nota,
                                  @RequestParam(required = false) String estado,
                                  @RequestParam Integer matricula,
                                  HttpSession session, RedirectAttributes flash) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        try {
            historiaService.registrarMateria(usuario.id(), materiaCodigo, matricula, nota, estado);
            if ((nota != null && nota >= 3.0) || "AP".equalsIgnoreCase(estado)) {
                try {
                    nivelacionService.marcarCumplida(usuario.id(), materiaCodigo);
                } catch (Exception ignored) {
                }
            }
            flash.addFlashAttribute("ok", "Materia registrada.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/historia";
    }

    @PostMapping("/historia/editar")
    public String editarHistoria(@RequestParam String materiaCodigo,
                                 @RequestParam Integer matricula,
                                 @RequestParam(required = false) Double nota,
                                 @RequestParam(required = false) String estado,
                                 HttpSession session, RedirectAttributes flash) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        try {
            historiaService.actualizarRegistro(usuario.id(), materiaCodigo, matricula, nota, estado);
            if ((nota != null && nota >= 3.0) || "AP".equalsIgnoreCase(estado)) {
                try {
                    nivelacionService.marcarCumplida(usuario.id(), materiaCodigo);
                } catch (Exception ignored) {
                }
            }
            flash.addFlashAttribute("ok", "Registro actualizado.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/historia";
    }

    @PostMapping("/historia/eliminar")
    public String eliminarHistoria(@RequestParam String materiaCodigo,
                                   HttpSession session, RedirectAttributes flash) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        try {
            historiaService.eliminarRegistro(usuario.id(), materiaCodigo);
            flash.addFlashAttribute("ok", "Registro eliminado.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/historia";
    }

    // Crea la nueva asignatura de libre elección como tipo "L" (LE-*) y la registra en historia_academica
    @PostMapping("/historia/libre")
    public String guardarLibre(@RequestParam String nombre,
                                @RequestParam String codigo,
                                @RequestParam Integer creditos,
                                @RequestParam Integer matricula,
                                @RequestParam(required = false) Double nota,
                                @RequestParam(required = false) String estado,
                                HttpSession session, RedirectAttributes flash) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        try {
            historiaService.registrarLibreEleccion(usuario.id(), codigo, nombre, creditos, matricula, nota, estado);
            flash.addFlashAttribute("ok", "Materia de libre elección registrada.");
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/historia";
    }

    @GetMapping("/ruta")
    public String ruta(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        if (esAdmin(usuario)) return "redirect:/admin/mallas";

        String codigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("malla", consulta.obtenerMalla(codigo));
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));
        model.addAttribute("ruta", rutaService.calcularRuta(usuario.id(), codigo));
        return "ruta";
    }

    private Usuario usuarioEnSesion(HttpSession session) {
        return (Usuario) session.getAttribute("usuario");
    }

    private boolean esAdmin(Usuario usuario) {
        return usuario != null && "ADMIN".equals(usuario.rol());
    }

    private void cargarDatosSesion(Model model, Usuario usuario) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("esAdmin", esAdmin(usuario));
    }

    private String resolverCarrera(Usuario usuario) {
        if (usuario.carreraCodigo() != null && !usuario.carreraCodigo().isBlank()) {
            return usuario.carreraCodigo();
        }
        return consulta.listarCarreras().get(0).codigo();
    }
}