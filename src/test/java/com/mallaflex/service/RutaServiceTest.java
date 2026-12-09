package com.mallaflex.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.LibreEleccion;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.RutaSugerida;
import com.mallaflex.repository.LibreEleccionRepository;
import com.mallaflex.repository.NivelacionRequeridaRepository;
import com.mallaflex.repository.ParametroRepository;

// Pruebas unitarias: los repositorios y los otros servicios se simulan con Mockito,
// asi que no se levanta Spring ni la base de datos.
class RutaServiceTest {

    private static final Long USUARIO = 1L;
    private static final String CARRERA = "2A74";

    private CatalogoConsultaService catalogo;
    private EstadosMallaService estadosService;
    private ParametroRepository parametroRepo;
    private LibreEleccionRepository libreRepo;
    private NivelacionRequeridaRepository nivelacionRepo;
    private RutaService rutaService;

    // estado de cada materia en la malla, como lo devolveria EstadosMallaService
    private final Map<String, String> estados = new HashMap<>();
    private int libreExigidos = 0;

    @BeforeEach
    void preparar() {
        catalogo = mock(CatalogoConsultaService.class);
        estadosService = mock(EstadosMallaService.class);
        parametroRepo = mock(ParametroRepository.class);
        libreRepo = mock(LibreEleccionRepository.class);
        nivelacionRepo = mock(NivelacionRequeridaRepository.class);
        rutaService = new RutaService(catalogo, estadosService, parametroRepo, libreRepo, nivelacionRepo);
        creditos(10, 21);   // los valores de la tabla parametro
    }

    // ---------- ayudas para armar cada escenario ----------

    private void creditos(int minimo, int maximo) {
        when(parametroRepo.findValorByClave("creditos_minimos")).thenReturn(Optional.of(minimo));
        when(parametroRepo.findValorByClave("creditos_sobrecarga")).thenReturn(Optional.of(maximo));
    }

    private void malla(MateriaDetalle... materias) {
        Carrera carrera = new Carrera(CARRERA, "Sistemas", "2A74", 165, 10, libreExigidos);
        MallaCarrera malla = new MallaCarrera(carrera, 0, List.of(new MallaSemestre(1, 0, List.of(materias))));
        when(catalogo.obtenerMalla(CARRERA)).thenReturn(malla);
        when(estadosService.estadosMalla(USUARIO, CARRERA)).thenReturn(estados);
    }

    private MateriaDetalle materia(String codigo, int creditos, String... prerrequisitos) {
        return new MateriaDetalle(codigo, codigo, creditos, "B", 1, false, List.of(prerrequisitos), List.of());
    }

    private MateriaDetalle conCorrequisitos(String codigo, int creditos, String... correquisitos) {
        return new MateriaDetalle(codigo, codigo, creditos, "B", 1, false, List.of(), List.of(correquisitos));
    }

    private MateriaDetalle conPrerrequisitosYCorrequisitos(String codigo, int creditos,
            List<String> prerrequisitos, List<String> correquisitos) {
        return new MateriaDetalle(codigo, codigo, creditos, "B", 1, false, prerrequisitos, correquisitos);
    }

    private MateriaDetalle nivelacion(String codigo, int creditos, String... prerrequisitos) {
        return new MateriaDetalle(codigo, codigo, creditos, "P", 1, false, List.of(prerrequisitos), List.of());
    }

    private MateriaDetalle requiereMallaCompleta(String codigo, int creditos, String... prerrequisitos) {
        return new MateriaDetalle(codigo, codigo, creditos, "B", 10, true, List.of(prerrequisitos), List.of());
    }

    private RutaSugerida ruta() {
        return rutaService.calcularRuta(USUARIO, CARRERA);
    }

    private List<String> codigos(MallaSemestre semestre) {
        return semestre.materias().stream().map(MateriaDetalle::codigo).toList();
    }

    private int creditosDeLibreEleccion(RutaSugerida ruta) {
        return ruta.semestres().stream().flatMap(s -> s.materias().stream())
            .filter(m -> m.codigo().equals("LIBRE-ELECCION"))
            .mapToInt(MateriaDetalle::creditos).sum();
    }

