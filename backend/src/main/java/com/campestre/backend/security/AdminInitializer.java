package com.campestre.backend.security;
import com.campestre.backend.model.Administrador;
import com.campestre.backend.repository.AdministradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner{
    private final AdministradorRepository adminRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_NAME:}")
    private String adminName;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (adminRepo.count() > 0) {
            return;
        }
        if (adminName.isBlank() || adminEmail.isBlank() || adminPassword.isBlank()) {
            return;
        }

        Administrador admin = Administrador.builder()
                .nombre(adminName)
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .rol("ADMIN")
                .build();

        adminRepo.save(admin);
        System.out.println("Administrador inicial creado correctamente para: " + adminEmail);
    }
}
