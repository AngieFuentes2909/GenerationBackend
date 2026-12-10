package barberclub.generationbackend.config;

import barberclub.generationbackend.entity.Usuario;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Bean
    CommandLineRunner crearAdmin(UsuarioRepository repo, PasswordEncoder encoder,
                                 @Value("${ADMIN_PASSWORD:Admin2026}") String clave) {
        return args -> {
            Usuario admin = repo.findByEmailIgnoreCase("admin@tripsbarber.com")
                    .orElseGet(() -> new Usuario("Administrador", "admin@tripsbarber.com",
                            "3015047928", "", "ADMIN"));
            admin.setRol("ADMIN");
            if (admin.getPassword() == null || !admin.getPassword().startsWith("$2")) {
                admin.setPassword(encoder.encode(clave));
            }
            repo.save(admin);
        };
    }
}