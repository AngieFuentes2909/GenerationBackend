package barberclub.generationbackend.controllers;

import barberclub.generationbackend.dto.CitaUpdateRequest;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.service.CitaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    // Inyeccion de dependencias
    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    // GET: Listar todas las citas
    @GetMapping
    public ResponseEntity<List<Cita>> listarCitas() {
        return ResponseEntity.ok(citaService.listarCitas());
    }

    // GET: Buscar una cita por ID
    @GetMapping("/{id}")
    public ResponseEntity<Cita> buscarPorId(
            @PathVariable("id") Integer id) {

        return citaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // GET: Consultar las citas de un usuario
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<Cita>> listarPorUsuario(
            @PathVariable("idUsuario") Integer idUsuario) {

        return ResponseEntity.ok(
                citaService.listarPorUsuario(idUsuario));
    }

    // POST: Crear una nueva cita
    @PostMapping
    public ResponseEntity<Cita> crearCita(
            @RequestBody Cita cita) {

        Cita nuevaCita = citaService.crearCita(cita);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevaCita);
    }

    // PUT: Actualizar una cita (solo los campos enviados)
    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizarCita(
            @PathVariable("id") Integer id,
            @RequestBody CitaUpdateRequest cita) {

        return citaService.actualizarCita(id, cita)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // DELETE: Eliminar una cita
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCita(
            @PathVariable("id") Integer id) {

        if (citaService.eliminarCita(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}