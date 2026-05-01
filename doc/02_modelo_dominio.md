# 02 — Modelo de dominio (entidades JPA)

## Objetivo
Crear las **19 entidades JPA** que representan el dominio del SGA, con sus atributos, relaciones, validaciones y enums. Sin Lombok — getters y setters manuales.

## Dependencias previas
- 01 — Setup inicial cerrado.

## Alcance

### Entidades a crear (en `com.sga.sistema_gestion_academica.model`)

#### Catálogos / núcleo
1. **`Usuario`** — `id`, `username`, `password (BCrypt)`, `dni`, `nombres`, `apellidos`, `correo`, `telefono`, `rol (enum)`, `passwordTemporal (boolean)`, `activo (boolean)`, `fechaCreacion`.
2. **`Estudiante`** — `id`, `dni`, `nombres`, `apellidos`, `fechaNacimiento`, `genero`, `direccion`, `grado (FK)`, `seccion (FK)`, `padre (FK)`, `usuario (FK 1-1)`.
3. **`Docente`** — `id`, `dni`, `nombres`, `apellidos`, `correo`, `telefono`, `especialidad`, `usuario (FK 1-1)`.
4. **`PadreFamilia`** — `id`, `dni`, `nombres`, `apellidos`, `telefono`, `correo`, `direccion`, `parentesco`, `usuario (FK 1-1)`, `hijos (List<Estudiante>)`.
5. **`Grado`** — `id`, `numero (1..5)`, `nombre ("1° Secundaria"...)`.
6. **`Seccion`** — `id`, `letra ("A","B","C")`, `grado (FK)`, `aula`.
7. **`Curso`** — `id`, `nombre`, `descripcion`, `horasSemanales`.
8. **`DocenteSeccionCurso`** — `id`, `docente (FK)`, `seccion (FK)`, `curso (FK)`, `anioAcademico (FK)`. UNIQUE (docente, seccion, curso, anioAcademico).
9. **`AnioAcademico`** — `id`, `anio`, `fechaInicio`, `fechaFin`, `estado (ACTIVO/CERRADO)`.

#### Académicas
10. **`Matricula`** — `id`, `estudiante (FK)`, `anioAcademico (FK)`, `fechaMatricula`, `estado (PENDIENTE/ACTIVA/RETIRADO/TRASLADADO)`, `observaciones`.
11. **`Bimestre`** — `id`, `numero (1..4)`, `anioAcademico (FK)`, `fechaInicio`, `fechaFin`, `estado (ACTIVO/CERRADO)`. UNIQUE (numero, anioAcademico).
12. **`Nota`** — `id`, `estudiante (FK)`, `docenteSeccionCurso (FK)`, `bimestre (FK)`, `valor (0..20)`, `observacion`, `fechaRegistro`. UNIQUE (estudiante, dsc, bimestre).
13. **`Asistencia`** — `id`, `estudiante (FK)`, `docenteSeccionCurso (FK)`, `fecha`, `estado (PRESENTE/TARDANZA/FALTA/JUSTIFICADO)`, `observacion`. UNIQUE (estudiante, dsc, fecha).
14. **`AsistenciaDocente`** — `id`, `docente (FK)`, `fecha`, `estado`, `observacion`, `registradoPor (FK Usuario)`.

#### Operativas
15. **`Incidencia`** — `id`, `estudiante (FK)`, `fecha`, `tipo`, `descripcion`, `gravedad (LEVE/MODERADA/GRAVE)`, `registradoPor (FK Usuario)`.
16. **`Horario`** — `id`, `docenteSeccionCurso (FK)`, `dia (LUNES..VIERNES)`, `horaInicio`, `horaFin`. Constraint: hora dentro de [07:45,12:45] excluyendo [10:15,10:30].
17. **`Notificacion`** — `id`, `destinatario (FK Usuario)`, `remitente (FK Usuario, nullable para sistema)`, `titulo`, `mensaje`, `tipo (enum)`, `estado (NO_LEIDA/LEIDA)`, `fechaEnvio`, `fechaLectura`, `urlAccion (nullable)`.
18. **`Tramite`** — `id`, `padre (FK)`, `estudiante (FK)`, `tipoTramite (FK)`, `descripcion`, `archivoNombre`, `archivoRuta`, `estado (ENVIADO/EN_REVISION_SECRETARIA/OBSERVADO/APROBADO_SECRETARIA/EN_REVISION_DIRECTOR/APROBADO/RECHAZADO)`, `observacionesSecretaria`, `respuestaDirector`, `fechaEnvio`, `fechaRevisionSecretaria`, `fechaRevisionDirector`, `revisadoPorSecretaria (FK Usuario)`, `revisadoPorDirector (FK Usuario)`.
19. **`TipoTramite`** — `id`, `codigo (T-001..T-007)`, `nombre`, `descripcion`, `documentosRequeridos`, `activo`.

### Enums a crear (en el mismo paquete `model` o subpaquete `model.enums`)
- `Rol` (ADMIN, SECRETARIA, DIRECTOR, DOCENTE, COORDINADOR_TOE, AUXILIAR, ESTUDIANTE, PADRE)
- `EstadoMatricula`
- `EstadoAsistencia`
- `EstadoBimestre`
- `EstadoNotificacion`
- `EstadoTramite`
- `TipoNotificacion` (INASISTENCIA, BAJO_RENDIMIENTO, INCIDENCIA, FALTA_DOCENTE, TRAMITE, GENERAL)
- `Gravedad` (LEVE, MODERADA, GRAVE)
- `DiaSemana` (LUNES..VIERNES)
- `Genero` (MASCULINO, FEMENINO)

### Validaciones (Bean Validation)
- `@NotBlank`, `@NotNull` en campos obligatorios.
- `@Size(min=8, max=8)` para DNI.
- `@Email` en correos.
- `@Min(0) @Max(20)` en `Nota.valor`.
- `@Pattern` para teléfono (9 dígitos).

### Convenciones
- Anotación `@Entity`, `@Table(name="<plural minúsculas>")`.
- ID auto-generado: `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Relaciones con `fetch = LAZY` por defecto, salvo claves de búsqueda directa.
- `@CreationTimestamp` / `@UpdateTimestamp` donde aplique.

## Criterios de aceptación
- [ ] Las 19 entidades existen en `model/`.
- [ ] Los 10 enums existen.
- [ ] Al levantar la app con `ddl-auto=update`, Hibernate crea las 19 tablas + tablas auxiliares de relación si las hubiera.
- [ ] Las relaciones bidireccionales están bien definidas (`mappedBy`).
- [ ] No hay ciclos infinitos en `toString` (omitir colecciones).
- [ ] Constraints UNIQUE están aplicadas (Nota, Asistencia, Bimestre, DSC).

## Pruebas mínimas
- Levantar app, revisar BD y verificar las 19 tablas con `\dt` en `psql`.
- Insertar manualmente un Usuario y un Estudiante para verificar que los FK funcionan.

## Notas / decisiones
- Sin Lombok por requerimiento del proyecto.
- `Usuario` 1-1 con `Estudiante`, `Docente`, `PadreFamilia` — la FK vive en la entidad de rol específico.
- `Bimestre` es **año-específico** (numero + anioAcademico únicos juntos).
- `Horario` no enforzará la regla de break (10:15–10:30) en BD; la validación se hace en `HorarioService`.
- Conflictos de horario (mismo docente/sección, mismo día y hora) se validan en `HorarioService`, no en BD.
