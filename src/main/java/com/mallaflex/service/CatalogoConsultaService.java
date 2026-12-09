package com.mallaflex.service;
  import java.util.List;
  import java.util.Map;
  import java.util.TreeMap;
  import java.util.stream.Collectors;

  import org.springframework.stereotype.Service;

  import com.mallaflex.entity.Carrera;
  import com.mallaflex.entity.MallaCarrera;
  import com.mallaflex.entity.MallaSemestre;
import com.mallaflex.entity.Materia;
import com.mallaflex.entity.MateriaDetalle;
import com.mallaflex.entity.MateriaMalla;
import com.mallaflex.exception.RecursoNoEncontradoException;
import com.mallaflex.repository.CarreraRepository;
import com.mallaflex.repository.MallaRepository;
import com.mallaflex.repository.MateriaRepository;


@Service 
  public class CatalogoConsultaService {
   
    private final CarreraRepository carreraRepo;
    private final MateriaRepository materiaRepo;
    private final MallaRepository mallaRepo;


    public CatalogoConsultaService(CarreraRepository carreraRepo,
                                   MateriaRepository materiaRepo,
                                   MallaRepository mallaRepo ) {
        this.carreraRepo = carreraRepo;
        this.materiaRepo = materiaRepo;
        this.mallaRepo = mallaRepo;
    
    }

    public List<Carrera> listarCarreras() {
    return carreraRepo.findAll();
}

public Map<String, Integer> contarMateriasPorCarrera() {
    return carreraRepo.findAll().stream()
        .collect(Collectors.toMap(
            Carrera::codigo,
            c -> mallaRepo.findMateriasByCarrera(c.codigo()).size()));
}

public Carrera obtenerCarrera(String codigo) {
    return carreraRepo.findById(codigo)
        .orElseThrow(() -> new RecursoNoEncontradoException(
            "Carrera no encontrada: " + codigo));
}

public List<Materia> listarMaterias() {
    return materiaRepo.findAll();
}

public Materia obtenerMateriaBasica(String codigo) {
    return materiaRepo.findById(codigo)
        .orElseThrow(() -> new RecursoNoEncontradoException(
            "Materia no encontrada: " + codigo));
}

public List<String> obtenerPrerrequisitos(String carreraCodigo, String materiaCodigo) {
    obtenerMateriaBasica(materiaCodigo); 
    return materiaRepo.findPrerrequisitosByMateria(carreraCodigo, materiaCodigo);
}

public List<String> obtenerCorrequisitos(String carreraCodigo, String materiaCodigo) {
    obtenerMateriaBasica(materiaCodigo); 
    return materiaRepo.findCorrequisitosByMateria(carreraCodigo, materiaCodigo);
}

private MateriaDetalle construirDetalle(String carreraCodigo, MateriaMalla m) {
    return new MateriaDetalle(
        m.codigo(), m.nombre(), m.creditos(), m.tipologia(),
        m.semestreSugerido(), m.requiereMallaCompleta(),
        materiaRepo.findPrerrequisitosByMateria(carreraCodigo, m.codigo()),
        materiaRepo.findCorrequisitosByMateria(carreraCodigo, m.codigo()));
}

public MallaCarrera obtenerMalla(String carreraCodigo) {
    Carrera carrera = obtenerCarrera(carreraCodigo);   // valida que exista

    Map<Integer, List<MateriaDetalle>> porSemestre =
        mallaRepo.findMateriasByCarrera(carreraCodigo).stream()
            .map(m -> construirDetalle(carreraCodigo, m))
            .collect(Collectors.groupingBy(
                d -> d.semestreSugerido() == null ? 0 : d.semestreSugerido(),
                TreeMap::new,
                Collectors.toList()));

    List<MallaSemestre> semestres = porSemestre.entrySet().stream()
        .map(e -> new MallaSemestre(
            e.getKey(),
            e.getValue().stream().mapToInt(MateriaDetalle::creditos).sum(),
            e.getValue()))
        .toList();

    int total = semestres.stream().mapToInt(MallaSemestre::creditos).sum();

    return new MallaCarrera(carrera, total, semestres);
}

public MateriaDetalle obtenerMateria(String carreraCodigo, String materiaCodigo) {
    obtenerCarrera(carreraCodigo);
    return mallaRepo.findMateriasByCarrera(carreraCodigo).stream()
        .filter(m -> m.codigo().equals(materiaCodigo))
        .findFirst()
        .map(m -> construirDetalle(carreraCodigo, m))
        .orElseThrow(() -> new RecursoNoEncontradoException(
            "La materia " + materiaCodigo + " no está en la carrera " + carreraCodigo));
}
}
