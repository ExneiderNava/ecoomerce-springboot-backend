package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Estructura de respuesta paginada para listados de tienda")
public record ProductPageResponseDTO(
        @Schema(description = "Lista de producto en la pagina actual")
        List<ProductResponseDTO> items,

        @Schema(description = "Numero de pagina actual")
        int page,

        @Schema(description = "Cantidad de elementos por pagina")
        int size,

        @Schema(description = "Total de registros encontrados")
        long totalItems,

        @Schema(description = "Total de paginas disponibles")
        int totalPages

) {}
