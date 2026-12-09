package barberclub.generationbackend.security;

import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Carga los usuarios de la base de datos para Spring Security.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario con email " + email));

        String rol = (usuario.getRol() == null || usuario.getRol().isBlank())
                ? "CLIENTE"
                : usuario.getRol().toUpperCase();

        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .roles(rol)
                .build();
    }
}