    // Revisa que la ruta este bien distribuida: cada materia una sola vez, los prerrequisitos en
    // semestres anteriores, los correquisitos antes o en el mismo semestre y ningun semestre
    // por encima del maximo de creditos.
    private void assertRutaValida(RutaSugerida ruta, int maximo) {
        Set<String> anteriores = estados.entrySet().stream()
            .filter(e -> e.getValue().equals("APROBADA") || e.getValue().equals("EN_CURSO"))
            .map(Map.Entry::getKey).collect(Collectors.toCollection(HashSet::new));
        Set<String> vistas = new HashSet<>();
        for (MallaSemestre semestre : ruta.semestres()) {
            Set<String> delSemestre = new HashSet<>();
            int suma = 0;
            for (MateriaDetalle m : semestre.materias()) {
                delSemestre.add(m.codigo());
                suma += m.creditos();
            }
            assertThat(semestre.creditos()).isEqualTo(suma).isLessThanOrEqualTo(maximo);
            for (MateriaDetalle m : semestre.materias()) {
                if (!m.codigo().equals("LIBRE-ELECCION")) {
                    assertThat(vistas.add(m.codigo())).as("%s esta repetida", m.codigo()).isTrue();
                }
                assertThat(anteriores).as("prerrequisitos de %s", m.codigo()).containsAll(m.prerrequisitos());
                for (String co : m.correquisitos()) {
                    assertThat(anteriores.contains(co) || delSemestre.contains(co))
                        .as("correquisito %s de %s", co, m.codigo()).isTrue();
                }
            }
            anteriores.addAll(delSemestre);
        }
    }

    // =====================================================================
    // Prerrequisitos y orden
    // =====================================================================

