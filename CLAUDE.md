# SGA — Sistema de Gestión Académica
# I.E. "San Francisco de Asís" — Huanta, Ayacucho

## ¿Qué es el SGA?

Sistema de gestión académica web para la Institución Educativa "San Francisco de Asís" de Huanta, Ayacucho. Desarrollado con Java + Spring Boot + PostgreSQL + Thymeleaf. Gestiona matrículas, notas, asistencia, horarios, incidencias, trámites, notificaciones y reportes para el nivel secundaria (1° a 5°, 649 estudiantes, 44 docentes, 27 secciones).

---

## Flujo principal

1. El **Administrador** registra docentes, crea usuarios con roles, gestiona secciones, cursos, horarios y bimestres.
2. La **Secretaria** registra estudiantes, gestiona matrículas, revisa trámites y genera reportes.
3. El **Director** visualiza reportes completos de estudiantes y docentes, revisa y responde trámites aprobados por secretaria.
4. El **Docente** registra notas y asistencia diaria de sus secciones asignadas.
5. El **Coordinador TOE** envía notificaciones masivas, grupales e individuales, y lleva el historial de incidencias de todos los estudiantes.
6. El **Auxiliar** registra incidencias de estudiantes y controla la asistencia diaria de los docentes.
7. El **Estudiante** consulta sus notas, asistencia, horario y cursos.
8. El **Padre de familia** consulta notas, asistencia e incidencias de su(s) hijo(s), y puede enviar trámites con archivos adjuntos.
9. Si un usuario olvida su contraseña → contacta al admin por WhatsApp → admin restablece usando DNI → sistema obliga cambio en el próximo inicio de sesión.
10. Las **alertas** se generan automáticamente y aparecen como notificaciones en pantalla según el rol.

---

## Roles (8 en total)

- `ADMIN` — Administrador: gestión total del sistema (usuarios, roles, secciones, cursos, horarios, bimestres)
- `SECRETARIA` — Secretaria: registra estudiantes, gestiona matrículas, revisa trámites y genera reportes
- `DIRECTOR` — Director: visualiza reportes completos de estudiantes y docentes, aprueba/rechaza trámites
- `DOCENTE` — Docente: registra notas y asistencia de sus secciones asignadas
- `COORDINADOR_TOE` — Coordinador TOE: envía notificaciones y lleva historial de incidencias
- `AUXILIAR` — Auxiliar: registra incidencias de estudiantes y asistencia de docentes
- `ESTUDIANTE` — Estudiante: consulta notas, asistencia, horario y cursos
- `PADRE` — Padre de familia: consulta información de su(s) hijo(s) y gestiona trámites

---

## Permisos por rol

| Función | ADMIN | SECRETARIA | DIRECTOR | DOCENTE | TOE | AUXILIAR | ESTUDIANTE | PADRE |
|---|---|---|---|---|---|---|---|---|
| Crear usuarios y roles | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Restablecer contraseñas | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Gestionar secciones y cursos | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Gestionar horarios | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Gestionar bimestres | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Registrar docentes | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Registrar estudiantes | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Matricular estudiantes | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Generar constancias | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Generar reportes | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Ver reportes de estudiantes | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Ver reportes de docentes | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Revisar trámites | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Registrar notas | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Registrar asistencia estudiantes | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Enviar notificaciones masivas | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Ver historial incidencias | ❌ | ❌ | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Registrar incidencias | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| Registrar asistencia docentes | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| Ver notas y asistencia propias | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| Gestionar trámites | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| Ver info de sus hijos | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |

---

## Estados

### Matrícula
`PENDIENTE` → `ACTIVA` → `RETIRADO` / `TRASLADADO`

### Asistencia estudiantes y docentes
`PRESENTE` | `TARDANZA` | `FALTA` | `JUSTIFICADO`

### Bimestre
`ACTIVO` | `CERRADO`

### Notificación
`NO_LEIDA` | `LEIDA`

### Trámite
`ENVIADO` → `EN_REVISION_SECRETARIA` → `OBSERVADO` → `APROBADO_SECRETARIA` → `EN_REVISION_DIRECTOR` → `APROBADO` / `RECHAZADO`

---

## Reglas de negocio

