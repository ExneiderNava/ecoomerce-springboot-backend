package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(
        @Schema(description = "ID unico de la venta", example = "1024")
        Long id,

        @Schema(description = "Numero de comprobante o factura", example = "INV-20261211-1024")
        String invoiceNumber,

        @Schema(description = "Fecha y hora ISO-8601 del registro", example = "2026-12-11T14:30:00")
        LocalDateTime createdAt,

        @Schema(description = "Nombre del cliente comprador", example = "Laura Gómez")
        String customerName,

        @Schema(description = "Moneda del cobro", example = "COP")
        String currency,

        @Schema(description = "Importe total acumulado en pesos colombianos", example = "90000")
        BigDecimal totalCop,

        @Schema(description = "Estado actual del pedido", example = "paid")
        String status,

        @Schema(description = "Detalle de lineas de articulos")
        List<OrderItemResponseDTO> items
) {}