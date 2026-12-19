package com.campestre.backend.service;

import com.campestre.backend.dto.MenuRequest;
import com.campestre.backend.model.Menu;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.MenuRepository;
import com.campestre.backend.repository.SedeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepo;
    private final SedeRepository sedeRepo;

    public List<Menu> listarPorSede(UUID sedeId) {
        return menuRepo.findBySedeIdOrderByNombreAsc(sedeId);
    }

    public Menu crear(MenuRequest req) {
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada"));

        Menu item = Menu.builder()
                .sede(sede)
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .imagenUrl(req.imagenUrl())
                .build();
        return menuRepo.save(item);
    }

    public Menu actualizar(UUID id, MenuRequest req) {
        Menu item = menuRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado"));
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada"));

        item.setSede(sede);
        item.setNombre(req.nombre());
        item.setDescripcion(req.descripcion());
        item.setPrecio(req.precio());
        item.setImagenUrl(req.imagenUrl());
        return menuRepo.save(item);
    }

    public void eliminar(UUID id) {
        if (!menuRepo.existsById(id)) {
            throw new IllegalArgumentException("Plato no encontrado");
        }
        menuRepo.deleteById(id);
    }
}
