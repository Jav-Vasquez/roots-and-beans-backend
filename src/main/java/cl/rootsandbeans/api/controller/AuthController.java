package cl.rootsandbeans.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.rootsandbeans.api.dto.AuthResponse;
import cl.rootsandbeans.api.dto.LoginRequest;
import cl.rootsandbeans.api.dto.RegisterRequest;
import cl.rootsandbeans.api.dto.UserResponse;
import cl.rootsandbeans.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest data) {
        return authService.login(data);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest data) {
        return authService.register(data);
    }

    // datos del usuario dueño del token
    @GetMapping("/me")
    public UserResponse me() {
        return authService.me();
    }
}
