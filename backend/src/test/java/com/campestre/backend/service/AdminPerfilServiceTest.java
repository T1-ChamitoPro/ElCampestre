package com.campestre.backend.service;

import com.campestre.backend.dto.AdminPerfilResponse;
import com.campestre.backend.dto.CambiarPasswordRequest;
import com.campestre.backend.model.Administrador;
import com.campestre.backend.repository.AdministradorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminPerfilServiceTest {
    @Mock
    private AdministradorRepository adminRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminPerfilService adminPerfilService;

    @Test
    void obtenerPerfil_AdminExiste_RetornaPerfilSinPassword() {
        Administrador admin = Administrador.builder()
                .id(UUID.randomUUID())
                .nombre("Admin Principal")
                .email("admin@elcampestre.com")
                .password("hash_bcrypt")
                .rol("ADMIN")
                .creadoEn(LocalDateTime.now())
                .build();

        when(adminRepo.findByEmailIgnoreCase("admin@elcampestre.com")).thenReturn(Optional.of(admin));

        AdminPerfilResponse resp = adminPerfilService.obtenerPerfil("admin@elcampestre.com");

        assertNotNull(resp);
        assertEquals("Admin Principal", resp.nombre());
        assertEquals("admin@elcampestre.com", resp.email());
        assertEquals("ADMIN", resp.rol());
    }

    @Test
    void cambiarPassword_ClaveActualCorrecta_ActualizaYEncripta() {
        Administrador admin = Administrador.builder()
                .id(UUID.randomUUID())
                .email("admin@elcampestre.com")
                .password("hash_actual")
                .build();
        CambiarPasswordRequest req = new CambiarPasswordRequest("claveVieja", "claveNueva123");

        when(adminRepo.findByEmailIgnoreCase("admin@elcampestre.com")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("claveVieja", "hash_actual")).thenReturn(true);
        when(passwordEncoder.encode("claveNueva123")).thenReturn("hash_nuevo");

        adminPerfilService.cambiarPassword("admin@elcampestre.com", req);

        assertEquals("hash_nuevo", admin.getPassword());
        verify(adminRepo).save(admin);
    }

    @Test
    void cambiarPassword_ClaveActualIncorrecta_LanzaIllegalStateException() {
        Administrador admin = Administrador.builder()
                .id(UUID.randomUUID())
                .email("admin@elcampestre.com")
                .password("hash_actual")
                .build();
        CambiarPasswordRequest req = new CambiarPasswordRequest("incorrecta", "claveNueva123");

        when(adminRepo.findByEmailIgnoreCase("admin@elcampestre.com")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("incorrecta", "hash_actual")).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> adminPerfilService.cambiarPassword("admin@elcampestre.com", req));
        verify(adminRepo, never()).save(any());
    }
}