- El **administrador** es el único que crea y gestiona usuarios y roles
- Los **estudiantes** no se registran solos, los registra el admin o la secretaria
- Las **notas** van del 0 al 20 (sistema peruano)
- Los **bimestres** son 4 por año académico y son **año-específicos**
- Solo puede haber **un bimestre activo** a la vez
- El **director cierra** el bimestre → sistema calcula promedios automáticamente
- Las **tardanzas** de estudiantes cuentan como 0.5 faltas
- Si un estudiante supera el **30% de inasistencias** → alerta a Director, Coordinador TOE y Padre
- Si un estudiante tiene **3 o más áreas desaprobadas** → alerta a Director, Coordinador TOE y Padre
- Si un estudiante tiene **nueva incidencia** → alerta a Director, Coordinador TOE y Padre correspondiente
- Si un docente tiene **falta registrada** → alerta al Director
- El promedio anual = (B1 + B2 + B3 + B4) / 4
- Si el estudiante desaprueba **3 o más áreas** → repite el año
- La **contraseña temporal** = DNI del usuario
- Al iniciar sesión con contraseña temporal → sistema obliga a cambiarla
- El **admin nunca puede ver** contraseñas (BCrypt encriptado)
- Sesiones inactivas por más de **30 minutos** se cierran automáticamente
- Un padre puede tener **varios hijos** → portal muestra selector de hijo
- El **horario es fijo** para los 4 bimestres del año académico
- No se puede asignar **2 cursos al mismo docente** en el mismo día y hora
- No se puede asignar **2 cursos a la misma sección** en el mismo día y hora
- El horario va de **Lunes a Viernes de 7:45 a 12:45** con break de 10:15 a 10:30
- Los archivos de trámites se guardan en `static/uploads/tramites/`
- Un trámite pasa primero por **secretaria** antes de llegar al **director**
- Si secretaria rechaza el trámite → padre puede **corregir y reenviar**
- El **Coordinador TOE** puede notificar individualmente al padre de un estudiante específico

---

## Stack tecnológico

| Área | Tecnología |
|------|-----------|
| Lenguaje | **Java 17** |
| Framework Backend | **Spring Boot 3.5.14** |
| Seguridad | **Spring Security** (BCrypt + roles) |
| ORM | **Spring Data JPA** + Hibernate |
| Base de datos | **PostgreSQL** |
| Vistas | **Thymeleaf** + HTML + CSS + JS |
| Reportes PDF | **iText 5.5.13.3** |
| Reportes Excel | **Apache POI 5.2.3** |
| Subida de archivos | **Spring MultipartFile** |
| DevTools | **Spring Boot DevTools** |
| IDE | **Eclipse / IntelliJ IDEA** |
| Control de versiones | **Git / GitHub** |

---

## Paquete base del proyecto

`com.sga.sistema_gestion_academica`

Subpaquetes:
- `config` — SecurityConfig, DataInitializer, WebConfig
- `model` — entidades JPA
- `repository` — interfaces Spring Data JPA
- `service` — lógica de negocio
- `controller` — controladores Thymeleaf (web)
- `dto` — Data Transfer Objects para formularios y reportes
- `util` — utilitarios (PDF, Excel, validadores)

---

## Entidades del modelo (19 en total)

```
01. Usuario              → todos los usuarios del sistema (login + rol)
02. Estudiante           → datos del estudiante + vínculo a PadreFamilia + Usuario
03. Docente              → datos del docente + vínculo a Usuario
04. PadreFamilia         → datos del padre + vínculo a Usuario + lista de hijos
05. Grado                → 1° al 5° de secundaria
06. Seccion              → A, B, C por grado
07. Curso                → áreas curriculares (Matemática, Comunicación, etc.)
08. DocenteSeccionCurso  → tabla join: qué docente enseña qué curso en qué sección
09. AnioAcademico        → año escolar con fecha inicio, fin y estado
10. Matricula            → matrícula del estudiante por año académico
11. Bimestre             → 4 bimestres por año, año-específicos (numero + anioAcademico)
12. Nota                 → calificación por estudiante, DocenteSeccionCurso y bimestre
13. Asistencia           → asistencia diaria de estudiantes por DocenteSeccionCurso
14. AsistenciaDocente    → asistencia diaria de docentes registrada por auxiliar
15. Incidencia           → incidencias de conducta registradas por auxiliar
16. Horario              → horario semanal (día, hora inicio, hora fin, DocenteSeccionCurso)
17. Notificacion         → alertas internas del sistema para todos los roles
18. Tramite              → trámites enviados por padres con archivo adjunto
19. TipoTramite          → catálogo de tipos de trámites con sus requisitos
```

