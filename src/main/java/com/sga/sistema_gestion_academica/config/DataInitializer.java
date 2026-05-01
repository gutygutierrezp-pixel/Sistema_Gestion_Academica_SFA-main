package com.sga.sistema_gestion_academica.config;

import com.sga.sistema_gestion_academica.model.*;
import com.sga.sistema_gestion_academica.model.enums.*;
import com.sga.sistema_gestion_academica.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final GradoRepository gradoRepository;
    private final SeccionRepository seccionRepository;
    private final CursoRepository cursoRepository;
    private final TipoTramiteRepository tipoTramiteRepository;
    private final AnioAcademicoRepository anioAcademicoRepository;
    private final BimestreRepository bimestreRepository;
    private final DocenteRepository docenteRepository;
    private final EstudianteRepository estudianteRepository;
    private final PadreFamiliaRepository padreFamiliaRepository;
    private final DocenteSeccionCursoRepository docenteSeccionCursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final HorarioRepository horarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("DataInitializer: iniciando carga de datos semilla...");
        inicializarGrados();
        inicializarCursos();
        inicializarTiposTramite();
        AnioAcademico anio = inicializarAnioAcademico();
        inicializarBimestres(anio);
        List<Seccion> secciones = inicializarSecciones();
        inicializarUsuariosBase();
        Docente docenteEjemplo = inicializarDocenteEjemplo();
        PadreFamilia padreEjemplo = inicializarPadreEjemplo();
        Estudiante estudianteEjemplo = inicializarEstudianteEjemplo(padreEjemplo, secciones);
        DocenteSeccionCurso dsc = inicializarDocenteSeccionCurso(docenteEjemplo, secciones, anio);
        inicializarMatriculaEjemplo(estudianteEjemplo, anio);
        inicializarHorarioEjemplo(dsc);
        log.info("DataInitializer: carga finalizada.");
    }

    private void inicializarGrados() {
        if (gradoRepository.count() > 0) return;
        for (int i = 1; i <= 5; i++) {
            gradoRepository.save(Grado.builder()
                    .numero(i)
                    .nombre(i + "° Secundaria")
                    .build());
        }
        log.info("Grados creados: 5");
    }

    private List<Seccion> inicializarSecciones() {
        if (seccionRepository.count() > 0) return seccionRepository.findAll();
        String[] letras = {"A", "B", "C"};
        List<Grado> grados = gradoRepository.findAll();
        for (Grado g : grados) {
            for (String letra : letras) {
                seccionRepository.save(Seccion.builder()
                        .grado(g)
                        .letra(letra)
                        .aula("Aula " + g.getNumero() + letra)
                        .build());
            }
        }
        log.info("Secciones creadas: 15");
        return seccionRepository.findAll();
    }

    private void inicializarCursos() {
        if (cursoRepository.count() > 0) return;
        String[][] cursos = {
                {"Matematica", "Razonamiento matematico y geometria", "6"},
                {"Comunicacion", "Lengua y literatura", "5"},
                {"Ciencia y Tecnologia", "Biologia, fisica y quimica", "5"},
                {"Ciencias Sociales", "Historia, geografia y economia", "4"},
                {"Ingles", "Idioma extranjero", "3"},
                {"Educacion Fisica", "Actividad fisica y deporte", "3"},
                {"Arte y Cultura", "Expresion artistica", "2"},
                {"Educacion Religiosa", "Formacion religiosa", "2"},
                {"DPCC", "Desarrollo Personal, Ciudadania y Civica", "3"},
                {"Educacion para el Trabajo", "Competencias laborales", "3"}
        };
        for (String[] c : cursos) {
            cursoRepository.save(Curso.builder()
                    .nombre(c[0])
                    .descripcion(c[1])
                    .horasSemanales(Integer.parseInt(c[2]))
                    .build());
        }
        log.info("Cursos creados: {}", cursos.length);
    }

    private void inicializarTiposTramite() {
        if (tipoTramiteRepository.count() > 0) return;
        String[][] tipos = {
                {"T-001", "Justificacion de inasistencias", "Documento medico o carta del padre"},
                {"T-002", "Solicitud de constancia de estudios", "DNI del estudiante"},
                {"T-003", "Solicitud de traslado", "DNI, partida de nacimiento, libreta"},
                {"T-004", "Solicitud de certificado de estudios", "DNI del estudiante"},
                {"T-005", "Rectificacion de datos personales", "DNI, partida de nacimiento"},
                {"T-006", "Solicitud de exoneracion de curso", "Carta medica o religiosa"},
                {"T-007", "Otros tramites", "Documento sustentatorio"}
        };
        for (String[] t : tipos) {
            tipoTramiteRepository.save(TipoTramite.builder()
                    .codigo(t[0])
                    .nombre(t[1])
                    .documentosRequeridos(t[2])
                    .activo(true)
                    .build());
        }
        log.info("Tipos de tramite creados: {}", tipos.length);
    }

    private AnioAcademico inicializarAnioAcademico() {
        return anioAcademicoRepository.findByAnio(2026).orElseGet(() ->
                anioAcademicoRepository.save(AnioAcademico.builder()
                        .anio(2026)
                        .fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFin(LocalDate.of(2026, 12, 15))
                        .estado(EstadoBimestre.ACTIVO)
                        .build()));
    }

    private void inicializarBimestres(AnioAcademico anio) {
        if (!bimestreRepository.findByAnioAcademicoIdOrderByNumeroAsc(anio.getId()).isEmpty()) return;
        LocalDate[][] rangos = {
                {LocalDate.of(2026, 3, 1), LocalDate.of(2026, 5, 15)},
                {LocalDate.of(2026, 5, 16), LocalDate.of(2026, 7, 31)},
                {LocalDate.of(2026, 8, 1), LocalDate.of(2026, 10, 15)},
                {LocalDate.of(2026, 10, 16), LocalDate.of(2026, 12, 15)}
        };
        for (int i = 0; i < 4; i++) {
            EstadoBimestre estado = (i == 1) ? EstadoBimestre.ACTIVO : EstadoBimestre.CERRADO;
            bimestreRepository.save(Bimestre.builder()
                    .numero(i + 1)
                    .anioAcademico(anio)
                    .fechaInicio(rangos[i][0])
                    .fechaFin(rangos[i][1])
                    .estado(estado)
                    .build());
        }
        log.info("Bimestres creados: 4");
    }

    private void inicializarUsuariosBase() {
        crearUsuarioSiNoExiste("admin", "admin123", "11111111", "Carlos", "Vargas",
                "admin@sfa.edu.pe", "999111111", Rol.ADMIN);
        crearUsuarioSiNoExiste("secretaria01", "secretaria123", "22222222", "Luisa", "Quispe",
                "secretaria@sfa.edu.pe", "999222222", Rol.SECRETARIA);
        crearUsuarioSiNoExiste("director01", "director123", "33333333", "Hugo", "Ramirez",
                "director@sfa.edu.pe", "999333333", Rol.DIRECTOR);
        crearUsuarioSiNoExiste("toe01", "toe123", "55555555", "Ana", "Salazar",
                "toe@sfa.edu.pe", "999555555", Rol.COORDINADOR_TOE);
        crearUsuarioSiNoExiste("aux01", "auxiliar123", "66666666", "Pedro", "Chavez",
                "auxiliar@sfa.edu.pe", "999666666", Rol.AUXILIAR);
    }

    private Usuario crearUsuarioSiNoExiste(String username, String password, String dni,
                                           String nombres, String apellidos,
                                           String correo, String telefono, Rol rol) {
        return usuarioRepository.findByUsername(username).orElseGet(() ->
                usuarioRepository.save(Usuario.builder()
                        .username(username)
                        .password(passwordEncoder.encode(password))
                        .dni(dni)
                        .nombres(nombres)
                        .apellidos(apellidos)
                        .correo(correo)
                        .telefono(telefono)
                        .rol(rol)
                        .passwordTemporal(false)
                        .activo(true)
                        .build()));
    }

    private Docente inicializarDocenteEjemplo() {
        return docenteRepository.findByDni("44444444").orElseGet(() -> {
            Usuario usuarioDocente = crearUsuarioSiNoExiste("jperez", "docente123", "44444444",
                    "Juan", "Perez", "jperez@sfa.edu.pe", "999444444", Rol.DOCENTE);
            return docenteRepository.save(Docente.builder()
                    .dni("44444444")
                    .nombres("Juan")
                    .apellidos("Perez")
                    .correo("jperez@sfa.edu.pe")
                    .telefono("999444444")
                    .especialidad("Matematica")
                    .usuario(usuarioDocente)
                    .build());
        });
    }

    private PadreFamilia inicializarPadreEjemplo() {
        return padreFamiliaRepository.findByDni("88888888").orElseGet(() -> {
            Usuario usuarioPadre = crearUsuarioSiNoExiste("pad001", "padre123", "88888888",
                    "Roberto", "Lopez", "pad001@sfa.edu.pe", "999888888", Rol.PADRE);
            return padreFamiliaRepository.save(PadreFamilia.builder()
                    .dni("88888888")
                    .nombres("Roberto")
                    .apellidos("Lopez")
                    .correo("pad001@sfa.edu.pe")
                    .telefono("999888888")
                    .direccion("Jr. Huanta 123, Huanta")
                    .parentesco("Padre")
                    .usuario(usuarioPadre)
                    .build());
        });
    }

    private Estudiante inicializarEstudianteEjemplo(PadreFamilia padre, List<Seccion> secciones) {
        return estudianteRepository.findByDni("77777777").orElseGet(() -> {
            Usuario usuarioEst = crearUsuarioSiNoExiste("est001", "est123", "77777777",
                    "Diego", "Lopez", "est001@sfa.edu.pe", "999777777", Rol.ESTUDIANTE);
            Grado primero = gradoRepository.findByNumero(1).orElseThrow();
            Seccion seccion1A = seccionRepository.findByGradoIdAndLetra(primero.getId(), "A")
                    .orElse(secciones.get(0));
            return estudianteRepository.save(Estudiante.builder()
                    .dni("77777777")
                    .nombres("Diego")
                    .apellidos("Lopez")
                    .fechaNacimiento(LocalDate.of(2012, 6, 15))
                    .genero(Genero.MASCULINO)
                    .direccion("Jr. Huanta 123, Huanta")
                    .grado(primero)
                    .seccion(seccion1A)
                    .padre(padre)
                    .usuario(usuarioEst)
                    .build());
        });
    }

    private DocenteSeccionCurso inicializarDocenteSeccionCurso(Docente docente, List<Seccion> secciones,
                                                                AnioAcademico anio) {
        Grado primero = gradoRepository.findByNumero(1).orElseThrow();
        Seccion seccion1A = seccionRepository.findByGradoIdAndLetra(primero.getId(), "A")
                .orElse(secciones.get(0));
        Curso matematica = cursoRepository.findByNombre("Matematica").orElseThrow();

        return docenteSeccionCursoRepository.findByDocenteIdAndSeccionIdAndCursoIdAndAnioAcademicoId(
                        docente.getId(), seccion1A.getId(), matematica.getId(), anio.getId())
                .orElseGet(() -> docenteSeccionCursoRepository.save(DocenteSeccionCurso.builder()
                        .docente(docente)
                        .seccion(seccion1A)
                        .curso(matematica)
                        .anioAcademico(anio)
                        .build()));
    }

    private void inicializarMatriculaEjemplo(Estudiante estudiante, AnioAcademico anio) {
        if (matriculaRepository.findByEstudianteIdAndAnioAcademicoId(estudiante.getId(), anio.getId()).isPresent()) {
            return;
        }
        matriculaRepository.save(Matricula.builder()
                .estudiante(estudiante)
                .anioAcademico(anio)
                .fechaMatricula(LocalDate.of(2026, 3, 1))
                .estado(EstadoMatricula.ACTIVA)
                .observaciones("Matricula automatica de prueba")
                .build());
    }

    private void inicializarHorarioEjemplo(DocenteSeccionCurso dsc) {
        if (!horarioRepository.findByDocenteSeccionCursoDocenteId(dsc.getDocente().getId()).isEmpty()) return;
        horarioRepository.save(Horario.builder()
                .docenteSeccionCurso(dsc)
                .dia(DiaSemana.LUNES)
                .horaInicio(LocalTime.of(8, 0))
                .horaFin(LocalTime.of(8, 45))
                .build());
    }
}
