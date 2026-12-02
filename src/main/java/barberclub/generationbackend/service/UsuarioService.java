package barberclub.generationbackend.service;

import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario registrar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el email: " + usuario.getEmail());
        }
        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            usuario.setRol("CLIENTE");
        } else {
            usuario.setRol(usuario.getRol().toUpperCase());
        }
        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> login(String email, String password) {
        return usuarioRepository.findByEmail(email)
                .filter(usuario -> usuario.getPassword().equals(password));
    }

    public Optional<Usuario> actualizar(Long id, Usuario datosActualizados) {
        return usuarioRepository.findById(id).map(usuarioExistente -> {
            if (datosActualizados.getNombre() != null && !datosActualizados.getNombre().isBlank()) {
                usuarioExistente.setNombre(datosActualizados.getNombre());
            }
            if (datosActualizados.getEmail() != null && !datosActualizados.getEmail().isBlank()) {
                usuarioExistente.setEmail(datosActualizados.getEmail());
            }
            if (datosActualizados.getTelefono() != null && !datosActualizados.getTelefono().isBlank()) {
                usuarioExistente.setTelefono(datosActualizados.getTelefono());
            }
            if (datosActualizados.getPassword() != null && !datosActualizados.getPassword().isBlank()) {
                usuarioExistente.setPassword(datosActualizados.getPassword());
            }
            if (datosActualizados.getRol() != null && !datosActualizados.getRol().isBlank()) {
                usuarioExistente.setRol(datosActualizados.getRol().toUpperCase());
            }
            return usuarioRepository.save(usuarioExistente);
        });
    }

    public boolean eliminar(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
