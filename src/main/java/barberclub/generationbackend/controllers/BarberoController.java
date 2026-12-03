package barberclub.generationbackend.controllers;

import barberclub.generationbackend.dto.BarberoRequest;
import barberclub.generationbackend.dto.BarberoResponse;
import barberclub.generationbackend.service.BarberoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/barberos")
@CrossOrigin(originPatterns = {
        "http://localhost:*",
        "http://127.0.0.1:*",
        "https://*.github.io"
})
public class BarberoController {

    private final BarberoService service;

    public BarberoController(BarberoService service) {
        this.service = service;
    }

    /**
     * GET /api/barberos             -> todos (panel de administrador)
     * GET /api/barberos?activo=true -> solo activos (página Sobre Nosotros)
     */
    @GetMapping
    public List<BarberoResponse> listar(@RequestParam(name = "activo", required = false) Boolean activo) {
        return service.listar(activo);
    }

    @GetMapping("/{id}")
    public BarberoResponse obtener(@PathVariable("id") Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<BarberoResponse> crear(@Valid @RequestBody BarberoRequest request) {
        BarberoResponse creado = service.crear(request);
        return ResponseEntity
                .created(URI.create("/api/barberos/" + creado.idBarbero()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public BarberoResponse actualizar(@PathVariable("id") Integer id,
                                      @Valid @RequestBody BarberoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}