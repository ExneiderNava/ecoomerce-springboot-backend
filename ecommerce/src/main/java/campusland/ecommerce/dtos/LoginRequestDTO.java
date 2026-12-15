package campusland.ecommerce.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "El correo electronico es obligatorio")
        @Email(message = "Formato de correo invalido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}
