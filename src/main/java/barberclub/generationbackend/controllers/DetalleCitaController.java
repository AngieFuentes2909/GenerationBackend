package barberclub.generationbackend.controllers;

import barberclub.generationbackend.config.OpenApiConfig;
import barberclub.generationbackend.entity.DetalleCita;
import barberclub.generationbackend.service.CitaService;
import barberclub.generationbackend.service.DetalleCitaService;
import barberclub.generationbackend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-citas")
@Tag(name = "Detalle de Citas", description = "Servicios asociados a cada cita")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
public class DetalleCitaController {

    private final DetalleCitaService detalleCitaService;
    private final CitaService citaService;
    private final UsuarioService usuarioService;

    public DetalleCitaController(
            DetalleCitaService detalleCitaService,
            CitaService citaService,
            UsuarioService usuarioService) {
        this.detalleCitaService = detalleCitaService;
        this.citaService = citaService;
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar detalles de citas", description = "Solo ADMIN.")
    @GetMapping
    public ResponseEntity<List<DetalleCita>> listarTodos() {
        return ResponseEntity.ok(detalleCitaService.listarTodos());
    }

    @Operation(summary = "Buscar detalle por ID", description = "Solo ADMIN.")
    @GetMapping("/{id}")
    public ResponseEntity<DetalleCita> buscarPorId(@PathVariable Long id) {
        return detalleCitaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Buscar detalles por cita", description = "Solo ADMIN.")
    @GetMapping("/cita/{idCita}")
    public ResponseEntity<List<DetalleCita>> buscarPorCita(@PathVariable Long idCita) {
        return ResponseEntity.ok(detalleCitaService.buscarPorCita(idCita));
    }

    @Operation(summary = "Crear detalle de cita", description = "CLIENTE (sobre sus propias citas) o ADMIN.")
    @PostMapping
    public ResponseEntity<DetalleCita> crear(
            @RequestBody DetalleCita detalle,
            Authentication auth) {
        var usuario = usuarioService.buscarEntidadPorEmail(auth.getName()).orElseThrow();
        var cita = citaService.buscarPorId(detalle.getIdCita().intValue()).orElseThrow();
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && cita.getIdUsuario() != usuario.getIdUsuario().intValue()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        detalle.setIdDetalle(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(detalleCitaService.guardar(detalle));
    }

    @Operation(summary = "Actualizar detalle de cita", description = "Solo ADMIN.")
    @PutMapping("/{id}")
    public ResponseEntity<DetalleCita> actualizar(@PathVariable Long id, @RequestBody DetalleCita detalleCita) {
        return detalleCitaService.actualizar(id, detalleCita)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar detalle de cita", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (detalleCitaService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}