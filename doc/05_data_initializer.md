# 05 — DataInitializer (datos semilla)

## Objetivo
Poblar la base con un set mínimo de datos de prueba para que cada rol pueda autenticarse y los módulos puedan probarse extremo a extremo. Idempotente: si los datos ya existen, no los duplica.

## Dependencias previas
- 04 — Seguridad cerrada (necesita `BCryptPasswordEncoder` para encriptar passwords).

## Alcance

### Archivo a crear
- `config/DataInitializer.java` (`implements CommandLineRunner` o `@PostConstruct`).

### Datos que debe insertar

#### 1) Catálogos base (siempre que no existan)
- **Grados** (5): 1° a 5° de secundaria.
- **Secciones** (3 letras × 5 grados = 15 mínimo, opcional 27 si se quiere reflejar el dato real).
- **Cursos** (mínimo 8): Matemática, Comunicación, Ciencia y Tecnología, Ciencias Sociales, Inglés, Educación Física, Arte y Cultura, Educación Religiosa, DPCC, Educación para el Trabajo.
- **TipoTramite** (7): T-001 a T-007 según el catálogo del CLAUDE.md.
- **AnioAcademico** activo: año actual (2026), `fechaInicio = 2026-03-01`, `fechaFin = 2026-12-15`, `estado=ACTIVO`.
- **Bimestres** (4): año 2026, fechas distribuidas en el año, todos `CERRADO` excepto el actual `ACTIVO`.

#### 2) Usuarios de prueba (con BCrypt)
| Username | Rol | Password (plain) | Entidad de rol asociada |
|----------|-----|------------------|-------------------------|
| admin | ADMIN | admin123 | — |
| secretaria01 | SECRETARIA | secretaria123 | — |
| director01 | DIRECTOR | director123 | — |
| jperez | DOCENTE | docente123 | Docente "Juan Pérez" |
| toe01 | COORDINADOR_TOE | toe123 | — |
| aux01 | AUXILIAR | auxiliar123 | — |
| est001 | ESTUDIANTE | est123 | Estudiante (vinculado a `pad001`) |
| pad001 | PADRE | padre123 | PadreFamilia (con `est001` como hijo) |

Todos con `passwordTemporal=false` (para que no se exija cambio en pruebas).
Todos con `activo=true`.

#### 3) Datos relacionados mínimos
- **Docente** "jperez" asignado a una sección (ej. 1°A) en un curso (Matemática) → crear `DocenteSeccionCurso`.
- **Estudiante** "est001" matriculado en 1°A en `AnioAcademico` 2026 → crear `Matricula` ACTIVA.
- **PadreFamilia** "pad001" vinculado a "est001".
- **Horario**: una entrada de muestra para `jperez` el lunes 8:00–8:45 en 1°A Matemática.

#### 4) Notas y asistencias de muestra (opcional)
- 1 registro de Nota para `est001` en bimestre 1.
- 1 registro de Asistencia PRESENTE para `est001` hoy.

### Reglas de implementación
- Cada bloque de inserción se envuelve en `if (repo.count() == 0)` o `if (repo.findByX(...).isEmpty())`.
- Las contraseñas se encriptan con `passwordEncoder.encode(plain)`.
- El método se ejecuta solo en perfil `dev` (anotar con `@Profile("dev")` o usar `application-dev.properties`).
- Logs informativos: "DataInitializer: insertando usuarios", "ya existen, se omite".

## Criterios de aceptación
- [ ] Tras `mvn spring-boot:run`, los 8 usuarios existen en la tabla `usuarios`.
- [ ] Los 8 usuarios pueden hacer login con sus credenciales.
- [ ] Las tablas de grados, secciones, cursos, tipo_tramites, año_académico y bimestres tienen datos.
- [ ] Existe al menos 1 `DocenteSeccionCurso`, 1 `Matricula`, 1 `Horario`.
- [ ] Re-ejecutar la app no duplica datos.

## Pruebas mínimas
- Run app dos veces consecutivas → conteos en tablas no cambian.
- Login con cada uno de los 8 usuarios redirige al dashboard correcto.

## Notas
- En producción este `@Profile("dev")` se desactiva — la primera carga real la hace el admin manualmente.
- Los DNI usados son ficticios (12345678, etc.).
- Se documenta en `doc/15_reportes_y_deploy.md` el procedimiento para producción.
