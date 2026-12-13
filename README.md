# MallaFlex

App web que calcula la ruta de inscripción semestre por semestre para estudiantes de Ingeniería de la Universidad Nacional de Colombia. Se ajusta cuando el estudiante pierde o aprueba una materia y evita cuellos de botella con los prerrequisitos.

Proyecto de Ingeniería de Software I, UNAL 2026-II.

## Funcionalidades

- Historia académica y malla curricular con el estado de cada materia.
- Generación de ruta por semestres, con prerrequisitos, correquisitos y créditos.
- Materias de nivelación y de libre elección.
- Cambio de carrera.
- Panel de administrador: mallas, materias y estadísticas.

## Requisitos

- Java 21
- Git
- Conexión a internet la primera vez (para descargar dependencias)

## Cómo ejecutar

```bash
git clone https://github.com/Laura26cal/MallaFlex.git
cd MallaFlex
./mvnw spring-boot:run
```

En Windows: `.\mvnw.cmd spring-boot:run`

Luego abre http://localhost:8080

## Pruebas y cobertura

```bash
./mvnw test
```

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@mallaflex.com | `Admin2026!` |
| Estudiante | estudiante@mallaflex.com | `Estudiante2026!` |

## Uso de asistentes de IA

La IA se usó como apoyo; el equipo tomó las decisiones y revisó el código.

| Módulo o capa | Herramienta | Uso |
|---|---|---|
| Presentación | Claude y Gemini | Diseño con CSS y revisión de código |
| Lógica de negocio | ChatGPT | Revisión de reglas y errores |
| Persistencia | Claude | Apoyo en consultas y migraciones |
| Autenticación y seguridad | Claude | Revisión de código |
| Pruebas unitarias | Claude | Apoyo en casos de prueba |

## Equipo

- Laura Sofia Calderón Torres
- Maria Paula Pérez Meléndez
- Martin Alejandro Vargas Buitrago
- Juan Diego Sanchez Peña
- Erik Santiago Martinez Perez
