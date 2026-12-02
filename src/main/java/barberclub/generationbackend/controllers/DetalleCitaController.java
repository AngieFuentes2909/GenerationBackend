package barberclub.generationbackend.controllers;

import barberclub.generationbackend.entity.DetalleCita;
import barberclub.generationbackend.service.DetalleCitaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-citas")
public class DetalleCitaController {

    private final DetalleCitaService detalleCitaService;

    public DetalleCitaController(DetalleCitaService detalleCitaService) {
        this.detalleCitaService = detalleCitaService;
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
    public ResponseEntity<DetalleCita> crear(@RequestBody DetalleCita detalleCita) {
        DetalleCita creado = detalleCitaService.guardar(detalleCita);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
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