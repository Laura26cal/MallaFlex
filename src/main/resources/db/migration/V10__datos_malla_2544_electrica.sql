INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2544', 'Ingeniería Eléctrica', '2544', 167, 10, 33);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000001',            'Matemática Básica', 4),
  ('1000002',            'Lecto - Escritura', 4),
  ('1000044',            'Inglés I', 3),
  ('1000045',            'Inglés II', 3),
  ('1000046',            'Inglés III', 3),
  ('1000047',            'Inglés IV', 3),
-- Primer semestre
  ('1000004',            'Cálculo Diferencial', 4),
  ('2015734',            'Programación de Computadores', 3),
  ('2016856',            'Introducción a la Ingeniería Eléctrica', 5),
  ('2016862',            'Taller de Ingeniería Eléctrica', 2),
-- Segundo semestre
  ('1000005',            'Cálculo Integral', 4),
  ('1000003',            'Álgebra Lineal', 4),
  ('1000019',            'Fundamentos de Mecánica', 4),
-- Tercer semestre
  ('1000006',            'Cálculo en Varias Variables', 4),
  ('1000007',            'Ecuaciones Diferenciales', 4),
  ('1000017',            'Fundamentos de Electricidad y Magnetismo', 4),
  ('1000040',            'Introducción a la Ciencia de Materiales', 3),
  ('2016489',            'Circuitos Eléctricos I', 3),
-- Cuarto semestre
  ('2015159',            'Variable Compleja', 4),
  ('1000020',            'Fundamentos de Oscilaciones, Ondas y Óptica', 4),
  ('1000021',            'Fundamentos de Mecánica de Fluidos y Termodinámica', 3),
  ('2016845',            'Mecánica para Ingeniería', 3),
  ('2016495',            'Electrónica Análoga I', 4),
-- Quinto semestre
  ('OPT-PROB-EST-ELE',   'Optativa: Probabilidad y Estadística', 3),
  ('2016487',            'Campos Electromagnéticos', 4),
  ('2016506',            'Señales y Sistemas I', 3),
  ('2016490',            'Circuitos Eléctricos II', 4),
  ('2016498',            'Electrónica Digital I', 4),
-- Sexto semestre
  ('OPT-HERR-ELE',       'Optativa - Herramientas de Ingeniería', 3),
  ('2016507',            'Señales y Sistemas II', 3),
  ('2016494',            'Conversión Electromagnética', 3),
  ('2016865',            'Transmisión y Distribución', 3),
-- Septimo semestre
  ('2015703',            'Ingeniería Económica', 3),
  ('2016863',            'Taller de Ingeniería', 3),
  ('2016493',            'Control', 4),
  ('2016861',            'Introducción a Sistemas de Energía Eléctrica', 3),
  ('2017003',            'Instalaciones Eléctricas', 3),
-- Octavo semestre
  ('OPT-ADMIN-A-ELE',    'Optativa - Administración I', 3),
  ('OPT-ELECTROTEC-ELE', 'Optativa - Electrotecnia', 2),
  ('2016851',            'Análisis de Sistemas de Potencia', 3),
-- Noveno semestre
  ('OPT-ADMIN-B-ELE',    'Optativa - Administración II', 3),
  ('OPT-CPII-ELE',       'Optativa - Contexto Profesional, Innovación e Investigación', 3),
  ('2024049',            'Subestaciones Eléctricas', 3),
  ('2024045',            'Taller de Proyectos Interdisciplinarios', 3),
-- Decimo semestre
  ('2016866',            'Trabajo de Grado (Ingeniería Eléctrica)', 6),
  
