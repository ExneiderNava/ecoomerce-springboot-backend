package campusland.ecommerce.services;

import campusland.ecommerce.dtos.CategoryResponseDTO;
import campusland.ecommerce.models.Categoria;
import campusland.ecommerce.repositories.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> obtenerTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    private CategoryResponseDTO convertirADTO(Categoria categoria) {
        return new CategoryResponseDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getSlug()
        );
    }
}