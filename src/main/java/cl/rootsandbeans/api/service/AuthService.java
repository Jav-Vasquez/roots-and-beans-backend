package cl.rootsandbeans.api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.dto.AuthResponse;
import cl.rootsandbeans.api.dto.LoginRequest;
import cl.rootsandbeans.api.dto.RegisterRequest;
import cl.rootsandbeans.api.dto.UserResponse;
import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Role;
import cl.rootsandbeans.api.model.User;
import cl.rootsandbeans.api.repository.UserRepository;
import cl.rootsandbeans.api.security.CurrentUser;
import cl.rootsandbeans.api.security.JwtService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;
    private final CurrentUser currentUser;

    // compara la clave con la version cifrada y si coincide entrega un token nuevo
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest data) {
        User user = userRepository.findByEmailIgnoreCase(data.getEmail().trim())
                .filter(u -> passwordEncoder.matches(data.getPassword(), u.getPassword()))
                // mismo mensaje para correo o clave incorrecta, asi no se sabe cual fallo
                .orElseThrow(() -> ApiException.unauthorized("Correo o contraseña incorrectos"));
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    // el registro de la tienda siempre crea clientes
    @Transactional
    public AuthResponse register(RegisterRequest data) {
        User user = User.builder()
                .run(userService.checkRun(data.getRun(), null))
                .email(userService.checkEmail(data.getEmail(), null))
                .name(data.getName().trim())
                .lastName(data.getLastName().trim())
                .password(passwordEncoder.encode(data.getPassword()))
                .role(Role.CLIENTE)
                .region(data.getRegion())
                .commune(data.getCommune())
                .address(data.getAddress().trim())
                .build();
        user = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    public UserResponse me() {
        return UserResponse.from(currentUser.get());
    }
}
