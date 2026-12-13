package com.mallaflex.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.RutaSugerida;

// Test de integracion con mallas reales (SQLite V1-V11). No suma a JaCoCo.
// Correr con: .\mvnw.cmd test "-Dtest=RutaMallaRealIT"
@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/ruta-real.db?foreign_keys=true")
class RutaMallaRealIT {

    @Autowired CatalogoConsultaService catalogo;
    @Autowired EstadosMallaService estadosService;
    @Autowired RutaService rutaService;
    @Autowired JdbcTemplate jdbc;

    @BeforeAll
    static void baseNueva() throws IOException {
        Files.deleteIfExists(Path.of("target/ruta-real.db"));
    }

    // ayudas

    private Long estudiante() {
        return jdbc.queryForObject("SELECT id FROM usuario WHERE correo = ?", Long.class, "estudiante@mallaflex.com");
    }

    private List<String> codigosDeCarreras() {
        List<String> codigos = new ArrayList<>();
        for (Carrera c : catalogo.listarCarreras()) {
            codigos.add(c.codigo());
        }
        return codigos;
    }

    private Map<String, List<String>> prerrequisitosDeLaBase(String carrera) {
        Map<String, List<String>> prerrequisitos = new HashMap<>();
        for (String[] fila : jdbc.query("SELECT materia_codigo, requisito_codigo FROM prerrequisito WHERE carrera_codigo = ?",
                (rs, i) -> new String[] {rs.getString(1), rs.getString(2)}, carrera)) {
            prerrequisitos.computeIfAbsent(fila[0], k -> new ArrayList<>()).add(fila[1]);
        }
        return prerrequisitos;
    }

    private void registrar(Long usuario, String materia, String estado, Double nota) {
        jdbc.update("INSERT INTO historia_academica (usuario_id, materia_codigo, numero_matricula, nota, estado) VALUES (?, ?, 1, ?, ?)",
            usuario, materia, nota, estado);
    }

    private void borrarHistoria(Long usuario) {
        jdbc.update("DELETE FROM historia_academica WHERE usuario_id = ?", usuario);
    }

    private List<String> codigosDeLaRuta(RutaSugerida ruta) {
        List<String> codigos = new ArrayList<>();
        for (MallaSemestre s : ruta.semestres()) {
            for (MateriaDetalle m : s.materias()) {
                codigos.add(m.codigo());
            }
        }
        return codigos;
    }

    // Revisa una ruta contra los prerrequisitos leidos directamente de la base: cada materia una
    // vez, prerrequisitos en semestres anteriores, ningun semestre sobre 21 creditos, la materia
    // que requiere la malla completa al final y todas las materias pendientes presentes.
    private void validarRuta(String carrera, RutaSugerida ruta, Set<String> yaCumplidas) {
        MallaCarrera malla = catalogo.obtenerMalla(carrera);
        Map<String, MateriaDetalle> todas = new LinkedHashMap<>();
        for (MallaSemestre s : malla.semestres()) {
            for (MateriaDetalle m : s.materias()) {
                todas.put(m.codigo(), m);
            }
        }
        Map<String, List<String>> prerrequisitos = prerrequisitosDeLaBase(carrera);

        // la nivelacion (tipologia P) que no le toca al estudiante cuenta como cumplida
        Set<String> anteriores = new HashSet<>(yaCumplidas);
        for (MateriaDetalle m : todas.values()) {
            if ("P".equals(m.tipologia())) {
                anteriores.add(m.codigo());
            }
        }

        Set<String> vistas = new HashSet<>();
        for (MallaSemestre semestre : ruta.semestres()) {
            Set<String> delSemestre = new HashSet<>();
            int suma = 0;
            for (MateriaDetalle m : semestre.materias()) {
                delSemestre.add(m.codigo());
                suma += m.creditos();
            }
            assertThat(semestre.creditos()).as("%s semestre %d", carrera, semestre.semestre())
                .isEqualTo(suma).isLessThanOrEqualTo(21);
            for (MateriaDetalle m : semestre.materias()) {
                if (m.codigo().equals("LIBRE-ELECCION")) {
                    continue;
                }
                assertThat(vistas.add(m.codigo())).as("%s: %s repetida", carrera, m.codigo()).isTrue();
                for (String p : prerrequisitos.getOrDefault(m.codigo(), List.of())) {
                    if (todas.containsKey(p)) {
                        assertThat(anteriores).as("%s: prerrequisito %s de %s", carrera, p, m.codigo()).contains(p);
                    }
                }
                if (m.requiereMallaCompleta()) {
                    for (MateriaDetalle otra : todas.values()) {
                        if (!otra.requiereMallaCompleta()) {
                            assertThat(anteriores).as("%s: %s antes de %s", carrera, otra.codigo(), m.codigo())
                                .contains(otra.codigo());
                        }
                    }
                }
            }
            anteriores.addAll(delSemestre);
        }

        Set<String> esperadas = new HashSet<>();
        for (MateriaDetalle m : todas.values()) {
            if (!yaCumplidas.contains(m.codigo()) && !"P".equals(m.tipologia())) {
                esperadas.add(m.codigo());
            }
        }
        assertThat(vistas).as("%s: materias pendientes", carrera).isEqualTo(esperadas);
    }

