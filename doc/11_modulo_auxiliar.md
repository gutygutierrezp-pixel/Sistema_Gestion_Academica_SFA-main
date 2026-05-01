# 11 — Módulo Auxiliar

## Objetivo
Implementar el portal del rol `AUXILIAR`: registro de incidencias de estudiantes y registro de asistencia diaria de docentes.

## Dependencias previas
- 06 — Admin (docentes y secciones existen).

## Casos de uso cubiertos
CU-027, CU-035.

## Alcance

### Servicios
- **`IncidenciaService`** (creación):
  - `registrar(estudianteId, fecha, tipo, descripcion, gravedad, registradoPorUsuarioId)`.
  - Tras guardar: dispara notificación al Director, TOE y Padre del estudiante.
- **`AsistenciaDocenteService`**:
  - `registrarAsistencia(docenteId, fecha, estado, observacion, registradoPor)`.
  - UNIQUE por (docente, fecha).
  - Tras guardar con estado `FALTA`: dispara notificación al Director.

### Controlador `AuxiliarController.java`
```
GET  /auxiliar                                 → auxiliar/dashboard.html
GET  /auxiliar/incidencias                     → list
GET  /auxiliar/incidencias/nuevo               → form
POST /auxiliar/incidencias                     → crear
GET  /auxiliar/asistencia-docentes             → list (por fecha)
GET  /auxiliar/asistencia-docentes/nuevo       → form (lista de docentes con radios)
POST /auxiliar/asistencia-docentes             → guardar
```

### Vistas (`templates/auxiliar/`)
- `dashboard.html` — accesos rápidos, total incidencias semana, faltas docentes hoy.
- `incidencias/{list,form}.html`
- `asistencia-docentes/{list,form}.html`

### Reglas
- El auxiliar solo crea incidencias, no las edita ni borra (una vez registradas son inmutables).
- En el form de asistencia docente: presenta TODOS los docentes activos para la fecha seleccionada; default `PRESENTE`.
- Tardanza docente no convierte a 0.5 falta (esa lógica solo aplica a estudiantes).

## Criterios de aceptación
- [ ] El auxiliar registra incidencia → padre, director y TOE reciben notificación.
- [ ] Registrar incidencia con gravedad GRAVE genera notificación con prioridad visual.
- [ ] Registrar asistencia docente con FALTA → director recibe notificación.
- [ ] No se puede registrar 2 asistencias del mismo docente en la misma fecha.
- [ ] El auxiliar no ve incidencias de otros auxiliares (puede ver todas, pero el caso de uso especifica que solo registra).

## Pruebas mínimas
- Crear incidencia para `est001` → notificación visible en `pad001`, `director01` y `toe01`.
- Registrar falta de `jperez` el día de hoy → notificación al director.

## Notas
- La inmutabilidad de incidencias se hace bloqueando los endpoints de edición/borrado (no se exponen).
- El auxiliar no es responsable del cálculo de % inasistencia — eso lo hace el módulo Docente al registrar asistencia de estudiantes.
