package campusland.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.cors.allowed-origins:http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/v1/**")
                // Permite orígenes explícitos configurados y patrones locales dinámicos para el equipo
                .allowedOriginPatterns(allowedOrigins)
                // Permite todos los métodos HTTP usados en la API y solicitudes Preflight (OPTIONS)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                // Permite cabeceras de contenido, autorización e idempotencia
                .allowedHeaders("*")
                // Expone cabeceras personalizadas si fuera necesario
                .exposedHeaders("Location", "Idempotency-Key")
                // Permite el intercambio de cookies/sesiones si el cliente envía credentials
                .allowCredentials(true)
                // Tiempo en segundos que el navegador puede guardar en caché la respuesta Preflight
                .maxAge(3600);
    }
}
