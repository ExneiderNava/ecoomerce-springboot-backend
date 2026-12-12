package campusland.ecommerce.dtos;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponseDTO(
        Long productCount,
        Long orderCount,
        Long unitsSold,
        BigDecimal revenueCop,
        List<CategorySummaryDTO> categories
) {}