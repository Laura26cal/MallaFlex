package com.mallaflex.web;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mallaflex.entity.FilaHistoria;
import com.mallaflex.entity.FilaLibre;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.RutaSugerida;
import com.mallaflex.entity.Usuario;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.exception.ReglaNegocioException;
import com.mallaflex.service.AvanceService;
import com.mallaflex.service.CatalogoConsultaService;
import com.mallaflex.service.EstadosMallaService;
import com.mallaflex.service.HistoriaService;
import com.mallaflex.service.NivelacionService;
import com.mallaflex.service.RutaService;
import com.mallaflex.repository.MateriaOpcionRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class PaginasController {

    private final CatalogoConsultaService consulta;
    private final HistoriaService historiaService;
    private final NivelacionService nivelacionService;
    private final EstadosMallaService estadosService;
    private final AvanceService avanceService;
    private final RutaService rutaService;
    private final MateriaOpcionRepository opcionRepo;

    public PaginasController(CatalogoConsultaService consulta,
                             HistoriaService historiaService,
                             NivelacionService nivelacionService,
                             EstadosMallaService estadosService,
                             AvanceService avanceService,
                             RutaService rutaService,
                             MateriaOpcionRepository opcionRepo) {
        this.consulta = consulta;
        this.historiaService = historiaService;
        this.nivelacionService = nivelacionService;
        this.estadosService = estadosService;
        this.avanceService = avanceService;
        this.rutaService = rutaService;
        this.opcionRepo = opcionRepo;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        if (esAdmin(usuario)) return "redirect:/admin/mallas";

        String codigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        var malla = consulta.obtenerMalla(codigo);
        Map<String, String> estados = estadosService.estadosMalla(usuario.id(), codigo);
        List<String> nivRequeridas = nivelacionService.listarRequeridas(usuario.id()).stream()
                .map(n -> n.materiaCodigo())
                .toList();

        // Nivelación del estudiante (en créditos): las asignadas + las que ya están en su historia
        int nivTotal = 0, nivAprobados = 0, nivCursando = 0;
        for (MateriaDetalle m : malla.semestres().stream().flatMap(s -> s.materias().stream()).toList()) {
            if (!"P".equals(m.tipologia())) continue;
            String e = estados.get(m.codigo());
            boolean enHistoria = "APROBADA".equals(e) || "EN_CURSO".equals(e) || "PERDIDA".equals(e);
            if (!nivRequeridas.contains(m.codigo()) && !enHistoria) continue;
            nivTotal += m.creditos();
            if ("APROBADA".equals(e)) nivAprobados += m.creditos();
            else if ("EN_CURSO".equals(e)) nivCursando += m.creditos();
        }

        model.addAttribute("malla", malla);
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));
        model.addAttribute("estados", estados);
        model.addAttribute("nivelaciones", nivRequeridas);
        model.addAttribute("nivTotal", nivTotal);
        model.addAttribute("nivAprobados", nivAprobados);
        model.addAttribute("nivCursando", nivCursando);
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
        Map<String, String> estados = estadosService.estadosMalla(usuario.id(), codigo);
        List<String> nivelaciones = nivelacionService.listarRequeridas(usuario.id()).stream()
                .map(n -> n.materiaCodigo())
                .toList();
        model.addAttribute("estados", estados);
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));
        model.addAttribute("nivelaciones", nivelaciones);
        // El resumen del servicio no cuenta las nivelaciones; se suman aquí porque la malla las muestra
        model.addAttribute("nivAprobadas", nivelaciones.stream().filter(c -> "APROBADA".equals(estados.get(c))).count());
        model.addAttribute("nivEnCurso", nivelaciones.stream().filter(c -> "EN_CURSO".equals(estados.get(c))).count());
        model.addAttribute("nivPerdidas", nivelaciones.stream().filter(c -> "PERDIDA".equals(estados.get(c))).count());
        // Las libres (LE-*) no están en carrera_materia, así que se leen de la historia académica
        var mallaCarrera = (com.mallaflex.entity.MallaCarrera) model.getAttribute("malla");
        Set<Integer> semestresMalla = mallaCarrera.semestres().stream()
                .map(sem -> sem.semestre()).collect(Collectors.toSet());
        Map<Integer, List<FilaLibre>> libresPorSemestre = libresDeLaHistoria(usuario.id()).stream()
                .collect(Collectors.groupingBy(FilaLibre::matricula, java.util.TreeMap::new, Collectors.toList()));
        model.addAttribute("libresPorSemestre", libresPorSemestre);
        // semestres cursados que no existen como columna en la malla (ej: matrícula 11)
        model.addAttribute("semestresExtra", libresPorSemestre.keySet().stream()
                .filter(n -> !semestresMalla.contains(n)).toList());
        return "malla";
    }

    @GetMapping("/historia")
    public String historia(HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";

        String carreraCodigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), carreraCodigo));

        // Selector superior: solo las materias de la malla de su carrera (con sus opciones),
        // sin las electivas creadas dinámicamente con prefijo LE-
        Set<String> codigosCarrera = new HashSet<>();
        for (MateriaDetalle m : consulta.obtenerMalla(carreraCodigo).semestres().stream()
                .flatMap(sem -> sem.materias().stream()).toList()) {
            codigosCarrera.add(m.codigo());
            opcionRepo.findOpcionesByMateria(m.codigo()).forEach(o -> codigosCarrera.add(o.codigo()));
        }
        List<Materia> materiasCatalogo = consulta.listarMaterias().stream()
            .filter(m -> m.codigo() != null
                    && !m.codigo().startsWith("LE-")
                    && codigosCarrera.contains(m.codigo()))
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
        
        Set<String> codigosNivelacion = consulta.obtenerMalla(carreraCodigo).semestres().stream()
            .flatMap(s -> s.materias().stream())
            .filter(m -> "P".equals(m.tipologia()))
            .map(MateriaDetalle::codigo)
            .collect(Collectors.toCollection(HashSet::new));
        nivelacionService.listarRequeridas(usuario.id())
            .forEach(n -> codigosNivelacion.add(n.materiaCodigo()));
        model.addAttribute("codigosNivelacion", codigosNivelacion);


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
    public String ruta(@RequestParam(required = false) Integer minimo,
                       @RequestParam(required = false) Integer maximo,
                       @RequestParam(required = false) List<String> aplazar,
                       HttpSession session, Model model) {
        Usuario usuario = usuarioEnSesion(session);
        if (usuario == null) return "redirect:/login";
        if (esAdmin(usuario)) return "redirect:/admin/mallas";

        String codigo = resolverCarrera(usuario);
        cargarDatosSesion(model, usuario);
        model.addAttribute("malla", consulta.obtenerMalla(codigo));
        model.addAttribute("resumen", avanceService.obtenerResumen(usuario.id(), codigo));

        Set<String> aplazadas = aplazar == null ? Set.of() : new HashSet<>(aplazar);
        boolean hayFiltros = minimo != null || maximo != null || !aplazadas.isEmpty();

        // La ruta sin filtros sirve de base: de ahí salen las materias que se pueden aplazar
        RutaSugerida base = rutaService.calcularRuta(usuario.id(), codigo);
        RutaSugerida ruta = hayFiltros
                ? rutaService.calcularRuta(usuario.id(), codigo, minimo, maximo, aplazadas)
                : base;

        List<MateriaDetalle> proximas = base.semestres().isEmpty()
                ? List.of()
                : base.semestres().get(0).materias().stream()
                        .filter(m -> !"LIBRE-ELECCION".equals(m.codigo()))
                        .toList();

        model.addAttribute("ruta", ruta);
        model.addAttribute("hayFiltros", hayFiltros);
        model.addAttribute("filtroMin", minimo != null ? minimo : rutaService.creditosMinimosPorDefecto());
        model.addAttribute("filtroMax", maximo != null ? maximo : rutaService.creditosMaximosPorDefecto());
        model.addAttribute("aplazar", aplazadas);
        model.addAttribute("proximas", proximas);
        model.addAttribute("periodos", periodos(ruta.semestres().size()));
        return "ruta";
    }

    // Una fila por cada intento de una materia LE-*, para mostrarla en el semestre en que se vio
    private List<FilaLibre> libresDeLaHistoria(Long usuarioId) {
        List<FilaLibre> libres = new ArrayList<>();
        for (HistoriaAcademica h : historiaService.listarHistoria(usuarioId)) {
            if (h.materiaCodigo() == null || !h.materiaCodigo().startsWith("LE-")) continue;
            Materia m = consulta.obtenerMateriaBasica(h.materiaCodigo());
            libres.add(new FilaLibre(h.materiaCodigo(), m.nombre(), m.creditos(),
                    h.numeroMatricula(), h.estado()));
        }
        libres.sort(java.util.Comparator.comparing(FilaLibre::nombre, String.CASE_INSENSITIVE_ORDER));
        return libres;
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
    
    private List<String> periodos(int cantidad) {
        LocalDate hoy = LocalDate.now();
        int anio = hoy.getYear();
        int periodo = hoy.getMonthValue() <= 6 ? 1 : 2;   // período actual
        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            if (periodo == 1) {
                periodo = 2;
            } else {
                periodo = 1;
                anio++;
            }
            resultado.add(anio + "-" + (periodo == 1 ? "I" : "II"));
        }
        return resultado;
    }
}