package campusland.ecommerce.repositories;

import campusland.ecommerce.models.Producto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE p.activo = true " +
            "AND (:categoryId IS NULL OR p.categoria.id = :categoryId) " +
            "AND (:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Producto> findPublicProducts(@Param("q") String q,
                                      @Param("categoryId") Long categoryId,
                                      Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE " +
            "(:categoryId IS NULL OR p.categoria.id = :categoryId) " +
            "AND (:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Producto> findAdminProducts(@Param("q") String q,
                                     @Param("categoryId") Long categoryId,
                                     Pageable pageable);
}
