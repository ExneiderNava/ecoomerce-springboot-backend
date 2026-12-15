package campusland.ecommerce.controllers;

import campusland.ecommerce.dtos.AuthResponseDTO;
import campusland.ecommerce.dtos.LoginRequestDTO;
import campusland.ecommerce.dtos.RegisterRequestDTO;
import campusland.ecommerce.dtos.UserResponseDTO;
import campusland.ecommerce.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion", description = "Endpoints para registro, incio de sesion y sesion de usuario")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registro público de usuarios", description = "Permite registrar un nuevo cliente en el sistema con rol CUSTOMER")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "El correo electrónico ya existe")
    })
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO dto) {
        UserResponseDTO createdUser = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicio de sesión", description = "Valida credenciales y emite el token Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        AuthResponseDTO response = authService.login(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Perfil del usuario autenticado", description = "Devuelve los datos del usuario actual a partir de la sesión o token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil obtenido exitosamente"),
            @ApiResponse(responseCode = "401", description = "Sesión no válida o token ausente/expirado")
    })
    public ResponseEntity<UserResponseDTO> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(new UserResponseDTO(1L, "Usuario Demo", "admin@ecomarket.com", "ADMIN"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cierre de sesión", description = "Invalida la sesión activa en el cliente")
    @ApiResponse(responseCode = "204", description = "Sesión cerrada correctamente")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
