package com.campestre.backend.repository;

import com.campestre.backend.model.AliadoProducto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AliadoProductoRepository extends JpaRepository<AliadoProducto, UUID> {
    List<AliadoProducto> findByAliadoIdOrderByNombreAsc(UUID aliadoId);
}
