package barberclub.generationbackend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI barberClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trips Barber Club API")
                        .description("Documentacion REST del sistema de reservas Trips Barber Club. "
                                + "Usa POST /api/usuarios/login para obtener un token JWT y haz clic en 'Authorize' "
                                + "para probar los endpoints protegidos.")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Ingresa el token JWT obtenido en /api/usuarios/login (sin prefijo 'Bearer ').")));
    }
}
