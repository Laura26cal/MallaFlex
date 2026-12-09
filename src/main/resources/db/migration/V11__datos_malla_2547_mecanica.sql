INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2547', 'Ingeniería Mecánica', '2547', 180, 10, 36);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000044',            'Inglés I', 3),
  ('1000045',            'Inglés II', 3),
  ('1000046',            'Inglés III', 3),
  ('1000047',            'Inglés IV', 3),
-- Primer semestre
  ('1000004',            'Cálculo Diferencial', 4),
  ('2015734',            'Programación de Computadores', 3),
  ('2015711',            'Dibujo Básico', 3),
  ('2017278',            'Tecnología Mecánica Básica', 3),
  ('2017265',            'Ingeniería y Desarrollo Sostenible', 3),
-- Segundo semestre
  ('1000005',            'Cálculo Integral', 4),
  ('1000003',            'Álgebra Lineal', 4),
  ('1000019',            'Fundamentos de Mecánica', 4),
  ('2017257',            'Dibujo de Máquinas', 3),
-- Tercer semestre
  ('1000006',            'Cálculo en Varias Variables', 4),
  ('1000013',            'Probabilidad y Estadística Fundamental', 3),
  ('OPT-FIS-A-MEC',      'Optativa - Física I', 4),
  ('1000024',            'Principios de Química', 3),
  ('2016640',            'Principios de Estática', 3),
-- Cuarto semestre
  ('1000007',            'Ecuaciones Diferenciales', 4),
  ('2017271',            'Principios de Dinámica', 3),
  ('2017256',            'Ciencia e Ingeniería de Materiales', 3),
  ('2017279',            'Termodinámica Técnica', 3),
-- Quinto semestre
  ('2015970',            'Métodos Numéricos', 3),
  ('OPT-FIS-B-MEC',      'Optativa - Física II', 4),
  ('2017277',            'Resistencia de Materiales', 3),
  ('2017268',            'Mecanismos', 3),
  ('2017267',            'Materiales de Ingeniería', 3),
  ('2017272',            'Principios de Mecánica de Fluidos', 3),
  ('2017266',            'Instalaciones y Máquinas Eléctricas', 3),
-- Sexto semestre
  ('2017293',            'Modelación Matemática', 3),
  ('2015703',            'Ingeniería Económica', 3),
  ('2017273',            'Procesos de Manufactura I', 3),
  ('2017262',            'Fundamentos de Transferencia de Calor', 3),
  ('2017260',            'Electrónica Básica', 3),
  ('2016506',            'Señales y Sistemas I', 3),
  ('2024045',            'Taller de Proyectos Interdisciplinarios', 3),
-- Septimo semestre
  ('2015942',            'Aplicaciones de Elementos Finitos', 3),
  ('2015702',            'Gerencia y Gestión de Proyectos', 3),
  ('2017258',            'Diseño de Elementos de Máquinas I', 3),
  ('2017274',            'Procesos de Manufactura II', 3),
  ('OPT-TERMO-A-MEC',    'Optativa - Ingeniería Térmica y Fluidos I', 3),
-- Octavo semestre
  ('2017259',            'Diseño de Elementos de Máquinas II', 3),
  ('2017264',            'Ingeniería de Manufactura', 3),
  ('OPT-TERMO-B-MEC',    'Optativa - Ingeniería Térmica y Fluidos II', 3),
  ('2015215',            'Análisis de Sistemas Dinámicos', 3),
-- Noveno semestre
  ('2017261',            'Fundamentos de Control', 3),
  ('2017275',            'Proyecto Aplicado de Ingeniería', 3),
-- Decimo semestre
  ('2017295',            'Trabajo de Grado (Ingeniería Mecánica)', 6),
  
-- Optativas
  ('1000017',            'Fundamentos de Electricidad y Magnetismo', 4),
  ('1000018',            'Fundamentos de Física Moderna', 3),
  ('1000020',            'Fundamentos de Oscilaciones, Ondas y Óptica', 4),
  ('1000021',            'Fundamentos de Mecánica de Fluidos', 3);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2547', '1000044',         'P', 1),
  ('2547', '1000045',         'P', 2),
  ('2547', '1000046',         'P', 3),
  ('2547', '1000047',         'P', 4),
-- Primer semestre
  ('2547', '1000004',         'B', 1),
  ('2547', '2015734',         'C', 1),
  ('2547', '2015711',         'B', 1),
  ('2547', '2017278',         'C', 1),
  ('2547', '2017265',         'C', 1),
-- Segundo semestre
  ('2547', '1000005',         'B', 2),
  ('2547', '1000003',         'B', 2),
  ('2547', '1000019',         'B', 2),
  ('2547', '2017257',         'C', 2),
-- Tercer semestre
  ('2547', '1000006',         'B', 3),
  ('2547', '1000013',         'B', 3),
  ('2547', 'OPT-FIS-A-MEC',   'B', 3),
  ('2547', '1000024',         'B', 3),
  ('2547', '2016640',         'C', 3),
