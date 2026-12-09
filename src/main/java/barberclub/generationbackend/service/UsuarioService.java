package barberclub.generationbackend.service;

import barberclub.generationbackend.dto.RegistroRequest;
import barberclub.generationbackend.dto.UsuarioResponse;
import barberclub.generationbackend.dto.UsuarioUpdateRequest;
import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UsuarioService {

    private static final Set<String> ROLES_VALIDOS = Set.of("CLIENTE", "ADMIN");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioResponse> buscarPorId(Long id) {
        return usuarioRepository.findById(id).map(UsuarioResponse::from);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarEntidadPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con el email: " + email);
        }

        Usuario usuario = new Usuario(
                request.nombre().trim(),
                email,
                request.telefono().trim(),
                passwordEncoder.encode(request.password()),
                "CLIENTE"
        );

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public Optional<UsuarioResponse> actualizar(Long id, UsuarioUpdateRequest datos) {
        return usuarioRepository.findById(id).map(usuario -> {

            if (textoConContenido(datos.nombre())) {
                usuario.setNombre(datos.nombre().trim());
            }

            if (textoConContenido(datos.email())) {
                String email = normalizarEmail(datos.email());
                if (!email.equalsIgnoreCase(usuario.getEmail())
                        && usuarioRepository.existsByEmailIgnoreCase(email)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe un usuario registrado con el email: " + email);
                }
                usuario.setEmail(email);
            }

            if (textoConContenido(datos.telefono())) {
                usuario.setTelefono(datos.telefono().trim());
            }

            if (textoConContenido(datos.password())) {
                usuario.setPassword(passwordEncoder.encode(datos.password()));
            }

            if (textoConContenido(datos.rol())) {
                String rol = datos.rol().trim().toUpperCase();
                if (!ROLES_VALIDOS.contains(rol)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "El rol debe ser CLIENTE o ADMIN.");
                }
                usuario.setRol(rol);
            }

            return UsuarioResponse.from(usuarioRepository.save(usuario));
        });
    }

    @Transactional
    public boolean eliminar(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private boolean textoConContenido(String texto) {
        return texto != null && !texto.isBlank();
    }
}