    private double percentil(List<Long> nanos, double p) {
        List<Long> orden = new ArrayList<>(nanos);
        Collections.sort(orden);
        int i = (int) Math.min(orden.size() - 1, Math.ceil(p * orden.size()) - 1);
        return orden.get(i) / 1e6;
    }

    // Validacion con la malla real

    @Test
    @DisplayName("Un estudiante nuevo obtiene una ruta completa y valida en cada malla real")
    void todasLasMallasRealesSalenCompletas() {
        Long estudiante = estudiante();
        for (String carrera : codigosDeCarreras()) {
            RutaSugerida ruta = rutaService.calcularRuta(estudiante, carrera);

            assertThat(ruta.sinProgramar()).as("%s sin programar", carrera).isEmpty();
            assertThat(ruta.semestreGraduacion()).as("%s graduacion", carrera).isNotNull();

            int libre = 0;
            for (MallaSemestre s : ruta.semestres()) {
                for (MateriaDetalle m : s.materias()) {
                    if (m.codigo().equals("LIBRE-ELECCION")) {
                        libre += m.creditos();
                    }
                }
            }
            // las materias L de la malla (Catedra) ya ocupan parte del cupo
            MallaCarrera malla = catalogo.obtenerMalla(carrera);
            int libreDeLaMalla = malla.semestres().stream()
                .flatMap(s -> s.materias().stream())
                .filter(m -> "L".equals(m.tipologia()))
                .mapToInt(MateriaDetalle::creditos).sum();
            assertThat(libre).as("%s libre eleccion", carrera)
                .isEqualTo(malla.carrera().creditosLibreEleccion() - libreDeLaMalla);

            validarRuta(carrera, ruta, Set.of());
        }
    }

    @Test
    @DisplayName("Con el semestre 1 aprobado la ruta de Sistemas es mas corta y no repite lo aprobado")
    void conHistoriaLaRutaEsMasCorta() {
        Long estudiante = estudiante();
        MallaCarrera malla = catalogo.obtenerMalla("2A74");
        Set<String> aprobadas = new HashSet<>();
        for (MateriaDetalle m : malla.semestres().get(0).materias()) {
            aprobadas.add(m.codigo());
        }
        RutaSugerida sinHistoria = rutaService.calcularRuta(estudiante, "2A74");
        try {
            for (String materia : aprobadas) {
                registrar(estudiante, materia, "APROBADA", 4.0);
            }
            RutaSugerida conHistoria = rutaService.calcularRuta(estudiante, "2A74");

            assertThat(conHistoria.semestres().size()).isLessThanOrEqualTo(sinHistoria.semestres().size());
            assertThat(codigosDeLaRuta(conHistoria)).doesNotContainAnyElementsOf(aprobadas);
            assertThat(conHistoria.sinProgramar()).isEmpty();
            validarRuta("2A74", conHistoria, aprobadas);
        } finally {
            borrarHistoria(estudiante);
        }
    }

