package campusland.ecommerce.services;

import campusland.ecommerce.dtos.CategorySimpleDTO;
import campusland.ecommerce.dtos.ProductPageResponseDTO;
import campusland.ecommerce.dtos.ProductRequestDTO;
import campusland.ecommerce.dtos.ProductResponseDTO;
import campusland.ecommerce.models.Categoria;
import campusland.ecommerce.models.Producto;
import campusland.ecommerce.repositories.CategoriaRepository;
import campusland.ecommerce.repositories.ProductoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public ProductPageResponseDTO getPublicProducts(String q, Long categoryId, String sort, int page, int size){
        Pageable pageable = createPageable(page, size, sort);
        Page<Producto> productosPage = productoRepository.findPublicProducts(q, categoryId, pageable);
        List<ProductResponseDTO> items = productosPage.getContent().stream().map(this::mapToResponseDTO).toList();

        return new ProductPageResponseDTO(
                items,
                productosPage.getNumber(),
                productosPage.getSize(),
                productosPage.getTotalElements(),
                productosPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getPublicProductById(Long id){
        Producto producto = productoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        if (!Boolean.TRUE.equals(producto.getActivo())){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no esta disponible en la tienda");
        }

        return mapToResponseDTO(producto);
    }

    @Transactional(readOnly = true)
    public ProductPageResponseDTO getAdminProducts(String q, Long categoryId, String sort, int page, int size) {
        Pageable pageable = createPageable(page, size, sort);
        Page<Producto> productosPage = productoRepository.findAdminProducts(q, categoryId, pageable);
        List<ProductResponseDTO> items = productosPage.getContent().stream().map(this::mapToResponseDTO).toList();

        return new ProductPageResponseDTO(
                items,
                productosPage.getNumber(),
                productosPage.getSize(),
                productosPage.getTotalElements(),
                productosPage.getTotalPages()
        );
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Long primaryCategoryId = request.categoryIds().get(0);
        Categoria categoria = categoriaRepository.findById(primaryCategoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La categoría especificada no existe"));

        Producto producto = new Producto();
        mapRequestToEntity(request, producto, categoria);
        Producto guardado = productoRepository.save(producto);

        return mapToResponseDTO(guardado);
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        Long primaryCategoryId = request.categoryIds().get(0);
        Categoria categoria = categoriaRepository.findById(primaryCategoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La categoría especificada no existe"));

        mapRequestToEntity(request, producto, categoria);
        Producto actualizado = productoRepository.save(producto);

        return mapToResponseDTO(actualizado);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        // Soft delete para conservar historial de ventas
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private Pageable createPageable(int page, int size, String sort) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.min(50, Math.max(1, size));

        Sort sortOrder = switch (sort != null ? sort : "featured") {
            case "price-asc" -> Sort.by(Sort.Direction.ASC, "precio");
            case "price-desc" -> Sort.by(Sort.Direction.DESC, "precio");
            case "name-asc" -> Sort.by(Sort.Direction.ASC, "nombre");
            default -> Sort.by(Sort.Direction.DESC, "id");
        };

        return PageRequest.of(pageNumber, pageSize, sortOrder);
    }

    private void mapRequestToEntity(ProductRequestDTO request, Producto producto, Categoria categoria) {
        producto.setNombre(request.name());
        producto.setDescripcion(request.description());
        producto.setPrecio(request.priceCop());
        producto.setImagen(request.imageUrl());
        producto.setCategoria(categoria);
        producto.setActivo(request.active() != null ? request.active() : true);
    }

    private ProductResponseDTO mapToResponseDTO(Producto producto) {
        String slug = producto.getCategoria().getNombre().toLowerCase().trim().replaceAll("[^a-z0-9]+", "-");
        CategorySimpleDTO catDTO = new CategorySimpleDTO(producto.getCategoria().getId(), producto.getCategoria().getNombre(), slug);

        return new ProductResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getImagen(),
                producto.getActivo(),
                List.of(catDTO)
        );
    }
}
