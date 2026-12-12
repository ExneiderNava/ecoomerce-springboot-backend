package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.ProductPageResponseDTO;
import campusland.ecommerce.dtos.ProductRequestDTO;
import campusland.ecommerce.dtos.ProductResponseDTO;
import campusland.ecommerce.services.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/products")
@Tag(name = "Administracion de productos")
public class AdminProductController {

    private final ProductoService productoService;
    public AdminProductController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los productos para administración",
            description = "Retorna productos activos e inactivos con soporte de paginación y filtros.")
    @ApiResponse(responseCode = "200", description = "Listado administrativo obtenido correctamente")
    public ResponseEntity<ProductPageResponseDTO> getAdminProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(productoService.getAdminProducts(q, categoryId, sort, page, size));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto en el catálogo")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO nuevo = productoService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto existente")
    @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.ok(productoService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar un producto del catálogo (Soft Delete)")
    @ApiResponse(responseCode = "204", description = "Producto deshabilitado correctamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productoService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

}
