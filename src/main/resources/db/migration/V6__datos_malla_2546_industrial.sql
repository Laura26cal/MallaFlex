INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2546', 'Ingeniería Industrial', '2546', 168, 10, 34);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000044',           'Inglés I', 3),
  ('1000045',           'Inglés II', 3),
  ('1000046',           'Inglés III', 3),
  ('1000047',           'Inglés IV', 3),
-- Primer semestre
  ('1000004',           'Cálculo Diferencial', 4),
  ('2015811',           'Sociología Especial: Industrial y del Trabajo', 3),
  ('2026805',           'Introducción a la Ingeniería Industrial', 3),
  ('2015734',           'Programación de Computadores', 3),
-- Segundo semestre
  ('1000005',           'Cálculo Integral', 4),
  ('1000003',           'Álgebra Lineal', 4),
  ('2016615',           'Taller de Invención y Creatividad', 3),
  ('2016375',           'Programación Orientada a Objetos', 3),
-- Tercer semestre
  ('1000006',           'Cálculo en Varias Variables', 4),
  ('1000019',           'Fundamentos de Mecánica', 4),
  ('OPT-ECON-IND',      'Optativa - Economía General', 3),
  ('2026488',           'Taller de Herramientas y Problemas en Ingeniería Industrial', 3),
  ('2027877',           'Probabilidad Fundamental', 4),
-- Cuarto semestre
  ('1000007',           'Ecuaciones Diferenciales', 4),
  ('1000017',           'Fundamentos de Electricidad y Magnetismo', 4),
  ('OPT-COSTOS-IND',    'Optativa - Sistemas de Costos', 4),
  ('OPT-GEST-IND',      'Optativa - Gestión Empresarial', 3),
  ('2025993',           'Taller de Ciencia y Tecnología de Materiales', 4),
-- Quinto semestre
  ('OPT-MOD-IND',       'Optativa - Modelos y Simulación', 3),
  ('OPT-OPT-IND',       'Optativa - Optimización', 3),
  ('2025986',           'Ingeniería Económica y Análisis de Riesgo', 3),
  ('2016619',           'Taller de Procesos Químicos y Biotecnológicos', 3),
  ('2016618',           'Taller de Procesos Metalmecánicos', 3),
  ('2027878',           'Inferencia Estadística Fundamental', 4),
-- Sexto semestre
  ('2025987',           'Modelos Estocásticos para Procesos de Manufactura y Sistemas de Servicios', 3),
  ('OPT-PROY-IND',      'Optativa - Gerencia y Gestión de Proyectos', 3),
  ('OPT-FIN-IND',       'Optativa - Finanzas', 3),
  ('2016613',           'Taller de Ergonomía e Ingeniería de Métodos', 4),
  ('OPT-CAL-IND',       'Optativa - Control y Gestión de Calidad', 3),
-- Septimo semestre
  ('2025988',           'Taller de Simulación de Procesos de Manufactura y Sistemas de Servicios', 3),
  ('OPT-SIS-IND',       'Optativa - Sistemas de Información', 3),
  ('2016609',           'Seguridad Industrial', 3),
  ('2016614',           'Taller de Ingeniería de la Producción', 4),
  ('2016616',           'Taller de Metodología de la Investigación', 3),
-- Octavo semestre
  ('2016605',           'Logística', 3),
  ('OPT-TEC-IND',       'Optativa - Gestión Tecnológica', 3),
  ('OPT-RRHH-IND',      'Optativa - Gerencia de Recursos Humanos', 3),
  ('2016612',           'Taller de Diseño de Plantas', 4),
-- Decimo semestre
  ('TRABAJO-GRADO-IND', 'Trabajo de Grado (Ingeniería Industrial)', 6),

