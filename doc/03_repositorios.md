# 03 — Repositorios Spring Data JPA

## Objetivo
Crear las interfaces `Repository` para las 19 entidades, con los métodos de consulta que cada caso de uso necesita.

## Dependencias previas
- 02 — Modelo de dominio cerrado.

## Alcance

### Repositorios a crear (en `com.sga.sistema_gestion_academica.repository`)

Todos extienden `JpaRepository<Entidad, Long>`.

#### UsuarioRepository
- `Optional<Usuario> findByUsername(String username);`
- `Optional<Usuario> findByDni(String dni);`
- `boolean existsByUsername(String username);`
- `boolean existsByDni(String dni);`
- `List<Usuario> findByRol(Rol rol);`
- `List<Usuario> findByActivoTrue();`

#### EstudianteRepository
- `Optional<Estudiante> findByDni(String dni);`
- `Optional<Estudiante> findByUsuarioId(Long usuarioId);`
- `List<Estudiante> findBySeccionId(Long seccionId);`
- `List<Estudiante> findByGradoIdAndSeccionId(Long gradoId, Long seccionId);`
- `List<Estudiante> findByPadreId(Long padreId);`

#### DocenteRepository
- `Optional<Docente> findByDni(String dni);`
- `Optional<Docente> findByUsuarioId(Long usuarioId);`

#### PadreFamiliaRepository
- `Optional<PadreFamilia> findByDni(String dni);`
- `Optional<PadreFamilia> findByUsuarioId(Long usuarioId);`

#### GradoRepository
- `Optional<Grado> findByNumero(Integer numero);`

#### SeccionRepository
- `List<Seccion> findByGradoId(Long gradoId);`
- `Optional<Seccion> findByGradoIdAndLetra(Long gradoId, String letra);`

#### CursoRepository
- `Optional<Curso> findByNombre(String nombre);`

#### DocenteSeccionCursoRepository
- `List<DocenteSeccionCurso> findByDocenteId(Long docenteId);`
- `List<DocenteSeccionCurso> findBySeccionId(Long seccionId);`
- `List<DocenteSeccionCurso> findByDocenteIdAndAnioAcademicoId(Long docenteId, Long anioId);`
- `Optional<DocenteSeccionCurso> findByDocenteIdAndSeccionIdAndCursoIdAndAnioAcademicoId(...);`

#### AnioAcademicoRepository
- `Optional<AnioAcademico> findByEstadoActivoTrue();` (basta query con enum ACTIVO).
- `Optional<AnioAcademico> findByAnio(Integer anio);`

#### MatriculaRepository
- `List<Matricula> findByEstudianteId(Long estudianteId);`
- `List<Matricula> findByAnioAcademicoIdAndEstado(Long anioId, EstadoMatricula estado);`
- `Optional<Matricula> findByEstudianteIdAndAnioAcademicoId(Long estudianteId, Long anioId);`

#### BimestreRepository
- `Optional<Bimestre> findByNumeroAndAnioAcademicoId(Integer numero, Long anioId);`
- `Optional<Bimestre> findByEstadoAndAnioAcademicoId(EstadoBimestre estado, Long anioId);`
- `List<Bimestre> findByAnioAcademicoIdOrderByNumeroAsc(Long anioId);`

#### NotaRepository
- `List<Nota> findByEstudianteId(Long estudianteId);`
- `List<Nota> findByEstudianteIdAndBimestreId(Long estudianteId, Long bimestreId);`
- `List<Nota> findByDocenteSeccionCursoIdAndBimestreId(Long dscId, Long bimestreId);`
- `Optional<Nota> findByEstudianteIdAndDocenteSeccionCursoIdAndBimestreId(...);`

#### AsistenciaRepository
- `List<Asistencia> findByEstudianteId(Long id);`
- `List<Asistencia> findByEstudianteIdAndFechaBetween(Long id, LocalDate ini, LocalDate fin);`
- `List<Asistencia> findByDocenteSeccionCursoIdAndFecha(Long dscId, LocalDate fecha);`
- `long countByEstudianteIdAndEstado(Long id, EstadoAsistencia estado);`

#### AsistenciaDocenteRepository
- `List<AsistenciaDocente> findByDocenteId(Long docenteId);`
- `List<AsistenciaDocente> findByFecha(LocalDate fecha);`
- `List<AsistenciaDocente> findByDocenteIdAndFechaBetween(Long id, LocalDate ini, LocalDate fin);`

#### IncidenciaRepository
- `List<Incidencia> findByEstudianteId(Long estudianteId);`
- `List<Incidencia> findByFechaBetween(LocalDate ini, LocalDate fin);`
- `Page<Incidencia> findAllByOrderByFechaDesc(Pageable pageable);`

#### HorarioRepository
- `List<Horario> findByDocenteSeccionCursoDocenteId(Long docenteId);`
- `List<Horario> findByDocenteSeccionCursoSeccionId(Long seccionId);`
- Para validar conflictos: query custom `@Query` que detecta solapamientos por (docente, día, rango horario) y por (sección, día, rango horario).

#### NotificacionRepository
- `List<Notificacion> findByDestinatarioIdOrderByFechaEnvioDesc(Long usuarioId);`
- `List<Notificacion> findByDestinatarioIdAndEstado(Long id, EstadoNotificacion estado);`
- `long countByDestinatarioIdAndEstado(Long id, EstadoNotificacion estado);`

#### TramiteRepository
- `List<Tramite> findByPadreId(Long padreId);`
- `List<Tramite> findByEstado(EstadoTramite estado);`
- `Page<Tramite> findByEstadoOrderByFechaEnvioDesc(EstadoTramite estado, Pageable pageable);`

#### TipoTramiteRepository
- `List<TipoTramite> findByActivoTrue();`
- `Optional<TipoTramite> findByCodigo(String codigo);`

## Criterios de aceptación
- [ ] Los 19 repositorios existen y compilan.
- [ ] Los métodos derivados de query no tienen errores de naming.
- [ ] Las queries `@Query` para conflictos de horario están escritas y son JPQL válido.
- [ ] Spring escanea los repos (en el paquete `repository`, dentro del base package).

## Pruebas mínimas
- Test de smoke con `@DataJpaTest` que carga el contexto y verifica que los beans existan.

## Notas
- No usar `findAll` cuando se pueda paginar — listas grandes (notas, asistencias) deben pasarse por `Pageable`.
- Las queries de "conflicto de horario" se documentan en el módulo Admin (06).