---

## Relaciones del modelo

```
PadreFamilia      (1) ────→ (N) Estudiante
Estudiante        (N) ────→ (1) Grado
Estudiante        (N) ────→ (1) Seccion
Estudiante        (1) ────→ (1) Usuario
PadreFamilia      (1) ────→ (1) Usuario
Docente           (1) ────→ (1) Usuario
Docente           (1) ────→ (N) DocenteSeccionCurso
Seccion           (1) ────→ (N) DocenteSeccionCurso
Curso             (1) ────→ (N) DocenteSeccionCurso
Nota              (N) ────→ (1) DocenteSeccionCurso
Nota              (N) ────→ (1) Estudiante
Nota              (N) ────→ (1) Bimestre
Asistencia        (N) ────→ (1) DocenteSeccionCurso
Asistencia        (N) ────→ (1) Estudiante
AsistenciaDocente (N) ────→ (1) Docente
AsistenciaDocente (N) ────→ (1) Usuario (auxiliar que registró)
Incidencia        (N) ────→ (1) Estudiante
Incidencia        (N) ────→ (1) Usuario (auxiliar que registró)
Horario           (N) ────→ (1) DocenteSeccionCurso
Notificacion      (N) ────→ (1) Usuario (destinatario)
Notificacion      (N) ────→ (1) Usuario (remitente)
Matricula         (N) ────→ (1) Estudiante
Matricula         (N) ────→ (1) AnioAcademico
Bimestre          (N) ────→ (1) AnioAcademico
Tramite           (N) ────→ (1) PadreFamilia
Tramite           (N) ────→ (1) Estudiante
Tramite           (N) ────→ (1) TipoTramite
Tramite           (N) ────→ (1) Usuario (revisadoPorSecretaria)
Tramite           (N) ────→ (1) Usuario (revisadoPorDirector)
```

---

## Estructura del proyecto

```
Sistema_Gestion_Academica/
├── doc/                            ← contexto de cada entregable
│   ├── 00_PLAN_MAESTRO.md
│   ├── 01_setup_inicial.md
│   ├── 02_modelo_dominio.md
│   ├── ...
├── src/
│   └── main/
│       ├── java/
│       │   └── com/sga/sistema_gestion_academica/
│       │       ├── config/
│       │       │   ├── SecurityConfig.java
│       │       │   ├── WebConfig.java
│       │       │   └── DataInitializer.java
│       │       ├── model/
│       │       │   ├── Usuario.java
│       │       │   ├── Estudiante.java
│       │       │   ├── Docente.java
│       │       │   ├── PadreFamilia.java
│       │       │   ├── Grado.java
│       │       │   ├── Seccion.java
│       │       │   ├── Curso.java
│       │       │   ├── DocenteSeccionCurso.java
│       │       │   ├── AnioAcademico.java
│       │       │   ├── Matricula.java
│       │       │   ├── Bimestre.java
│       │       │   ├── Nota.java
│       │       │   ├── Asistencia.java
│       │       │   ├── AsistenciaDocente.java
│       │       │   ├── Incidencia.java
│       │       │   ├── Horario.java
│       │       │   ├── Notificacion.java
│       │       │   ├── Tramite.java
│       │       │   └── TipoTramite.java
│       │       ├── repository/
│       │       ├── service/
│       │       ├── controller/
│       │       ├── dto/
│       │       ├── util/
│       │       └── SistemaGestionAcademicaApplication.java
│       └── resources/
│           ├── templates/
│           │   ├── fragments/nav.html
│           │   ├── auth/{login.html, cambiar-password.html}
│           │   ├── admin/...
│           │   ├── secretaria/...
│           │   ├── director/...
│           │   ├── docente/...
│           │   ├── toe/...
│           │   ├── auxiliar/...
│           │   ├── estudiante/...
│           │   ├── padre/...
│           │   └── notificaciones/list.html
│           ├── static/
│           │   ├── css/style.css
│           │   ├── js/main.js
│           │   └── uploads/tramites/
│           └── application.properties
├── pom.xml
└── CLAUDE.md
```

