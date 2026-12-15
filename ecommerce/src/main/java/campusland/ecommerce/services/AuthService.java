package campusland.ecommerce.services;

import campusland.ecommerce.dtos.AuthResponseDTO;
import campusland.ecommerce.dtos.LoginRequestDTO;
import campusland.ecommerce.dtos.RegisterRequestDTO;
import campusland.ecommerce.dtos.UserResponseDTO;
import campusland.ecommerce.exceptions.BusinessConflictException;
import campusland.ecommerce.exceptions.ResourceNotFoundException;
import campusland.ecommerce.exceptions.UnauthorizedException;
import campusland.ecommerce.models.Usuario;
import campusland.ecommerce.repositories.UsuarioRepository;
import campusland.ecommerce.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponseDTO register(RegisterRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new BusinessConflictException("El correo electrónico ya se encuentra registrado");
        }

        Usuario nuevoUsuario = new Usuario(
                dto.name(),
                dto.email(),
                passwordEncoder.encode(dto.password())
        );

        Usuario guardado = usuarioRepository.save(nuevoUsuario);

        return new UserResponseDTO(guardado.getId(), guardado.getNombre(), guardado.getEmail(), "ADMIN");
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales de acceso invalidas"));

        if (!passwordEncoder.matches(dto.password(), usuario.getPassword())) {
            throw new UnauthorizedException("Credenciales de acceso invalidas");
        }

        String token = jwtService.generateToken(usuario);
        UserResponseDTO userDTO = new UserResponseDTO(usuario.getId(), usuario.getNombre(), usuario.getEmail(), "ADMIN");

        return new AuthResponseDTO(token, "Bearer", jwtService.getExpirationInSeconds(), userDTO);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getProfile(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        return new UserResponseDTO(usuario.getId(), usuario.getNombre(), usuario.getEmail(), "ADMIN");
    }
}
