package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.OrderRequestDTO;
import campusland.ecommerce.dtos.OrderResponseDTO;
import campusland.ecommerce.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Ventas y Carrito", description = "Endpoints para registro de compras e idempotencia")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Registrar compra desde el carrito", description = "Confirma artículos, liquida precios vigentes y descuenta stock.")
    @ApiResponse(responseCode = "201", description = "Venta registrada exitosamente")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente o producto no existe")
    public ResponseEntity<OrderResponseDTO> createOrder(
            @Valid @RequestBody OrderRequestDTO request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        OrderResponseDTO createdOrder = orderService.createOrder(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }
}