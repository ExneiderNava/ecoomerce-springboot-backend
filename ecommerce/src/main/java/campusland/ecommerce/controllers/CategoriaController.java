package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.CategoryResponseDTO;
import campusland.ecommerce.services.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categorías", description = "Endpoints públicos para la gestión y consulta de categorías del e-commerce")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @Operation(
            summary = "Obtener catálogo público de categorías",
            description = "Retorna la lista completa de categorías activas conteniendo id, name y slug para el uso en la tienda y selectores."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponseDTO.class))
            )
    })
    public ResponseEntity<List<CategoryResponseDTO>> obtenerCategorias() {
        List<CategoryResponseDTO> categorias = categoriaService.obtenerTodas();
        return ResponseEntity.ok(categorias);
    }
}