---

## Rutas del sistema

```
/login
/logout
/cambiar-password

/admin
/admin/usuarios
/admin/usuarios/nuevo
/admin/usuarios/editar/{id}
/admin/usuarios/restablecer/{dni}
/admin/docentes
/admin/docentes/nuevo
/admin/docentes/{id}/secciones
/admin/secciones
/admin/secciones/nuevo
/admin/cursos
/admin/cursos/nuevo
/admin/horarios
/admin/horarios/nuevo
/admin/bimestres
/admin/bimestres/nuevo
/admin/bimestres/{id}/cerrar

/secretaria
/secretaria/estudiantes
/secretaria/estudiantes/nuevo
/secretaria/matriculas
/secretaria/matriculas/nuevo
/secretaria/tramites
/secretaria/tramites/{id}
/secretaria/tramites/{id}/aprobar
/secretaria/tramites/{id}/rechazar
/secretaria/constancias/{id}
/secretaria/reportes
/secretaria/reportes/notas/pdf
/secretaria/reportes/notas/excel
/secretaria/reportes/asistencia/pdf
/secretaria/reportes/asistencia/excel

/director
/director/estudiantes
/director/estudiantes/{id}/notas
/director/estudiantes/{id}/asistencia
/director/estudiantes/{id}/incidencias
/director/docentes
/director/docentes/{id}/horario
/director/docentes/{id}/asistencia
/director/tramites
/director/tramites/{id}
/director/tramites/{id}/aprobar
/director/tramites/{id}/rechazar
/director/reportes

/docente
/docente/notas
/docente/asistencia
/docente/horario
/docente/horario/pdf
/docente/horario/excel

/toe
/toe/notificaciones
/toe/notificaciones/nueva
/toe/notificaciones/nueva/masiva
/toe/notificaciones/nueva/grupal
/toe/notificaciones/nueva/individual
/toe/incidencias
/toe/incidencias/{id}

/auxiliar
/auxiliar/incidencias
/auxiliar/incidencias/nuevo
/auxiliar/asistencia-docentes
/auxiliar/asistencia-docentes/nuevo

/estudiante
/estudiante/notas
/estudiante/asistencia
/estudiante/horario
/estudiante/horario/pdf
/estudiante/cursos

/padre
/padre/hijos/{id}/notas
/padre/hijos/{id}/asistencia
/padre/hijos/{id}/incidencias
/padre/tramites
/padre/tramites/nuevo
/padre/tramites/{id}

/notificaciones
/notificaciones/{id}/leer
```

---

## Casos de uso (57 en total)

