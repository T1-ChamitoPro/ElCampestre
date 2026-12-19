package com.campestre.backend.service;

import com.campestre.backend.dto.SedeRequest;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.SedeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SedeServiceTest {
    @Mock
    private SedeRepository sedeRepo;

    @InjectMocks
    private SedeService sedeService;

    @Test
    void crear_SedeNueva_RetornaSedeGuardada() {
        SedeRequest req = new SedeRequest("Sede Norte", "Km 2", "12:00-22:00", true);
        Sede guardada = Sede.builder().id(UUID.randomUUID()).nombre("Sede Norte").activo(true).build();

        when(sedeRepo.existsByNombreIgnoreCase("Sede Norte")).thenReturn(false);
        when(sedeRepo.save(any(Sede.class))).thenReturn(guardada);

        Sede resultado = sedeService.crear(req);

        assertNotNull(resultado);
        assertEquals("Sede Norte", resultado.getNombre());
        verify(sedeRepo).save(any(Sede.class));
    }

    @Test
    void crear_NombreDuplicado_LanzaIllegalStateException() {
        SedeRequest req = new SedeRequest("Sede Norte", "Km 2", "12:00-22:00", true);
        when(sedeRepo.existsByNombreIgnoreCase("Sede Norte")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> sedeService.crear(req));
        verify(sedeRepo, never()).save(any(Sede.class));
    }

    @Test
    void actualizar_SedeNoExiste_LanzaIllegalArgumentException() {
        UUID id = UUID.randomUUID();
        SedeRequest req = new SedeRequest("Sede Sur", "Calle 10", "12:00-22:00", true);
        when(sedeRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> sedeService.actualizar(id, req));
    }

    @Test
    void eliminar_SedeExiste_LlamaDeleteById() {
        UUID id = UUID.randomUUID();
        when(sedeRepo.existsById(id)).thenReturn(true);

        sedeService.eliminar(id);

        verify(sedeRepo).deleteById(id);
    }

    @Test
    void eliminar_SedeNoExiste_LanzaIllegalArgumentException() {
        UUID id = UUID.randomUUID();
        when(sedeRepo.existsById(id)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> sedeService.eliminar(id));
        verify(sedeRepo, never()).deleteById(any());
    }
}
