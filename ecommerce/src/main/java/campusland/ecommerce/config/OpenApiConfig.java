package campusland.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "EcoMarket Commerce API",
                version = "1.0",
                description = "Somos el poderoso equipo: Exneider, Nini, Yeimer y Said",
                contact = @Contact(name = "Exneider, Nini, Yeimer y Said")
        )
)
public class OpenApiConfig {
}
