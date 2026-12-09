package barberclub.generationbackend;

import barberclub.generationbackend.entity.Barbero;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.entity.Usuario;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de autorizacion: comprueban que un CLIENTE no puede ejecutar
 * operaciones de administrador y que un anonimo no puede entrar.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PermisosTest {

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

    private Usuario cliente;
    private Usuario otroCliente;
    private Usuario admin;
    private Barbero barbero;

    @BeforeEach
    void preparar() {
        detalleCitaRepository.deleteAll();
        citaRepository.deleteAll();
        serviciosRepository.deleteAll();
        barberoRepository.deleteAll();
        usuarioRepository.deleteAll();

        cliente = usuarioRepository.save(new Usuario(
                "Cliente", "cliente@test.com", "3001111111",
                passwordEncoder.encode("123456"), "CLIENTE"));

        otroCliente = usuarioRepository.save(new Usuario(
                "Otro Cliente", "otro@test.com", "3002222222",
                passwordEncoder.encode("123456"), "CLIENTE"));

        admin = usuarioRepository.save(new Usuario(
                "Admin", "admin@test.com", "3003333333",
                passwordEncoder.encode("admin123"), "ADMIN"));

        barbero = new Barbero();
        barbero.setNombre("Barbero");
        barbero.setEspecialidad("Cortes");
        barbero.setActivo(true);
        barbero = barberoRepository.save(barbero);
    }

    /* ---------------------- Anonimo ---------------------- */

    @Test
    @DisplayName("Sin token: crear servicio devuelve 401")
    void anonimoNoPuedeCrearServicio() throws Exception {
        mockMvc.perform(post("/api/servicios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(servicioJson()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Sin token: listar usuarios devuelve 401")
    void anonimoNoPuedeListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Un token invalido no autentica (401)")
    void tokenInvalidoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/citas")
                        .header("Authorization", "Bearer token-basura"))
                .andExpect(status().isUnauthorized());
    }

    /* ---------------------- CLIENTE ---------------------- */

    @Test
    @DisplayName("CLIENTE no puede crear un servicio (403)")
    void clienteNoPuedeCrearServicio() throws Exception {
        mockMvc.perform(post("/api/servicios")
                        .header("Authorization", "Bearer " + token(cliente, "123456"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(servicioJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE no puede modificar una cita (403)")
    void clienteNoPuedeModificarCita() throws Exception {
        Cita cita = crearCita(cliente, LocalDate.now().plusDays(10), LocalTime.of(10, 0));

        mockMvc.perform(put("/api/citas/" + cita.getIdCita())
                        .header("Authorization", "Bearer " + token(cliente, "123456"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"CANCELADA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE no puede eliminar un barbero (403)")
    void clienteNoPuedeEliminarBarbero() throws Exception {
        mockMvc.perform(delete("/api/barberos/" + barbero.getIdBarbero())
                        .header("Authorization", "Bearer " + token(cliente, "123456")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE no puede listar todos los usuarios (403)")
    void clienteNoPuedeListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + token(cliente, "123456")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE no puede listar todas las citas (403)")
    void clienteNoPuedeListarTodasLasCitas() throws Exception {
        mockMvc.perform(get("/api/citas")
                        .header("Authorization", "Bearer " + token(cliente, "123456")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE solo puede ver sus propias citas")
    void clienteSoloVeSusCitas() throws Exception {
        crearCita(cliente, LocalDate.now().plusDays(11), LocalTime.of(11, 0));
        crearCita(otroCliente, LocalDate.now().plusDays(12), LocalTime.of(12, 0));

        String token = "Bearer " + token(cliente, "123456");

        mockMvc.perform(get("/api/citas/usuario/" + cliente.getIdUsuario())
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/citas/usuario/" + otroCliente.getIdUsuario())
                        .header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CLIENTE no puede crear una cita a nombre de otro usuario")
    void clienteSoloCreaCitasParaSiMismo() throws Exception {
        String body = """
                {
                  "idUsuario": %d,
                  "idBarbero": %d,
                  "fecha": "%s",
                  "hora": "13:00:00",
                  "total": 50000
                }
                """.formatted(
                otroCliente.getIdUsuario(),
                barbero.getIdBarbero(),
                LocalDate.now().plusDays(13)
        );

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + token(cliente, "123456"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(cliente.getIdUsuario()));
    }

    @Test
    @DisplayName("El registro publico ignora el rol enviado y crea CLIENTE")
    void registroIgnoraRolAdmin() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Intruso",
                                  "email": "intruso@test.com",
                                  "telefono": "3111111111",
                                  "password": "123456",
                                  "rol": "ADMIN"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        String rol = JsonPath.read(resultado.getResponse().getContentAsString(), "$.rol");
        org.assertj.core.api.Assertions.assertThat(rol).isEqualTo("CLIENTE");

        mockMvc.perform(delete("/api/usuarios/" + JsonPath.read(
                        resultado.getResponse().getContentAsString(), "$.idUsuario"))
                        .header("Authorization", "Bearer " + token(admin, "admin123")))
                .andExpect(status().isNoContent());
    }

    /* ---------------------- ADMIN ---------------------- */

    @Test
    @DisplayName("ADMIN si puede crear un servicio (201)")
    void adminPuedeCrearServicio() throws Exception {
        mockMvc.perform(post("/api/servicios")
                        .header("Authorization", "Bearer " + token(admin, "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(servicioJson()))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("ADMIN si puede listar todos los usuarios sin contrasenas")
    void adminPuedeListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + token(admin, "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    /* ---------------------- Helpers ---------------------- */

    private Cita crearCita(Usuario duenio, LocalDate fecha, LocalTime hora) {
        Cita cita = new Cita();
        cita.setIdUsuario(duenio.getIdUsuario().intValue());
        cita.setIdBarbero(barbero.getIdBarbero());
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setTotal(new BigDecimal("50000"));
        return citaRepository.save(cita);
    }

    private String token(Usuario usuario, String password) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(usuario.getEmail(), password)))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.token");
    }

    private String servicioJson() {
        return """
                {
                  "nombre": "Servicio de prueba",
                  "tipo": "Corte",
                  "duracion": 30,
                  "precio": 20000,
                  "sede": "Sede Centro"
                }
                """;
    }
}
