# 07 — Módulo Secretaria

## Objetivo
Implementar la gestión académico-administrativa que corresponde al rol `SECRETARIA`: registro de estudiantes, matrículas, revisión de trámites (parte del flujo) y generación de reportes/constancias.

## Dependencias previas
- 06 — Módulo Admin cerrado (necesita secciones, cursos y año académico).

## Casos de uso cubiertos
CU-001, CU-002, CU-003, CU-024, parte de CU-014..016, CU-048, CU-049, CU-050. (CU-048..050 también se completan en doc/14_modulo_tramites.md)

## Alcance

### Servicios
- **`EstudianteService`**:
  - Crear estudiante: genera Usuario asociado (username `est<seq>`, password = DNI, `passwordTemporal=true`).
  - Editar, listar (paginado y filtrado por grado/sección).
  - Vincular a `PadreFamilia` (si no existe, crear padre + usuario padre).
- **`MatriculaService`**:
  - Crear matrícula con `AnioAcademico` activo.
  - Cambio de estado: ACTIVA → RETIRADO/TRASLADADO.
  - Listar matrículas por año.
  - Una matrícula por estudiante por año (validación).
- **`ConstanciaService`** (parte de `ReporteService`):
  - Generar PDF de constancia de matrícula con iText.

### Controlador `SecretariaController.java`
```
GET  /secretaria                              → secretaria/dashboard.html
GET  /secretaria/estudiantes                  → list (paginado, filtros)
GET  /secretaria/estudiantes/nuevo            → form
POST /secretaria/estudiantes                  → crear
GET  /secretaria/estudiantes/editar/{id}
POST /secretaria/estudiantes/{id}             → actualizar
GET  /secretaria/matriculas                   → list
GET  /secretaria/matriculas/nuevo             → form
POST /secretaria/matriculas                   → crear
POST /secretaria/matriculas/{id}/retirar
POST /secretaria/matriculas/{id}/trasladar
GET  /secretaria/constancias/{idMatricula}    → descarga PDF
GET  /secretaria/tramites                     → list (estado=ENVIADO o EN_REVISION_SECRETARIA)
GET  /secretaria/tramites/{id}                → detalle
POST /secretaria/tramites/{id}/aprobar        → pasa a EN_REVISION_DIRECTOR
POST /secretaria/tramites/{id}/rechazar       → OBSERVADO con observaciones
GET  /secretaria/reportes                     → index
```

### Vistas (`templates/secretaria/`)
- `dashboard.html` — conteos: total matriculados, pendientes, trámites por revisar.
- `estudiantes/{list,form}.html`
- `matriculas/{list,form}.html`
- `tramites/{list,detalle}.html` (compartida con director — ver 14)
- `reportes/index.html`

### Reglas
- Al crear un estudiante: si el padre no existe (por DNI), crearlo y crear su usuario automáticamente.
- Al matricular: verificar año académico activo; si no, error.
- Aprobar trámite por secretaria: cambia estado a `APROBADO_SECRETARIA` y luego a `EN_REVISION_DIRECTOR`; genera notificación al Director.
- Rechazar trámite por secretaria: estado `OBSERVADO`, persiste `observacionesSecretaria`, notifica al padre.

## Criterios de aceptación
- [ ] Crear estudiante con padre nuevo crea ambos usuarios.
- [ ] Crear matrícula sin año activo lanza error claro.
- [ ] Listado paginado funciona con filtros (grado, sección, nombre).
- [ ] PDF de constancia se descarga con datos correctos.
- [ ] Aprobar trámite cambia estado y notifica al director.
- [ ] Rechazar trámite con observaciones notifica al padre.

## Pruebas mínimas
- Crear estudiante con padre nuevo → 2 usuarios nuevos.
- Crear estudiante con padre existente → reutiliza el padre.
- Generar constancia → archivo PDF descargado.

## Notas
- La constancia es la primera salida PDF del sistema; se reutilizan utilitarios de PDF que se desarrollarán en 15.
- Los reportes complejos (notas, asistencia) se implementan en 15.
