package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Estructura de respuesta individual de producto")
public record ProductResponseDTO(

        @Schema(description = "Identificador unico")
        Long id,

        @Schema(description = "Nombre del producto")
        String name,

        @Schema(description = "Descripcion detallada")
        String description,

        @Schema(description = "Precio en COP")
        BigDecimal priceCop,

        @Schema(description = "Cantidad disponible en inventario")
        Integer stock,

        @Schema(description = "Url de la imagen")
        String imageUrl,

        @Schema(description = "Estado del producto")
        Boolean active,

        @Schema(description = "Categorias a las que pertenece el producto")
        List<CategorySimpleDTO> categories
) {}
