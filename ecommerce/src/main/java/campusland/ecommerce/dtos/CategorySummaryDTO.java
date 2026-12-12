package campusland.ecommerce.dtos;

public record CategorySummaryDTO(
        Long categoryId,
        String name,
        Long productCount
) {}