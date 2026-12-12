package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequestDTO(

        @NotNull(message = "El ID del producto es obligatorio")
        @Schema(description = "ID único del producto a comprar", example = "10")
        Long productId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "Debe comprar al menos 1 unidad")
        @Max(value = 99, message = "No puede comprar mas de 99 unidades por linea")
        @Schema(description = "Unidades solicitadas", example = "2")
        Integer quantity
) {}