-- Optativas  
  ('2016377',           'Cálculo Diferencial en una Variable', 4),
  ('2015556',           'Cálculo Integral en una Variable', 4),
  ('2015162',           'Cálculo Vectorial', 4),
  ('2015555',           'Álgebra Lineal Básica', 4),
  ('2016342',           'Cálculo de Ecuaciones Diferenciales Ordinarias', 4),
  ('2016592',           'Economía General', 3),
  ('2016017',           'Microeconomía I', 3),
  ('2016610',           'Sistemas de Costos', 4),
  ('2016038',           'Fundamentos de Contabilidad de Gestión', 4),
  ('2026551',           'Creación y Gestión de Empresas', 3),
  ('2016007',           'Fundamentos de Administración', 4),
  ('2025970',           'Modelos y Simulación', 3),
  ('2015177',           'Modelos Matemáticos', 4),
  ('2025971',           'Optimización', 3),
  ('2015173',           'Introducción a la Optimización', 4),
  ('2015702',           'Gerencia y Gestión de Proyectos', 3),
  ('2016028',           'Diseño, Gestión y Evaluación de Proyectos', 4),
  ('2016741',           'Finanzas', 3),
  ('2016037',           'Finanzas Avanzadas', 4),
  ('2016589',           'Control y Gestión de Calidad', 3),
  ('2016316',           'Control de Calidad y Sistemas de Gestión', 3),
  ('2016317',           'Control Estadístico de Calidad', 3),
  ('2025982',           'Sistemas de Información', 3),
  ('2016053',           'Sistemas de Información Gerencial', 4),
  ('2016600',           'Gestión Tecnológica', 3),
  ('2016599',           'Gestión de la Ciencia, la Tecnología y la Innovación', 3),
  ('2015701',           'Gerencia de Recursos Humanos', 3),
  ('2016111',           'Administración de Personal I', 4),
  ('2025990',           'Trabajo de Grado - Modalidad Trabajos de Investigación', 6),
  ('2025989',           'Trabajo de Grado - Modalidad Práctica de Extensión', 6),
  ('2015321',           'Trabajo de Grado - Asignaturas de Posgrado', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2546', '1000044',        'P', 1),
  ('2546', '1000045',        'P', 2),
  ('2546', '1000046',        'P', 3),
  ('2546', '1000047',        'P', 4),
-- Primer semestre
  ('2546', '1000004',        'B', 1),
  ('2546', '2015811',        'C', 1),
  ('2546', '2026805',        'C', 1),
  ('2546', '2015734',        'B', 1),
-- Segundo semestre
  ('2546', '1000005',        'B', 2),
  ('2546', '1000003',        'B', 2),
  ('2546', '2016615',        'C', 2),
  ('2546', '2016375',        'B', 2),
-- Tercer semestre
  ('2546', '1000006',        'B', 3),
  ('2546', '1000019',        'B', 3),
  ('2546', 'OPT-ECON-IND',   'C', 3),
  ('2546', '2026488',        'C', 3),
  ('2546', '2027877',        'B', 3),
-- Cuarto semestre
  ('2546', '1000007',        'B', 4),
  ('2546', '1000017',        'B', 4),
  ('2546', 'OPT-COSTOS-IND', 'C', 4),
  ('2546', 'OPT-GEST-IND',   'C', 4),
  ('2546', '2025993',        'C', 4),
-- Quinto semestre
  ('2546', 'OPT-MOD-IND',    'C', 5),
  ('2546', 'OPT-OPT-IND',    'C', 5),
  ('2546', '2025986',        'C', 5),
  ('2546', '2016619',        'C', 5),
  ('2546', '2016618',        'C', 5),
  ('2546', '2027878',        'B', 5),
-- Sexto semestre
  ('2546', '2025987',        'C', 6),
  ('2546', 'OPT-PROY-IND',   'C', 6),
  ('2546', 'OPT-FIN-IND',    'C', 6),
  ('2546', '2016613',        'C', 6),
  ('2546', 'OPT-CAL-IND',    'C', 6),
-- Septimo semestre
  ('2546', '2025988',        'C', 7),
  ('2546', 'OPT-SIS-IND',    'C', 7),
  ('2546', '2016609',        'C', 7),
  ('2546', '2016614',        'C', 7),
  ('2546', '2016616',        'C', 7),
-- Octavo semestre
  ('2546', '2016605',        'C', 8),
  ('2546', 'OPT-TEC-IND',    'C', 8),
  ('2546', 'OPT-RRHH-IND',   'C', 8),
  ('2546', '2016612',        'C', 8);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2546', 'TRABAJO-GRADO-IND', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('2546', '1000005', '1000004'),
  ('2546', '1000003', '1000004'),
  ('2546', '2016615', '2026805'),
  ('2546', '2016375', '2015734'),
-- Tercer semestre
  ('2546', '1000006', '1000005'),
  ('2546', '1000019', '1000004'),
  ('2546', 'OPT-ECON-IND', '1000004'),
  ('2546', 'OPT-ECON-IND', '2026805'),
  ('2546', '2026488', '1000004'),
  ('2546', '2026488', '2026805'),
  ('2546', '2026488', '2016375'),
  ('2546', '2027877', '1000005'),
-- Cuarto semestre
  ('2546', '1000007', '1000005'),
  ('2546', '1000007', '1000003'),
  ('2546', '1000017', '1000019'),
  ('2546', '1000017', '1000005'),
  ('2546', 'OPT-COSTOS-IND', 'OPT-ECON-IND'),
  ('2546', 'OPT-COSTOS-IND', '2026488'),
  ('2546', 'OPT-GEST-IND', '2016615'),
  ('2546', 'OPT-GEST-IND', 'OPT-ECON-IND'),
  ('2546', '2025993', '1000019'),
-- Quinto semestre
  ('2546', 'OPT-MOD-IND', '1000007'),
  ('2546', 'OPT-MOD-IND', '1000006'),
  ('2546', 'OPT-MOD-IND', '2027877'),
  ('2546', 'OPT-MOD-IND', '2026488'),
  ('2546', 'OPT-OPT-IND', '1000006'),
  ('2546', 'OPT-OPT-IND', '1000003'),
  ('2546', '2025986', '1000006'),
  ('2546', '2025986', 'OPT-COSTOS-IND'),
  ('2546', '2016619', '2025993'),
  ('2546', '2016618', '2025993'),
  ('2546', '2027878', '2027877'),
-- Sexto semestre
  ('2546', '2025987', 'OPT-OPT-IND'),
  ('2546', '2025987', 'OPT-MOD-IND'),
  ('2546', '2025987', '2027878'),
  ('2546', 'OPT-PROY-IND', '2025986'),
  ('2546', 'OPT-FIN-IND', '2025986'),
  ('2546', '2016613', 'OPT-OPT-IND'),
  ('2546', '2016613', '2016618'),
  ('2546', 'OPT-CAL-IND', '2027878'),
  ('2546', 'OPT-CAL-IND', 'OPT-GEST-IND'),
-- Septimo semestre
  ('2546', '2025988', '2025987'),
  ('2546', 'OPT-SIS-IND', 'OPT-PROY-IND'),
  ('2546', '2016609', '1000017'),
  ('2546', '2016614', '2016613'),
  ('2546', '2016614', '2025987'),
  ('2546', '2016616', '2016615'),
  ('2546', '2016616', '2027878'),
-- Octavo semestre
  ('2546', '2016605', '2016614'),
  ('2546', '2016605', '2025988'),
  ('2546', 'OPT-TEC-IND', 'OPT-GEST-IND'),
  ('2546', 'OPT-TEC-IND', 'OPT-SIS-IND'),
  ('2546', 'OPT-RRHH-IND', '2016609'),
  ('2546', 'OPT-RRHH-IND', 'OPT-GEST-IND'),
  ('2546', '2016612', '2016609'),
  ('2546', '2016612', 'OPT-SIS-IND'),
  ('2546', '2016612', '2016614');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Primer semestre
  ('1000004',           '2016377'),
-- Segundo semestre
  ('1000005',           '2015556'),
  ('1000003',           '2015555'),
-- Tercer semestre
  ('1000006',           '2015162'),
  ('OPT-ECON-IND',      '2016592'),
  ('OPT-ECON-IND',      '2016017'),
-- Cuarto semestre
  ('1000007',           '2016342'),
  ('OPT-COSTOS-IND',    '2016610'),
  ('OPT-COSTOS-IND',    '2016038'),
  ('OPT-GEST-IND',      '2026551'),
  ('OPT-GEST-IND',      '2016007'),
-- Quinto semestre
  ('OPT-MOD-IND',       '2025970'),
  ('OPT-MOD-IND',       '2015177'),
  ('OPT-OPT-IND',       '2025971'),
  ('OPT-OPT-IND',       '2015173'),
-- Sexto semestre
  ('OPT-PROY-IND',      '2015702'),
  ('OPT-PROY-IND',      '2016028'),
  ('OPT-FIN-IND',       '2016741'),
  ('OPT-FIN-IND',       '2016037'),
  ('OPT-CAL-IND',       '2016589'),
  ('OPT-CAL-IND',       '2016316'),
  ('OPT-CAL-IND',       '2016317'),
-- Septimo semestre
  ('OPT-SIS-IND',       '2025982'),
  ('OPT-SIS-IND',       '2016053'),
-- Octavo semestre
  ('OPT-TEC-IND',       '2016600'),
  ('OPT-TEC-IND',       '2016599'),
  ('OPT-RRHH-IND',      '2015701'),
  ('OPT-RRHH-IND',      '2016111'),
-- Decimo semestre
  ('TRABAJO-GRADO-IND', '2025990'),
  ('TRABAJO-GRADO-IND', '2025989'),
  ('TRABAJO-GRADO-IND', '2015321');