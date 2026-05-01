# 13 — Módulo de notificaciones internas

## Objetivo
Implementar el sistema centralizado de notificaciones internas: visualización (campana 🔔 con contador), envío manual (TOE) y eventos automáticos disparados desde otros módulos.

## Dependencias previas
- Todos los módulos por rol (06–12) deben existir como puntos de origen de eventos.

## Casos de uso cubiertos
CU-039, CU-040 + automatización de los 4 eventos de alerta.

## Alcance

### Servicio central `NotificacionService`
Métodos que consumen otros módulos:
```java
void notificarInasistencia30(Long estudianteId);
void notificarBajoRendimiento(Long estudianteId, int areasDesaprobadas);
void notificarIncidencia(Long incidenciaId);
void notificarFaltaDocente(Long asistenciaDocenteId);
void notificarTramiteEnviado(Long tramiteId);
void notificarTramiteAprobadoPorSecretaria(Long tramiteId);
void notificarTramiteRechazadoPorSecretaria(Long tramiteId);
void notificarTramiteAprobadoPorDirector(Long tramiteId);
void notificarTramiteRechazadoPorDirector(Long tramiteId);

// para el TOE
List<Notificacion> enviarMasiva(Long remitenteId, String titulo, String mensaje, Set<Rol> roles);
List<Notificacion> enviarGrupal(Long remitenteId, String titulo, String mensaje, Long seccionId, boolean estudiantes, boolean padres);
Notificacion enviarIndividual(Long remitenteId, String titulo, String mensaje, Long destinatarioId);

// para el navbar / panel
List<Notificacion> listarPorUsuario(Long usuarioId, Pageable page);
long contarNoLeidas(Long usuarioId);
void marcarLeida(Long notificacionId, Long usuarioId);
```

### Disparadores (donde inyectar el servicio)
- **`AsistenciaService`** (al guardar asistencia diaria): si % inasistencia ≥ 30 → `notificarInasistencia30`.
- **`NotaService`** (al guardar nota): si tras la inserción el estudiante tiene 3+ áreas desaprobadas (promedio < 11 por curso) en el bimestre → `notificarBajoRendimiento`.
- **`IncidenciaService`** (al guardar): `notificarIncidencia`.
- **`AsistenciaDocenteService`** (al guardar con FALTA): `notificarFaltaDocente`.
- **`TramiteService`** (en cada transición): los respectivos métodos.

### Componente común: campana + panel
- **`fragments/nav.html`**:
  - Icono campana con `<span>` mostrando `count` (consulta a `/notificaciones/count` AJAX o renderizado en cada request mediante `@ControllerAdvice`).
  - Click → desplegable con últimas 5 notificaciones.
  - "Ver todas" → `/notificaciones`.

### Controlador `NotificacionController.java`
```
GET  /notificaciones                          → list paginado del usuario logueado
GET  /notificaciones/{id}                     → marcar leída + redirect a urlAccion (si existe) o quedarse
POST /notificaciones/{id}/leer                → marcar leída (AJAX)
GET  /notificaciones/count                    → JSON {count: N}
POST /notificaciones/marcar-todas             → marcar todas como leídas
```

### Vista `templates/notificaciones/list.html`
- Tabla con: fecha, título, mensaje (preview), estado, link al detalle.
- Filtros por tipo y estado.

### `@ControllerAdvice GlobalModelAttributes`
- Inyecta `notificacionesNoLeidas` y `notificacionesPreview` en todos los modelos para que el fragmento `nav.html` siempre tenga los datos.

## Criterios de aceptación
- [ ] La campana muestra el contador correcto en cada vista.
- [ ] Marcar una notificación como leída la quita del contador.
- [ ] Los 4 eventos automáticos disparan notificaciones a los destinatarios correctos.
- [ ] El TOE puede generar notificaciones masivas/grupales/individuales y todas llegan.
- [ ] Las notificaciones de trámites llegan en cada cambio de estado.
- [ ] No se generan duplicados: si un estudiante ya superó 30% y se marca otra falta, no se notifica de nuevo (idempotencia: una notificación por (estudiante, evento, día)).

## Pruebas mínimas
- Auxiliar registra incidencia → padre, director y TOE ven contador +1.
- Padre marca como leída → contador -1.
- Docente marca 3 desaprobados → notificación a padre, director y TOE.

## Notas
- La idempotencia se logra con un campo `claveEvento` (ej. `INASISTENCIA_30:est001:2026-05-01`) único por usuario destinatario para evitar duplicados.
- Las notificaciones nunca se borran, solo se marcan como leídas (auditoría).
