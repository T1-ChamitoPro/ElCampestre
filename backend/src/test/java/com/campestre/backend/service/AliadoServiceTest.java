package com.campestre.backend.service;

import com.campestre.backend.dto.AliadoProductoRequest;
import com.campestre.backend.dto.AliadoRequest;
import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.AliadoProducto;
import com.campestre.backend.model.Sede;
import com.campestre.backend.model.TipoAliado;
import com.campestre.backend.repository.AliadoProductoRepository;
import com.campestre.backend.repository.AliadoRepository;
import com.campestre.backend.repository.SedeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AliadoServiceTest {
    @Mock
    private AliadoRepository aliadoRepo;

    @Mock
    private AliadoProductoRepository productoRepo;

    @Mock
    private SedeRepository sedeRepo;

    @InjectMocks
    private AliadoService aliadoService;

    @Test
    void crear_SedeExiste_GuardaAliado() {
        UUID sedeId = UUID.randomUUID();
        Sede sede = Sede.builder().id(sedeId).nombre("Sede Norte").build();
        AliadoRequest req = new AliadoRequest(
                sedeId, "Café Campestre", TipoAliado.CONSUMO, true,
                "Café artesanal", "Lun-Dom", null, true
        );

        when(sedeRepo.findById(sedeId)).thenReturn(Optional.of(sede));
        when(aliadoRepo.save(any(Aliado.class))).thenAnswer(inv -> inv.getArgument(0));

        Aliado resultado = aliadoService.crear(req);

        assertEquals("Café Campestre", resultado.getNombre());
        assertTrue(resultado.getTieneMenu());
    }

    @Test
    void crearProducto_AliadoSinMenu_LanzaIllegalStateException() {
        UUID aliadoId = UUID.randomUUID();
        Aliado aliado = Aliado.builder().id(aliadoId).nombre("Música en Vivo").tieneMenu(false).build();
        AliadoProductoRequest req = new AliadoProductoRequest(
                aliadoId, "Camiseta", "Talla M", new BigDecimal("50000"), null
        );

        when(aliadoRepo.findById(aliadoId)).thenReturn(Optional.of(aliado));

        assertThrows(IllegalStateException.class, () -> aliadoService.crearProducto(req));
        verify(productoRepo, never()).save(any());
    }

    @Test
    void crearProducto_AliadoConMenu_GuardaProducto() {
        UUID aliadoId = UUID.randomUUID();
        Aliado aliado = Aliado.builder().id(aliadoId).nombre("Café Campestre").tieneMenu(true).build();
        AliadoProductoRequest req = new AliadoProductoRequest(
                aliadoId, "Capuccino", "Doble shot", new BigDecimal("12000"), null
        );

        when(aliadoRepo.findById(aliadoId)).thenReturn(Optional.of(aliado));
        when(productoRepo.save(any(AliadoProducto.class))).thenAnswer(inv -> inv.getArgument(0));

        AliadoProducto resultado = aliadoService.crearProducto(req);

        assertEquals("Capuccino", resultado.getNombre());
        assertEquals(aliado, resultado.getAliado());
    }
}
