package campusland.ecommerce.dtos;

public record AuthResponseDTO(
        String token,
        String tokenType,
        Long expiresIn,
        UserResponseDTO user
) {}
