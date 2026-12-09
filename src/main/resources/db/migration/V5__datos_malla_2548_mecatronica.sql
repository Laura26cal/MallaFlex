INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2548', 'Ingeniería Mecatrónica', '2548', 179, 10, 36);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000044',           'Inglés I', 3),
  ('1000045',           'Inglés II', 3),
  ('1000046',           'Inglés III', 3),
  ('1000047',           'Inglés IV', 3),
-- Primer semestre
  ('1000004',           'Cálculo diferencial', 4),
  ('2015734',           'Programación de computadores', 3),
  ('2016509',           'Taller de ingeniería electrónica', 2),
  ('2017265',           'Ingeniería y desarrollo sostenible', 3),
  ('2015711',           'Dibujo básico', 3),
-- Segundo semestre
  ('1000005',           'Cálculo integral', 4),
  ('1000003',           'Álgebra lineal', 4),
  ('1000019',           'Fundamentos de mecánica', 4),
  ('2017278',           'Tecnología mecánica básica', 3),
-- Tercer semestre
  ('1000006',           'Cálculo en varias variables', 4),
  ('1000013',           'Probabilidad y estadística fundamental', 3),
  ('1000017',           'Fundamentos de electricidad y magnetismo', 4),
  ('2016489',           'Circuitos eléctricos I', 3),
  ('2016640',           'Principios de estática', 3),
  ('1000024',           'Principios de química', 3),
-- Cuarto semestre
  ('1000007',           'Ecuaciones diferenciales', 4),
  ('2016375',           'Programación orientada a objetos', 3),
  ('2016495',           'Electrónica análoga I', 4),
  ('2017271',           'Principios de dinámica', 3),
-- Quinto semestre
  ('2015159',           'Variable compleja', 4),
  ('OPT-FISICA-MEC',    'Optativa - Física', 3),
  ('2016506',           'Señales y sistemas I', 4),
  ('2016699',           'Estructuras de datos', 3),
  ('2017277',           'Resistencia de materiales', 3),
  ('2017256',           'Ciencia e ingeniería de materiales', 3),
-- Sexto semestre
  ('2015703',           'Ingeniería económica', 3),
  ('2016507',           'Señales y sistemas II', 4),
  ('2016498',           'Electrónica digital I', 4),
  ('2024045',           'Taller de proyectos interdisciplinarios', 3),
  ('2017282',           'Diseño mecatrónico', 3),
  ('2017273',           'Optativa - Procesos de manufactura', 3),
-- Septimo semestre
  ('OPT-ECON-MEC',      'Optativa - Ciencias económicas y administrativas', 3),
  ('2016493',           'Control', 4),
  ('2017287',           'Sensores y actuadores', 4),
  ('2025967',           'Redes de computadores', 3),
  ('2016753',           'Microcontroladores I', 3),
  ('OPT-HERR-MEC',      'Optativa - Herramientas para ingeniería', 3),
-- Octavo semestre
  ('2017770',           'Robótica', 3),
  ('OPT-CTRL-MEC',      'Optativa - Herramientas para automatización de procesos', 3),
  ('2017288',           'Servomecanismos', 3),
-- Noveno semestre
  ('2017275',           'Proyecto aplicado de ingeniería', 4),
  ('2017280',           'Automatización de procesos de manufactura', 3),
-- Decimo semestre
  ('TRABAJO-GRADO-MEC', 'Trabajo de grado (Ingeniería Mecatrónica)', 6),

