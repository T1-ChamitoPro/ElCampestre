package com.campestre.backend.repository;

import com.campestre.backend.model.Aliado;
import com.campestre.backend.model.TipoAliado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AliadoRepository extends JpaRepository<Aliado, UUID> {
    List<Aliado> findBySedeIdAndActivoTrue(UUID sedeId);
    List<Aliado> findBySedeIdAndTipoAndActivoTrue(UUID sedeId, TipoAliado tipo);
    List<Aliado> findBySedeIdOrderByNombreAsc(UUID sedeId);
}
