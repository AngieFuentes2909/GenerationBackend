package barberclub.generationbackend;

import barberclub.generationbackend.entity.Barbero;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.entity.servicios;
import barberclub.generationbackend.repository.BarberoRepository;
import barberclub.generationbackend.repository.CitaRepository;
import barberclub.generationbackend.repository.DetalleCitaRepository;
import barberclub.generationbackend.repository.UsuarioRepository;
import barberclub.generationbackend.repository.serviciosRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integracion de la API contra H2 en memoria.
 * Verifican el comportamiento funcional (CRUD, validaciones y errores)
 * usando autenticacion JWT real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiFuncionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BarberoRepository barberoRepository;

    @Autowired
    private serviciosRepository serviciosRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private DetalleCitaRepository detalleCitaRepository;

    @BeforeEach
    void limpiarBaseDeDatos() {
        detalleCitaRepository.deleteAll();
        citaRepository.deleteAll();
        serviciosRepository.deleteAll();
        barberoRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    /* ------------------------------------------------------------------ */
    /* Servicios                                                           */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("GET /api/servicios devuelve 200 y el catalogo (publico)")
    void listarServicios() throws Exception {
        servicios servicio = new servicios();
        servicio.setNombre("Corte clasico");
        servicio.setTipo("Corte");
        servicio.setDuracion_minutos(45);
        servicio.setPrecio(new BigDecimal("35000"));
        servicio.setSede("Sede Country Club");
        serviciosRepository.save(servicio);

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Corte clasico"))
                .andExpect(jsonPath("$[0].duracion").value(45));
    }

    @Test
    @DisplayName("POST /api/servicios como ADMIN devuelve 201")
    void crearServicioValido() throws Exception {
        String body = """
                {
                  "nombre": "Afeitado premium",
                  "tipo": "Barba",
                  "duracion": 30,
                  "precio": 25000,
                  "imagen": "img/afeitado.png",
                  "sede": "Sede Chapinero"
                }
                """;

        mockMvc.perform(post("/api/servicios")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Afeitado premium"));

        assertThat(serviciosRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("POST /api/servicios con datos invalidos devuelve 400")
    void crearServicioInvalido() throws Exception {
        String body = """
                {
                  "nombre": "AB",
                  "tipo": "",
                  "duracion": 0,
                  "precio": -5,
                  "sede": ""
                }
                """;

        mockMvc.perform(post("/api/servicios")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").exists());

        assertThat(serviciosRepository.count()).isZero();
    }

    /* ------------------------------------------------------------------ */
    /* Barberos                                                            */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("POST /api/barberos crea y GET ?activo=true filtra inactivos")
    void crearBarberoYFiltrarActivos() throws Exception {
        String body = """
                {
                  "nombre": "Carlos Ramirez",
                  "especialidad": "Cortes clasicos y degradados",
                  "activo": true
                }
                """;

        mockMvc.perform(post("/api/barberos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idBarbero").isNumber());

        Barbero inactivo = new Barbero();
        inactivo.setNombre("Barbero Inactivo");
        inactivo.setEspecialidad("Pruebas");
        inactivo.setActivo(false);
        barberoRepository.save(inactivo);

        mockMvc.perform(get("/api/barberos").param("activo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Carlos Ramirez"));
    }

    /* ------------------------------------------------------------------ */
    /* Citas                                                               */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("POST /api/citas como CLIENTE devuelve 201 y fuerza PENDIENTE")
    void crearCitaValida() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaJson(usuario, barbero, LocalDate.now().plusDays(15), LocalTime.of(10, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCita").isNumber())
                .andExpect(jsonPath("$.idUsuario").value(usuario.getIdUsuario()))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.metodoPago").value("EFECTIVO"));
    }

    @Test
    @DisplayName("POST /api/citas con fecha pasada devuelve 400")
    void crearCitaFechaPasada() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaJson(usuario, barbero, LocalDate.now().minusDays(1), LocalTime.of(10, 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La fecha y hora de la cita deben ser futuras."));
    }

    @Test
    @DisplayName("POST /api/citas en un horario ocupado devuelve 409")
    void crearCitaHorarioOcupado() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();
        LocalDate fecha = LocalDate.now().plusDays(20);
        LocalTime hora = LocalTime.of(11, 0);

        String body = citaJson(usuario, barbero, fecha, hora);

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El barbero ya tiene una cita en ese horario."));
    }

    @Test
    @DisplayName("PUT /api/citas/{id} como ADMIN actualiza solo los campos enviados")
    void actualizarCitaParcial() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();
        Cita cita = crearCitaEnBase(usuario, barbero, LocalDate.now().plusDays(25), LocalTime.of(9, 0));

        mockMvc.perform(put("/api/citas/" + cita.getIdCita())
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"CONFIRMADA\",\"metodoPago\":\"NEQUI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.metodoPago").value("NEQUI"))
                .andExpect(jsonPath("$.hora").value("09:00:00"));
    }

    @Test
    @DisplayName("PUT /api/citas/{id} con estado invalido devuelve 400")
    void actualizarCitaEstadoInvalido() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();
        Cita cita = crearCitaEnBase(usuario, barbero, LocalDate.now().plusDays(26), LocalTime.of(8, 0));

        mockMvc.perform(put("/api/citas/" + cita.getIdCita())
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"BORRADA\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET y DELETE de citas responden segun exista o no el recurso")
    void consultarYEliminarCita() throws Exception {
        Usuario usuario = crearCliente();
        Barbero barbero = crearBarbero();
        Cita cita = crearCitaEnBase(usuario, barbero, LocalDate.now().plusDays(27), LocalTime.of(15, 0));
        String admin = "Bearer " + tokenAdmin();

        mockMvc.perform(get("/api/citas/" + cita.getIdCita())
                        .header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCita").value(cita.getIdCita()));

        mockMvc.perform(get("/api/citas/usuario/" + usuario.getIdUsuario())
                        .header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/api/citas/" + cita.getIdCita())
                        .header("Authorization", admin))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/citas/" + cita.getIdCita())
                        .header("Authorization", admin))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/citas/" + cita.getIdCita())
                        .header("Authorization", admin))
                .andExpect(status().isNotFound());
    }

    /* ------------------------------------------------------------------ */
    /* Usuarios                                                            */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("POST /api/usuarios/login valida credenciales y devuelve token")
    void loginValidaCredenciales() throws Exception {
        Usuario usuario = crearCliente();

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"123456"}
                                """.formatted(usuario.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.usuario.email").value(usuario.getEmail()))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"incorrecta"}
                                """.formatted(usuario.getEmail())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/usuarios/registro rechaza emails duplicados")
    void registroEmailDuplicado() throws Exception {
        crearCliente();

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Otro Usuario",
                                  "email": "cliente@test.com",
                                  "telefono": "3000000000",
                                  "password": "123456"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/usuarios como ADMIN no expone contrasenas")
    void listarUsuariosSinPassword() throws Exception {
        crearCliente();

        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    private Usuario crearCliente() {
        return usuarioRepository.save(new Usuario(
                "Cliente Prueba",
                "cliente@test.com",
                "3001234567",
                passwordEncoder.encode("123456"),
                "CLIENTE"
        ));
    }

    private Usuario crearAdmin() {
        return usuarioRepository.save(new Usuario(
                "Administrador",
                "admin@test.com",
                "3000000000",
                passwordEncoder.encode("admin123"),
                "ADMIN"
        ));
    }

    private Barbero crearBarbero() {
        Barbero barbero = new Barbero();
        barbero.setNombre("Carlos Ramirez");
        barbero.setEspecialidad("Cortes clasicos");
        barbero.setActivo(true);
        return barberoRepository.save(barbero);
    }

    private Cita crearCitaEnBase(Usuario usuario, Barbero barbero, LocalDate fecha, LocalTime hora) {
        Cita cita = new Cita();
        cita.setIdUsuario(usuario.getIdUsuario().intValue());
        cita.setIdBarbero(barbero.getIdBarbero());
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setTotal(new BigDecimal("50000"));
        return citaRepository.save(cita);
    }

    private String tokenCliente() throws Exception {
        if (usuarioRepository.findByEmail("cliente@test.com").isEmpty()) {
            crearCliente();
        }
        return token("cliente@test.com", "123456");
    }

    private String tokenAdmin() throws Exception {
        if (usuarioRepository.findByEmail("admin@test.com").isEmpty()) {
            crearAdmin();
        }
        return token("admin@test.com", "admin123");
    }

    private String token(String email, String password) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.token");
    }

    private String citaJson(Usuario usuario, Barbero barbero, LocalDate fecha, LocalTime hora) {
        return """
                {
                  "idUsuario": %d,
                  "idBarbero": %d,
                  "fecha": "%s",
                  "hora": "%s",
                  "total": 50000
                }
                """.formatted(
                usuario.getIdUsuario(),
                barbero.getIdBarbero(),
                fecha,
                hora
        );
    }
}
