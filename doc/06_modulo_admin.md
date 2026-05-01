# 06 — Módulo Administrador

## Objetivo
Implementar todas las funcionalidades CRUD y de gestión que corresponden al rol `ADMIN`: usuarios, docentes, secciones, cursos, horarios y bimestres.

## Dependencias previas
- 05 — DataInitializer cerrado.

## Casos de uso cubiertos
CU-004, CU-005, CU-006, CU-007, CU-028, CU-036, CU-057, parte de CU-001..003 (también para Secretaria), gestión de bimestres, secciones, cursos.

## Alcance

### Servicios (`service/`)
- **`UsuarioService`**: crear, editar, listar, restablecer contraseña (set DNI + temporal), activar/desactivar.
- **`DocenteService`**: CRUD + asignar a sección/curso.
- **`SeccionService`**: CRUD básico, listar por grado.
- **`CursoService`**: CRUD básico.
- **`HorarioService`**: CRUD + **validación de conflictos**:
  - No solapar horario del mismo docente en mismo día.
  - No solapar horario de la misma sección en mismo día.
  - No permitir bloques en el break (10:15–10:30).
  - Solo Lunes–Viernes y dentro de [07:45,12:45].
- **`BimestreService`**:
  - Crear bimestre asociado a un año académico.
  - Solo 1 bimestre puede estar `ACTIVO` por año.
  - **Cerrar bimestre** (CU-010, CU-011): calcula promedios; aquí se delega a `NotaService.calcularPromediosBimestrales(bimestreId)`.
- **`TipoTramiteService`**: CRUD para CU-057.

### Controladores (`controller/AdminController.java`)
Rutas (todas protegidas por `hasRole("ADMIN")`):

```
GET  /admin                                  → admin/dashboard.html
GET  /admin/usuarios                         → list
GET  /admin/usuarios/nuevo                   → form
POST /admin/usuarios                         → crear
GET  /admin/usuarios/editar/{id}             → form (edit)
POST /admin/usuarios/{id}                    → actualizar
POST /admin/usuarios/restablecer/{dni}       → reset password
POST /admin/usuarios/{id}/desactivar
GET  /admin/docentes                         → list
GET  /admin/docentes/nuevo                   → form
POST /admin/docentes                         → crear
GET  /admin/docentes/{id}/secciones          → asignar secciones/cursos
POST /admin/docentes/{id}/secciones          → guardar asignaciones
GET  /admin/secciones                        → list
GET  /admin/secciones/nuevo
POST /admin/secciones
GET  /admin/cursos                           → list
POST /admin/cursos                           → crear
GET  /admin/horarios                         → list (vista semanal por sección)
GET  /admin/horarios/nuevo
POST /admin/horarios                         → crear (con validación de conflicto)
GET  /admin/bimestres
GET  /admin/bimestres/nuevo
POST /admin/bimestres
POST /admin/bimestres/{id}/cerrar            → cierre + cálculo promedios
GET  /admin/tipos-tramite                    → CU-057
POST /admin/tipos-tramite
```

### Vistas (`templates/admin/`)
- `dashboard.html` — tarjetas con conteos: usuarios activos, docentes, secciones, bimestre activo, total estudiantes.
- `usuarios/{list,form}.html`
- `docentes/{list,form}.html` + `docentes/secciones.html`
- `secciones/{list,form}.html`
- `cursos/{list,form}.html`
- `horarios/{list,form}.html` (vista grilla semanal)
- `bimestres/{list,form}.html`
- `tipos-tramite/{list,form}.html`

### Validaciones especiales
- **Crear usuario**: validar `dni` único y `username` único antes de persistir; encriptar password (DNI por defecto), `passwordTemporal=true`.
- **Restablecer**: `password = bcrypt(dni)`, `passwordTemporal=true`. Generar notificación al usuario afectado: "Tu contraseña fue restablecida".
- **Crear horario**: query previa que detecta conflictos; si existe, devolver error con mensaje claro.
- **Cerrar bimestre**: solo el bimestre `ACTIVO` puede cerrarse; tras cerrar, dispara cálculo de promedios bimestrales para todos los estudiantes con notas en ese bimestre.

## Criterios de aceptación
- [ ] El admin puede crear, editar, listar, desactivar usuarios.
- [ ] El admin puede crear docentes con su usuario auto-generado.
- [ ] El admin puede asignar un docente a múltiples (sección, curso).
- [ ] Crear horarios bloquea correctamente los conflictos.
- [ ] Crear bimestre con estado ACTIVO desactiva el ACTIVO previo del mismo año.
- [ ] Cerrar bimestre calcula y guarda promedios.
- [ ] Restablecer contraseña fuerza cambio en el siguiente login.
- [ ] CU-057: el admin puede crear/editar/desactivar tipos de trámite.

## Pruebas mínimas
- Crear usuario → login → forzar cambio de contraseña.
- Crear horario duplicado → debe rechazarse con mensaje.
- Crear 2 bimestres ACTIVOS → el segundo desactiva al primero.
- Cerrar bimestre → verificar que se generan filas en cualquier tabla derivada de promedios o que las consultas calculadas devuelven valores.

## Notas
- El "cálculo de promedio bimestral" se implementa como una consulta agregada en `NotaService` (no se persiste; se calcula al vuelo por curso × estudiante × bimestre). El "cierre" simplemente marca `Bimestre.estado=CERRADO` y dispara las alertas de bajo rendimiento (≥3 desaprobados → notificar Director, TOE, Padre).
