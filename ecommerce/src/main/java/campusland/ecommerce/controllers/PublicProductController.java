package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.ProductPageResponseDTO;
import campusland.ecommerce.dtos.ProductResponseDTO;
import campusland.ecommerce.services.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Productos publicos", description = "Endpoints de catalogo")
public class PublicProductController {
    private final ProductoService productoService;

    public PublicProductController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Consultar catalogo publico de productos paginado")
    @ApiResponse(responseCode = "200", description = "Lista paginada exitosamente")
    public ResponseEntity<ProductPageResponseDTO> getProducts(
            @Parameter(description = "Búsqueda por texto en nombre o descripción") @RequestParam(required = false) String q,
            @Parameter(description = "ID de la categoría a filtrar") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Criterio de orden: featured, price-asc, price-desc, name-asc") @RequestParam(required = false, defaultValue = "featured") String sort,
            @Parameter(description = "Número de página (inicia en 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página (máximo 50)") @RequestParam(defaultValue = "8") int size) {

        return ResponseEntity.ok(productoService.getPublicProducts(q, categoryId, sort, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un producto por ID",
            description = "Retorna la información del producto si está activo y disponible.")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado o inactivo")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.getPublicProductById(id));
    }
}
