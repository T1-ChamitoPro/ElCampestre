package com.campestre.backend.controller;

import com.campestre.backend.controllers.AuthController;
import com.campestre.backend.dto.LoginRequest;
import com.campestre.backend.model.Administrador;
import com.campestre.backend.repository.AdministradorRepository;
import com.campestre.backend.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AdministradorRepository adminRepo;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void login_CredencialesValidas_Retorna200YToken() throws Exception {
        LoginRequest req = new LoginRequest("admin@elcampestre.com", "clave123");
        Administrador admin = Administrador.builder()
                .id(UUID.randomUUID())
                .nombre("admin-test")
                .email("admin@elcampestre.com")
                .password("hash_bcrypt")
                .rol("ADMIN")
                .build();

        when(adminRepo.findByEmailIgnoreCase("admin@elcampestre.com")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("clave123", "hash_bcrypt")).thenReturn(true);
        when(jwtService.generateToken("admin@elcampestre.com", "ADMIN")).thenReturn("token_jwt_simulado");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token_jwt_simulado"));
    }

    @Test
    void login_CredencialesInvalidas_Retorna401() throws Exception {
        LoginRequest req = new LoginRequest("admin@elcampestre.com", "clave_incorrecta");
        Administrador admin = Administrador.builder()
                .email("admin@elcampestre.com")
                .password("hash_bcrypt")
                .build();

        when(adminRepo.findByEmailIgnoreCase("admin@elcampestre.com")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("clave_incorrecta", "hash_bcrypt")).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }
}
