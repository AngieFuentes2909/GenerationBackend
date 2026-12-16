package barberclub.generationbackend.controllers;

import barberclub.generationbackend.config.OpenApiConfig;
import barberclub.generationbackend.dto.CitaUpdateRequest;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.service.CitaService;
import barberclub.generationbackend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Reserva, consulta y gestion de citas")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
public class CitaController {

    private final CitaService citaService;
    private final UsuarioService usuarioService;

    public CitaController(CitaService citaService, UsuarioService usuarioService) {
        this.citaService = citaService;
        this.usuarioService = usuarioService;
    }

    /**
     * Solo ADMIN: listado global de citas.
     */
    @Operation(summary = "Listar todas las citas", description = "Solo ADMIN.")
    @GetMapping
    public ResponseEntity<List<Cita>> listarCitas() {
        return ResponseEntity.ok(citaService.listarCitas());
    }

    /**
     * ADMIN o el dueno de la cita.
     */
    @Operation(summary = "Buscar cita por ID", description = "ADMIN o el cliente dueno de la cita.")
    @GetMapping("/{id}")
    public ResponseEntity<Cita> buscarPorId(@PathVariable("id") Integer id,
                                            Authentication authentication) {

        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe una cita con id " + id + "."));

        validarAccesoACita(cita, authentication);
        return ResponseEntity.ok(cita);
    }

    /**
     * ADMIN o el propio usuario.
     */
    @Operation(summary = "Listar citas por usuario", description = "ADMIN o el propio usuario.")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<Cita>> listarPorUsuario(
            @PathVariable("idUsuario") Integer idUsuario,
            Authentication authentication) {

        if (!esAdmin(authentication)
                && !idUsuario.equals(usuarioActual(authentication).getIdUsuario().intValue())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puedes consultar las citas de otro usuario.");
        }

        return ResponseEntity.ok(citaService.listarPorUsuario(idUsuario));
    }

    /**
     * CLIENTE o ADMIN. Un CLIENTE solo puede crear citas a su propio nombre.
     */
    @Operation(summary = "Crear cita", description = "CLIENTE o ADMIN. Un cliente solo puede crear citas a su propio nombre.")
    @PostMapping
    public ResponseEntity<Cita> crearCita(@RequestBody Cita cita,
                                          Authentication authentication) {

        if (!esAdmin(authentication)) {
            Usuario usuario = usuarioActual(authentication);
            cita.setIdUsuario(usuario.getIdUsuario().intValue());
            cita.setEstado("PENDIENTE");
        }

        Cita nuevaCita = citaService.crearCita(cita);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevaCita);
    }

    /**
     * Solo ADMIN: modificar una cita.
     */
    @Operation(summary = "Actualizar cita", description = "Solo ADMIN.")
    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizarCita(
            @PathVariable("id") Integer id,
            @RequestBody CitaUpdateRequest cita) {

        return citaService.actualizarCita(id, cita)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    /**
     * Solo ADMIN: eliminar una cita.
     */
    @Operation(summary = "Eliminar cita", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCita(
            @PathVariable("id") Integer id) {

        if (citaService.eliminarCita(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    /* ---------- helpers ---------- */

    private void validarAccesoACita(Cita cita, Authentication authentication) {
        if (!esAdmin(authentication)
                && !cita.getIdUsuario().equals(usuarioActual(authentication).getIdUsuario().intValue())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puedes consultar una cita de otro usuario.");
        }
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private Usuario usuarioActual(Authentication authentication) {
        return usuarioService.buscarEntidadPorEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario no encontrado."));
    }
}
