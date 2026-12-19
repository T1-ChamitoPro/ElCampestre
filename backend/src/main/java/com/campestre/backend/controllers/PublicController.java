package com.campestre.backend.controllers;

import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.AliadoProducto;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.AliadoProductoRepository;
import com.campestre.backend.repository.AliadoRepository;
import com.campestre.backend.repository.MenuRepository;
import com.campestre.backend.repository.SedeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {
    private final SedeRepository sedeRepo;
    private final MenuRepository menuRepo;
    private final AliadoRepository aliadoRepo;
    private final AliadoProductoRepository productoRepo;

    @GetMapping("/sedes")
    public ResponseEntity<List<Sede>> listarSedesActivas() {
        return ResponseEntity.ok(sedeRepo.findByActivoTrue());
    }

    @GetMapping("/sedes/{sedeId}/menu")
    public ResponseEntity<List<Menu>> listarMenuPorSede(@PathVariable UUID sedeId) {
        return ResponseEntity.ok(menuRepo.findBySedeIdOrderByNombreAsc(sedeId));
    }

    @GetMapping("/sedes/{sedeId}/aliados")
    public ResponseEntity<List<Aliado>> listarAliadosPorSede(@PathVariable UUID sedeId) {
        return ResponseEntity.ok(aliadoRepo.findBySedeIdAndActivoTrue(sedeId));
    }

    @GetMapping("/aliados/{aliadoId}/productos")
    public ResponseEntity<List<AliadoProducto>> listarProductosDeAliado(@PathVariable UUID aliadoId) {
        return ResponseEntity.ok(productoRepo.findByAliadoIdOrderByNombreAsc(aliadoId));
    }
}
