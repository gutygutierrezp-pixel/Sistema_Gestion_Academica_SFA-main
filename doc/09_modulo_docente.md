# 09 — Módulo Docente

## Objetivo
Implementar el portal del rol `DOCENTE`: ver sus secciones asignadas, registrar notas por bimestre, registrar asistencia diaria y consultar/descargar su horario.

## Dependencias previas
- 06 — Módulo Admin (asignaciones DocenteSeccionCurso, horarios, bimestres).

## Casos de uso cubiertos
CU-009, CU-012, CU-018, CU-019, CU-020, CU-037, CU-038.

## Alcance

### Servicios
- **`NotaService`**:
  - `registrarNotas(dscId, bimestreId, Map<estudianteId, valor>)` — upsert por (estudiante, dsc, bimestre).
  - Validación: 0 ≤ valor ≤ 20.
  - Validación: bimestre debe estar `ACTIVO`.
  - Tras guardar: calcular si el estudiante ya tiene 3+ desaprobados → disparar notificación.
- **`AsistenciaService`**:
  - `registrarAsistenciaDia(dscId, fecha, Map<estudianteId, estado>)`.
  - Validación: la fecha pertenece al año académico activo.
  - Tras guardar: recalcular % inasistencia del estudiante; si ≥30% → notificación.
  - Tardanza cuenta como 0.5 falta para el cálculo.
- **`HorarioService`**:
  - `obtenerHorarioDocente(docenteId)` — devuelve estructura semanal.
  - Exportar a PDF y Excel (ver 15).

### Controlador `DocenteController.java`
```
GET  /docente                                  → docente/dashboard.html
GET  /docente/notas                            → seleccionar sección/curso/bimestre
GET  /docente/notas/registrar?dsc=&bimestre=  → form con lista de estudiantes
POST /docente/notas                            → guardar
GET  /docente/asistencia                       → seleccionar sección/curso/fecha
GET  /docente/asistencia/registrar?dsc=&fecha= → form de checkboxes
POST /docente/asistencia                       → guardar
GET  /docente/horario                          → vista semanal
GET  /docente/horario/pdf                      → descarga PDF
GET  /docente/horario/excel                    → descarga Excel
```

### Vistas (`templates/docente/`)
- `dashboard.html` — secciones asignadas, próximas clases del día, accesos rápidos.
- `notas/{list,form}.html`
- `asistencia/{list,form}.html`
- `horario.html`

### Reglas
- El docente solo ve sus DSC asignados (filtrado por `Authentication`).
- No puede modificar notas de un bimestre `CERRADO`.
- La fecha de asistencia se restringe a días donde el horario indica que tiene clase con esa sección.
- Al registrar nota: si el bimestre está cerrado → 403 + mensaje.

## Criterios de aceptación
- [ ] Docente ve solo sus secciones/cursos.
- [ ] Registrar notas: lista correcta de estudiantes de la sección, validación 0–20.
- [ ] Registrar asistencia: 4 estados disponibles, tardanza marcada cuenta como 0.5 falta.
- [ ] Tras guardar 3+ notas desaprobadas → notificación generada.
- [ ] Tras superar el 30% de inasistencia → notificación.
- [ ] Bimestre CERRADO bloquea edición.
- [ ] Horario descargable en PDF y Excel.

## Pruebas mínimas
- Login como `jperez` → dashboard muestra 1°A Matemática.
- Registrar nota con valor 25 → error de validación.
- Marcar 30% faltas a un estudiante → notificación al director, TOE y padre.

## Notas
- El cálculo del 30% se hace contra el total de días con clase del docente con esa sección hasta la fecha actual.
- Una nota registrada "deja huella" — no se borra; se reemplaza vía upsert (mismo registro UNIQUE).
