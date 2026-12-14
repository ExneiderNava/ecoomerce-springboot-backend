package campusland.ecommerce.services;

import campusland.ecommerce.dtos.*;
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

        // 1. Obtener o crear Cliente
        String customerName = (request.customerName() != null && !request.customerName().isBlank())
                ? request.customerName() : "Cliente Visitante";

        Cliente cliente = clienteRepository.findByEmail("visitante@ecomarket.com")
                .orElseGet(() -> clienteRepository.save(
                        new Cliente("Visitante", "General", "visitante@ecomarket.com", "0000000000")
                ));

        // 2. Construir el Pedido
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(OrderStatus.paid);
        pedido.setMetodoPago("Credit Card / Digital");
        pedido.setPago(true);

        BigDecimal acumuladoTotal = BigDecimal.ZERO;

        // 3. Procesar líneas, verificar stock y congelar precios
        for (OrderItemRequestDTO itemReq : request.items()) {
            Producto producto = productoRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT, "Producto ID " + itemReq.productId() + " no existe"
                    ));

            if (producto.getCantidad() < itemReq.quantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para '" + producto.getNombre() + "'. Disponibles: " + producto.getCantidad()
                );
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Venta ID " + id + " no encontrada"
                ));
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