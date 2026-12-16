package barberclub.generationbackend.controllers;

import barberclub.generationbackend.config.OpenApiConfig;
import barberclub.generationbackend.dto.LoginRequest;
import barberclub.generationbackend.dto.LoginResponse;
import barberclub.generationbackend.dto.RegistroRequest;
import barberclub.generationbackend.dto.UsuarioResponse;
import barberclub.generationbackend.dto.UsuarioUpdateRequest;
import barberclub.generationbackend.service.AuthService;
import barberclub.generationbackend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios y Autenticacion", description = "Registro, login JWT y administracion de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    public UsuarioController(UsuarioService usuarioService, AuthService authService) {
        this.usuarioService = usuarioService;
        this.authService = authService;
    }

    /**
     * Solo ADMIN. Devuelve usuarios sin contrasena.
     */
    @Operation(summary = "Listar usuarios", description = "Solo ADMIN. Devuelve todos los usuarios sin contrasena.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    /**
     * Solo ADMIN.
     */
    @Operation(summary = "Buscar usuario por ID", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Registro publico. El rol siempre es CLIENTE.
     */
    @Operation(summary = "Registrar cliente", description = "Endpoint publico. Crea un nuevo usuario con rol CLIENTE.")
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.registrar(request));
    }

    /**
     * Login publico. Devuelve un token JWT y los datos del usuario (sin contrasena).
     */
    @Operation(summary = "Iniciar sesion", description = "Endpoint publico. Devuelve un token JWT y los datos del usuario.")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(
                authService.login(loginRequest.getEmail(), loginRequest.getPassword()));
    }

    /**
     * Solo ADMIN.
     */
    @Operation(summary = "Actualizar usuario", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {

        return usuarioService.actualizar(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Solo ADMIN.
     */
    @Operation(summary = "Eliminar usuario", description = "Solo ADMIN.")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (usuarioService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
