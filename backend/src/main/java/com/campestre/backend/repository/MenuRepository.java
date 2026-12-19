package com.campestre.backend.repository;

import com.campestre.backend.model.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MenuRepository extends JpaRepository<Menu, UUID> {
    List<Menu> findBySedeIdOrderByNombreAsc(UUID sedeId);
}
