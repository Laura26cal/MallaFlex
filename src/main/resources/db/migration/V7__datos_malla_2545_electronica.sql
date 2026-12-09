INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2545', 'Ingeniería Electrónica', '2545', 172, 10, 34);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000044',             'Inglés I', 3),
  ('1000045',             'Inglés II', 3),
  ('1000046',             'Inglés III', 3),
  ('1000047',             'Inglés IV', 3),
-- Primer semestre
  ('1000004',             'Cálculo Diferencial', 4),
  ('2016502',             'Introducción a la Ingeniería Electrónica', 3),
  ('2015734',             'Programación de Computadores', 3),
  ('2016509',             'Taller de Electrónica', 3),
-- Segundo semestre
  ('1000005',             'Cálculo Integral', 4),
  ('1000003',             'Álgebra Lineal', 4),
  ('1000019',             'Fundamentos de Mecánica', 4),
  ('2016375',             'Programación Orientada a Objetos', 3),
-- Tercer semestre
  ('1000006',             'Cálculo en Varias Variables', 4),
  ('1000007',             'Ecuaciones Diferenciales', 4),
  ('1000017',             'Fundamentos de Electricidad y Magnetismo', 4),
  ('1000040',             'Introducción a la Ciencia de Materiales', 3),
  ('2016489',             'Circuitos Eléctricos I', 3),
-- Cuarto semestre
  ('2015159',             'Variable Compleja', 4),
  ('1000020',             'Fundamentos de Oscilaciones, Ondas y Óptica', 4),
  ('2016495',             'Electrónica Análoga I', 3),
  ('2016490',             'Circuitos Eléctricos II', 4),
-- Quinto semestre
  ('OPT-PROB-ELEC',       'Optativa - Probabilidad y Estadística', 3),
  ('2016506',             'Señales y Sistemas I', 3),
  ('2016501',             'Instrumentación y Medidas', 3),
  ('2016496',             'Electrónica Análoga II', 3),
  ('2016498',             'Electrónica Digital I', 4),
-- Sexto semestre
  ('2016500',             'Física de Semiconductores', 3),
  ('2016507',             'Señales y Sistemas II', 3),
  ('2016487',             'Campos Electromagnéticos', 4),
  ('OPT-ANA-ELEC',        'Optativa - Electrónica Análoga', 3),
  ('2016499',             'Electrónica Digital II', 4),
-- Septimo semestre
  ('2015703',             'Ingeniería Económica', 3),
  ('2016493',             'Control', 4),
  ('2016503',             'Líneas y Antenas', 3),
  ('2016492',             'Comunicaciones', 3),
  ('OPT-DIG-ELEC',        'Optativa - Electrónica Digital', 3),
-- Octavo semestre
  ('OPT-ADM1-ELEC',       'Optativa - Administración I', 3),
  ('2016494',             'Conversión Electromagnética', 3),
  ('2019125',             'Optativa - Telecomunicaciones', 3),
  ('2016497',             'Electrónica de Potencia', 3),
-- Noveno semestre
  ('OPT-ADM2-ELEC',       'Optativa - Administración II', 3),
  ('2016510',             'Taller de Proyectos Interdisciplinarios', 3),
-- Decimo semestre
  ('2015316',             'Trabajo de Grado (Ingeniería Electrónica)', 6),

