package com.campestre.backend.controllers;

import com.campestre.backend.dto.LoginRequest;
import com.campestre.backend.model.Administrador;
import com.campestre.backend.repository.AdministradorRepository;
import com.campestre.backend.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AdministradorRepository adminRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Administrador admin = adminRepo.findByEmailIgnoreCase(request.email())
                .orElse(null);

        if (admin == null || !passwordEncoder.matches(request.password(), admin.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        String token = jwtService.generateToken(admin.getEmail(), admin.getRol());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "nombre", admin.getNombre(),
                "email", admin.getEmail(),
                "rol", admin.getRol()
        ));
    }
}
