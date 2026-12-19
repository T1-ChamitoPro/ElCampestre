package com.campestre.backend.controller;

import com.campestre.backend.controllers.PublicController;
import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.model.TipoAliado;
import com.campestre.backend.repository.AdministradorRepository;
import com.campestre.backend.repository.AliadoProductoRepository;
import com.campestre.backend.repository.AliadoRepository;
import com.campestre.backend.repository.MenuRepository;
import com.campestre.backend.repository.SedeRepository;
import com.campestre.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublicController.class)
@AutoConfigureMockMvc(addFilters = false)

public class PublicControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SedeRepository sedeRepo;

    @MockitoBean
    private MenuRepository menuRepo;

    @MockitoBean
    private AliadoRepository aliadoRepo;

    @MockitoBean
    private AliadoProductoRepository aliadoProductoRepo;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AdministradorRepository adminRepo;

    @Test
    void listarSedesActivas_Retorna200() throws Exception {
        Sede sede = Sede.builder().id(UUID.randomUUID()).nombre("Sede Norte").activo(true).build();
        when(sedeRepo.findByActivoTrue()).thenReturn(List.of(sede));

        mockMvc.perform(get("/api/public/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Sede Norte"));
    }

    @Test
    void listarMenuPorSede_Retorna200() throws Exception {
        UUID sedeId = UUID.randomUUID();
        Menu plato = Menu.builder().id(UUID.randomUUID()).nombre("Churrasco").precio(new BigDecimal("45000")).build();
        when(menuRepo.findBySedeIdOrderByNombreAsc(sedeId)).thenReturn(List.of(plato));

        mockMvc.perform(get("/api/public/sedes/{sedeId}/menu", sedeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Churrasco"));
    }

    @Test
    void listarAliadosPorSede_Retorna200() throws Exception {
        UUID sedeId = UUID.randomUUID();
        Aliado aliado = Aliado.builder().id(UUID.randomUUID()).nombre("Café Campestre").tipo(TipoAliado.CONSUMO).activo(true).build();
        when(aliadoRepo.findBySedeIdAndActivoTrue(sedeId)).thenReturn(List.of(aliado));

        mockMvc.perform(get("/api/public/sedes/{sedeId}/aliados", sedeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Café Campestre"));
    }
}