-- Optativas
  ('1000013',            'Probabilidad y Estadística Fundamental', 3),
  ('2015970',            'Métodos Numéricos', 3),
  ('2015698',            'Administración de Empresas', 3),
  ('2015702',            'Gerencia y Gestión de Proyectos', 3),
  ('2016867',            'Trabajo de Grado - Asignaturas de Posgrado (Ingeniería Eléctrica)', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2544', '1000001',            'P', 1),
  ('2544', '1000002',            'P', 2),
  ('2544', '1000044',            'P', 1),
  ('2544', '1000045',            'P', 2),
  ('2544', '1000046',            'P', 3),
  ('2544', '1000047',            'P', 4),
-- Primer semestre
  ('2544', '1000004',            'B', 1),
  ('2544', '2015734',            'B', 1),
  ('2544', '2016856',            'C', 1),
  ('2544', '2016862',            'C', 1),
-- Segundo semestre
  ('2544', '1000005',            'B', 2),
  ('2544', '1000003',            'B', 2),
  ('2544', '1000019',            'B', 2),
-- Tercer semestre
  ('2544', '1000006',            'B', 3),
  ('2544', '1000007',            'B', 3),
  ('2544', '1000017',            'B', 3),
  ('2544', '1000040',            'B', 3),
  ('2544', '2016489',            'C', 3),
-- Cuarto semestre
  ('2544', '2015159',            'B', 4),
  ('2544', '1000020',            'B', 4),
  ('2544', '1000021',            'B', 4),
  ('2544', '2016845',            'B', 4),
  ('2544', '2016495',            'C', 4),
-- Quinto semestre
  ('2544', 'OPT-PROB-EST-ELE',   'B', 5),
  ('2544', '2016487',            'C', 5),
  ('2544', '2016506',            'C', 5),
  ('2544', '2016490',            'C', 5),
  ('2544', '2016498',            'C', 5),
-- Sexto semestre
  ('2544', 'OPT-HERR-ELE',       'B', 6),
  ('2544', '2016507',            'C', 6),
  ('2544', '2016494',            'C', 6),
  ('2544', '2016865',            'C', 6),
-- Septimo semestre
  ('2544', '2015703',            'B', 7),
  ('2544', '2016863',            'C', 7),
  ('2544', '2016493',            'C', 7),
  ('2544', '2016861',            'C', 7),
  ('2544', '2017003',            'C', 7),
-- Octavo semestre
  ('2544', 'OPT-ADMIN-A-ELE',    'B', 8),
  ('2544', 'OPT-ELECTROTEC-ELE', 'C', 8),
  ('2544', '2016851',            'C', 8),
-- Noveno semestre
  ('2544', 'OPT-ADMIN-B-ELE',    'B', 9),
  ('2544', 'OPT-CPII-ELE',       'C', 9),
  ('2544', '2024049',            'C', 9),
  ('2544', '2024045',            'C', 9);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2544', '2016866', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('1000005',            '1000004'),
  ('1000003',            '1000004'),
  ('1000019',            '1000004'),
-- Tercer semestre
  ('1000006',            '1000005'),
  ('1000006',            '1000003'),
  ('1000007',            '1000005'),
  ('1000007',            '1000003'),
  ('1000017',            '1000005'),
  ('1000017',            '1000019'),
  ('2016489',            '1000003'),
-- Cuarto semestre
  ('2015159',            '1000006'),
  ('1000020',            '1000005'),
  ('1000020',            '1000019'),
  ('1000021',            '1000005'),
  ('1000021',            '1000019'),
  ('2016845',            '1000003'),
  ('2016845',            '1000019'),
  ('2016495',            '2016489'),
-- Quinto semestre
  ('OPT-PROB-EST-ELE',   '1000005'),
  ('2016487',            '1000006'),
  ('2016487',            '1000017'),
  ('2016506',            '1000007'),
  ('2016506',            '2015159'),
  ('2016490',            '1000007'),
  ('2016490',            '2016489'),
  ('2016498',            '2016495'),
-- Sexto semestre
  ('2016507',            '2016506'),
  ('2016494',            '2016487'),
  ('2016494',            '2016490'),
  ('2016865',            '2016490'),
-- Septimo semestre
  ('2015703',            '1000005'),
  ('2016863',            '2016498'),
  ('2016493',            '2016507'),
  ('2016861',            '2016494'),
  ('2016861',            '2016865'),
  ('2017003',            '2016490'),
-- Octavo semestre
  ('OPT-ADMIN-A-ELE',    '2015703'),
  ('OPT-ELECTROTEC-ELE', '2016494'),
  ('2016851',            '2016861'),
-- Noveno semestre
  ('OPT-ADMIN-B-ELE',    '2015703'),
  ('2024049',            '2016861'),
-- Prerrequisitos de opciones
  ('1000013',            '1000004'),
  ('2015970',            '1000007'),
  ('2015698',            '2015703'),
  ('2015702',            '2015703');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Quinto semestre
  ('OPT-PROB-EST-ELE', '1000013'),
-- Sexto semestre
  ('OPT-HERR-ELE',     '2015970'),
-- Octavo semestre
  ('OPT-ADMIN-A-ELE',  '2015698'),
  ('OPT-ADMIN-A-ELE',  '2015702'),
-- Noveno semestre
  ('OPT-ADMIN-B-ELE',  '2015698'),
  ('OPT-ADMIN-B-ELE',  '2015702'),
-- Decimo semestre
  ('2016866',          '2016867');