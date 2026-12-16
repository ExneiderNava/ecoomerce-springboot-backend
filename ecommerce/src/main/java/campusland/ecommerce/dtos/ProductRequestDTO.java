package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Objeto de entrada para creacion y actualizacion de productos")
public record ProductRequestDTO(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
        @Schema(description = "Nombre comercial del producto")
        String name,

        @Schema(description = "Descripcion detallada del producto")
        String description,

        @NotNull(message = "El precio en COP es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El precio no puede ser negativo")
        @Schema(description = "Precio del producto COP")
        BigDecimal priceCop,

        @NotNull(message = "La cantidad en stock es obligatoria")
        @Min(value = 0, message = "Prohibido el negativo")
        @Schema(description = "Cantidad disponible en inventario")
        Integer Stock,

        @Schema(description = "Url de la imagen del producto")
        String imageUrl,

        @NotEmpty(message = "Debe asociar al menos una categoria al producto")
        @Schema(description = "Lista de los IDs de las categorias asociadas")
        List<Long> categoryIds,

        @Schema(description = "Estado de visibilidad en tienda.")
        Boolean active
) {}
