# 01 — Setup inicial y dependencias

## Objetivo
Dejar el proyecto Spring Boot listo para arrancar con todas las dependencias necesarias, estructura de paquetes definida y conexión a PostgreSQL operativa.

## Dependencias previas
Ninguna. Es el primer entregable.

## Alcance

### Tareas
1. Validar y completar `pom.xml`:
   - Añadir **iText 5.5.13.3** (`com.itextpdf:itextpdf`).
   - Añadir **Apache POI 5.2.3** (`org.apache.poi:poi-ooxml`).
   - Confirmar Spring Web, Security, JPA, Validation, Thymeleaf, DevTools, PostgreSQL, `thymeleaf-extras-springsecurity6` (ya están).
2. Mover `application.properties` a la ubicación correcta:
   - Actualmente está en `src/main/java/com/sga/sistema_gestion_academica/application.properties`.
   - Debe estar en `src/main/resources/application.properties`.
3. Configurar `application.properties` con los valores definitivos:
   - Datasource Postgres `SGA_IE_San_Francisco_de_Asis`.
   - JPA `ddl-auto=update`.
   - Multipart 10 MB.
   - Session timeout 30 min.
   - Carpeta de uploads servida estáticamente.
4. Crear la estructura de paquetes vacíos:
   - `config`, `model`, `repository`, `service`, `controller`, `dto`, `util`.
5. Crear base de datos PostgreSQL `SGA_IE_San_Francisco_de_Asis` (script SQL o instrucción manual documentada).
6. Crear archivo `.gitignore` con `target/`, `*.class`, `.idea/`, `.vscode/`, etc.
7. Crear carpeta `src/main/resources/static/uploads/tramites/` con un `.gitkeep`.

### Archivos a crear / modificar
- `pom.xml` — añadir iText y POI.
- `src/main/resources/application.properties` — configuración completa.
- `src/main/java/com/sga/sistema_gestion_academica/SistemaGestionAcademicaApplication.java` — sin cambios, validar que arranca.
- Borrar `src/main/java/com/sga/sistema_gestion_academica/application.properties` (mal ubicado).
- `.gitignore`
- `src/main/resources/static/uploads/tramites/.gitkeep`

## Criterios de aceptación
- [ ] `mvn clean install` termina sin errores.
- [ ] `mvn spring-boot:run` levanta la app en `http://localhost:8080`.
- [ ] La base de datos `SGA_IE_San_Francisco_de_Asis` existe en PostgreSQL local.
- [ ] No hay archivos `application.properties` duplicados.
- [ ] La estructura de paquetes está creada (aunque vacía).
- [ ] iText y Apache POI aparecen en `mvn dependency:tree`.

## Pruebas mínimas
- Acceder a `http://localhost:8080` → debe pedir login (Spring Security default).
- Revisar logs: sin errores de conexión a Postgres.

## Notas / decisiones
- Se mantiene Spring Boot **3.5.14** (la versión real del pom), aunque el CLAUDE.md original mencionaba "4.0.6" — esa versión no existe.
- El paquete base es `com.sga.sistema_gestion_academica`, no `com.example.demo` como decía el CLAUDE.md original.
- DevTools queda activo solo en desarrollo.
