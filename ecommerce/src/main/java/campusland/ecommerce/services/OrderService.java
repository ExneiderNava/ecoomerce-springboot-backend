package campusland.ecommerce.services;

import campusland.ecommerce.dtos.*;
import campusland.ecommerce.exceptions.BusinessConflictException;
import campusland.ecommerce.exceptions.ResourceNotFoundException;
import campusland.ecommerce.models.*;
import campusland.ecommerce.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final CategoriaRepository categoriaRepository;

    // Cache simple en memoria para idempotencia
    private final Map<String, OrderResponseDTO> idempotencyCache = new ConcurrentHashMap<>();

    public OrderService(
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            ProductoRepository productoRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request, String idempotencyKey) {
        // Control de Idempotencia
        if (idempotencyKey != null && !idempotencyKey.isBlank() && idempotencyCache.containsKey(idempotencyKey)) {
            return idempotencyCache.get(idempotencyKey);
        }

        // 1. Obtener o crear Cliente por email único
        String emailNormalizado = request.email().trim().toLowerCase();
        Cliente cliente = clienteRepository.findByEmail(emailNormalizado)
                .map(existing -> {
                    existing.setNombres(request.nombres().trim());
                    existing.setApellidos(request.apellidos().trim());
                    if (request.phone() != null && !request.phone().isBlank()) {
                        existing.setPhone(request.phone().trim());
                    }
                    return clienteRepository.save(existing);
                })
                .orElseGet(() -> clienteRepository.save(
                        new Cliente(
                                request.nombres().trim(),
                                request.apellidos().trim(),
                                emailNormalizado,
                                (request.phone() != null && !request.phone().isBlank()) ? request.phone().trim() : null
                        )
                ));

        // 2. Construir el Pedido
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(OrderStatus.paid);
        pedido.setMetodoPago((request.metodoPago() != null && !request.metodoPago().isBlank())
        ? request.metodoPago().trim(): "Credit Card / Digital");
        pedido.setPago(true);

        BigDecimal acumuladoTotal = BigDecimal.ZERO;

        // 3. Procesar líneas, verificar stock y congelar precios
        for (OrderItemRequestDTO itemReq : request.items()) {
            Producto producto = productoRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new BusinessConflictException("El producto no existe"));

            if (producto.getCantidad() < itemReq.quantity()) {
                throw new BusinessConflictException("Stock insuficiente");
            }

            // Descontar inventario
            producto.setCantidad(producto.getCantidad() - itemReq.quantity());
            productoRepository.save(producto);

            // Congelar precio unitario y calcular subtotal
            BigDecimal precioUnitario = producto.getPrecio();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(itemReq.quantity()));
            acumuladoTotal = acumuladoTotal.add(subtotal);

            DetallePedido detalle = new DetallePedido(producto, itemReq.quantity(), precioUnitario);
            pedido.addDetalle(detalle);
        }

        pedido.setTotal(acumuladoTotal);
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        String customerName = cliente.getNombres() + " " + cliente.getApellidos();

        OrderResponseDTO response = mapToResponseDTO(pedidoGuardado, customerName);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyCache.put(idempotencyKey, response);
        }

        return response;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAdminOrders(int page, int size, LocalDate from, LocalDate to) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        LocalDateTime fromDT = (from != null) ? from.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime toDT = (to != null) ? to.atTime(LocalTime.MAX) : LocalDateTime.now().plusYears(10);

        return pedidoRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(fromDT, toDT, pageable)
                .map(p -> mapToResponseDTO(p, p.getCliente().getNombres() + " " + p.getCliente().getApellidos()));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        return mapToResponseDTO(pedido, pedido.getCliente().getNombres() + " " + pedido.getCliente().getApellidos());
    }

    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboardMetrics() {
        Long productCount = productoRepository.count();
        Long orderCount = pedidoRepository.count();
        Long unitsSold = Optional.ofNullable(detallePedidoRepository.sumTotalUnitsSold()).orElse(0L);
        BigDecimal revenueCop = Optional.ofNullable(pedidoRepository.sumTotalRevenue()).orElse(BigDecimal.ZERO);

        List<CategorySummaryDTO> categorySummaries = categoriaRepository.findAll().stream()
                .map(c -> new CategorySummaryDTO(c.getId(), c.getNombre(), (long) c.getProductos().size()))
                .toList();

        return new DashboardResponseDTO(productCount, orderCount, unitsSold, revenueCop, categorySummaries);
    }

    private OrderResponseDTO mapToResponseDTO(Pedido pedido, String customerName) {
        String invoiceNumber = "INV-" + pedido.getCreatedAt().getYear() + "-" + String.format("%06d", pedido.getId());

        List<OrderItemResponseDTO> itemDTOs = pedido.getDetalles().stream()
                .map(d -> new OrderItemResponseDTO(
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()))
                ))
                .toList();

        return new OrderResponseDTO(
                pedido.getId(),
                invoiceNumber,
                pedido.getCreatedAt(),
                customerName,
                "COP",
                pedido.getTotal(),
                pedido.getStatus().name(),
                itemDTOs
        );
    }
}