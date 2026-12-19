package com.campestre.backend.service;

import com.campestre.backend.dto.AliadoProductoRequest;
import com.campestre.backend.dto.AliadoRequest;
import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.AliadoProducto;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.AliadoProductoRepository;
import com.campestre.backend.repository.AliadoRepository;
import com.campestre.backend.repository.SedeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AliadoService {
    private final AliadoRepository aliadoRepo;
    private final AliadoProductoRepository productoRepo;
    private final SedeRepository sedeRepo;

    public List<Aliado> listarActivosPorSede(UUID sedeId) {
        return aliadoRepo.findBySedeIdAndActivoTrue(sedeId);
    }

    public List<Aliado> listarTodosPorSede(UUID sedeId) {
        return aliadoRepo.findBySedeIdOrderByNombreAsc(sedeId);
    }

    public Aliado crear(AliadoRequest req) {
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada"));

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
        return aliadoRepo.save(aliado);
    }

    public Aliado actualizar(UUID id, AliadoRequest req) {
        Aliado aliado = aliadoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aliado no encontrado"));
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada"));

        aliado.setSede(sede);
        aliado.setNombre(req.nombre());
        aliado.setTipo(req.tipo());
        if (req.tieneMenu() != null) aliado.setTieneMenu(req.tieneMenu());
        aliado.setDescripcion(req.descripcion());
        aliado.setFechaHorario(req.fechaHorario());
        aliado.setImagenUrl(req.imagenUrl());
        if (req.activo() != null) aliado.setActivo(req.activo());
        return aliadoRepo.save(aliado);
    }

    public void eliminar(UUID id) {
        if (!aliadoRepo.existsById(id)) {
            throw new IllegalArgumentException("Aliado no encontrado");
        }
        aliadoRepo.deleteById(id);
    }

    public List<AliadoProducto> listarProductos(UUID aliadoId) {
        return productoRepo.findByAliadoIdOrderByNombreAsc(aliadoId);
    }

    public AliadoProducto crearProducto(AliadoProductoRequest req) {
        Aliado aliado = aliadoRepo.findById(req.aliadoId())
                .orElseThrow(() -> new IllegalArgumentException("Aliado no encontrado"));
        if (!Boolean.TRUE.equals(aliado.getTieneMenu())) {
            throw new IllegalStateException("Este aliado no tiene menú habilitado");
        }

        AliadoProducto prod = AliadoProducto.builder()
                .aliado(aliado)
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .imagenUrl(req.imagenUrl())
                .build();
        return productoRepo.save(prod);
    }

    public AliadoProducto actualizarProducto(UUID id, AliadoProductoRequest req) {
        AliadoProducto prod = productoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        Aliado aliado = aliadoRepo.findById(req.aliadoId())
                .orElseThrow(() -> new IllegalArgumentException("Aliado no encontrado"));

        prod.setAliado(aliado);
        prod.setNombre(req.nombre());
        prod.setDescripcion(req.descripcion());
        prod.setPrecio(req.precio());
        prod.setImagenUrl(req.imagenUrl());
        return productoRepo.save(prod);
    }

    public void eliminarProducto(UUID id) {
        if (!productoRepo.existsById(id)) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        productoRepo.deleteById(id);
    }
}