-- Cuarto semestre
  ('2547', '1000007',         'B', 4),
  ('2547', '2017271',         'C', 4),
  ('2547', '2017256',         'C', 4),
  ('2547', '2017279',         'C', 4),
-- Quinto semestre
  ('2547', '2015970',         'C', 5),
  ('2547', 'OPT-FIS-B-MEC',   'B', 5),
  ('2547', '2017277',         'C', 5),
  ('2547', '2017268',         'C', 5),
  ('2547', '2017267',         'C', 5),
  ('2547', '2017272',         'C', 5),
  ('2547', '2017266',         'C', 5),
-- Sexto semestre
  ('2547', '2017293',         'C', 6),
  ('2547', '2015703',         'B', 6),
  ('2547', '2017273',         'C', 6),
  ('2547', '2017262',         'C', 6),
  ('2547', '2017260',         'C', 6),
  ('2547', '2016506',         'C', 6),
  ('2547', '2024045',         'C', 6),
-- Septimo semestre
  ('2547', '2015942',         'C', 7),
  ('2547', '2015702',         'B', 7),
  ('2547', '2017258',         'C', 7),
  ('2547', '2017274',         'C', 7),
  ('2547', 'OPT-TERMO-A-MEC', 'C', 7),
-- Octavo semestre
  ('2547', '2017259',         'C', 8),
  ('2547', '2017264',         'C', 8),
  ('2547', 'OPT-TERMO-B-MEC', 'C', 8),
  ('2547', '2015215',         'C', 8),
-- Noveno semestre
  ('2547', '2017261',         'C', 9),
  ('2547', '2017275',         'C', 9);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2547', '2017295', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (carrera_codigo, materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('2547', '1000005', '1000004'),
  ('2547', '1000003', '1000004'),
  ('2547', '1000019', '1000004'),
  ('2547', '2017257', '2015711'),
-- Tercer semestre
  ('2547', '1000006', '1000005'),
  ('2547', '1000006', '1000003'),
  ('2547', '1000013', '1000005'),
  ('2547', 'OPT-FIS-A-MEC', '1000005'),
  ('2547', 'OPT-FIS-A-MEC', '1000019'),
  ('2547', '2016640', '1000003'),
  ('2547', '2016640', '1000019'),
-- Cuarto semestre
  ('2547', '1000007', '1000005'),
  ('2547', '1000007', '1000003'),
  ('2547', '2017271', '1000006'),
  ('2547', '2017271', '1000019'),
  ('2547', '2017256', '2017278'),
  ('2547', '2017256', '1000024'),
  ('2547', '2017279', '1000006'),
  ('2547', '2017279', '1000019'),
-- Quinto semestre
  ('2547', '2015970', '1000007'),
  ('2547', 'OPT-FIS-B-MEC', '1000005'),
  ('2547', 'OPT-FIS-B-MEC', '1000019'),
  ('2547', '2017277', '2016640'),
  ('2547', '2017268', '2017257'),
  ('2547', '2017268', '2017271'),
  ('2547', '2017267', '2017256'),
  ('2547', '2017272', '1000007'),
  ('2547', '2017272', '2017279'),
  ('2547', '2017266', '1000003'),
  ('2547', '2017266', '1000019'),
-- Sexto semestre
  ('2547', '2017293', '2015970'),
  ('2547', '2015703', '1000005'),
  ('2547', '2017273', '2017267'),
  ('2547', '2017262', '2017272'),
  ('2547', '2017260', '1000003'),
  ('2547', '2017260', '1000019'),
  ('2547', '2016506', '1000007'),
  ('2547', '2024045', '2017265'),
-- Septimo semestre
  ('2547', '2015942', '2017293'),
  ('2547', '2015702', '2015703'),
  ('2547', '2017258', '2017277'),
  ('2547', '2017258', '2017268'),
  ('2547', '2017274', '2017273'),
  ('2547', 'OPT-TERMO-A-MEC', '2017262'),
-- Octavo semestre
  ('2547', '2017259', '2017258'),
  ('2547', '2017264', '2017274'),
  ('2547', 'OPT-TERMO-B-MEC', '2017262'),
  ('2547', '2015215', '2016506'),
-- Noveno semestre
  ('2547', '2017261', '2015215'),
-- Prerrequisitos de opciones de Física
  ('2547', '1000017', '1000005'),
  ('2547', '1000017', '1000019'),
  ('2547', '1000018', '1000005'),
  ('2547', '1000018', '1000019'),
  ('2547', '1000020', '1000005'),
  ('2547', '1000020', '1000019'),
  ('2547', '1000021', '1000005'),
  ('2547', '1000021', '1000019');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Tercer semestre (Optativa - Física I)
  ('OPT-FIS-A-MEC', '1000017'),
  ('OPT-FIS-A-MEC', '1000018'),
  ('OPT-FIS-A-MEC', '1000020'),
  ('OPT-FIS-A-MEC', '1000021'),
-- Quinto semestre (Optativa - Física II)
  ('OPT-FIS-B-MEC', '1000017'),
  ('OPT-FIS-B-MEC', '1000018'),
  ('OPT-FIS-B-MEC', '1000020'),
  ('OPT-FIS-B-MEC', '1000021');