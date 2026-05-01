# 15 — Reportes PDF / Excel y Deploy

## Objetivo
Implementar el módulo unificado de reportes (PDF con iText, Excel con Apache POI), pulir el botón de WhatsApp en login, y empaquetar / desplegar la aplicación.

## Dependencias previas
- 06–14 cerrados (necesita data real para reportes).

## Casos de uso cubiertos
CU-014, CU-015, CU-016, CU-024 (constancia, ya iniciada en 07), CU-038, CU-029.

## Alcance

### Servicio `ReporteService` (en `service/` o `util/`)

Métodos PDF (con iText 5):
```java
byte[] generarConstanciaMatriculaPdf(Long matriculaId);
byte[] generarReporteNotasPdf(Long anioId, Long bimestreId, Long seccionId);
byte[] generarReporteAsistenciaPdf(Long anioId, LocalDate ini, LocalDate fin, Long seccionId);
byte[] generarHorarioDocentePdf(Long docenteId);
byte[] generarHorarioEstudiantePdf(Long estudianteId);
byte[] generarReporteIncidenciasPdf(Long anioId, LocalDate ini, LocalDate fin);
```

Métodos Excel (con Apache POI XSSF):
```java
byte[] generarReporteNotasExcel(...);
byte[] generarReporteAsistenciaExcel(...);
byte[] generarHorarioDocenteExcel(Long docenteId);
```

### Helper `util/PdfBuilder.java`
- Cabecera con logo, nombre IE, dirección, anio académico.
- Footer con paginación.
- Estilos: títulos, tablas con bordes y zebra striping.

### Helper `util/ExcelBuilder.java`
- Hoja con estilos, ancho de columnas autoajustado, encabezados en negrita, color institucional.

### Endpoints (ya declarados en docs previos, ahora se implementan)

| Ruta | Tipo | Servicio |
|------|------|----------|
| `/secretaria/constancias/{idMatricula}` | PDF | `generarConstanciaMatriculaPdf` |
| `/secretaria/reportes/notas/pdf` | PDF | `generarReporteNotasPdf` |
| `/secretaria/reportes/notas/excel` | XLSX | `generarReporteNotasExcel` |
| `/secretaria/reportes/asistencia/pdf` | PDF | `generarReporteAsistenciaPdf` |
| `/secretaria/reportes/asistencia/excel` | XLSX | `generarReporteAsistenciaExcel` |
| `/director/reportes/...` | varios | reusa los anteriores |
| `/docente/horario/pdf` | PDF | `generarHorarioDocentePdf` |
| `/docente/horario/excel` | XLSX | `generarHorarioDocenteExcel` |
| `/estudiante/horario/pdf` | PDF | `generarHorarioEstudiantePdf` |

Cada controlador devuelve:
```java
ResponseEntity<byte[]> ... 
  .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=archivo.pdf")
  .contentType(MediaType.APPLICATION_PDF)
  .body(bytes);
```

### Botón WhatsApp en login (cierre)
- Confirmar que el `application.properties` tiene `sga.whatsapp.admin` y `sga.whatsapp.mensaje`.
- En `auth/login.html` el botón abre `https://wa.me/{numero}?text={mensaje url-encoded}`.
- Si el usuario está logueado y olvida la contraseña tras logout, el botón está disponible.

### Deploy

#### Empaquetado
- `mvn clean package` → genera `target/sistema_gestion_academica-0.0.1-SNAPSHOT.jar`.
- Verificar arranque con `java -jar` apuntando a una BD productiva.

#### Configuración productiva
- `application-prod.properties`:
  - `spring.jpa.hibernate.ddl-auto=validate` (no `update` en prod).
  - `spring.thymeleaf.cache=true`.
  - DataSource con credenciales de producción.
  - `spring.profiles.active=prod` desactiva `DataInitializer`.
  - Logging a archivo (`logging.file.name=logs/sga.log`).
- Variables de entorno para credenciales:
  ```
  SPRING_DATASOURCE_URL=...
  SPRING_DATASOURCE_USERNAME=...
  SPRING_DATASOURCE_PASSWORD=...
  ```

#### Hosting recomendado
- VPS Linux con PostgreSQL local.
- Servicio `systemd` para auto-restart:
  ```
  [Service]
  ExecStart=/usr/bin/java -jar /opt/sga/sga.jar --spring.profiles.active=prod
  Restart=always
  ```
- Reverse proxy con nginx para HTTPS (Let's Encrypt).
- Backup automatizado diario de la BD y de `uploads/tramites/` con cron.

### Carga inicial productiva
- Ejecutar el sistema con un perfil `init-prod` que solo crea:
  - Catálogos (grados, secciones, cursos, tipo_tramites).
  - Año académico actual.
  - Bimestres del año.
  - Usuario `admin` con contraseña temporal.
- El admin luego carga los demás usuarios desde su panel.

## Criterios de aceptación
- [ ] Constancia de matrícula descargable en PDF con datos correctos.
- [ ] Reporte de notas por sección/bimestre exportable en PDF y Excel.
- [ ] Reporte de asistencia por rango de fechas exportable en PDF y Excel.
- [ ] Horario descargable en PDF y Excel para docente y estudiante.
- [ ] Botón WhatsApp en login abre el chat con mensaje predefinido.
- [ ] `mvn package` produce un JAR ejecutable.
- [ ] El JAR levanta con perfil `prod` apuntando a BD remota.
- [ ] El servicio systemd reinicia tras kill -9.
- [ ] HTTPS configurado en el dominio de producción.
- [ ] Backup diario de BD configurado y verificado.

## Pruebas mínimas
- Descargar constancia → PDF se abre correctamente.
- Descargar reporte de notas con datos reales → Excel abre con formato.
- Empaquetar y correr `java -jar` localmente con perfil prod (a una BD de test).

## Notas
- iText 5 está bajo licencia AGPL — para uso institucional educativo está bien; si se quiere comercializar conviene revisar la licencia o migrar a OpenPDF.
- El logo institucional debe colocarse en `static/img/logo.png` y referenciarse desde el PdfBuilder.
- Para el reporte de asistencia, el cálculo del % inasistencia debe alinearse con la lógica de tardanza = 0.5 falta.
- La tarea de deploy (systemd, nginx, certificados) se documenta paso a paso en un anexo `doc/15_anexo_deploy.md` si se requiere; aquí se deja el lineamiento.
