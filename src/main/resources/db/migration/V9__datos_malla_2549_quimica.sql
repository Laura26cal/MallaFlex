INSERT OR IGNORE INTO carrera (codigo, nombre, plan, creditos_totales, num_semestres, creditos_libre_eleccion)
VALUES ('2549', 'Ingeniería Química', '2549', 180, 10, 36);

INSERT OR IGNORE INTO materia (codigo, nombre, creditos) VALUES
-- Nivelacion
  ('1000001',            'Matemática Básica', 4),
  ('1000002',            'Lecto - Escritura', 4),
  ('1000044',            'Inglés I', 3),
  ('1000045',            'Inglés II', 3),
  ('1000046',            'Inglés III', 3),
  ('1000047',            'Inglés IV', 3),
-- Primer semestre
  ('1000024',            'Principios de Química', 3),
  ('1000025',            'Laboratorio Técnicas Básicas en Química', 3),
  ('1000004',            'Cálculo Diferencial', 4),
  ('OPT-HERR-ING-QUI',   'Optativa - Herramientas de la Ingeniería', 3),
  ('2015718',            'Introducción a la Ingeniería Química', 3),
-- Segundo semestre
  ('1000026',            'Principios de Análisis Químico', 3),
  ('1000003',            'Álgebra Lineal', 4),
  ('1000005',            'Cálculo Integral', 4),
  ('1000019',            'Fundamentos de Mecánica', 4),
  ('2015708',            'Balance de Materia', 3),
-- Tercer semestre
  ('1000027',            'Laboratorio Principios de Análisis Químico', 3),
  ('1000025-BIO',        'Biología Molecular y Celular', 3),
  ('1000006',            'Cálculo en Varias Variables', 4),
  ('1000017',            'Fundamentos de Electricidad y Magnetismo', 4),
  ('2015741',            'Termodinámica', 3),
-- Cuarto semestre
  ('1000028',            'Principios de Química Inorgánica', 3),
  ('1000013',            'Probabilidad y Estadística Fundamental', 3),
  ('1000007',            'Ecuaciones Diferenciales', 4),
  ('2015714',            'Fluidos', 3),
  ('2015735',            'Taller 1', 1),
  ('2015740',            'Termodinámica Química', 3),
-- Quinto semestre
  ('1000030',            'Principios de Química Orgánica', 3),
  ('2015970',            'Métodos Numéricos', 3),
  ('2015743',            'Transferencia de Calor', 4),
  ('2015726',            'Manejo de Sólidos', 3),
  ('2015707',            'Balance de Energía y Equilibrio Químico', 3),
-- Sexto semestre
  ('1000010',            'Laboratorio Principios de Química Orgánica', 2),
  ('2015703',            'Ingeniería Económica', 3),
  ('2015744',            'Transferencia de Masa', 3),
  ('2015736',            'Taller 2', 1),
  ('2015721',            'Laboratorio de Propiedades Termodinámicas y de Transporte', 3),
  ('OPT-TERMO-QUI',      'Optativa - Termodinámica', 3),
-- Septimo semestre
  ('OPT-ECON-ADM-QUI',   'Optativa - Ciencias Económicas y Administrativas', 3),
  ('2015702',            'Gerencia y Gestión de Proyectos', 3),
  ('2015731',            'Operaciones de Separación', 3),
  ('2015719',            'Laboratorio de Fluidos, Sólidos y Transferencia de Calor', 3),
  ('2015716',            'Ingeniería de Reacciones Químicas', 3),
-- Octavo semestre
  ('OPT-MAT-QUI',        'Optativa - Materiales', 3),
  ('2015710',            'Control de Procesos', 3),
  ('2015720',            'Laboratorio de Operaciones de Separación, Reacción y Control', 3),
  ('OPT-PROC-QB-QUI',    'Optativa - Procesos Químicos y Bioquímicos', 3),
  ('2015713',            'Diseño de Procesos Químicos y Bioquímicos', 3),
-- Noveno semestre
  ('2015737',            'Taller de Proyectos Interdisciplinarios', 3),
  ('2015712',            'Diseño de Plantas y Equipos', 3),
  ('2015715',            'Ingeniería de Procesos', 3),
-- Decimo semestre
  ('2015289',            'Trabajo de Grado (Ingeniería Química)', 6),

