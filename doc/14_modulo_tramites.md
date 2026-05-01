# 14 — Módulo de trámites con archivos adjuntos

## Objetivo
Implementar el flujo completo de trámites: el padre los crea con archivo adjunto; secretaria revisa y aprueba/rechaza; director aprueba/rechaza con respuesta. Si secretaria rechaza, el padre puede corregir y reenviar.

## Dependencias previas
- 07 — Secretaria (UI base de revisión).
- 08 — Director (UI base de revisión).
- 13 — Notificaciones (cada cambio de estado dispara notificación).

## Casos de uso cubiertos
CU-045, CU-046, CU-047, CU-048, CU-049, CU-050, CU-051, CU-052, CU-053, CU-054.

## Alcance

### Servicio `TramiteService`
```java
Tramite crear(Long padreId, Long estudianteId, Long tipoTramiteId, String descripcion, MultipartFile archivo);
Tramite reenviar(Long tramiteId, Long padreId, String descripcion, MultipartFile archivo); // solo si OBSERVADO
List<Tramite> listarPorPadre(Long padreId);
List<Tramite> listarPorEstadoSecretaria(); // ENVIADO + EN_REVISION_SECRETARIA + OBSERVADO
List<Tramite> listarPorEstadoDirector();   // EN_REVISION_DIRECTOR
Tramite obtener(Long id);

void tomarParaRevisionSecretaria(Long tramiteId, Long secretariaUserId); // ENVIADO → EN_REVISION_SECRETARIA
Tramite aprobarPorSecretaria(Long id, Long secretariaUserId);            // → APROBADO_SECRETARIA → EN_REVISION_DIRECTOR
Tramite rechazarPorSecretaria(Long id, Long secretariaUserId, String observaciones); // → OBSERVADO
Tramite aprobarPorDirector(Long id, Long directorUserId, String respuesta); // → APROBADO
Tramite rechazarPorDirector(Long id, Long directorUserId, String motivo);   // → RECHAZADO
```

### Almacenamiento de archivos
- Carpeta: `src/main/resources/static/uploads/tramites/`.
- Nombre del archivo guardado: `<tramiteId>_<UUID>.<ext>`.
- Validar extensión: PDF, JPG, PNG. Tamaño ≤ 10 MB (ya en config).
- Guardar `archivoNombre` (original) y `archivoRuta` (relativa, ej. `/uploads/tramites/123_abc.pdf`).
- Servir vía controlador `GET /padre/tramites/{id}/archivo` para autorización (no público directo).

### Controlador `TramiteController.java` (rutas del padre)
```
GET  /padre/tramites                          → list (estado de cada uno)
GET  /padre/tramites/nuevo                    → form (selecciona tipo, hijo, descripción, archivo)
POST /padre/tramites                          → crear
GET  /padre/tramites/{id}                     → detalle
GET  /padre/tramites/{id}/archivo             → descarga del adjunto (autorizada)
GET  /padre/tramites/{id}/corregir            → form con datos prellenados (solo si OBSERVADO)
POST /padre/tramites/{id}/reenviar            → reenviar
```

Las rutas de `/secretaria/tramites/*` y `/director/tramites/*` ya están en docs 07 y 08, pero su implementación de transición de estado vive en este servicio.

### Máquina de estados
```
ENVIADO ──→ EN_REVISION_SECRETARIA ──→ APROBADO_SECRETARIA ──→ EN_REVISION_DIRECTOR ──→ APROBADO
                                  │                                                 │
                                  └──→ OBSERVADO ←─────────────┐                    └──→ RECHAZADO
                                                                │
                                  (padre corrige y reenvía) ────┘  →  vuelve a EN_REVISION_SECRETARIA
```

### Reglas
- Solo el padre puede crear y reenviar.
- Solo secretaria puede aprobar/rechazar mientras `EN_REVISION_SECRETARIA`.
- Solo director puede aprobar/rechazar mientras `EN_REVISION_DIRECTOR`.
- Al subir archivo: validar extensión y tamaño antes de guardar.
- Al reenviar: el archivo nuevo reemplaza al anterior (se borra el archivo del filesystem viejo).
- Cada transición → notificación al destinatario correspondiente (ver doc/13).

### Vistas `templates/padre/tramites/`
- `list.html` — tabla con tipo, fecha, estado, acciones.
- `nuevo.html` — formulario.
- `detalle.html` — historial completo (fechas, observaciones, respuesta, link a archivo).
- `corregir.html` — formulario prellenado con observaciones de secretaria visibles.

## Criterios de aceptación
- [ ] El padre puede crear un trámite con archivo PDF ≤ 10 MB.
- [ ] El archivo se guarda con nombre único en `uploads/tramites/`.
- [ ] El padre ve el estado de su trámite en cada momento.
- [ ] Secretaria aprueba → trámite avanza a Director y se genera notificación al director.
- [ ] Secretaria rechaza con observaciones → padre puede corregir y reenviar.
- [ ] Director aprueba con respuesta → padre recibe notificación con respuesta.
- [ ] Director rechaza con motivo → padre recibe notificación con motivo.
- [ ] Solo el padre dueño puede descargar su archivo.
- [ ] Subir archivo > 10 MB → error claro.
- [ ] Subir archivo .exe → rechazado.

## Pruebas mínimas
- Crear trámite tipo T-002 → ver en lista del padre y de secretaria.
- Aprobar por secretaria → estado y notificaciones correctas.
- Rechazar por secretaria → padre corrige, reenvía y vuelve a la cola de secretaria.

## Notas
- El historial completo de un trámite vive en sus campos de fecha (`fechaEnvio`, `fechaRevisionSecretaria`, `fechaRevisionDirector`) y observaciones; no se requiere tabla auxiliar de auditoría salvo que se quiera detalle de cada reenvío.
- Si se requiere auditoría detallada de cambios de estado, se podría añadir una tabla `tramite_log` (no incluido en este alcance).
