package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de categoria dentro de la respuesta de producto")
public record CategorySimpleDTO(
   @Schema(description = "Id de la categoria")
   long id,

   @Schema(description = "Nombre de la categoria")
   String name,

   @Schema(description = "Slug amigable")
   String slug
) {}
