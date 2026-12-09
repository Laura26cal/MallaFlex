INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2541', 'Ingeniería Agrícola', '2541', 180, 10, 36);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000001',   'Matemáticas básicas', 4),
  ('1000002',   'Lecto-escritura', 4),
  ('1000044',   'Inglés I', 3),
  ('1000045',   'Inglés II', 3),
  ('1000046',   'Inglés III', 3),
  ('1000047',   'Inglés IV', 3),
-- Primer semestre
  ('2016635',   'Introducción a la ingeniería agrícola', 3),
  ('1000004',   'Cálculo diferencial', 4),
  ('1000024',   'Principios de química', 3),
  ('1000009',   'Biología general', 3),
  ('2015711',   'Dibujo básico', 3),
-- Segundo semestre
  ('1000003',   'Álgebra lineal', 4),
  ('1000005',   'Cálculo integral', 4),
  ('1000019',   'Fundamentos de mecánica', 4),
  ('2015734',   'Programación de computadores', 3),
-- Tercer semestre
  ('1000006',   'Cálculo en varias variables', 4),
  ('1000013',   'Probabilidad y estadística fundamental', 3),
  ('2026134',   'Estática', 3),
  ('2015958',   'Geomática básica', 4),
-- Cuarto semestre
  ('1000007',   'Ecuaciones diferenciales', 4),
  ('2017538',   'Fisiología vegetal', 4),
  ('2016632',   'Suelos agrícolas', 3),
  ('2015703',   'Ingeniería económica', 3),
-- Quinto semestre
  ('2015966',        'Mecánica de fluidos', 4),
  ('OPT-FISICA-AGR', 'Optativa - Física', 4),
  ('2015968',        'Mecánica de sólidos', 4),
  ('2015741',        'Termodinámica', 3),
  ('OPT-HERR-INF',   'Optativa - Herramientas informáticas y métodos numéricos', 3),
-- Sexto semestre
  ('2015961',   'Hidráulica básica', 4),
  ('2015969',   'Mecánica de suelos', 3),
  ('2015941',   'Análisis estructural básico', 3),
  ('2016631',   'Elementos de máquinas agrícolas', 3),
  ('2016643',   'Transferencia de calor y masa', 3),
-- Septimo semestre
  ('2016634',   'Ingeniería de riegos', 3),
  ('2015978',   'Hidrología', 3),
  ('2016627',   'Diseño de estructuras en concreto', 3),
  ('2016633',   'Fuentes de potencia en la agricultura', 3),
  ('2016638',   'Poscosecha de frutas y hortalizas', 3),
-- Octavo semestre
  ('2016628',       'Diseño de sistemas de riego', 3),
  ('2016629',       'Drenaje de tierras agrícolas', 3),
  ('OPT-CONST-RUR', 'Optativa - Construcciones rurales', 3),
  ('2016636',       'Máquinas agrícolas', 3),
  ('2016639',       'Poscosecha de granos y semillas', 3),
  ('2015702',       'Gerencia y gestión de proyectos', 3),
-- Noveno semestre
  ('2016630',      'Electrotecnia', 3),
  ('2024045',      'Taller de proyectos interdisciplinarios', 3),
  ('OPT-ECON-AGR', 'Optativa - Ciencias económicas y administrativas', 3),
-- Decimo semestre
  ('2016626',           'Control en biosistemas', 3),
  ('TRABAJO-GRADO-AGR', 'Optativa - Trabajo de grado (Ingeniería Agrícola)', 6),

