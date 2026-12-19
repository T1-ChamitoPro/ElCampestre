package com.campestre.backend.service;

import com.campestre.backend.dto.SedeRequest;
import com.campestre.backend.model.Sede;
import com.campestre.backend.repository.SedeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SedeService {
    private final SedeRepository sedeRepo;

    public List<Sede> listarActivas() {
        return sedeRepo.findByActivoTrue();
    }

    public List<Sede> listarTodas() {
        return sedeRepo.findAll();
    }

    public Sede crear(SedeRequest req) {
        if (sedeRepo.existsByNombreIgnoreCase(req.nombre())) {
            throw new IllegalStateException("Ya existe una sede con ese nombre");
        }
        Sede sede = Sede.builder()
                .nombre(req.nombre())
                .direccion(req.direccion())
                .horario(req.horario())
                .activo(req.activo() != null ? req.activo() : true)
                .build();
        return sedeRepo.save(sede);
    }

    public Sede actualizar(UUID id, SedeRequest req) {
        Sede sede = sedeRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada"));
        sede.setNombre(req.nombre());
        sede.setDireccion(req.direccion());
        sede.setHorario(req.horario());
        if (req.activo() != null) {
            sede.setActivo(req.activo());
        }
        return sedeRepo.save(sede);
    }

    public void eliminar(UUID id) {
        if (!sedeRepo.existsById(id)) {
            throw new IllegalArgumentException("Sede no encontrada");
        }
        sedeRepo.deleteById(id);
    }
}