| Código | Nombre | Actor |
|--------|--------|-------|
| CU-001 | Registrar estudiante | Admin, Secretaria |
| CU-002 | Matricular estudiante | Admin, Secretaria |
| CU-003 | Listar estudiantes por sección | Admin, Secretaria, Director |
| CU-004 | Registrar docente | Admin |
| CU-005 | Asignar docente a sección y curso | Admin |
| CU-006 | Crear usuario | Admin |
| CU-007 | Asignar rol | Admin |
| CU-008 | Iniciar sesión | Todos |
| CU-009 | Registrar nota por bimestre | Docente |
| CU-010 | Calcular promedio bimestral | Sistema |
| CU-011 | Calcular promedio anual | Sistema |
| CU-012 | Registrar asistencia diaria de estudiantes | Docente |
| CU-013 | Calcular inasistencias acumuladas | Sistema |
| CU-014 | Generar reporte de notas | Admin, Secretaria, Director |
| CU-015 | Generar reporte de asistencia | Admin, Secretaria, Director |
| CU-016 | Exportar reporte PDF/Excel | Admin, Secretaria, Director |
| CU-017 | Ver historial académico del estudiante | Director |
| CU-018 | Ver secciones asignadas | Docente |
| CU-019 | Registrar notas desde portal docente | Docente |
| CU-020 | Registrar asistencia desde portal docente | Docente |
| CU-021 | Ver notas de mi hijo | Padre |
| CU-022 | Ver asistencia de mi hijo | Padre |
| CU-023 | Ver promedio bimestral | Padre |
| CU-024 | Generar constancia de matrícula | Admin, Secretaria |
| CU-025 | Monitorear rendimiento de sección | Coordinador TOE |
| CU-026 | Ver incidencias de todos los estudiantes | Coordinador TOE, Director |
| CU-027 | Registrar incidencia de estudiante | Auxiliar |
| CU-028 | Restablecer contraseña de usuario | Admin |
| CU-029 | Solicitar restablecimiento por WhatsApp | Docente, TOE, Auxiliar, Estudiante, Padre |
| CU-030 | Ver reporte de notas por estudiante | Director |
| CU-031 | Ver reporte de asistencia por estudiante | Director |
| CU-032 | Ver incidencias por estudiante | Director, TOE |
| CU-033 | Ver lista de docentes y sus horarios | Director |
| CU-034 | Ver asistencia de docentes | Director |
| CU-035 | Registrar asistencia de docentes | Auxiliar |
| CU-036 | Crear horario semanal | Admin |
| CU-037 | Ver horario semanal | Docente, Estudiante |
| CU-038 | Descargar horario en PDF/Excel | Docente, Estudiante |
| CU-039 | Ver notificaciones | Todos los roles |
| CU-040 | Marcar notificación como leída | Todos los roles |
| CU-041 | Enviar notificación masiva | Coordinador TOE |
| CU-042 | Enviar notificación grupal a padres | Coordinador TOE |
| CU-043 | Enviar notificación individual a padre | Coordinador TOE |
| CU-044 | Ver historial de notificaciones enviadas | Coordinador TOE |
| CU-045 | Crear nuevo trámite | Padre |
| CU-046 | Cargar archivo adjunto en trámite | Padre |
| CU-047 | Ver estado de trámite | Padre |
| CU-048 | Revisar trámite | Secretaria |
| CU-049 | Aprobar trámite y enviar al director | Secretaria |
| CU-050 | Rechazar trámite con observaciones | Secretaria |
| CU-051 | Corregir y reenviar trámite | Padre |
| CU-052 | Revisar trámite aprobado por secretaria | Director |
| CU-053 | Aprobar trámite con respuesta | Director |
| CU-054 | Rechazar trámite con motivo | Director |
| CU-055 | Ver incidencias de su hijo | Padre |
| CU-056 | Ver horario de su hijo | Padre |
| CU-057 | Gestionar tipos de trámites | Admin |

---

## Sistema de notificaciones

Notificaciones **internas** visibles en la barra superior (campana 🔔 con contador).

| Evento | Destinatarios |
|--------|--------------|
| Estudiante supera 30% de inasistencias | Director, TOE, Padre |
| Estudiante tiene 3 o más áreas desaprobadas | Director, TOE, Padre |
| Estudiante tiene nueva incidencia | Director, TOE, Padre del estudiante |
| Docente tiene falta registrada | Director |
| Trámite enviado por padre | Secretaria |
| Trámite aprobado por secretaria | Director |
| Trámite rechazado por secretaria | Padre |
| Trámite aprobado por director | Padre |
| Trámite rechazado por director | Padre |
| Notificación del TOE (masiva/grupal/individual) | Destinatarios seleccionados |

---

## Tipos de trámites

| Código | Trámite | Documentos requeridos |
|--------|---------|----------------------|
| T-001 | Justificación de inasistencias | Documento médico o carta |
| T-002 | Solicitud de constancia de estudios | DNI del estudiante |
| T-003 | Solicitud de traslado | DNI, partida de nacimiento, libreta |
| T-004 | Solicitud de certificado de estudios | DNI del estudiante |
| T-005 | Rectificación de datos personales | DNI, partida de nacimiento |
| T-006 | Solicitud de exoneración de curso | Carta médica o religiosa |
| T-007 | Otros trámites | Documento sustentatorio |

---

## Horario escolar

- Días: Lunes a Viernes
- Horario: 7:45 am a 12:45 pm
- Break: 10:15 am a 10:30 am (no se asignan cursos)
- Fijo para los 4 bimestres del año académico
- Descargable en PDF o Excel por docente y por estudiante

---

## Usuarios de prueba

| Username | Rol | Password |
|----------|-----|----------|
| admin | ADMIN | admin123 |
| secretaria01 | SECRETARIA | secretaria123 |
| director01 | DIRECTOR | director123 |
| jperez | DOCENTE | docente123 |
| toe01 | COORDINADOR_TOE | toe123 |
| aux01 | AUXILIAR | auxiliar123 |
| est001 | ESTUDIANTE | est123 |
| pad001 | PADRE | padre123 |

