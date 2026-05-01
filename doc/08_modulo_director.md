# 08 — Módulo Director

## Objetivo
Implementar las vistas y operaciones que corresponden al rol `DIRECTOR`: monitoreo completo de estudiantes y docentes, reportes, y aprobación final de trámites.

## Dependencias previas
- 06 — Módulo Admin (bimestres, asistencias docentes).
- 07 — Módulo Secretaria (estudiantes, matrículas).

## Casos de uso cubiertos
CU-017, CU-026, CU-030..034, CU-052..054, parte de CU-014..016.

## Alcance

### Servicios
Reutiliza servicios existentes (`EstudianteService`, `DocenteService`, `NotaService`, `AsistenciaService`, `IncidenciaService`, `HorarioService`, `AsistenciaDocenteService`, `TramiteService`, `BimestreService`, `ReporteService`).

Métodos nuevos requeridos:
- `EstudianteService.obtenerHistorialAcademico(id)` — devuelve estructura agregada con notas por bimestre, asistencia y promedios.
- `IncidenciaService.listarPorEstudiante(id, page)`.
- `DocenteService.listarConHorario()`.
- `BimestreService.cerrar(id)` — el director es quien lo invoca formalmente.
- `TramiteService.aprobarPorDirector(id, respuesta)` y `rechazarPorDirector(id, motivo)`.

### Controlador `DirectorController.java`
```
GET  /director                                → director/dashboard.html
GET  /director/estudiantes                    → list (filtros)
GET  /director/estudiantes/{id}/notas         → vista detallada por bimestre
GET  /director/estudiantes/{id}/asistencia
GET  /director/estudiantes/{id}/incidencias
GET  /director/docentes                       → list
GET  /director/docentes/{id}/horario
GET  /director/docentes/{id}/asistencia
GET  /director/tramites                       → list (estado=EN_REVISION_DIRECTOR)
GET  /director/tramites/{id}                  → detalle
POST /director/tramites/{id}/aprobar
POST /director/tramites/{id}/rechazar
GET  /director/reportes                       → index (panel de reportes)
POST /director/bimestres/{id}/cerrar          → cierre formal del bimestre (también CU-010,011)
```

### Vistas (`templates/director/`)
- `dashboard.html` — KPIs: estudiantes en riesgo (>30% inasistencia), estudiantes con 3+ desaprobados, trámites pendientes, faltas docentes esta semana.
- `estudiantes/{list,notas,asistencia,incidencias}.html`
- `docentes/{list,horario,asistencia}.html`
- `tramites/{list,detalle}.html`
- `reportes/index.html`

### Reglas
- El director es el único rol con visibilidad completa cruzada (todos los estudiantes + todos los docentes).
- Aprobar trámite por director: estado `APROBADO`, persiste `respuestaDirector` y `revisadoPorDirector`, notifica al padre.
- Rechazar trámite por director: estado `RECHAZADO` con motivo, notifica al padre.
- Al cerrar bimestre: dispara cálculo de promedios + alertas de bajo rendimiento (3+ desaprobados → notificar padre, TOE y al propio director).

## Criterios de aceptación
- [ ] El director ve la lista completa de estudiantes con filtros.
- [ ] Las notas se muestran agrupadas por bimestre y curso, con promedios.
- [ ] La asistencia se muestra con totales (P, T, F, J) y % de inasistencia.
- [ ] Las incidencias se listan en orden cronológico inverso.
- [ ] El director puede aprobar/rechazar un trámite que ya pasó por secretaria.
- [ ] Cerrar un bimestre actualiza estado y dispara notificaciones.
- [ ] Dashboard muestra los 4 KPIs con datos reales.

## Pruebas mínimas
- Login como director → dashboard carga sin errores.
- Aprobar un trámite → estado pasa a APROBADO y aparece notificación en el padre.
- Cerrar bimestre con estudiantes con 3+ desaprobados → notificaciones generadas.

## Notas
- El director NO crea usuarios, NO matricula y NO registra notas.
- Las acciones del director son de revisión, aprobación y reporte.
