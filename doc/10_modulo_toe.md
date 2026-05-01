# 10 — Módulo Coordinador TOE

## Objetivo
Implementar el portal del rol `COORDINADOR_TOE`: envío de notificaciones (masiva, grupal, individual) y consulta del historial completo de incidencias.

## Dependencias previas
- 06 — Admin (secciones, grados).
- 11 — Auxiliar (incidencias, ya que TOE solo las consulta).

> Nota: el módulo Auxiliar (11) crea las incidencias y el TOE (10) las consulta. Se puede desarrollar en paralelo si se respeta la interfaz `IncidenciaService.listarTodas()`.

## Casos de uso cubiertos
CU-025, CU-026, CU-032, CU-041..044.

## Alcance

### Servicios
- **`NotificacionService`** (parte de él):
  - `enviarMasiva(remitenteId, titulo, mensaje, Set<Rol> roles)` — destinatarios = todos los usuarios activos con esos roles.
  - `enviarGrupal(remitenteId, titulo, mensaje, Long seccionId, boolean incluirPadres)` — destinatarios = estudiantes/padres de esa sección.
  - `enviarIndividual(remitenteId, titulo, mensaje, Long destinatarioId)`.
  - `historialEnviadas(remitenteId, page)`.
- **`IncidenciaService`**:
  - `listarTodas(page, filtros)`.
  - `obtenerPorEstudiante(estudianteId)`.

### Controlador `ToeController.java`
```
GET  /toe                                       → toe/dashboard.html
GET  /toe/notificaciones                        → list (enviadas)
GET  /toe/notificaciones/nueva                  → menú: masiva | grupal | individual
GET  /toe/notificaciones/nueva/masiva           → form
POST /toe/notificaciones/nueva/masiva
GET  /toe/notificaciones/nueva/grupal           → form
POST /toe/notificaciones/nueva/grupal
GET  /toe/notificaciones/nueva/individual       → form (busca padre o usuario destino)
POST /toe/notificaciones/nueva/individual
GET  /toe/incidencias                           → list (paginado)
GET  /toe/incidencias/{id}                      → detalle (incluye historial del estudiante)
```

### Vistas (`templates/toe/`)
- `dashboard.html` — KPIs: notificaciones enviadas este mes, incidencias graves del mes, secciones con más incidencias.
- `notificaciones/{list,nueva,nueva-individual}.html` (`nueva.html` muestra el menú; `nueva-masiva.html`, `nueva-grupal.html`, `nueva-individual.html` los forms específicos).
- `incidencias/{list,detalle}.html`

### Reglas
- Notificación masiva: limitar selección a roles `ESTUDIANTE`, `PADRE`, `DOCENTE` (no rol técnico ADMIN).
- Notificación grupal por sección: notifica a padres y/o estudiantes; los del trío se eligen con checkboxes.
- Notificación individual: el destinatario puede ser un padre (con selección de su hijo asociado mostrado en el contexto) o cualquier usuario.
- Historial de incidencias: el TOE no puede crear ni editar incidencias, solo consultarlas.

## Criterios de aceptación
- [ ] El TOE puede enviar notificación masiva → todos los destinatarios la reciben en su campana.
- [ ] El TOE puede enviar notificación grupal a padres de la sección 1°A.
- [ ] El TOE puede enviar notificación individual a un padre específico.
- [ ] El historial de notificaciones enviadas es paginado y filtrable por fecha.
- [ ] El TOE ve todas las incidencias con filtros por sección, fecha y gravedad.
- [ ] El detalle de incidencia muestra el historial completo del estudiante.

## Pruebas mínimas
- Enviar masiva a rol PADRE → todos los padres del sistema tienen una nueva notificación.
- Enviar grupal a sección 1°A incluyendo padres → solo padres de hijos en 1°A reciben.
- Listar incidencias filtradas por gravedad GRAVE → solo aparecen las graves.

## Notas
- La generación masiva puede crear muchas filas en `notificaciones`; usar `saveAll` en lotes.
- Las notificaciones automáticas (incidencia nueva → padre) se disparan en el módulo Auxiliar (11) y/o en `NotificacionService` como punto central.