-- Optativa  
  ('2016377',             'Cálculo Diferencial en una Variable', 4),
  ('2015556',             'Cálculo Integral en una Variable', 4),
  ('2015555',             'Álgebra Lineal Básica', 4),
  ('2015162',             'Cálculo Vectorial', 4),
  ('2016342',             'Cálculo de Ecuaciones Diferenciales Ordinarias', 4),
  ('2027877',             'Probabilidad Fundamental', 4),
  ('1000013',             'Probabilidad y Estadística Fundamental', 3),
  ('2015178',             'Probabilidad', 4),
  ('2016588',             'Circuitos de RF', 3),
  ('2016590',             'CMOS Analógico', 3),
  ('2016587',             'Circuitos Integrados Lineales y Aplicaciones', 3),
  ('2016508',             'Sistemas Embebidos', 3),
  ('2016505',             'Microsistemas', 3),
  ('2016512',             'Verificación de Sistemas Digitales', 3),
  ('2016511',             'Técnicas de Integración', 3),
  ('2015702',             'Gerencia y Gestión de Proyectos', 3),
  ('2026551',             'Creación y Gestión de Empresas', 3),
  ('2016007',             'Fundamentos de Administración', 4),
  ('2016741',             'Finanzas', 3),
  ('2016610',             'Sistemas de Costos', 4),
  ('2016600',             'Gestión Tecnológica', 3),
  ('2016504',             'Redes de Telecomunicaciones', 3),
  ('2016491',             'Comunicaciones Inalámbricas', 3),
  ('2025990',             'Trabajo de Grado - Modalidad Trabajos de Investigación', 6),
  ('2025989',             'Trabajo de Grado - Modalidad Práctica de Extensión', 6),
  ('2015321',             'Trabajo de Grado - Asignaturas de Posgrado', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2545', '1000044',       'P', 1),
  ('2545', '1000045',       'P', 2),
  ('2545', '1000046',       'P', 3),
  ('2545', '1000047',       'P', 4),
-- Primer semestre
  ('2545', '1000004',       'B', 1),
  ('2545', '2016502',       'C', 1),
  ('2545', '2015734',       'B', 1),
  ('2545', '2016509',       'C', 1),
-- Segundo semestre
  ('2545', '1000005',       'B', 2),
  ('2545', '1000003',       'B', 2),
  ('2545', '1000019',       'B', 2),
  ('2545', '2016375',       'B', 2),
-- Tercer semestre
  ('2545', '1000006',       'B', 3),
  ('2545', '1000007',       'B', 3),
  ('2545', '1000017',       'B', 3),
  ('2545', '1000040',       'B', 3),
  ('2545', '2016489',       'C', 3),
-- Cuarto semestre
  ('2545', '2015159',       'B', 4),
  ('2545', '1000020',       'B', 4),
  ('2545', '2016495',       'C', 4),
  ('2545', '2016490',       'C', 4),
-- Quinto semestre
  ('2545', 'OPT-PROB-ELEC', 'B', 5),
  ('2545', '2016506',       'C', 5),
  ('2545', '2016501',       'C', 5),
  ('2545', '2016496',       'C', 5),
  ('2545', '2016498',       'C', 5),
-- Sexto semestre
  ('2545', '2016500',       'B', 6),
  ('2545', '2016507',       'C', 6),
  ('2545', '2016487',       'C', 6),
  ('2545', 'OPT-ANA-ELEC',  'C', 6),
  ('2545', '2016499',       'C', 6),
-- Septimo semestre
  ('2545', '2015703',       'B', 7),
  ('2545', '2016493',       'C', 7),
  ('2545', '2016503',       'C', 7),
  ('2545', '2016492',       'C', 7),
  ('2545', 'OPT-DIG-ELEC',  'C', 7),
-- Octavo semestre
  ('2545', 'OPT-ADM1-ELEC', 'B', 8),
  ('2545', '2016494',       'C', 8),
  ('2545', '2019125',       'C', 8),
  ('2545', '2016497',       'C', 8),
-- Noveno semestre
  ('2545', 'OPT-ADM2-ELEC', 'B', 9),
  ('2545', '2016510',       'C', 9);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2545', '2015316', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('2545', '1000005', '1000004'),
  ('2545', '1000003', '1000004'),
  ('2545', '1000019', '1000004'),
  ('2545', '2016375', '2015734'),
-- Tercer semestre
  ('2545', '1000006', '1000005'),
  ('2545', '1000006', '1000003'),
  ('2545', '1000007', '1000005'),
  ('2545', '1000007', '1000003'),
  ('2545', '1000017', '1000019'),
  ('2545', '1000017', '1000005'),
  ('2545', '2016489', '1000005'),
  ('2545', '2016489', '2016509'),
-- Cuarto semestre
  ('2545', '2015159', '1000006'),
  ('2545', '2015159', '1000007'),
  ('2545', '1000020', '1000019'),
  ('2545', '1000020', '1000005'),
  ('2545', '2016495', '2016489'),
  ('2545', '2016490', '2016489'),
  ('2545', '2016490', '1000007'),
-- Quinto semestre
  ('2545', 'OPT-PROB-ELEC', '1000006'),
  ('2545', '2016506', '2015159'),
  ('2545', '2016506', '2016490'),
  ('2545', '2016501', '2016495'),
  ('2545', '2016501', '2016490'),
  ('2545', '2016496', '2016495'),
  ('2545', '2016496', '2016490'),
  ('2545', '2016498', '2016375'),
  ('2545', '2016498', '2016495'),
-- Sexto semestre
  ('2545', '2016500', '1000017'),
  ('2545', '2016500', '1000020'),
  ('2545', '2016500', '1000040'),
  ('2545', '2016507', '2016506'),
  ('2545', '2016507', 'OPT-PROB-ELEC'),
  ('2545', '2016487', '1000006'),
  ('2545', '2016487', '1000017'),
  ('2545', '2016487', '1000020'),
  ('2545', 'OPT-ANA-ELEC', '2016496'),
  ('2545', '2016499', '2016498'),
-- Septimo semestre
  ('2545', '2016493', '2016507'),
  ('2545', '2016503', '2016487'),
  ('2545', '2016492', '2016507'),
  ('2545', '2016492', '2016496'),
  ('2545', 'OPT-DIG-ELEC', '2016499'),
-- Octavo semestre
  ('2545', '2016494', '2016487'),
  ('2545', '2019125', '2016492'),
  ('2545', '2016497', '2016496'),
  ('2545', '2016497', '2016499');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Primer semestre
  ('1000004',       '2016377'),
-- Segundo semestre
  ('1000005',       '2015556'),
  ('1000003',       '2015555'),
-- Tercer semestre
  ('1000006',       '2015162'),
  ('1000007',       '2016342'),
-- Quinto semestre
  ('OPT-PROB-ELEC', '2027877'),
  ('OPT-PROB-ELEC', '1000013'),
  ('OPT-PROB-ELEC', '2015178'),
-- Sexto semestre
  ('OPT-ANA-ELEC',  '2016588'),
  ('OPT-ANA-ELEC',  '2016590'),
  ('OPT-ANA-ELEC',  '2016587'),
-- Septimo semestre
  ('OPT-DIG-ELEC',  '2016512'),
  ('OPT-DIG-ELEC',  '2016511'),
  ('OPT-DIG-ELEC',  '2016508'),
  ('OPT-DIG-ELEC',  '2016505'),
-- Octavo semestre
  ('OPT-ADM1-ELEC', '2015702'),
  ('OPT-ADM1-ELEC', '2026551'),
  ('OPT-ADM1-ELEC', '2016007'),
  ('OPT-ADM1-ELEC', '2016741'),
  ('OPT-ADM1-ELEC', '2016610'),
  ('OPT-ADM1-ELEC', '2016600'),
  ('2019125',       '2016504'),
  ('2019125',       '2016491'),
-- Noveno semestre
  ('OPT-ADM2-ELEC', '2015702'),
  ('OPT-ADM2-ELEC', '2026551'),
  ('OPT-ADM2-ELEC', '2016007'),
  ('OPT-ADM2-ELEC', '2016741'),
  ('OPT-ADM2-ELEC', '2016610'),
  ('OPT-ADM2-ELEC', '2016600'),
-- Decimo semestre
  ('2015316',       '2025990'),
  ('2015316',       '2025989'),
  ('2015316',       '2015321');