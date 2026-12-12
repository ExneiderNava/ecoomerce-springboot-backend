package campusland.ecommerce.repositories;

import campusland.ecommerce.models.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    @Query("SELECT SUM(d.cantidad) FROM DetallePedido d")
    Long sumTotalUnitsSold();
}