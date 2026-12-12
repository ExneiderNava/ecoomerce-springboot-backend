package campusland.ecommerce.repositories;

import campusland.ecommerce.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}