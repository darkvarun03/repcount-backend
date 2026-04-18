package com.repcount.repcount.controller;

import com.repcount.repcount.model.User;
import com.repcount.repcount.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterRequest request) {
        User user = authService.register(
                request.name(),
                request.email(),
                request.password(),
                request.role()
        );
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.email(), request.password());
        return ResponseEntity.ok(Map.of("token", token));
    }

    public record RegisterRequest(
            String name,
            String email,
            String password,
            User.Role role
    ) {}

    public record LoginRequest(
            String email,
            String password
    ) {}
}