    @Test
    @DisplayName("Una cadena de prerrequisitos se programa un semestre por materia")
    void cadenaDePrerrequisitos() {
        malla(materia("A", 3), materia("B", 3, "A"), materia("C", 3, "B"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(3);
        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
        assertThat(codigos(ruta.semestres().get(2))).containsExactly("C");
        assertThat(ruta.semestreGraduacion()).isEqualTo(3);
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Una materia no se programa en el mismo semestre que su prerrequisito")
    void prerrequisitoNuncaEnElMismoSemestre() {
        malla(materia("A", 3), materia("B", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).doesNotContain("B");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
    }

    @Test
    @DisplayName("Las materias aprobadas no se vuelven a programar")
    void aprobadasNoSeProgramanDeNuevo() {
        malla(materia("A", 3), materia("B", 3, "A"));
        estados.put("A", "APROBADA");

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B");
        assertThat(ruta.semestreGraduacion()).isEqualTo(1);
    }

    @Test
    @DisplayName("Una materia en curso cuenta como cumplida para las siguientes")
    void enCursoCuentaComoCumplida() {
        malla(materia("A", 3), materia("B", 3, "A"));
        estados.put("A", "EN_CURSO");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B");
    }

    @Test
    @DisplayName("Una materia perdida se vuelve a programar")
    void perdidaSeVuelveAProgramar() {
        malla(materia("A", 3), materia("B", 3, "A"));
        estados.put("A", "PERDIDA");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
    }

    @Test
    @DisplayName("Si todo esta aprobado la ruta queda vacia")
    void todoAprobadoDevuelveRutaVacia() {
        malla(materia("A", 3), materia("B", 3, "A"));
        estados.put("A", "APROBADA");
        estados.put("B", "APROBADA");

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).isEmpty();
        assertThat(ruta.sinProgramar()).isEmpty();
        assertThat(ruta.semestreGraduacion()).isZero();
    }

    @Test
    @DisplayName("Primero va la materia con la cadena de dependientes mas larga")
    void prioridadALaCadenaMasLarga() {
        creditos(3, 3);   // una sola materia por semestre
        malla(materia("X", 3), materia("A", 3), materia("B", 3, "A"), materia("C", 3, "B"));

        RutaSugerida ruta = ruta();

        List<String> orden = ruta.semestres().stream().map(s -> codigos(s).get(0)).toList();
        assertThat(orden).containsExactly("A", "B", "C", "X");
    }

    @Test
    @DisplayName("Con la misma cadena, va primero la que desbloquea mas materias")
    void prioridadALaQueDesbloqueaMas() {
        creditos(3, 3);
        malla(materia("A2", 3), materia("D3", 3, "A2"),
              materia("B1", 3), materia("D1", 3, "B1"), materia("D2", 3, "B1"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B1");
    }

    @Test
    @DisplayName("Si todo empata, se ordena por codigo")
    void empateSeOrdenaPorCodigo() {
        creditos(3, 3);
        malla(materia("B", 3), materia("A", 3));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
    }

    // =====================================================================
    // Creditos minimos y maximos
    // =====================================================================

    @Test
    @DisplayName("Un semestre se llena hasta el maximo de creditos")
    void llenaHastaElMaximo() {
        malla(materia("M1", 3), materia("M2", 3), materia("M3", 3), materia("M4", 3),
              materia("M5", 3), materia("M6", 3), materia("M7", 3), materia("M8", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(21);
        assertThat(ruta.semestres().get(0).materias()).hasSize(7);
        assertThat(ruta.semestreGraduacion()).isEqualTo(2);
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Ningun semestre pasa del maximo configurado")
    void respetaElMaximoConfigurado() {
        creditos(10, 12);
        malla(materia("A", 6), materia("B", 6), materia("C", 6));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(12);
        assertRutaValida(ruta, 12);
    }

    @Test
    @DisplayName("Sin parametros usa 12 y 20 creditos por defecto")
    void usaLosValoresPorDefecto() {
        when(parametroRepo.findValorByClave(anyString())).thenReturn(Optional.empty());
        malla(materia("M1", 3), materia("M2", 3), materia("M3", 3), materia("M4", 3),
              materia("M5", 3), materia("M6", 3), materia("M7", 3), materia("M8", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(18);
        assertThat(ruta.semestres().get(1).creditos()).isEqualTo(6);
    }

    @Test
    @DisplayName("Un semestre bajo el minimo se completa con libre eleccion")
    void libreEleccionCompletaElMinimo() {
        libreExigidos = 12;
        malla(materia("A", 3), materia("B", 3, "A"), materia("C", 3, "B"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(10);
        assertThat(ruta.semestres().get(1).creditos()).isEqualTo(8);
        assertThat(ruta.semestres().get(2).creditos()).isEqualTo(3);
        assertThat(creditosDeLibreEleccion(ruta)).isEqualTo(12);
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("La libre eleccion ya aprobada o en curso se descuenta; la perdida no")
    void libreEleccionCursadaSeDescuenta() {
        libreExigidos = 12;
        malla(materia("A", 3));
        when(libreRepo.findByUsuarioId(USUARIO)).thenReturn(List.of(
            new LibreEleccion(1L, USUARIO, "Arte", 6, 1, 4.0, "APROBADA"),
            new LibreEleccion(2L, USUARIO, "Musica", 3, 1, null, "EN_CURSO"),
            new LibreEleccion(3L, USUARIO, "Teatro", 5, 1, 1.0, "PERDIDA")));

        RutaSugerida ruta = ruta();

        // faltan 3 creditos: el semestre queda en 3 + 3
        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(6);
        assertThat(creditosDeLibreEleccion(ruta)).isEqualTo(3);
    }

    @Test
    @DisplayName("Un semestre que ya llego al minimo no recibe libre eleccion")
    void semestreLlenoNoRecibeLibre() {
        libreExigidos = 30;
        malla(materia("M1", 3), materia("M2", 3), materia("M3", 3), materia("M4", 3),
              materia("M5", 3), materia("M6", 3), materia("M7", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).materias()).hasSize(7);
        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(21);
    }

    @Test
    @DisplayName("La libre eleccion sube el semestre hasta el minimo, sin pasar del maximo")
    void libreEleccionNoPasaDelMaximo() {
        creditos(10, 12);
        libreExigidos = 30;
        malla(materia("A", 9));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(10);
        assertRutaValida(ruta, 12);
    }

    @Test
    @DisplayName("Sin creditos de libre eleccion exigidos no se agrega nada")
    void sinLibreEleccionExigida() {
        malla(materia("A", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(3);
        assertThat(creditosDeLibreEleccion(ruta)).isZero();
    }

    @Test
    @DisplayName("Los creditos de libre eleccion que faltan van en semestres adicionales")
    void semestresAdicionalesDeLibreEleccion() {
        libreExigidos = 33;
        malla(materia("A", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(3);
        assertThat(ruta.semestres().get(0).creditos()).isEqualTo(10);
        assertThat(ruta.semestres().get(1).creditos()).isEqualTo(21);
        assertThat(ruta.semestres().get(2).creditos()).isEqualTo(5);
        assertThat(creditosDeLibreEleccion(ruta)).isEqualTo(33);
        assertThat(ruta.semestreGraduacion()).isEqualTo(3);
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Si solo falta libre eleccion, la ruta tiene solo esos semestres")
    void soloFaltaLibreEleccion() {
        libreExigidos = 50;
        malla(materia("A", 3));
        estados.put("A", "APROBADA");

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(3);
        assertThat(creditosDeLibreEleccion(ruta)).isEqualTo(50);
    }

    // =====================================================================
    // Materia que requiere la malla completa (Trabajo de grado)
    // =====================================================================

    @Test
    @DisplayName("La materia que requiere la malla completa va despues de todas las demas")
    void mallaCompletaVaAlFinal() {
        malla(materia("A", 3), requiereMallaCompleta("TG", 6));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("TG");
        assertThat(ruta.semestreGraduacion()).isEqualTo(2);
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Si las demas estan en curso, la materia de malla completa va de una vez")
    void mallaCompletaConLasDemasEnCurso() {
        malla(materia("A", 3), requiereMallaCompleta("TG", 6));
        estados.put("A", "EN_CURSO");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("TG");
    }

    @Test
    @DisplayName("La materia de malla completa tambien espera a sus propios prerrequisitos")
    void mallaCompletaConPrerrequisitos() {
        malla(materia("A", 3), materia("B", 3, "A"), requiereMallaCompleta("TG", 6, "B"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(3);
        assertThat(codigos(ruta.semestres().get(2))).containsExactly("TG");
    }

    // =====================================================================
    // Correquisitos
    // =====================================================================

    @Test
    @DisplayName("Una materia y su correquisito van en el mismo semestre")
    void correquisitosJuntos() {
        malla(conCorrequisitos("A", 3, "B"), materia("B", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactlyInAnyOrder("A", "B");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Si el correquisito tiene un prerrequisito pendiente, la materia espera")
    void correquisitoConPrerrequisitoPendiente() {
        malla(materia("P", 3), conPrerrequisitosYCorrequisitos("B", 3, List.of("P"), List.of()),
              conCorrequisitos("A", 3, "B"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("P");
        assertThat(codigos(ruta.semestres().get(1))).containsExactlyInAnyOrder("A", "B");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Los correquisitos encadenados van todos juntos")
    void correquisitosEncadenados() {
        malla(conCorrequisitos("A", 3, "B"), conCorrequisitos("B", 3, "C"), materia("C", 3));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactlyInAnyOrder("A", "B", "C");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Un correquisito encadenado con prerrequisito pendiente retrasa a todo el grupo")
    void correquisitoEncadenadoConPrerrequisito() {
        malla(materia("P", 3), conPrerrequisitosYCorrequisitos("C", 3, List.of("P"), List.of()),
              conCorrequisitos("A", 3, "B"), conCorrequisitos("B", 3, "C"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("P");
        assertThat(codigos(ruta.semestres().get(1))).containsExactlyInAnyOrder("A", "B", "C");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Dos materias que son correquisito una de otra van juntas")
    void correquisitosMutuos() {
        malla(conCorrequisitos("A", 3, "B"), conCorrequisitos("B", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactlyInAnyOrder("A", "B");
    }

    @Test
    @DisplayName("Un correquisito en curso no se vuelve a programar")
    void correquisitoEnCurso() {
        malla(conCorrequisitos("A", 3, "B"), materia("B", 3));
        estados.put("B", "EN_CURSO");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
    }

    @Test
    @DisplayName("Un correquisito que no esta en la malla se ignora")
    void correquisitoFueraDeLaMalla() {
        malla(conCorrequisitos("A", 3, "FUERA"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
    }

    @Test
    @DisplayName("Un grupo de correquisitos que no cabe en el maximo no se programa")
    void grupoMasGrandeQueElMaximo() {
        creditos(6, 6);
        malla(conCorrequisitos("A", 6, "B"), conCorrequisitos("B", 6, "A"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).isEmpty();
        assertThat(ruta.semestreGraduacion()).isNull();
        assertThat(ruta.sinProgramar()).hasSize(2);
    }

    // =====================================================================
    // Nivelacion
    // =====================================================================

    @Test
    @DisplayName("Una nivelacion que no le toca no se programa ni bloquea a las siguientes")
    void nivelacionNoRequerida() {
        malla(nivelacion("N", 3), materia("B", 3, "N"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B");
        assertThat(ruta.semestreGraduacion()).isEqualTo(1);
    }

    @Test
    @DisplayName("Una nivelacion pendiente se programa antes de las materias que dependen de ella")
    void nivelacionPendiente() {
        malla(nivelacion("N", 3), materia("B", 3, "N"));
        when(nivelacionRepo.findMateriasByUsuarioIdAndEstado(USUARIO, "PENDIENTE")).thenReturn(List.of("N"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("N");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Una nivelacion perdida se vuelve a cursar aunque no este pendiente")
    void nivelacionPerdida() {
        malla(nivelacion("N", 3), materia("B", 3, "N"));
        estados.put("N", "PERDIDA");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("N");
    }

    @Test
    @DisplayName("Una nivelacion en curso cuenta como cumplida")
    void nivelacionEnCurso() {
        malla(nivelacion("N", 3), materia("B", 3, "N"));
        when(nivelacionRepo.findMateriasByUsuarioIdAndEstado(USUARIO, "PENDIENTE")).thenReturn(List.of("N"));
        estados.put("N", "EN_CURSO");

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B");
    }

    @Test
    @DisplayName("Una cadena de nivelaciones pendientes se programa completa")
    void cadenaDeNivelaciones() {
        malla(nivelacion("N1", 3), nivelacion("N2", 3, "N1"), materia("B", 3, "N2"));
        when(nivelacionRepo.findMateriasByUsuarioIdAndEstado(USUARIO, "PENDIENTE")).thenReturn(List.of("N1", "N2"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(3);
    }

    // =====================================================================
    // Rutas incompletas
    // =====================================================================

    @Test
    @DisplayName("Una ruta completa no deja materias sin programar")
    void rutaCompleta() {
        malla(materia("A", 3), materia("B", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.sinProgramar()).isEmpty();
        assertThat(ruta.semestreGraduacion()).isNotNull();
    }

    @Test
    @DisplayName("Una ruta incompleta informa las materias que no se pudieron programar")
    void rutaIncompleta() {
        malla(materia("A", 3, "Z"), materia("Z", 3, "A"), materia("B", 3), materia("C", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("B");
        assertThat(ruta.semestreGraduacion()).isNull();
        assertThat(ruta.sinProgramar()).extracting(MateriaDetalle::codigo).containsExactlyInAnyOrder("A", "Z", "C");
    }

    @Test
    @DisplayName("Una ruta incompleta no agrega semestres de libre eleccion")
    void rutaIncompletaSinLibre() {
        libreExigidos = 33;
        malla(materia("A", 3, "Z"), materia("Z", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).isEmpty();
        assertThat(ruta.semestreGraduacion()).isNull();
    }

    @Test
    @DisplayName("Un ciclo de prerrequisitos no cuelga el calculo y deja la ruta incompleta")
    void cicloDePrerrequisitos() {
        malla(materia("A", 3, "B"), materia("B", 3, "A"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).isEmpty();
        assertThat(ruta.sinProgramar()).hasSize(2);
    }

    @Test
    @DisplayName("Una ruta mas larga que el tope de semestres queda incompleta")
    void superaElTopeDeSemestres() {
        List<MateriaDetalle> cadena = new ArrayList<>();
        cadena.add(materia("M1", 3));
        for (int i = 2; i <= 31; i++) {
            cadena.add(materia("M" + i, 3, "M" + (i - 1)));
        }
        malla(cadena.toArray(new MateriaDetalle[0]));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(30);
        assertThat(ruta.semestreGraduacion()).isNull();
        assertThat(ruta.sinProgramar()).extracting(MateriaDetalle::codigo).containsExactly("M31");
    }

    // =====================================================================
    // Prerrequisitos que no son de la malla y varias materias de malla completa
    // =====================================================================

    @Test
    @DisplayName("Un prerrequisito que no es de esta malla no bloquea a la materia")
    void prerrequisitoDeOtraMallaNoBloquea() {
        malla(materia("A", 3, "OTRA_MALLA"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(ruta.semestreGraduacion()).isEqualTo(1);
        assertThat(ruta.sinProgramar()).isEmpty();
    }

    @Test
    @DisplayName("Si ademas de uno de otra malla pide uno de esta malla, espera a ese")
    void prerrequisitoDeLaMallaYDeOtraMalla() {
        malla(materia("A", 3), materia("B", 3, "A", "OTRA_MALLA"));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactly("B");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Un correquisito con prerrequisito de otra malla se programa con su materia")
    void correquisitoConPrerrequisitoDeOtraMalla() {
        malla(conPrerrequisitosYCorrequisitos("B", 3, List.of("OTRA_MALLA"), List.of()),
              conCorrequisitos("A", 3, "B"));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactlyInAnyOrder("A", "B");
    }

    @Test
    @DisplayName("Varias materias que requieren la malla completa van juntas al final")
    void variasMateriasDeMallaCompleta() {
        malla(materia("A", 3), requiereMallaCompleta("TG1", 6), requiereMallaCompleta("TG2", 6));

        RutaSugerida ruta = ruta();

        assertThat(codigos(ruta.semestres().get(0))).containsExactly("A");
        assertThat(codigos(ruta.semestres().get(1))).containsExactlyInAnyOrder("TG1", "TG2");
        assertThat(ruta.semestreGraduacion()).isEqualTo(2);
        assertThat(ruta.sinProgramar()).isEmpty();
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Si todas las materias requieren la malla completa, van juntas desde el inicio")
    void soloMateriasDeMallaCompleta() {
        malla(requiereMallaCompleta("TG1", 6), requiereMallaCompleta("TG2", 6));

        RutaSugerida ruta = ruta();

        assertThat(ruta.semestres()).hasSize(1);
        assertThat(codigos(ruta.semestres().get(0))).containsExactlyInAnyOrder("TG1", "TG2");
    }

    // =====================================================================
    // Una malla mas completa y la interaccion con los simulados
    // =====================================================================

    @Test
    @DisplayName("Una malla con prerrequisitos, correquisitos y trabajo de grado queda bien distribuida")
    void mallaCompletaBienDistribuida() {
        libreExigidos = 6;
        malla(materia("M1", 4), materia("M2", 4), materia("M3", 3),
              materia("F1", 4, "M1"), materia("F2", 4, "M2"),
              conPrerrequisitosYCorrequisitos("L1", 3, List.of("M3"), List.of("L2")),
              conPrerrequisitosYCorrequisitos("L2", 3, List.of("M3"), List.of("L1")),
              materia("S1", 3, "F1", "F2"), materia("S2", 3, "S1"),
              requiereMallaCompleta("TG", 6, "S2"));
        estados.put("M1", "APROBADA");

        RutaSugerida ruta = ruta();

        assertThat(ruta.sinProgramar()).isEmpty();
        assertThat(ruta.semestreGraduacion()).isEqualTo(ruta.semestres().size());
        assertThat(codigos(ruta.semestres().get(ruta.semestres().size() - 1))).contains("TG");
        assertRutaValida(ruta, 21);
    }

    @Test
    @DisplayName("Consulta la malla y los estados una sola vez")
    void consultaUnaSolaVez() {
        malla(materia("A", 3));

        ruta();

        verify(catalogo, times(1)).obtenerMalla(CARRERA);
        verify(estadosService, times(1)).estadosMalla(USUARIO, CARRERA);
        verify(libreRepo, times(1)).findByUsuarioId(USUARIO);
        verify(nivelacionRepo, times(1)).findMateriasByUsuarioIdAndEstado(USUARIO, "PENDIENTE");
    }
}
