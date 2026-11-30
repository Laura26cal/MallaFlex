INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2542', 'Ingeniería Civil', '2542', 180, 10, 36);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000002',             'Lecto - Escritura', 4),
  ('1000001',             'Matemática Básica', 4),
  ('1000044',             'Inglés I', 3),
  ('1000045',             'Inglés II', 3),
  ('1000046',             'Inglés III', 3),
  ('1000047',             'Inglés IV', 3),
-- Primer semestre
  ('1000011',             'Fundamentos de Ecología', 3),
  ('1000004',             'Cálculo Diferencial', 4),
  ('1000024',             'Principios de Química', 3),
  ('2015711',             'Dibujo Básico', 3),
  ('2026186',             'Introducción a la Ingeniería Civil', 3),
-- Segundo semestre
  ('1000003',             'Álgebra Lineal', 4),
  ('1000005',             'Cálculo Integral', 4),
  ('1000019',             'Fundamentos de Mecánica', 4),
  ('2026134',             'Estática', 3),
  ('OPT-HERR-A-CIV',      'Herramientas de Ingeniería "A"', 3),
-- Tercer semestre
  ('1000006',             'Cálculo en Varias Variables', 4),
  ('1000013',             'Probabilidad y Estadística Fundamental', 3),
  ('2015948',             'Dinámica', 4),
  ('2015958',             'Geomática Básica', 3),
  ('2015703',             'Ingeniería Económica', 3),
-- Cuarto semestre
  ('1000007',             'Ecuaciones Diferenciales', 4),
  ('2015968',             'Mecánica de Sólidos', 4),
  ('2015956',             'Geología', 3),
  ('2015957',             'Geomática Aplicada', 3),
-- Quinto semestre
  ('2015966',             'Mecánica de Fluidos', 4),
  ('2015965',             'Materiales para Construcción', 4),
  ('OPT-HERR-B-CIV',      'Herramientas de Ingeniería "B"', 3),
-- Sexto semestre
  ('2015961',             'Hidráulica Básica', 4),
  ('2015978',             'Hidrología', 3),
  ('2015941',             'Análisis Estructural Básico', 3),
  ('2015969',             'Mecánica de Suelos', 3),
  ('2026138',             'Ingeniería de Transporte', 3),
  ('OPT-ELEC-TEC-CIV',    'Electiva Técnica (Ingeniería Civil)', 3),
-- Septimo semestre
  ('2015954',             'Estructuras Hidráulicas', 3),
  ('2015938',             'Acueductos', 3),
  ('2015940',             'Análisis Estructural Aplicado', 3),
  ('2015959',             'Geotecnia', 3),
  ('2015963',             'Ingeniería de Tránsito', 3),
-- Octavo semestre
  ('2015973',             'Saneamiento Ambiental', 3),
  ('2015939',             'Alcantarillados', 3),
  ('2015950',             'Diseño Estructural', 3),
  ('2015971',             'Pavimentos', 3),
  ('2015949',             'Diseño Geométrico de Vías', 3),
-- Noveno semestre
  ('2015955',             'Fundamentos de Construcción', 3),
  ('2026135',             'Ingeniería Civil Sostenible', 3),
  ('2015972',             'Preparación y Evaluación de Proyectos de Infraestructura', 3),
-- Decimo semestre
  ('OPT-CONST-OBRAS-CIV', 'Construcción de Obras Civiles', 3),
  ('2015296',             'Trabajo de Grado (Ingeniería Civil)', 6),

