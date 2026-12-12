package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record OrderItemResponseDTO(
        @Schema(description = "ID del producto", example = "10")
        Long productId,

        @Schema(description = "Nombre del producto en el momento de compra", example = "Camiseta Algodón Eco")
        String productName,

        @Schema(description = "Unidades compradas", example = "2")
        Integer quantity,

        @Schema(description = "Precio unitario congelado en pesos colombianos", example = "45000")
        BigDecimal unitPriceCop,

        @Schema(description = "Subtotal de la linea en pesos colombianos", example = "90000")
        BigDecimal lineTotalCop
) {}