package com.campestre.backend.service;

import com.campestre.backend.dto.MenuRequest;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.MenuRepository;
import com.campestre.backend.repository.SedeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuServiceTest {
    @Mock
    private MenuRepository menuRepo;

    @Mock
    private SedeRepository sedeRepo;

    @InjectMocks
    private MenuService menuService;

    @Test
    void listarPorSede_RetornaListaDePlatos() {
        UUID sedeId = UUID.randomUUID();
        when(menuRepo.findBySedeIdOrderByNombreAsc(sedeId))
                .thenReturn(List.of(Menu.builder().nombre("Parrillada").build()));

        List<Menu> resultado = menuService.listarPorSede(sedeId);

        assertEquals(1, resultado.size());
        assertEquals("Parrillada", resultado.get(0).getNombre());
    }

    @Test
    void crear_SedeExiste_GuardaPlato() {
        UUID sedeId = UUID.randomUUID();
        Sede sede = Sede.builder().id(sedeId).nombre("Sede Norte").build();
        MenuRequest req = new MenuRequest(sedeId, "Churrasco", "Con papas", new BigDecimal("45000"), null);

        when(sedeRepo.findById(sedeId)).thenReturn(Optional.of(sede));
        when(menuRepo.save(any(Menu.class))).thenAnswer(inv -> inv.getArgument(0));

        Menu resultado = menuService.crear(req);

        assertEquals("Churrasco", resultado.getNombre());
        assertEquals(sede, resultado.getSede());
    }

    @Test
    void crear_SedeNoExiste_LanzaIllegalArgumentException() {
        UUID sedeId = UUID.randomUUID();
        MenuRequest req = new MenuRequest(sedeId, "Churrasco", "Con papas", new BigDecimal("45000"), null);
        when(sedeRepo.findById(sedeId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> menuService.crear(req));
        verify(menuRepo, never()).save(any());
    }

    @Test
    void eliminar_PlatoNoExiste_LanzaIllegalArgumentException() {
        UUID id = UUID.randomUUID();
        when(menuRepo.existsById(id)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> menuService.eliminar(id));
        verify(menuRepo, never()).deleteById(any());
    }
}
