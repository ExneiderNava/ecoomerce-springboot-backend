package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objeto de transferencia para responder la información pública de una categoría")
public class CategoryResponseDTO {

    @Schema(description = "Identificador único de la categoría", example = "1")
    private Long id;

    @Schema(description = "Nombre visible de la categoría", example = "Hogar")
    private String name;

    public CategoryResponseDTO() {
    }

    public CategoryResponseDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}