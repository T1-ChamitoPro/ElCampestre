package com.campestre.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campestre.backend.controllers.AdminController;
import com.campestre.backend.dto.AdminPerfilResponse;
import com.campestre.backend.dto.CambiarPasswordRequest;
import com.campestre.backend.dto.SedeRequest;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.AdministradorRepository;
import com.campestre.backend.security.JwtService;
import com.campestre.backend.service.AdminPerfilService;
import com.campestre.backend.service.AliadoService;
import com.campestre.backend.service.MenuService;
import com.campestre.backend.service.SedeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
public class AdminControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private SedeService sedeService;

    @MockitoBean
    private MenuService menuService;

    @MockitoBean
    private AliadoService aliadoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AdministradorRepository adminRepo;

    @MockitoBean
    private AdminPerfilService adminPerfilService;


    @Test
    void listarSedes_SinToken_Retorna401() throws Exception {
        mockMvc.perform(get("/api/admin/sedes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarSedes_ConAdmin_Retorna200() throws Exception {
        Sede sede = Sede.builder().id(UUID.randomUUID()).nombre("Sede Norte").activo(true).build();
        when(sedeService.listarTodas()).thenReturn(List.of(sede));

        mockMvc.perform(get("/api/admin/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Sede Norte"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearSede_DatosValidos_Retorna201() throws Exception {
        SedeRequest req = new SedeRequest("Sede Sur", "Calle 10", "12:00-22:00", true);
        Sede guardada = Sede.builder().id(UUID.randomUUID()).nombre("Sede Sur").activo(true).build();
        when(sedeService.crear(any(SedeRequest.class))).thenReturn(guardada);

        mockMvc.perform(post("/api/admin/sedes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Sede Sur"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearSede_NombreVacio_Retorna400() throws Exception {
        SedeRequest req = new SedeRequest("", "Calle 10", "12:00-22:00", true);

        mockMvc.perform(post("/api/admin/sedes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos inválidos"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearSede_Duplicada_Retorna409() throws Exception {
        SedeRequest req = new SedeRequest("Sede Norte", "Km 2", "12:00-22:00", true);
        when(sedeService.crear(any(SedeRequest.class)))
                .thenThrow(new IllegalStateException("Ya existe una sede con ese nombre"));

        mockMvc.perform(post("/api/admin/sedes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Ya existe una sede con ese nombre"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminarSede_NoExiste_Retorna404() throws Exception {
        UUID id = UUID.randomUUID();
        org.mockito.Mockito.doThrow(new IllegalArgumentException("Sede no encontrada"))
                .when(sedeService).eliminar(id);

        mockMvc.perform(delete("/api/admin/sedes/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Sede no encontrada"));
    }

    @Test
    @WithMockUser(username = "admin@elcampestre.com", roles = "ADMIN")
    void obtenerPerfil_ConAdmin_Retorna200() throws Exception {
        AdminPerfilResponse perfil = new AdminPerfilResponse(
                UUID.randomUUID(), "Admin Principal", "admin@elcampestre.com", "ADMIN", LocalDateTime.now()
        );
        when(adminPerfilService.obtenerPerfil("admin@elcampestre.com")).thenReturn(perfil);

        mockMvc.perform(get("/api/admin/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@elcampestre.com"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    @WithMockUser(username = "admin@elcampestre.com", roles = "ADMIN")
    void cambiarPassword_DatosValidos_Retorna200() throws Exception {
        CambiarPasswordRequest req = new CambiarPasswordRequest("claveActual", "claveNueva123");

        mockMvc.perform(put("/api/admin/password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente"));
    }

    @Test
    @WithMockUser(username = "admin@elcampestre.com", roles = "ADMIN")
    void cambiarPassword_ClaveNuevaCorta_Retorna400() throws Exception {
        CambiarPasswordRequest req = new CambiarPasswordRequest("claveActual", "123");

        mockMvc.perform(put("/api/admin/password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos inválidos"));
    }
}
