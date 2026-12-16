package barberclub.generationbackend.controllers;

import barberclub.generationbackend.config.OpenApiConfig;
import barberclub.generationbackend.dto.ServicioRequest;
import barberclub.generationbackend.dto.servicioDTO;
import barberclub.generationbackend.service.ServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@Tag(name = "Servicios", description = "Catalogo publico y gestion administrativa de servicios")
public class serviciosController {

    private final ServicioService service;

    public serviciosController(ServicioService service) {
        this.service = service;
    }

    @Operation(summary = "Listar servicios", description = "Publico.")
    @GetMapping
    public List<servicioDTO> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener servicio por ID", description = "Publico.")
    @GetMapping("/{id}")
    public servicioDTO obtener(@PathVariable("id") Integer id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear servicio", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @PostMapping
    public ResponseEntity<servicioDTO> crear(@Valid @RequestBody ServicioRequest request) {
        servicioDTO creado = service.crear(request);
        return ResponseEntity
                .created(URI.create("/api/servicios/" + creado.getId()))
                .body(creado);
    }

    @Operation(summary = "Actualizar servicio", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @PutMapping("/{id}")
    public servicioDTO actualizar(@PathVariable("id") Integer id,
                                  @Valid @RequestBody ServicioRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Eliminar servicio", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
