# 12 — Módulos Estudiante y Padre

## Objetivo
Implementar los portales de **consulta** del rol `ESTUDIANTE` (sus propios datos) y del rol `PADRE` (datos de su(s) hijo(s)). El módulo de trámites del padre se desarrolla en doc/14.

## Dependencias previas
- 09 — Módulo Docente (notas y asistencia ya generadas).
- 06 — Admin (horarios, secciones).

## Casos de uso cubiertos
- Estudiante: CU-008 (login), CU-021 (parte de), CU-037, CU-038.
- Padre: CU-021, CU-022, CU-023, CU-055, CU-056. (CU-045..047, 051 → doc 14)

## Alcance

### Servicios
Reutiliza:
- `NotaService.consultarPorEstudiante(id, anio)` — agrupado por bimestre y curso, con promedio.
- `AsistenciaService.consultarPorEstudiante(id, fechaIni, fechaFin)` — totales y % inasistencia.
- `IncidenciaService.listarPorEstudiante(id)`.
- `HorarioService.obtenerHorarioPorSeccion(seccionId)`.

### Controlador `EstudianteController.java`
```
GET /estudiante                                → estudiante/dashboard.html
GET /estudiante/notas                          → notas por bimestre y curso
GET /estudiante/asistencia                     → resumen asistencia
GET /estudiante/horario                        → grilla semanal
GET /estudiante/horario/pdf                    → descarga PDF
GET /estudiante/cursos                         → lista de cursos del año
```

### Controlador `PadreController.java`
```
GET /padre                                     → padre/dashboard.html (selector de hijo)
GET /padre/hijos/{idHijo}/notas
GET /padre/hijos/{idHijo}/asistencia
GET /padre/hijos/{idHijo}/incidencias
GET /padre/hijos/{idHijo}/horario              → CU-056
```

### Vistas (`templates/estudiante/`)
- `dashboard.html` — saludo + resumen del bimestre actual + próximas clases.
- `notas.html` — tabla bimestre × curso con promedios.
- `asistencia.html` — gráfico simple (barras) y tabla diaria.
- `horario.html` — grilla L–V × franjas.
- `cursos.html` — lista de cursos con docente.

### Vistas (`templates/padre/`)
- `dashboard.html` — selector de hijo (si tiene >1) + accesos rápidos.
- `notas.html` / `asistencia.html` / `incidencias.html` — análogas a estudiante pero filtradas por hijo seleccionado.

### Reglas
- El estudiante solo ve **sus propios** datos (filtrado por `Authentication` → `Usuario` → `Estudiante`).
- El padre solo ve datos de **sus hijos**:
  - En `PadreController`, antes de servir, validar que `idHijo` esté en la lista `padre.getHijos()`.
  - Si no, devolver 403.
- Si el padre tiene un solo hijo, el dashboard muestra directamente al hijo.
- Si tiene varios, el dashboard muestra una tarjeta por hijo y rutas con `{idHijo}`.

## Criterios de aceptación
- [ ] El estudiante `est001` ve solo sus notas, asistencias y horario.
- [ ] El padre `pad001` ve la información de su hijo `est001`.
- [ ] Acceder a `/padre/hijos/<otro>/notas` con un id que no le pertenece → 403.
- [ ] El selector de hijo funciona si el padre tiene varios.
- [ ] El horario se descarga en PDF correctamente.
- [ ] Las incidencias del hijo se muestran en orden cronológico.

## Pruebas mínimas
- Login como `est001` → ver dashboard con notas.
- Login como `pad001` → ver tarjeta del hijo + acceder a notas.
- Login como `pad001` y forzar URL con id ajeno → 403.

## Notas
- El padre y el estudiante NO modifican nada en este módulo (solo consulta).
- La gestión de trámites del padre va en doc/14.
- Si el sistema escala, se podría unificar el render de notas/asistencia entre estudiante y padre con un fragmento Thymeleaf compartido.
