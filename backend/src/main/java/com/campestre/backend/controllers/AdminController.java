package com.campestre.backend.controllers;

import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.AliadoProducto;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.AliadoProductoRepository;
import com.campestre.backend.repository.AliadoRepository;
import com.campestre.backend.repository.MenuRepository;
import com.campestre.backend.repository.SedeRepository;
import com.campestre.backend.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final SedeRepository sedeRepo;
    private final MenuRepository menuRepo;
    private final AliadoRepository aliadoRepo;
    private final AliadoProductoRepository productoRepo;

    @GetMapping("/sedes")
    public ResponseEntity<List<Sede>> listarTodasSedes() {
        return ResponseEntity.ok(sedeRepo.findAll());
    }

    @PostMapping("/sedes")
    public ResponseEntity<?> crearSede(@Valid @RequestBody SedeRequest req) {
        if (sedeRepo.existsByNombreIgnoreCase(req.nombre())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ya existe una sede con ese nombre"));
        }
        Sede sede = Sede.builder()
                .nombre(req.nombre())
                .direccion(req.direccion())
                .horario(req.horario())
                .activo(req.activo() != null ? req.activo() : true)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(sedeRepo.save(sede));
    }

    @PutMapping("/sedes/{id}")
    public ResponseEntity<?> actualizarSede(@PathVariable UUID id, @Valid @RequestBody SedeRequest req) {
        return sedeRepo.findById(id).map(sede -> {
            sede.setNombre(req.nombre());
            sede.setDireccion(req.direccion());
            sede.setHorario(req.horario());
            if (req.activo() != null) sede.setActivo(req.activo());
            return ResponseEntity.ok(sedeRepo.save(sede));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/sedes/{id}")
    public ResponseEntity<?> eliminarSede(@PathVariable UUID id) {
        if (!sedeRepo.existsById(id)) return ResponseEntity.notFound().build();
        sedeRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/menu")
    public ResponseEntity<?> crearPlato(@Valid @RequestBody MenuRequest req) {
        Sede sede = sedeRepo.findById(req.sedeId()).orElse(null);
        if (sede == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sede no encontrada"));
        }

        Menu item = Menu.builder()
                .sede(sede)
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .imagenUrl(req.imagenUrl())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(menuRepo.save(item));
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<?> eliminarPlato(@PathVariable UUID id) {
        if (!menuRepo.existsById(id)) return ResponseEntity.notFound().build();
        menuRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/aliados")
    public ResponseEntity<?> crearAliado(@Valid @RequestBody AliadoRequest req) {
        Sede sede = sedeRepo.findById(req.sedeId()).orElse(null);
        if (sede == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sede no encontrada"));
        }

        Aliado aliado = Aliado.builder()
                .sede(sede)
                .nombre(req.nombre())
                .tipo(req.tipo())
                .tieneMenu(req.tieneMenu() != null ? req.tieneMenu() : false)
                .descripcion(req.descripcion())
                .fechaHorario(req.fechaHorario())
                .imagenUrl(req.imagenUrl())
                .activo(req.activo() != null ? req.activo() : true)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(aliadoRepo.save(aliado));
    }

    @DeleteMapping("/aliados/{id}")
    public ResponseEntity<?> eliminarAliado(@PathVariable UUID id) {
        if (!aliadoRepo.existsById(id)) return ResponseEntity.notFound().build();
        aliadoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/aliados/productos")
    public ResponseEntity<?> crearProductoAliado(@Valid @RequestBody AliadoProductoRequest req) {
        Aliado aliado = aliadoRepo.findById(req.aliadoId()).orElse(null);
        if (aliado == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Aliado no encontrado"));
        }
        if (!Boolean.TRUE.equals(aliado.getTieneMenu())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Este aliado no tiene menú habilitado"));
        }

        AliadoProducto prod = AliadoProducto.builder()
                .aliado(aliado)
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .imagenUrl(req.imagenUrl())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(productoRepo.save(prod));
    }

    @DeleteMapping("/aliados/productos/{id}")
    public ResponseEntity<?> eliminarProductoAliado(@PathVariable UUID id) {
        if (!productoRepo.existsById(id)) return ResponseEntity.notFound().build();
        productoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
