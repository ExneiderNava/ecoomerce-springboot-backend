package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.DashboardResponseDTO;
import campusland.ecommerce.dtos.OrderResponseDTO;
import campusland.ecommerce.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Administracion de Ventas y Dashboard", description = "Gestión administrativa de facturas y métricas")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    @Operation(summary = "Listar ventas paginadas por rango de fechas")
    public ResponseEntity<Page<OrderResponseDTO>> getAdminOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(orderService.getAdminOrders(page, size, from, to));
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Consultar el detalle de una venta por ID")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Obtener métricas consolidadas para el dashboard")
    public ResponseEntity<DashboardResponseDTO> getDashboard() {
        return ResponseEntity.ok(orderService.getDashboardMetrics());
    }
}