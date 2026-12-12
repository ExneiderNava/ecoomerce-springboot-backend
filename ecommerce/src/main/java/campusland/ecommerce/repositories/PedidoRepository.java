package campusland.ecommerce.repositories;

import campusland.ecommerce.models.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Page<Pedido> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime from, LocalDateTime to, Pageable pageable
    );

    @Query("SELECT SUM(p.total) FROM Pedido p WHERE p.pago = true")
    BigDecimal sumTotalRevenue();
}