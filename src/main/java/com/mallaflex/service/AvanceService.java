package com.mallaflex.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mallaflex.entity.Carrera;
import com.mallaflex.entity.HistoriaAcademica;
import com.mallaflex.entity.LibreEleccion;
import com.mallaflex.entity.MallaCarrera;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.ResumenAcademico;
import com.mallaflex.entity.ResumenTipologia;
import com.mallaflex.repository.HistoriaAcademicaRepository;
import com.mallaflex.repository.LibreEleccionRepository;

@Service
public class AvanceService {

    private final CatalogoConsultaService catalogo;
    private final EstadosMallaService estadosService;
    private final HistoriaAcademicaRepository historiaRepo;
    private final LibreEleccionRepository libreRepo;
    private final RutaService rutaService;

    public AvanceService(CatalogoConsultaService catalogo,
                         EstadosMallaService estadosService,
                         HistoriaAcademicaRepository historiaRepo,
                         LibreEleccionRepository libreRepo,
                         RutaService rutaService) {
        this.catalogo = catalogo;
        this.estadosService = estadosService;
        this.historiaRepo = historiaRepo;
        this.libreRepo = libreRepo;
        this.rutaService = rutaService;
    }

    @SuppressWarnings("ConvertToStringSwitch")
    public ResumenAcademico obtenerResumen(Long usuarioId, String carreraCodigo) {
        MallaCarrera malla = catalogo.obtenerMalla(carreraCodigo);
        Carrera carrera = malla.carrera();

        Map<String, String> estados = estadosService.estadosMalla(usuarioId, carreraCodigo);

        List<MateriaDetalle> todasLasMaterias = malla.semestres().stream()
            .flatMap(s -> s.materias().stream())
            .toList();

        List<MateriaDetalle> materias = todasLasMaterias.stream()
            .filter(m -> !esNivelacion(m.tipologia()))
            .toList();

        int aprobadas = 0, cursando = 0, perdidas = 0, creditosAprobados = 0;
        for (MateriaDetalle m : materias) {
            String e = estados.get(m.codigo());
            if ("APROBADA".equals(e)) {
                aprobadas++;
                creditosAprobados += m.creditos();
            } else if ("EN_CURSO".equals(e)) {
                cursando++;
            } else if ("PERDIDA".equals(e)) {
                perdidas++;
            }
        }

        // Sumar materias de Libre Elección registradas manualmente
        List<LibreEleccion> libres = libreRepo.findByUsuarioId(usuarioId);
        int creditosLibreAprobados = 0;
        int libresAprobadas = 0, libresCursando = 0;
        for (LibreEleccion le : libres) {
            if ("APROBADA".equals(le.estado())) {
                aprobadas++;
                libresAprobadas++;
                creditosLibreAprobados += le.creditos();
            } else if ("EN_CURSO".equals(le.estado())) {
                cursando++;
                libresCursando++;
            } else if ("PERDIDA".equals(le.estado())) {
                perdidas++;
            }
        }

        // Tope de créditos de libre elección que cuentan para el grado
        int topeLibre = carrera.creditosLibreEleccion() == null ? 0 : carrera.creditosLibreEleccion();
        creditosAprobados += Math.min(creditosLibreAprobados, topeLibre);

        double progreso = carrera.creditosTotales() > 0
            ? Math.min(100.0, creditosAprobados * 100.0 / carrera.creditosTotales()) : 0.0;

        Integer semestreGraduacion = rutaService.calcularRuta(usuarioId, carreraCodigo).semestreGraduacion();

        return new ResumenAcademico(
            calcularPapa(usuarioId, todasLasMaterias, libres),
            aprobadas, cursando, perdidas, creditosAprobados,
            progreso,
            semestreGraduacion,
            resumenPorTipologia(materias, estados, libresAprobadas, libresCursando));
    }

    private Double calcularPapa(Long usuarioId, List<MateriaDetalle> materiasMalla, List<LibreEleccion> libres) {
        Map<String, Integer> creditos = materiasMalla.stream()
            .filter(m -> m.creditos() > 0)
            .collect(Collectors.toMap(MateriaDetalle::codigo, MateriaDetalle::creditos, (a, b) -> a));

        double suma = 0;
        int totalCreditos = 0;

        for (HistoriaAcademica h : historiaRepo.findByUsuarioId(usuarioId)) {
            if (h.nota() == null || !creditos.containsKey(h.materiaCodigo())) continue;
            int cr = creditos.get(h.materiaCodigo());
            suma += h.nota() * cr;
            totalCreditos += cr;
        }

        for (LibreEleccion le : libres) {
            if (le.nota() == null || le.creditos() == null || le.creditos() <= 0) continue;
            suma += le.nota() * le.creditos();
            totalCreditos += le.creditos();
        }

        return totalCreditos == 0 ? null : suma / totalCreditos;
    }

    private List<ResumenTipologia> resumenPorTipologia(List<MateriaDetalle> materias,
                                                       Map<String, String> estados,
                                                       int libresAprobadas,
                                                       int libresCursando) {
        Map<String, List<MateriaDetalle>> porTipologia = materias.stream()
            .collect(Collectors.groupingBy(
                m -> m.tipologia() == null ? "SIN_TIPOLOGIA" : m.tipologia(),
                TreeMap::new, Collectors.toList()));

        List<ResumenTipologia> resultado = new ArrayList<>();
        porTipologia.forEach((tip, lista) -> {
            int apr = 0, cur = 0;
            for (MateriaDetalle m : lista) {
                String e = estados.get(m.codigo());
                if ("APROBADA".equals(e)) apr++;
                else if ("EN_CURSO".equals(e)) cur++;
            }
            resultado.add(new ResumenTipologia(tip, lista.size(), apr,
                lista.size() - apr - cur, cur));
        });

        if (libresAprobadas > 0 || libresCursando > 0) {
            resultado.add(new ResumenTipologia("L", libresAprobadas + libresCursando,
                libresAprobadas, 0, libresCursando));
        }
        return resultado;
    }

    private boolean esNivelacion(String tipologia) {
        if (tipologia == null) return false;
        String t = Normalizer.normalize(tipologia, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .trim()
            .toUpperCase(Locale.ROOT);
        return t.contains("P");
    }
}