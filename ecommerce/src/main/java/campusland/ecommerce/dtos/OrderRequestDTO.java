package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderRequestDTO(

        @NotEmpty(message = "El carrito debe contener al menos un articulo")
        @Valid
        @Schema(description = "Lista de lineas de productos solicitados")
        List<OrderItemRequestDTO> items,

        @Schema(description = "Nombre completo del comprador (requerido para visitante sin sesion)", example = "Laura Gómez")
        String customerName
) {}