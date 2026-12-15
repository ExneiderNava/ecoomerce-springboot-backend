package campusland.ecommerce.dtos;

public record UserResponseDTO(
        Long id,
        String name,
        String email,
        String role
) {}
