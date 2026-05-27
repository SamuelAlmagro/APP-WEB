package com.practica.todoapp.controller;

import com.practica.todoapp.dto.auth.LoginRequest;
import com.practica.todoapp.dto.auth.LoginResponse;
import com.practica.todoapp.dto.auth.RegisterRequest;
import com.practica.todoapp.dto.auth.ResetPasswordRequest;
import com.practica.todoapp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/registro
    @PostMapping("/registro")
    public ResponseEntity<LoginResponse> registro(
            @Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.registrar(req));
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    // POST /api/auth/forgot-password
    // Body: { "email": "usuario@gmail.com" }
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @RequestBody Map<String, String> body) {
        authService.forgotPassword(body.get("email"));
        // Siempre devolvemos el mismo mensaje aunque el email no exista
        // Evita que alguien pueda saber qué emails están registrados
        return ResponseEntity.ok(Map.of(
                "mensaje", "Si el email existe recibirás un enlace en breve"
        ));
    }

    // POST /api/auth/reset-password
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Contraseña actualizada correctamente"
        ));
    }
}