-- Optativas

  ('1000020',           'Fundamentos de oscilaciones, ondas y óptica', 4),
  ('1000018',           'Fundamentos de física moderna', 3),
  ('2017272',           'Procesos de manufactura I', 3),
  ('2017274',           'Procesos de manufactura II', 3),
  ('2015702',           'Gerencia y gestión de proyectos', 3),
  ('2015698',           'Administración de empresas', 3),
  ('2016592',           'Economía general', 3),
  ('2016741',           'Finanzas', 3),
  ('2016610',           'Sistemas de costos', 4),
  ('2015970',           'Métodos numéricos', 3),
  ('2025970',           'Modelos y simulación', 3),
  ('2015942',           'Aplicación de elementos finitos', 3),
  ('2025971',           'Optimización', 3),
  ('2017260',           'Control digital', 3),
  ('2017261',           'Control inteligente', 3),
  ('2017267',           'Instrumentación industrial', 3),
  ('2017289',           'Visión artificial', 3),
  ('2015372',           'Trabajo de grado - Trabajos investigativos', 6),
  ('2025973',           'Trabajo de grado - Práctica de extensión', 6),
  ('2015373',           'Trabajo de grado - Asignaturas de posgrado', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2548', '1000044',        'P', 1),
  ('2548', '1000045',        'P', 2),
  ('2548', '1000046',        'P', 3),
  ('2548', '1000047',        'P', 4),
-- Primer semestre
  ('2548', '1000004',        'B', 1),
  ('2548', '2015734',        'B', 1),
  ('2548', '2016509',        'C', 1),
  ('2548', '2017265',        'C', 1),
  ('2548', '2015711',        'B', 1),
-- Segundo semestre
  ('2548', '1000005',        'B', 2),
  ('2548', '1000003',        'B', 2),
  ('2548', '1000019',        'B', 2),
  ('2548', '2017278',        'C', 2),
-- Tercer semestre
  ('2548', '1000006',        'B', 3),
  ('2548', '1000013',        'B', 3),
  ('2548', '1000017',        'B', 3),
  ('2548', '2016489',        'C', 3),
  ('2548', '2016640',        'C', 3),
  ('2548', '1000024',        'B', 3),
-- Cuarto semestre
  ('2548', '1000007',        'B', 4),
  ('2548', '2016375',        'C', 4),
  ('2548', '2016495',        'C', 4),
  ('2548', '2017271',        'C', 4),
-- Quinto semestre
  ('2548', '2015159',        'B', 5),
  ('2548', 'OPT-FISICA-MEC', 'B', 5),
  ('2548', '2016506',        'C', 5),
  ('2548', '2016699',        'C', 5),
  ('2548', '2017277',        'C', 5),
  ('2548', '2017256',        'C', 5),
-- Sexto semestre
  ('2548', '2015703',        'B', 6),
  ('2548', '2016507',        'C', 6),
  ('2548', '2016498',        'C', 6),
  ('2548', '2024045',        'C', 6),
  ('2548', '2017282',        'C', 6),
  ('2548', '2017273',        'C', 6),
-- Septimo semestre
  ('2548', 'OPT-ECON-MEC',   'B', 7),
  ('2548', '2016493',        'C', 7),
  ('2548', '2017287',        'C', 7),
  ('2548', '2025967',        'C', 7),
  ('2548', '2016753',        'C', 7),
  ('2548', 'OPT-HERR-MEC',   'B', 7),
-- Octavo semestre
  ('2548', '2017770',        'C', 8),
  ('2548', 'OPT-CTRL-MEC',   'C', 8),
  ('2548', '2017288',        'C', 8),
-- Noveno semestre
  ('2548', '2017275',        'C', 9),
  ('2548', '2017280',        'C', 9);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2548', 'TRABAJO-GRADO-MEC', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('2548', '1000005', '1000004'),
  ('2548', '1000003', '1000004'),
  ('2548', '1000019', '1000004'),
  ('2548', '2017278', '2015711'),
-- Tercer semestre
  ('2548', '1000006', '1000005'),
  ('2548', '1000006', '1000003'),
  ('2548', '1000013', '1000005'),
  ('2548', '1000017', '1000005'),
  ('2548', '1000017', '1000019'),
  ('2548', '2016489', '1000005'),
  ('2548', '2016489', '2016509'),
  ('2548', '2016640', '1000005'),
  ('2548', '2016640', '1000019'),
-- Cuarto semestre
  ('2548', '1000007', '1000005'),
  ('2548', '1000007', '1000003'),
  ('2548', '2016375', '2015734'),
  ('2548', '2016495', '2016489'),
  ('2548', '2017271', '2016640'),
-- Quinto semestre
  ('2548', '2015159', '1000006'),
  ('2548', 'OPT-FISICA-MEC', '1000005'),
  ('2548', 'OPT-FISICA-MEC', '1000019'),
  ('2548', '2016506', '1000007'),
  ('2548', '2016506', '2016489'),
  ('2548', '2016699', '2016375'),
  ('2548', '2017277', '2016640'),
  ('2548', '2017256', '1000024'),
  ('2548', '2017256', '2017278'),
-- Sexto semestre
  ('2548', '2015703', '1000006'),
  ('2548', '2016507', '2016506'),
  ('2548', '2016498', '2016489'),
  ('2548', '2024045', '2017265'),
  ('2548', '2017282', '2017271'),
  ('2548', '2017282', '2017277'),
  ('2548', '2017273', '2017256'),
-- Septimo semestre
  ('2548', 'OPT-ECON-MEC', '2015703'),
  ('2548', '2016493', '2016507'),
  ('2548', '2017287', '2016495'),
  ('2548', '2017287', '2017271'),
  ('2548', '2025967', '2016699'),
  ('2548', '2016753', '2016498'),
  ('2548', 'OPT-HERR-MEC', '1000007'),
  ('2548', 'OPT-HERR-MEC', '2016375'),
-- Octavo semestre
  ('2548', '2017770', '2016493'),
  ('2548', '2017770', '2017271'),
  ('2548', 'OPT-CTRL-MEC', '2016493'),
  ('2548', '2017288', '2016493'),
  ('2548', '2017288', '2017287'),
-- Noveno semestre
  ('2548', '2017275', '2017282'),
  ('2548', '2017275', '2016753'),
  ('2548', '2017280', '2017273'),
  ('2548', '2017280', '2016753');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Quinto semestre
  ('OPT-FISICA-MEC',    '1000020'),
  ('OPT-FISICA-MEC',    '1000018'),
-- Sexto semestre
  ('2017273',           '2017272'),
  ('2017273',           '2017274'),
-- Septimo semestre
  ('OPT-ECON-MEC',      '2015702'),
  ('OPT-ECON-MEC',      '2015698'),
  ('OPT-ECON-MEC',      '2016592'),
  ('OPT-ECON-MEC',      '2016741'),
  ('OPT-ECON-MEC',      '2016610'),
  ('OPT-HERR-MEC',      '2015970'),
  ('OPT-HERR-MEC',      '2025970'),
  ('OPT-HERR-MEC',      '2015942'),
  ('OPT-HERR-MEC',      '2025971'),
-- Octavo semestre
  ('OPT-CTRL-MEC',      '2017260'),
  ('OPT-CTRL-MEC',      '2017261'),
  ('OPT-CTRL-MEC',      '2017267'),
  ('OPT-CTRL-MEC',      '2017289'),
-- Decimo semestre
  ('TRABAJO-GRADO-MEC', '2015372'),
  ('TRABAJO-GRADO-MEC', '2025973'),
  ('TRABAJO-GRADO-MEC', '2015373');
