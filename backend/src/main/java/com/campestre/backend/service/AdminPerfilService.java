package com.campestre.backend.service;

import com.campestre.backend.dto.AdminPerfilResponse;
import com.campestre.backend.dto.CambiarPasswordRequest;
import com.campestre.backend.model.Administrador;
import com.campestre.backend.repository.AdministradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminPerfilService {
    private final AdministradorRepository adminRepo;
    private final PasswordEncoder passwordEncoder;

    public AdminPerfilResponse obtenerPerfil(String email) {
        Administrador admin = adminRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado"));

        return new AdminPerfilResponse(
                admin.getId(),
                admin.getNombre(),
                admin.getEmail(),
                admin.getRol(),
                admin.getCreadoEn()
        );
    }

    public void cambiarPassword(String email, CambiarPasswordRequest req) {
        Administrador admin = adminRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado"));

        if (!passwordEncoder.matches(req.passwordActual(), admin.getPassword())) {
            throw new IllegalStateException("La contraseña actual no es correcta");
        }

        admin.setPassword(passwordEncoder.encode(req.passwordNueva()));
        adminRepo.save(admin);
    }
}