--OPTATIVAS

  ('1000017',   'Fundamentos de electricidad y magnetismo', 4),
  ('1000020',   'Fundamentos de oscilaciones, ondas y óptica', 4),
  ('2016375',   'Programación orientada a objetos', 3),
  ('2015970',   'Métodos numéricos', 3),
  ('2017293',   'Modelación matemática', 3),
  ('2015942',   'Aplicación de elementos finitos', 3),
  ('2025970',   'Modelos y simulación', 3),
  ('2016625',   'Construcciones rurales: Manejo ambiental', 3),
  ('2023219',   'Construcciones rurales: Materiales y administración de obra', 3),
  ('2015698',   'Administración de empresas', 3),
  ('2015699',   'Administración de mercados', 3),
  ('2015694',   'Derecho laboral', 3),
  ('2016592',   'Economía general', 3),
  ('2016741',   'Finanzas', 3),
  ('2016587',   'Competitividad, productividad y benchmarking', 3),
  ('2015695',   'Diseño, gestión y evaluación de proyectos', 3),
  ('2015700',   'Fundamentos de contabilidad financiera', 3),
  ('2015701',   'Gerencia de recursos humanos', 3),
  ('2016597',   'Gerencia y planeación estratégica', 3),
  ('2016598',   'Gestión ambiental empresarial', 3),
  ('2016602',   'Investigación de mercados', 3),
  ('2015704',   'Mercadeo internacional', 3),
  ('2016046',   'Mercados I', 4),
  ('2016056',   'Teoría de la decisión', 4),
  ('2016609',   'Seguridad industrial', 3),
  ('2016610',   'Sistemas de costos', 4),
  ('2015372',   'Trabajo de grado', 6),
  ('2015373',   'Trabajo de grado - Asignaturas de posgrado', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2541', '1000001', 'P', 1),
  ('2541', '1000002', 'P', 1),
  ('2541', '1000044', 'P', 1),
  ('2541', '1000045', 'P', 2),
  ('2541', '1000046', 'P', 3),
  ('2541', '1000047', 'P', 4),
-- Primer semestre
  ('2541', '2016635', 'C', 1),
  ('2541', '1000004', 'B', 1),
  ('2541', '1000024', 'B', 1),
  ('2541', '1000009', 'B', 1),
  ('2541', '2015711', 'B', 1),
-- Segundo semestre
  ('2541', '1000003', 'B', 2),
  ('2541', '1000005', 'B', 2),
  ('2541', '1000019', 'B', 2),
  ('2541', '2015734', 'B', 2),
-- Tercer semestre
  ('2541', '1000006', 'B', 3),
  ('2541', '1000013', 'B', 3),
  ('2541', '2026134', 'C', 3),
  ('2541', '2015958', 'C', 3),
-- Cuarto semestre
  ('2541', '1000007', 'B', 4),
  ('2541', '2017538', 'B', 4),
  ('2541', '2016632', 'C', 4),
  ('2541', '2015703', 'B', 4),
-- Quinto semestre
  ('2541', '2015966',        'C', 5),
  ('2541', 'OPT-FISICA-AGR', 'B', 5),
  ('2541', '2015968',        'C', 5),
  ('2541', '2015741',        'C', 5),
  ('2541', 'OPT-HERR-INF',   'B', 5),
-- Sexto semestre
  ('2541', '2015961', 'C', 6),
  ('2541', '2015969', 'C', 6),
  ('2541', '2015941', 'C', 6),
  ('2541', '2016631', 'C', 6),
  ('2541', '2016643', 'C', 6),
-- Septimo semestre
  ('2541', '2016634', 'C', 7),
  ('2541', '2015978', 'C', 7),
  ('2541', '2016627', 'C', 7),
  ('2541', '2016633', 'C', 7),
  ('2541', '2016638', 'C', 7),
-- Octavo semestre
  ('2541', '2016628',       'C', 8),
  ('2541', '2016629',       'C', 8),
  ('2541', 'OPT-CONST-RUR', 'C', 8),
  ('2541', '2016636',       'C', 8),
  ('2541', '2016639',       'C', 8),
  ('2541', '2015702',       'B', 8),
-- Noveno semestre
  ('2541', '2016630',      'C', 9),
  ('2541', '2024045',      'C', 9),
  ('2541', 'OPT-ECON-AGR', 'B', 9),
-- Decimo semestre
  ('2541', '2016626', 'C', 10);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
  ('2541', 'TRABAJO-GRADO-AGR', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('2541', '1000003', '1000004'),
  ('2541', '1000005', '1000004'),
  ('2541', '1000019', '1000004'),
  ('2541', '2015734', '2015711'),
-- Tercer semestre
  ('2541', '1000006', '1000003'),
  ('2541', '1000006', '1000005'),
  ('2541', '1000013', '1000005'),
  ('2541', '2026134', '1000019'),
  ('2541', '2015958', '2016635'),
  ('2541', '2015958', '2015711'),
-- Cuarto semestre
  ('2541', '1000007', '1000003'),
  ('2541', '1000007', '1000006'),
  ('2541', '2017538', '1000024'),
  ('2541', '2017538', '1000009'),
  ('2541', '2016632', '1000024'),
  ('2541', '2016632', '1000009'),
  ('2541', '2015703', '1000006'),
-- Quinto semestre
  ('2541', '2015966', '1000007'),
  ('2541', '2015966', '2026134'),
  ('2541', 'OPT-FISICA-AGR', '1000005'),
  ('2541', 'OPT-FISICA-AGR', '1000019'),
  ('2541', '2015968', '1000007'),
  ('2541', '2015968', '2026134'),
  ('2541', '2015741', '1000005'),
  ('2541', '2015741', '1000024'),
  ('2541', 'OPT-HERR-INF', '1000003'),
  ('2541', 'OPT-HERR-INF', '2015734'),
-- Sexto semestre
  ('2541', '2015961', '2015966'),
  ('2541', '2015969', '2016632'),
  ('2541', '2015969', '2015968'),
  ('2541', '2015941', '2015968'),
  ('2541', '2016631', '2015968'),
  ('2541', '2016643', '2015741'),
  ('2541', '2016643', '1000007'),
-- Septimo semestre
  ('2541', '2016634', '2015961'),
  ('2541', '2016634', '2016632'),
  ('2541', '2015978', '2015958'),
  ('2541', '2015978', '2015966'),
  ('2541', '2015978', '1000013'),
  ('2541', '2016627', '2015941'),
  ('2541', '2016633', '2015741'),
  ('2541', '2016638', '2017538'),
  ('2541', '2016638', '2016643'),
-- Octavo semestre
  ('2541', '2016628', '2016634'),
  ('2541', '2016629', '2016634'),
  ('2541', '2016629', '2015978'),
  ('2541', 'OPT-CONST-RUR', '2016627'),
  ('2541', '2016636', '2016631'),
  ('2541', '2016636', '2016633'),
  ('2541', '2016639', '2016638'),
  ('2541', '2015702', '2015703'),
-- Noveno semestre
  ('2541', '2016630', 'OPT-FISICA-AGR'),
  ('2541', '2024045', '2015702'),
  ('2541', 'OPT-ECON-AGR', '2015702'),
-- Decimo semestre
  ('2541', '2016626', '2016630');

-- Optativas en opcion
INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES

  ('OPT-FISICA-AGR', '1000017'),
  ('OPT-FISICA-AGR', '1000020'),
  ('OPT-HERR-INF', '2016375'),
  ('OPT-HERR-INF', '2015970'),
  ('OPT-HERR-INF', '2017293'),
  ('OPT-HERR-INF', '2015942'),
  ('OPT-HERR-INF', '2025970'),
  ('OPT-CONST-RUR', '2016625'),
  ('OPT-CONST-RUR', '2023219'),
  ('OPT-ECON-AGR', '2015698'),
  ('OPT-ECON-AGR', '2015699'),
  ('OPT-ECON-AGR', '2015694'),
  ('OPT-ECON-AGR', '2016592'),
  ('OPT-ECON-AGR', '2016741'),
  ('OPT-ECON-AGR', '2016587'),
  ('OPT-ECON-AGR', '2015695'),
  ('OPT-ECON-AGR', '2015700'),
  ('OPT-ECON-AGR', '2015701'),
  ('OPT-ECON-AGR', '2016597'),
  ('OPT-ECON-AGR', '2016598'),
  ('OPT-ECON-AGR', '2016602'),
  ('OPT-ECON-AGR', '2015704'),
  ('OPT-ECON-AGR', '2016046'),
  ('OPT-ECON-AGR', '2016056'),
  ('OPT-ECON-AGR', '2016609'),
  ('OPT-ECON-AGR', '2016610'),
  ('TRABAJO-GRADO-AGR', '2015372'),
  ('TRABAJO-GRADO-AGR', '2015373');