---

## application.properties

```properties
spring.application.name=Sistema_Gestion_Academica
spring.datasource.url=jdbc:postgresql://localhost:5432/SGA_IE_San_Francisco_de_Asis
spring.datasource.username=postgres
spring.datasource.password=root
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.thymeleaf.cache=false
spring.thymeleaf.encoding=UTF-8
server.port=8080
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
server.servlet.session.timeout=30m
```

---

## Dependencias (pom.xml)

```xml
<!-- Spring Web -->
<!-- Spring Security -->
<!-- Spring Data JPA -->
<!-- PostgreSQL Driver -->
<!-- Thymeleaf -->
<!-- thymeleaf-extras-springsecurity6 -->
<!-- Spring Boot DevTools -->
<!-- Validation -->
<!-- iText PDF: com.itextpdf:itextpdf:5.5.13.3 -->
<!-- Apache POI Excel: org.apache.poi:poi-ooxml:5.2.3 -->
```

---

## Convenciones de código

- Todo en **español** (variables, clases, métodos, comentarios)
- Usar **getters y setters** explícitos (sin Lombok por ahora)
- Nombres de tablas en **plural y minúsculas**
- Nombres de clases en **PascalCase**
- Nombres de métodos en **camelCase**
- Rutas con **prefijo del rol** (/admin/, /secretaria/, /director/, /toe/)
- Vistas organizadas **por rol** en carpetas separadas
- Documentación de cada entregable en `doc/<numero>_<nombre>.md`

---

## Planificación end-to-end (15 entregables)

| # | Entregable | Documento | Estado |
|---|------------|-----------|--------|
| 01 | Setup inicial y dependencias | `doc/01_setup_inicial.md` | ⬜ |
| 02 | Modelo de dominio (entidades JPA) | `doc/02_modelo_dominio.md` | ⬜ |
| 03 | Repositorios Spring Data JPA | `doc/03_repositorios.md` | ⬜ |
| 04 | Seguridad y autenticación | `doc/04_seguridad_autenticacion.md` | ⬜ |
| 05 | Inicialización de datos (DataInitializer) | `doc/05_data_initializer.md` | ⬜ |
| 06 | Módulo Administrador | `doc/06_modulo_admin.md` | ⬜ |
| 07 | Módulo Secretaria | `doc/07_modulo_secretaria.md` | ⬜ |
| 08 | Módulo Director | `doc/08_modulo_director.md` | ⬜ |
| 09 | Módulo Docente | `doc/09_modulo_docente.md` | ⬜ |
| 10 | Módulo Coordinador TOE | `doc/10_modulo_toe.md` | ⬜ |
| 11 | Módulo Auxiliar | `doc/11_modulo_auxiliar.md` | ⬜ |
| 12 | Módulo Estudiante y Padre | `doc/12_modulo_estudiante_padre.md` | ⬜ |
| 13 | Módulo de notificaciones internas | `doc/13_modulo_notificaciones.md` | ⬜ |
| 14 | Módulo de trámites con archivos | `doc/14_modulo_tramites.md` | ⬜ |
| 15 | Reportes PDF / Excel y deploy | `doc/15_reportes_y_deploy.md` | ⬜ |

> El plan maestro completo se encuentra en [`doc/00_PLAN_MAESTRO.md`](doc/00_PLAN_MAESTRO.md).

---

## Estado actual del proyecto

- [x] Crear proyecto Spring Boot con dependencias
- [x] Configurar application.properties
- [x] Definir CLAUDE.md con arquitectura completa
- [x] Crear carpeta `doc/` con plan maestro y contexto por entregable
- [ ] Crear entidades (model)
- [ ] Crear repositorios (repository)
- [ ] Crear servicios (service)
- [ ] Crear controladores (controller)
- [ ] Configurar SecurityConfig
- [ ] Crear DataInitializer
- [ ] Crear vistas HTML (templates)
- [ ] Módulo de notificaciones
- [ ] Módulo de horarios
- [ ] Módulo de trámites con subida de archivos
- [ ] Módulo de reportes PDF y Excel
- [ ] Botón WhatsApp en login
- [ ] Deploy