-- Optativas
  ('2015734',            'Programación de Computadores', 3),
  ('2015709',            'Comunicación Oral y Escrita', 3),
  ('2015711',            'Dibujo Básico', 3),
  ('2015739',            'Termodinámica Molecular', 3),
  ('2015738',            'Termodinámica de Ciclos', 3),
  ('1000038',            'Fisicoquímica II', 3),
  ('2015698',            'Administración de Empresas', 3),
  ('2016609',            'Seguridad Industrial', 3),
  ('2016741',            'Finanzas', 3),
  ('2016610',            'Sistemas de Costos', 4),
  ('2015699',            'Administración de Mercados', 3),
  ('2016592',            'Economía General', 3),
  ('2015695',            'Diseño, Gestión y Evaluación de Proyectos', 3),
  ('2015705',            'Mercados I', 4),
  ('2016056',            'Teoría de la Decisión', 4),
  ('2015700',            'Fundamentos de Contabilidad Financiera', 3),
  ('2015704',            'Mercadeo Internacional', 3),
  ('2015694',            'Derecho Laboral', 3),
  ('2015717',            'Introducción a la Ingeniería de Materiales', 3),
  ('2020326',            'Nuevos Tópicos en Ingeniería Química', 3),
  ('1000040',            'Introducción a la Ciencia de Materiales', 3),
  ('2015727',            'Materiales', 3),
  ('2024929',            'Introducción a la Ingeniería de Materiales Poliméricos', 3),
  ('2017348',            'Tecnología de Materiales', 3),
  ('2017256',            'Ciencia e Ingeniería de Materiales', 3),
  ('2015598',            'Química de Sólidos', 3),
  ('2015729',            'Modelamiento y Simulación de Procesos Químicos', 3),
  ('2015728',            'Modelamiento y Simulación de Procesos Bioquímicos', 3),
  ('2015290',            'Trabajo de Grado - Asignaturas de Posgrado (Ingeniería Química)', 6);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido) VALUES
-- Nivelacion
  ('2549', '1000001',          'P', 1),
  ('2549', '1000002',          'P', 2),
  ('2549', '1000044',          'P', 1),
  ('2549', '1000045',          'P', 2),
  ('2549', '1000046',          'P', 3),
  ('2549', '1000047',          'P', 4),
-- Primer semestre
  ('2549', '1000024',          'B', 1),
  ('2549', '1000025',          'B', 1),
  ('2549', '1000004',          'B', 1),
  ('2549', 'OPT-HERR-ING-QUI', 'B', 1),
  ('2549', '2015718',          'C', 1),
-- Segundo semestre
  ('2549', '1000026',          'B', 2),
  ('2549', '1000003',          'B', 2),
  ('2549', '1000005',          'B', 2),
  ('2549', '1000019',          'B', 2),
  ('2549', '2015708',          'C', 2),
-- Tercer semestre
  ('2549', '1000027',          'B', 3),
  ('2549', '1000025-BIO',      'B', 3),
  ('2549', '1000006',          'B', 3),
  ('2549', '1000017',          'B', 3),
  ('2549', '2015741',          'C', 3),
-- Cuarto semestre
  ('2549', '1000028',          'B', 4),
  ('2549', '1000013',          'B', 4),
  ('2549', '1000007',          'B', 4),
  ('2549', '2015714',          'C', 4),
  ('2549', '2015735',          'C', 4),
  ('2549', '2015740',          'C', 4),
-- Quinto semestre
  ('2549', '1000030',          'B', 5),
  ('2549', '2015970',          'B', 5),
  ('2549', '2015743',          'C', 5),
  ('2549', '2015726',          'C', 5),
  ('2549', '2015707',          'C', 5),
-- Sexto semestre
  ('2549', '1000010',          'B', 6),
  ('2549', '2015703',          'B', 6),
  ('2549', '2015744',          'C', 6),
  ('2549', '2015736',          'C', 6),
  ('2549', '2015721',          'C', 6),
  ('2549', 'OPT-TERMO-QUI',    'C', 6),
-- Septimo semestre
  ('2549', 'OPT-ECON-ADM-QUI', 'B', 7),
  ('2549', '2015702',          'B', 7),
  ('2549', '2015731',          'C', 7),
  ('2549', '2015719',          'C', 7),
  ('2549', '2015716',          'C', 7),
-- Octavo semestre
  ('2549', 'OPT-MAT-QUI',      'C', 8),
  ('2549', '2015710',          'C', 8),
  ('2549', '2015720',          'C', 8),
  ('2549', 'OPT-PROC-QB-QUI',  'C', 8),
  ('2549', '2015713',          'C', 8),
-- Noveno semestre
  ('2549', '2015737',          'C', 9),
  ('2549', '2015712',          'C', 9),
  ('2549', '2015715',          'C', 9);

INSERT OR IGNORE INTO carrera_materia (carrera_codigo, materia_codigo, tipologia, semestre_sugerido, requiere_malla_completa) VALUES
-- Decimo semestre
  ('2549', '2015289', 'C', 10, 1);

