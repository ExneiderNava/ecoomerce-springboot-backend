package campusland.ecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequestDTO(
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Los nombres no pueden superar 100 caracteres")
        @Schema(description = "Nombres del cliente")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        @Schema(description = "Apellidos del cliente")
        String apellidos,

        @NotBlank(message = "El correo electronido es obligatorio")
        @Email(message = "Formato de correo invalido")
        @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
        @Schema(description = "Correo electronico unico del cleinte")
        String email,

        @Size(max = 30, message = "El telefono no puede superar los 30 caracteres")
        @Schema(description = "Telefono de contacto")
        String phone,

        @Size(max = 50, message = "El metodo de pago no puede superar los 50 caracteres")
        @Schema(description = "Metodo de pago")
        String metodoPago,

        @NotEmpty(message = "El carrito debe contener al menos un articulo")
        @Valid
        @Schema(description = "Lista de productos")
        List<OrderItemRequestDTO> items
) {}