    @Test
    @DisplayName("Aprobar una opcion del Trabajo de grado aprueba la materia y la saca de la ruta")
    void opcionAprobadaApruebaElTrabajoDeGrado() {
        Long estudiante = estudiante();
        try {
            registrar(estudiante, "2025973", "APROBADA", 4.5);

            Map<String, String> estados = estadosService.estadosMalla(estudiante, "2A74");
            RutaSugerida ruta = rutaService.calcularRuta(estudiante, "2A74");

            assertThat(estados.get("TRABAJO-GRADO")).isEqualTo("APROBADA");
            assertThat(codigosDeLaRuta(ruta)).doesNotContain("TRABAJO-GRADO");
        } finally {
            borrarHistoria(estudiante);
        }
    }

    // NFR-01: rendimiento

    @Test
    @DisplayName("NFR-01: generar la ruta completa tarda menos de 3 segundos en el 90% de los casos")
    void tiempoDeGenerarLaRuta() {
        Long estudiante = estudiante();
        List<String> carreras = codigosDeCarreras();
        for (int i = 0; i < 30; i++) {          // calentamiento
            for (String carrera : carreras) {
                rutaService.calcularRuta(estudiante, carrera);
            }
        }

        List<Long> todos = new ArrayList<>();
        for (String carrera : carreras) {
            List<Long> tiempos = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                long inicio = System.nanoTime();
                rutaService.calcularRuta(estudiante, carrera);
                tiempos.add(System.nanoTime() - inicio);
            }
            todos.addAll(tiempos);
            System.out.printf("NFR-01 %s: p50 %.2f ms, p90 %.2f ms, max %.2f ms%n", carrera,
                percentil(tiempos, 0.5), percentil(tiempos, 0.9), percentil(tiempos, 1.0));
        }
        System.out.printf("NFR-01 total (%d ejecuciones): p50 %.2f ms, p90 %.2f ms, max %.2f ms%n", todos.size(),
            percentil(todos, 0.5), percentil(todos, 0.9), percentil(todos, 1.0));

        assertThat(percentil(todos, 0.9)).isLessThan(3000);
        assertThat(percentil(todos, 1.0)).isLessThan(30000);
    }

    @Test
    @DisplayName("NFR-01: 100 usuarios generando su ruta a la vez")
    void cienUsuariosSimultaneos() throws Exception {
        Long estudiante = estudiante();
        List<String> carreras = codigosDeCarreras();
        int usuarios = 100;
        ExecutorService pool = Executors.newFixedThreadPool(usuarios);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Long>> tareas = new ArrayList<>();
        for (int i = 0; i < usuarios; i++) {
            String carrera = carreras.get(i % carreras.size());
            tareas.add(pool.submit(() -> {
                salida.await();
                long inicio = System.nanoTime();
                rutaService.calcularRuta(estudiante, carrera);
                return System.nanoTime() - inicio;
            }));
        }
        long inicioTotal = System.nanoTime();
        salida.countDown();
        List<Long> tiempos = new ArrayList<>();
        for (Future<Long> tarea : tareas) {
            tiempos.add(tarea.get());
        }
        double total = (System.nanoTime() - inicioTotal) / 1e6;
        pool.shutdown();

        System.out.printf("NFR-01 con %d usuarios a la vez: p50 %.0f ms, p90 %.0f ms, max %.0f ms, todos en %.0f ms%n",
            usuarios, percentil(tiempos, 0.5), percentil(tiempos, 0.9), percentil(tiempos, 1.0), total);

        assertThat(percentil(tiempos, 0.9)).isLessThan(3000);
        assertThat(percentil(tiempos, 1.0)).isLessThan(30000);
    }
}