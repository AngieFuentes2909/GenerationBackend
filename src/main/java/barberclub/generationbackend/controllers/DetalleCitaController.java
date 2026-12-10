package barberclub.generationbackend.controllers;

import barberclub.generationbackend.entity.DetalleCita;
import barberclub.generationbackend.service.CitaService;
import barberclub.generationbackend.service.DetalleCitaService;
import barberclub.generationbackend.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-citas")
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

    @GetMapping
    public ResponseEntity<List<DetalleCita>> listarTodos() {
        return ResponseEntity.ok(detalleCitaService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleCita> buscarPorId(@PathVariable Long id) {
        return detalleCitaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cita/{idCita}")
    public ResponseEntity<List<DetalleCita>> buscarPorCita(@PathVariable Long idCita) {
        return ResponseEntity.ok(detalleCitaService.buscarPorCita(idCita));
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<DetalleCita> actualizar(@PathVariable Long id, @RequestBody DetalleCita detalleCita) {
        return detalleCitaService.actualizar(id, detalleCita)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (detalleCitaService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}