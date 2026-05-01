# 00 — PLAN MAESTRO end-to-end

Sistema de Gestión Académica · I.E. "San Francisco de Asís" — Huanta, Ayacucho.

Este documento es la hoja de ruta completa. Cada entregable tiene su propio archivo con detalle de alcance, archivos a crear, criterios de aceptación, pruebas y dependencias.

---

## Objetivo del proyecto

Construir un sistema web monolítico con Spring Boot + PostgreSQL + Thymeleaf que cubra los 57 casos de uso del SGA para 8 roles, con módulos de matrícula, notas, asistencia, horarios, incidencias, trámites con adjuntos, notificaciones internas y reportes PDF/Excel.

## Convenciones de planificación

- Cada entregable se documenta en `doc/<NN>_<nombre>.md`.
- Cada entregable cierra cuando: compila, pasa pruebas locales mínimas, y los criterios de aceptación están marcados.
- Se trabaja en orden — los entregables tardíos dependen de los previos (ver tabla de dependencias).
- No se introducen abstracciones especulativas: lo que pide el caso de uso, ni más ni menos.
- Toda decisión de diseño relevante se anota dentro del documento del entregable correspondiente.

## Roadmap por fases

### Fase 0 — Fundación (entregables 01–05)
Pone el cimiento: dependencias completas, modelo de dominio, repos, seguridad y datos semilla. Sin esto, ningún módulo funcional puede existir.

| # | Entregable | Por qué primero |
|---|------------|-----------------|
| 01 | Setup inicial y dependencias | iText, Apache POI y la config inicial habilitan los entregables siguientes. |
| 02 | Modelo de dominio | Las 19 entidades son la base del resto. |
| 03 | Repositorios | Acceso a datos para todos los módulos. |
| 04 | Seguridad y autenticación | Sin login, ningún módulo funcional puede protegerse. |
| 05 | DataInitializer | Datos de prueba para cada rol; permite probar los módulos. |

### Fase 1 — Módulos por rol (entregables 06–12)
Cada módulo cubre los casos de uso del rol y sus pantallas. Se desarrollan en orden de dependencia: Admin primero (crea las entidades base), luego Secretaria, Director, Docente, TOE, Auxiliar, y al final Estudiante/Padre que consumen lo generado por los demás.

| # | Entregable | Casos de uso cubiertos |
|---|------------|------------------------|
| 06 | Módulo Administrador | CU-004..007, CU-028, CU-036, CU-057 + gestión de bimestres, secciones, cursos |
| 07 | Módulo Secretaria | CU-001..003, CU-024, parte de CU-014..016 |
| 08 | Módulo Director | CU-017, CU-026, CU-030..034, parte de CU-014..016, cierre de bimestre |
| 09 | Módulo Docente | CU-009, CU-012, CU-018..020, CU-037..038 |
| 10 | Módulo Coordinador TOE | CU-025, CU-026, CU-032, CU-041..044 |
| 11 | Módulo Auxiliar | CU-027, CU-035 |
| 12 | Módulos Estudiante y Padre | CU-021..023, CU-037..038, CU-055..056 |

### Fase 2 — Módulos transversales (entregables 13–15)
Atraviesan a todos los roles. Se hacen al final porque consumen información de todos los módulos previos.

| # | Entregable | Casos de uso cubiertos |
|---|------------|------------------------|
| 13 | Notificaciones internas | CU-039..040 + alertas automáticas (incidencia nueva, 30% inasistencia, 3+ desaprobados, falta docente) |
| 14 | Trámites con archivos | CU-045..054 |
| 15 | Reportes PDF/Excel y deploy | CU-014..016, CU-038 + WhatsApp en login + deploy |

---

## Dependencias entre entregables

```
01 ─→ 02 ─→ 03 ─→ 04 ─→ 05 ──┬──→ 06 ──┬──→ 07 ──┬──→ 13
                              │         │         │
                              ├──→ 08   ├──→ 09 ──┤
                              │         │         │
                              ├──→ 10 ──┤         ├──→ 14
                              │         │         │
                              └──→ 11   └──→ 12 ──┴──→ 15
```

Reglas:
- Ningún entregable de Fase 1 arranca sin Fase 0 cerrada.
- Notificaciones (13) depende de los módulos que disparan los eventos (06–11).
- Trámites (14) depende de los módulos Padre, Secretaria, Director.
- Reportes (15) depende de toda la data acumulada.

---

## Cronograma sugerido

Asumiendo 1 desarrollador trabajando ~4 h/día.

| Semana | Entregables | Días estimados |
|--------|-------------|----------------|
| 1 | 01, 02, 03 | 5 |
| 2 | 04, 05 | 5 |
| 3 | 06 (Admin) | 5 |
| 4 | 07 (Secretaria), 08 (Director) | 5 |
| 5 | 09 (Docente), 10 (TOE), 11 (Auxiliar) | 5 |
| 6 | 12 (Estudiante/Padre), 13 (Notificaciones) | 5 |
| 7 | 14 (Trámites) | 5 |
| 8 | 15 (Reportes y deploy) | 5 |

Total: ~8 semanas (~40 días útiles).

---

## Criterios de cierre por fase

**Fase 0 cerrada cuando:**
- `mvn spring-boot:run` levanta el proyecto sin errores.
- BD `SGA_IE_San_Francisco_de_Asis` tiene las 19 tablas creadas.
- Los 8 usuarios de prueba existen y pueden hacer login.
- Cada rol entra a un dashboard placeholder protegido por su rol.

**Fase 1 cerrada cuando:**
- Cada rol puede ejecutar todos los CU de su columna en la matriz de permisos.
- Las pantallas de listado, alta, edición y borrado funcionan.
- La validación cliente y servidor está activa.

**Fase 2 cerrada cuando:**
- Las notificaciones automáticas se disparan en los 4 eventos clave.
- Un padre puede crear, adjuntar archivo, y ver el flujo completo de un trámite.
- Reportes PDF y Excel se descargan correctamente.
- Botón de WhatsApp funcional en login.
- App empaquetada como `.jar` y desplegada en entorno de prueba.

---

## Riesgos y mitigaciones

| Riesgo | Mitigación |
|--------|-----------|
| Conflicto Spring Security 6 vs Thymeleaf extras | Usar `thymeleaf-extras-springsecurity6` (ya en pom). |
| Spring Boot 3 ≠ "4.0.6" mencionado en CLAUDE original | El pom usa 3.5.14 — se documenta y usa la versión real instalada. |
| Cierre de bimestre con cálculos costosos | Hacer el cálculo en una transacción y ofrecer rollback si falla. |
| Subida masiva de archivos por padres | Limitar a 10 MB por archivo, validar extensión (PDF/JPG/PNG). |
| Sesiones expiradas a media operación | Mensaje claro y redirect a login con mensaje. |
| Notas duplicadas (estudiante × bimestre × DSC) | Constraint UNIQUE en BD + validación en service. |

---

## Cómo trabajar cada entregable

1. Abrir `doc/<NN>_<nombre>.md`.
2. Revisar dependencias y prerequisitos.
3. Ejecutar las tareas en el orden listado.
4. Validar criterios de aceptación uno por uno.
5. Marcar el checkbox del entregable en `CLAUDE.md` y en este plan maestro.
6. Solo entonces pasar al siguiente.