INSERT OR IGNORE INTO prerrequisito (materia_codigo, requisito_codigo) VALUES
-- Segundo semestre
  ('1000026',          '1000024'),
  ('1000003',          '1000004'),
  ('1000005',          '1000004'),
  ('1000019',          '1000004'),
  ('2015708',          '1000024'),
  ('2015708',          '1000004'),
-- Tercer semestre
  ('1000027',          '1000024'),
  ('1000006',          '1000003'),
  ('1000006',          '1000005'),
  ('1000017',          '1000005'),
  ('1000017',          '1000019'),
  ('2015741',          '1000004'),
  ('2015741',          '2015708'),
-- Cuarto semestre
  ('1000028',          '1000024'),
  ('1000013',          '1000004'),
  ('1000007',          '1000003'),
  ('1000007',          '1000005'),
  ('2015714',          '1000019'),
  ('2015714',          '2015741'),
  ('2015735',          '1000006'),
  ('2015735',          '2015741'),
  ('2015740',          '1000006'),
  ('2015740',          '2015741'),
-- Quinto semestre
  ('1000030',          '1000024'),
  ('2015970',          '1000007'),
  ('2015743',          '1000007'),
  ('2015743',          '2015741'),
  ('2015726',          '2015714'),
  ('2015707',          '2015740'),
-- Sexto semestre
  ('1000010',          '1000024'),
  ('2015703',          '1000005'),
  ('2015744',          '1000007'),
  ('2015736',          '1000007'),
  ('2015721',          '2015707'),
  ('OPT-TERMO-QUI',    '2015707'),
-- Septimo semestre
  ('2015702',          '2015703'),
  ('2015731',          '2015744'),
  ('2015731',          '2015707'),
  ('2015719',          '2015714'),
  ('2015719',          '2015743'),
  ('2015719',          '2015726'),
  ('2015716',          '2015707'),
-- Octavo semestre
  ('2015710',          '2015970'),
  ('2015710',          '2015716'),
  ('2015720',          '2015731'),
  ('2015720',          '2015710'),
  ('OPT-PROC-QB-QUI',  '2015744'),
  ('OPT-PROC-QB-QUI',  '2015716'),
  ('2015713',          '2015707'),
-- Noveno semestre
  ('2015712',          '2015731'),
  ('2015712',          '2015713'),
  ('2015715',          '2015713'),
  
-- Prerrequisitos de opciones de agrupaciones
  ('2015739',          '2015740'),
  ('2015738',          '2015741'),
  ('1000038',          '2015707'),
  ('2015698',          '2015703'),
  ('2016609',          '1000017'),
  ('2015717',          '2015740'),
  ('2015727',          '2015740'),
  ('2015729',          '2015744'),
  ('2015729',          '2015716'),
  ('2015728',          '2015744'),
  ('2015728',          '2015716');

INSERT OR IGNORE INTO materia_opcion (materia_codigo, opcion_codigo) VALUES
-- Primer semestre
  ('OPT-HERR-ING-QUI', '2015734'),
  ('OPT-HERR-ING-QUI', '2015709'),
  ('OPT-HERR-ING-QUI', '2015711'),
-- Sexto semestre
  ('OPT-TERMO-QUI',    '2015739'),
  ('OPT-TERMO-QUI',    '2015738'),
  ('OPT-TERMO-QUI',    '1000038'),
-- Septimo semestre
  ('OPT-ECON-ADM-QUI', '2015698'),
  ('OPT-ECON-ADM-QUI', '2016609'),
  ('OPT-ECON-ADM-QUI', '2016741'),
  ('OPT-ECON-ADM-QUI', '2016610'),
  ('OPT-ECON-ADM-QUI', '2015699'),
  ('OPT-ECON-ADM-QUI', '2016592'),
  ('OPT-ECON-ADM-QUI', '2015695'),
  ('OPT-ECON-ADM-QUI', '2015705'),
  ('OPT-ECON-ADM-QUI', '2016056'),
  ('OPT-ECON-ADM-QUI', '2015700'),
  ('OPT-ECON-ADM-QUI', '2015704'),
  ('OPT-ECON-ADM-QUI', '2015694'),
-- Octavo semestre
  ('OPT-MAT-QUI',      '2015717'),
  ('OPT-MAT-QUI',      '2020326'),
  ('OPT-MAT-QUI',      '1000040'),
  ('OPT-MAT-QUI',      '2015727'),
  ('OPT-MAT-QUI',      '2024929'),
  ('OPT-MAT-QUI',      '2017348'),
  ('OPT-MAT-QUI',      '2017256'),
  ('OPT-MAT-QUI',      '2015598'),
  ('OPT-PROC-QB-QUI',  '2015729'),
  ('OPT-PROC-QB-QUI',  '2015728'),
-- Decimo semestre
  ('2015289',          '2015290');