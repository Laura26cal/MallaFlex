package com.mallaflex.service;

import com.mallaflex.entity.*;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.NivelacionRequeridaRepository;
import com.mallaflex.repository.ParametroRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RutaService {

    private static final int MIN_POR_DEFECTO = 12;
    private static final int MAX_POR_DEFECTO = 20;
    private static final int TOPE_SEMESTRES = 30;
    private static final int TOPE_CREDITOS = 30;
    private static final String TIPOLOGIA_LIBRE = "L";
    /** Las libres que se registran en Historia académica se guardan con este prefijo en el código. */
    private static final String PREFIJO_LIBRE = "LE-";

    private final CatalogoConsultaService catalogo;
    private final EstadosMallaService estadosService;
    private final ParametroRepository parametroRepo;
    private final HistoriaAcademicaRepository historiaRepo;
    private final NivelacionRequeridaRepository nivelacionRepo;

    public RutaService(CatalogoConsultaService catalogo,
                       EstadosMallaService estadosService,
                       ParametroRepository parametroRepo,
                       HistoriaAcademicaRepository historiaRepo,
                       NivelacionRequeridaRepository nivelacionRepo) {
        this.catalogo = catalogo;
        this.estadosService = estadosService;
        this.parametroRepo = parametroRepo;
        this.historiaRepo = historiaRepo;
        this.nivelacionRepo = nivelacionRepo;
    }

    /** Créditos mínimos por semestre que se usan si el estudiante no elige otros. */
    public int creditosMinimosPorDefecto() {
        return parametroRepo.findValorByClave("creditos_minimos").orElse(MIN_POR_DEFECTO);
    }

    /** Créditos máximos por semestre que se usan si el estudiante no elige otros. */
    public int creditosMaximosPorDefecto() {
        return parametroRepo.findValorByClave("creditos_sobrecarga").orElse(MAX_POR_DEFECTO);
    }

    public RutaSugerida calcularRuta(Long usuarioId, String carreraCodigo) {
        return calcularRuta(usuarioId, carreraCodigo, null, null, Set.of());
    }

    /**
     * Calcula la ruta con filtros del estudiante.
     * @param minimoElegido créditos mínimos por semestre (null = el de los parámetros)
     * @param maximoElegido créditos máximos por semestre (null = el de los parámetros)
     * @param aplazar       materias que no quiere cursar en el próximo semestre
     */
    public RutaSugerida calcularRuta(Long usuarioId, String carreraCodigo,
                                     Integer minimoElegido, Integer maximoElegido,
                                     Set<String> aplazar) {
        MallaCarrera malla = catalogo.obtenerMalla(carreraCodigo);
        Map<String, String> estados = estadosService.estadosMalla(usuarioId, carreraCodigo);

        int minimo = creditosMinimosPorDefecto();
        int maximo = creditosMaximosPorDefecto();
        if (maximoElegido != null) maximo = Math.max(1, Math.min(TOPE_CREDITOS, maximoElegido));
        if (minimoElegido != null) minimo = Math.max(0, minimoElegido);
        minimo = Math.min(minimo, maximo);

        // las materias aplazadas solo se esquivan en el primer semestre
        Set<String> aplazadas = new HashSet<>(aplazar == null ? Set.of() : aplazar);

        int libreRestante = creditosLibrePendientes(malla, usuarioId);
        Set<String> nivelacionPendiente = new HashSet<>(
            nivelacionRepo.findMateriasByUsuarioIdAndEstado(usuarioId, "PENDIENTE"));

        Map<String, MateriaDetalle> todas = malla.semestres().stream()
            .flatMap(s -> s.materias().stream())
            .collect(Collectors.toMap(MateriaDetalle::codigo, m -> m, (a, b) -> a, LinkedHashMap::new));

        // los prerrequisitos y correquisitos que no son de esta malla no aplican
        todas.replaceAll((codigo, m) -> new MateriaDetalle(m.codigo(), m.nombre(), m.creditos(),
            m.tipologia(), m.semestreSugerido(), m.requiereMallaCompleta(),
            soloDeLaMalla(m.prerrequisitos(), todas), soloDeLaMalla(m.correquisitos(), todas)));

        // Ya cumplidas: aprobadas, en curso y las nivelaciones que no le toca cursar
        Set<String> cumplidas = new HashSet<>();
        Map<String, MateriaDetalle> pendientes = new LinkedHashMap<>();
        todas.forEach((codigo, m) -> {
            String e = estados.get(codigo);
            boolean nivelacionNoRequerida = "P".equals(m.tipologia())
                && !nivelacionPendiente.contains(codigo) && !"PERDIDA".equals(e);
            if ("APROBADA".equals(e) || "EN_CURSO".equals(e) || nivelacionNoRequerida) cumplidas.add(codigo);
            else pendientes.put(codigo, m);
        });

        Map<String, Integer> cadena = calcularCadenas(todas);
        Map<String, Integer> desbloquea = calcularDesbloqueos(todas);

        List<MallaSemestre> resultado = new ArrayList<>();
        int numero = 1;

        while (!pendientes.isEmpty() && numero <= TOPE_SEMESTRES) {
            List<MateriaDetalle> elegidas = new ArrayList<>();
            int creditos = 0;

            // Candidatas ordenadas por prioridad
            List<MateriaDetalle> candidatas = pendientes.values().stream()
                .sorted(Comparator
                    .comparing((MateriaDetalle m) -> m.requiereMallaCompleta())
                    .thenComparing((MateriaDetalle m) -> -cadena.getOrDefault(m.codigo(), 0))
                    .thenComparing((MateriaDetalle m) -> -desbloquea.getOrDefault(m.codigo(), 0))
                    .thenComparing(MateriaDetalle::codigo))
                .toList();

            boolean agrego = true;
            while (agrego) {
                agrego = false;
                for (MateriaDetalle m : candidatas) {
                    if (!pendientes.containsKey(m.codigo())) continue;
                    if (elegidas.contains(m)) continue;
                    if (!puedeIr(m, cumplidas, pendientes)) continue;
                    if (numero == 1 && aplazadas.contains(m.codigo())) continue;

                    // La materia junto con sus correquisitos pendientes
                    List<MateriaDetalle> grupo = grupoConCorrequisitos(m, todas, cumplidas, elegidas, pendientes);
                    if (grupo == null) continue;
                    if (numero == 1 && algunaAplazada(grupo, aplazadas)) continue;
                    int extra = grupo.stream().mapToInt(MateriaDetalle::creditos).sum();
                    if (creditos + extra > maximo) continue;

                    elegidas.addAll(grupo);
                    creditos += extra;
                    agrego = true;
                }
            }

            // si al aplazar materias el primer semestre queda vacío, se ignora el aplazamiento
            if (elegidas.isEmpty() && numero == 1 && !aplazadas.isEmpty()) {
                aplazadas.clear();
                continue;
            }

            if (elegidas.isEmpty()) break;   // nada se puede programar: evita bucle infinito

            for (MateriaDetalle m : elegidas) pendientes.remove(m.codigo());

            // si el semestre queda bajo el minimo, se completa con libre eleccion
            List<MateriaDetalle> delSemestre = new ArrayList<>(elegidas);
            int libre = Math.min(libreRestante, Math.min(minimo, maximo) - creditos);
            if (libre > 0) {
                for (int c : partirLibre(libre)) delSemestre.add(libreEleccion(c));
                creditos += libre;
                libreRestante -= libre;
            }

            // Las elegidas cuentan como cumplidas solo para el semestre siguiente
            resultado.add(new MallaSemestre(numero, creditos, List.copyOf(delSemestre)));
            elegidas.forEach(m -> cumplidas.add(m.codigo()));
            numero++;
        }

        // los creditos de libre eleccion que faltan van en semestres adicionales
        while (pendientes.isEmpty() && libreRestante > 0 && numero <= TOPE_SEMESTRES) {
            int creditos = Math.min(libreRestante, maximo);
            List<MateriaDetalle> libres = new ArrayList<>();
            for (int c : partirLibre(creditos)) libres.add(libreEleccion(c));
            resultado.add(new MallaSemestre(numero, creditos, List.copyOf(libres)));
            libreRestante -= creditos;
            numero++;
        }

        // Si quedaron pendientes sin poder programarse, la ruta es incompleta
        Integer graduacion = (pendientes.isEmpty() && libreRestante == 0)
            ? Integer.valueOf(resultado.size()) : null;
        return new RutaSugerida(resultado, graduacion, List.copyOf(pendientes.values()));
    }

    private boolean algunaAplazada(List<MateriaDetalle> grupo, Set<String> aplazadas) {
        for (MateriaDetalle g : grupo) {
            if (aplazadas.contains(g.codigo())) return true;
        }
        return false;
    }

    // creditos de libre eleccion que todavia le faltan al estudiante
    private int creditosLibrePendientes(MallaCarrera malla, Long usuarioId) {
        Integer exigidos = malla.carrera().creditosLibreEleccion();

        // Las materias L de la malla (Cátedra de inducción) ocupan parte del cupo de libre elección,
        // ya sea que estén cursadas o que la ruta las vaya a programar
        int deLaMalla = malla.semestres().stream()
            .flatMap(s -> s.materias().stream())
            .filter(m -> TIPOLOGIA_LIBRE.equals(m.tipologia()))
            .mapToInt(MateriaDetalle::creditos)
            .sum();

        // Libres registradas en la historia (LE-...): aprobadas o en curso, cada materia una sola vez
        int registradas = historiaRepo.findByUsuarioId(usuarioId).stream()
            .filter(h -> h.materiaCodigo() != null && h.materiaCodigo().startsWith(PREFIJO_LIBRE))
            .filter(h -> "APROBADA".equals(h.estado()) || "EN_CURSO".equals(h.estado()))
            .map(HistoriaAcademica::materiaCodigo)
            .distinct()
            .mapToInt(this::creditosDe)
            .sum();

        return Math.max(0, (exigidos == null ? 0 : exigidos) - deLaMalla - registradas);
    }

    private int creditosDe(String codigo) {
        Integer creditos = catalogo.obtenerMateriaBasica(codigo).creditos();
        return creditos == null ? 0 : creditos;
    }

    // reparte los creditos de libre eleccion en materias de 2 o 3 creditos (ej: 7 -> 3 + 2 + 2)
    private List<Integer> partirLibre(int creditos) {
        List<Integer> partes = new ArrayList<>();
        int resto = creditos;
        while (resto >= 5) {
            partes.add(3);
            resto -= 3;
        }
        if (resto == 4) {
            partes.add(2);
            partes.add(2);
        } else if (resto > 0) {
            partes.add(resto);
        }
        return partes;
    }

    private MateriaDetalle libreEleccion(int creditos) {
        return new MateriaDetalle("LIBRE-ELECCION", "Libre elección", creditos, "L",
            null, false, List.of(), List.of());
    }

    // Una materia puede ir si todos sus prerrequisitos ya están cumplidos en semestres ANTERIORES
    private boolean puedeIr(MateriaDetalle m, Set<String> cumplidas,
                            Map<String, MateriaDetalle> pendientes) {
        if (!cumplidas.containsAll(m.prerrequisitos())) return false;
        // Malla completa: solo cuando las demás ya se programaron en semestres anteriores
        // (si hay varias materias así, pueden ir juntas al final)
        if (m.requiereMallaCompleta()) {
            return pendientes.values().stream().allMatch(MateriaDetalle::requiereMallaCompleta);
        }
        return true;
    }

    // Devuelve la materia más sus correquisitos pendientes (también los de sus correquisitos),
    // o null si alguno no puede ir
    private List<MateriaDetalle> grupoConCorrequisitos(MateriaDetalle m,
                                                      Map<String, MateriaDetalle> todas,
                                                      Set<String> cumplidas,
                                                      List<MateriaDetalle> elegidas,
                                                      Map<String, MateriaDetalle> pendientes) {
        List<MateriaDetalle> grupo = new ArrayList<>();
        Deque<MateriaDetalle> porRevisar = new ArrayDeque<>();
        grupo.add(m);
        porRevisar.add(m);
        while (!porRevisar.isEmpty()) {
            MateriaDetalle actual = porRevisar.pop();
            for (String co : actual.correquisitos()) {
                if (cumplidas.contains(co)) continue;
                if (elegidas.stream().anyMatch(e -> e.codigo().equals(co))) continue;
                if (grupo.stream().anyMatch(g -> g.codigo().equals(co))) continue;
                MateriaDetalle c = todas.get(co);
                if (c == null) continue;                       // correquisito fuera de la malla
                if (!puedeIr(c, cumplidas, pendientes)) return null;
                grupo.add(c);
                porRevisar.add(c);
            }
        }
        return grupo;
    }

    // Longitud de la cadena más larga de materias que dependen de esta (incluyéndola)
    private Map<String, Integer> calcularCadenas(Map<String, MateriaDetalle> todas) {
        Map<String, List<String>> dependientes = dependientes(todas);
        Map<String, Integer> memo = new HashMap<>();
        for (String c : todas.keySet()) cadena(c, dependientes, memo, new HashSet<>());
        return memo;
    }

    private int cadena(String codigo, Map<String, List<String>> dep,
                       Map<String, Integer> memo, Set<String> visitando) {
        if (memo.containsKey(codigo)) return memo.get(codigo);
        if (!visitando.add(codigo)) return 0;              // ciclo: se corta
        int max = 0;
        for (String d : dep.getOrDefault(codigo, List.of()))
            max = Math.max(max, cadena(d, dep, memo, visitando));
        visitando.remove(codigo);
        memo.put(codigo, max + 1);
        return max + 1;
    }

    // Cantidad total de materias que se desbloquean (directa o indirectamente)
    private Map<String, Integer> calcularDesbloqueos(Map<String, MateriaDetalle> todas) {
        Map<String, List<String>> dep = dependientes(todas);
        Map<String, Integer> resultado = new HashMap<>();
        for (String c : todas.keySet()) {
            Set<String> vistos = new HashSet<>();
            Deque<String> pila = new ArrayDeque<>(dep.getOrDefault(c, List.of()));
            while (!pila.isEmpty()) {
                String x = pila.pop();
                if (vistos.add(x)) pila.addAll(dep.getOrDefault(x, List.of()));
            }
            resultado.put(c, vistos.size());
        }
        return resultado;
    }

    private List<String> soloDeLaMalla(List<String> codigos, Map<String, MateriaDetalle> todas) {
        return codigos.stream().filter(todas::containsKey).toList();
    }

    private Map<String, List<String>> dependientes(Map<String, MateriaDetalle> todas) {
        Map<String, List<String>> dep = new HashMap<>();
        todas.values().forEach(m -> m.prerrequisitos()
            .forEach(p -> dep.computeIfAbsent(p, k -> new ArrayList<>()).add(m.codigo())));
        return dep;
    }
}