-- Optativas
  ('2015734',             'Programación de Computadores', 3),
  ('2016375',             'Programación Orientada a Objetos', 3),
  ('2025971',             'Optimización', 3),
  ('2025970',             'Modelos y Simulación', 3),
  ('2017293',             'Modelación Matemática', 3),
  ('2015942',             'Aplicación de Elementos Finitos', 3),
  ('2015970',             'Métodos Numéricos', 3),
  ('2022761',             'SIG para Ingeniería Civil', 3),
  ('2015977',             'Transporte Sostenible', 3),
  ('2026136',             'Tecnología del Concreto', 3),
  ('2015975',             'Taller de Experimentación y Modelación', 3),
  ('2024045',             'Taller de Proyectos Interdisciplinarios', 3),
  ('2026137',             'Pacificación del Tráfico', 3),
  ('2015952',             'Métodos Numéricos en Ingeniería Civil', 3),
  ('2015967',             'Mecánica de Rocas', 3),
  ('2022760',             'Gestión en Construcción', 3),
  ('2015299',             'Colombia Contemporánea', 3),
  ('2026183',             'Análisis de Incertidumbre en Ingeniería Civil', 3),
  ('2015943',             'Construcción de Edificaciones', 3),
  ('2015944',             'Construcción de Infraestructura Vial', 3),
  ('2015945',             'Construcción de Obras Fluviales y Litorales', 3),
  ('2015297',             'Trabajo de Grado - Asignaturas de Posgrado', 6),
  ('2015298',             'Trabajo de Grado - Prácticas de Extensión', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2542', '1000002',             'P', 1),
  ('2542', '1000001',             'P', 1),
  ('2542', '1000044',             'P', 1),
  ('2542', '1000045',             'P', 2),
  ('2542', '1000046',             'P', 3),
  ('2542', '1000047',             'P', 4),
-- Primer semestre
  ('2542', '1000011',             'B', 1),
  ('2542', '1000004',             'B', 1),
  ('2542', '1000024',             'B', 1),
  ('2542', '2015711',             'B', 1),
  ('2542', '2026186',             'C', 1),
-- Segundo semestre
  ('2542', '1000003',             'B', 2),
  ('2542', '1000005',             'B', 2),
  ('2542', '1000019',             'B', 2),
  ('2542', '2026134',             'C', 2),
  ('2542', 'OPT-HERR-A-CIV',      'B', 2),
-- Tercer semestre
  ('2542', '1000006',             'B', 3),
  ('2542', '1000013',             'B', 3),
  ('2542', '2015948',             'C', 3),
  ('2542', '2015958',             'C', 3),
  ('2542', '2015703',             'B', 3),
-- Cuarto semestre
  ('2542', '1000007',             'B', 4),
  ('2542', '2015968',             'C', 4),
  ('2542', '2015956',             'C', 4),
  ('2542', '2015957',             'C', 4),
-- Quinto semestre
  ('2542', '2015966',             'C', 5),
  ('2542', '2015965',             'C', 5),
  ('2542', 'OPT-HERR-B-CIV',      'B', 5),
-- Sexto semestre
  ('2542', '2015961',             'C', 6),
  ('2542', '2015978',             'C', 6),
  ('2542', '2015941',             'C', 6),
  ('2542', '2015969',             'C', 6),
  ('2542', '2026138',             'C', 6),
  ('2542', 'OPT-ELEC-TEC-CIV',    'C', 6),
-- Septimo semestre
  ('2542', '2015954',             'C', 7),
  ('2542', '2015938',             'C', 7),
  ('2542', '2015940',             'C', 7),
  ('2542', '2015959',             'C', 7),
  ('2542', '2015963',             'C', 7),
-- Octavo semestre
  ('2542', '2015973',             'C', 8),
  ('2542', '2015939',             'C', 8),
  ('2542', '2015950',             'C', 8),
  ('2542', '2015971',             'C', 8),
  ('2542', '2015949',             'C', 8),
-- Noveno semestre
  ('2542', '2015955',             'C', 9),
  ('2542', '2026135',             'C', 9),
  ('2542', '2015972',             'B', 9),
-- Decimo semestre
  ('2542', 'OPT-CONST-OBRAS-CIV', 'C', 10);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2542', '2015296', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('1000003',             '1000004'),
  ('1000005',             '1000004'),
  ('1000019',             '1000004'),
  ('2026134',             '1000003'),
  ('2026134',             '1000019'),
-- Tercer semestre
  ('1000006',             '1000005'),
  ('1000013',             '1000004'),
  ('2015948',             '2026134'),
  ('2015958',             '2015711'),
  ('2015958',             '2026186'),
  ('2015703',             '1000005'),
-- Cuarto semestre
  ('1000007',             '1000003'),
  ('1000007',             '1000005'),
  ('2015968',             '1000006'),
  ('2015968',             '2026134'),
  ('2015956',             '2015958'),
  ('2015957',             '2015958'),
-- Quinto semestre
  ('2015966',             '1000006'),
  ('2015966',             '1000007'),
  ('2015966',             '2026134'),
  ('2015965',             '1000024'),
  ('2015965',             '2015956'),
-- Sexto semestre
  ('2015961',             '2015966'),
  ('2015978',             '1000013'),
  ('2015978',             '2015966'),
  ('2015941',             '2015968'),
  ('2015969',             '2015968'),
  ('2026138',             '1000011'),
  ('2026138',             '1000003'),
-- Septimo semestre
  ('2015954',             '2015961'),
  ('2015938',             '2015961'),
  ('2015940',             '2015948'),
  ('2015940',             '2015941'),
  ('2015959',             '2015969'),
  ('2015963',             '2026138'),
-- Octavo semestre
  ('2015973',             '1000011'),
  ('2015973',             '2015938'),
  ('2015939',             '2015978'),
  ('2015939',             '2015938'),
  ('2015950',             '2015965'),
  ('2015950',             '2015940'),
  ('2015971',             '2015965'),
  ('2015971',             '2015959'),
  ('2015949',             '2015957'),
  ('2015949',             '2015963'),
-- Noveno semestre
  ('2015972',             '2026138'),
-- Decimo semestre
  ('OPT-CONST-OBRAS-CIV', '2015955'),
  
-- Prerrequisitos de opciones de Herramientas de Ingenieria
  ('2016375',             '2015734'),
  ('2025971',             '2025970'),
  ('2025970',             '1000006'),
  ('2025970',             '1000007'),
  ('2017293',             '1000007'),
  ('2015942',             '1000007'),
  ('2015970',             '1000007'),
  ('2022761',             '2015957');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Segundo semestre
  ('OPT-HERR-A-CIV',      '2015734'),
  ('OPT-HERR-A-CIV',      '2016375'),
  ('OPT-HERR-A-CIV',      '2025971'),
  ('OPT-HERR-A-CIV',      '2025970'),
  ('OPT-HERR-A-CIV',      '2017293'),
  ('OPT-HERR-A-CIV',      '2015942'),
  ('OPT-HERR-A-CIV',      '2015970'),
  ('OPT-HERR-A-CIV',      '2022761'),
-- Quinto semestre
  ('OPT-HERR-B-CIV',      '2015734'),
  ('OPT-HERR-B-CIV',      '2016375'),
  ('OPT-HERR-B-CIV',      '2025971'),
  ('OPT-HERR-B-CIV',      '2025970'),
  ('OPT-HERR-B-CIV',      '2017293'),
  ('OPT-HERR-B-CIV',      '2015942'),
  ('OPT-HERR-B-CIV',      '2015970'),
  ('OPT-HERR-B-CIV',      '2022761'),
-- Sexto semestre
  ('OPT-ELEC-TEC-CIV',    '2015977'),
  ('OPT-ELEC-TEC-CIV',    '2026136'),
  ('OPT-ELEC-TEC-CIV',    '2015975'),
  ('OPT-ELEC-TEC-CIV',    '2024045'),
  ('OPT-ELEC-TEC-CIV',    '2026137'),
  ('OPT-ELEC-TEC-CIV',    '2015952'),
  ('OPT-ELEC-TEC-CIV',    '2015967'),
  ('OPT-ELEC-TEC-CIV',    '2022760'),
  ('OPT-ELEC-TEC-CIV',    '2015299'),
  ('OPT-ELEC-TEC-CIV',    '2026183'),
-- Decimo semestre
  ('OPT-CONST-OBRAS-CIV', '2015943'),
  ('OPT-CONST-OBRAS-CIV', '2015944'),
  ('OPT-CONST-OBRAS-CIV', '2015945'),
  ('2015296',             '2015297'),
  ('2015296',             '2015298');