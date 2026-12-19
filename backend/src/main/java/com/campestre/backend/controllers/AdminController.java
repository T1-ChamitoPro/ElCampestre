package com.campestre.backend.controllers;

import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.AliadoProducto;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.service.AdminPerfilService;
import com.campestre.backend.service.AliadoService;
import com.campestre.backend.service.MenuService;
import com.campestre.backend.service.SedeService;
import com.campestre.backend.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final SedeService sedeService;
    private final MenuService menuService;
    private final AliadoService aliadoService;
    private final AdminPerfilService adminPerfilService;


    @GetMapping("/sedes")
    public ResponseEntity<List<Sede>> listarTodasSedes() {
        return ResponseEntity.ok(sedeService.listarTodas());
    }

    @PostMapping("/sedes")
    public ResponseEntity<Sede> crearSede(@Valid @RequestBody SedeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sedeService.crear(req));
    }

    @PutMapping("/sedes/{id}")
    public ResponseEntity<Sede> actualizarSede(@PathVariable UUID id, @Valid @RequestBody SedeRequest req) {
        return ResponseEntity.ok(sedeService.actualizar(id, req));
    }

    @DeleteMapping("/sedes/{id}")
    public ResponseEntity<Void> eliminarSede(@PathVariable UUID id) {
        sedeService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sedes/{sedeId}/menu")
    public ResponseEntity<List<Menu>> listarMenuPorSede(@PathVariable UUID sedeId) {
        return ResponseEntity.ok(menuService.listarPorSede(sedeId));
    }

    @PostMapping("/menu")
    public ResponseEntity<Menu> crearPlato(@Valid @RequestBody MenuRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.crear(req));
    }

    @PutMapping("/menu/{id}")
    public ResponseEntity<Menu> actualizarPlato(@PathVariable UUID id, @Valid @RequestBody MenuRequest req) {
        return ResponseEntity.ok(menuService.actualizar(id, req));
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<Void> eliminarPlato(@PathVariable UUID id) {
        menuService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sedes/{sedeId}/aliados")
    public ResponseEntity<List<Aliado>> listarAliadosPorSede(@PathVariable UUID sedeId) {
        return ResponseEntity.ok(aliadoService.listarTodosPorSede(sedeId));
    }

    @PostMapping("/aliados")
    public ResponseEntity<Aliado> crearAliado(@Valid @RequestBody AliadoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aliadoService.crear(req));
    }

    @PutMapping("/aliados/{id}")
    public ResponseEntity<Aliado> actualizarAliado(@PathVariable UUID id, @Valid @RequestBody AliadoRequest req) {
        return ResponseEntity.ok(aliadoService.actualizar(id, req));
    }

    @DeleteMapping("/aliados/{id}")
    public ResponseEntity<Void> eliminarAliado(@PathVariable UUID id) {
        aliadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/aliados/{aliadoId}/productos")
    public ResponseEntity<List<AliadoProducto>> listarProductosAliado(@PathVariable UUID aliadoId) {
        return ResponseEntity.ok(aliadoService.listarProductos(aliadoId));
    }

    @PostMapping("/aliados/productos")
    public ResponseEntity<AliadoProducto> crearProductoAliado(@Valid @RequestBody AliadoProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aliadoService.crearProducto(req));
    }

    @PutMapping("/aliados/productos/{id}")
    public ResponseEntity<AliadoProducto> actualizarProductoAliado(@PathVariable UUID id, @Valid @RequestBody AliadoProductoRequest req) {
        return ResponseEntity.ok(aliadoService.actualizarProducto(id, req));
    }

    @DeleteMapping("/aliados/productos/{id}")
    public ResponseEntity<Void> eliminarProductoAliado(@PathVariable UUID id) {
        aliadoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<AdminPerfilResponse> obtenerPerfil(
            org.springframework.security.core.Authentication authentication) {
        return ResponseEntity.ok(adminPerfilService.obtenerPerfil(authentication.getName()));
    }

    @PutMapping("/password")
    public ResponseEntity<java.util.Map<String, String>> cambiarPassword(
            org.springframework.security.core.Authentication authentication,
            @Valid @RequestBody CambiarPasswordRequest req) {
        adminPerfilService.cambiarPassword(authentication.getName(), req);
        return ResponseEntity.ok(java.util.Map.of("mensaje", "Contraseña actualizada correctamente"));
    }
}
