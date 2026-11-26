package com.taller.service;

import com.taller.entity.Repuesto;
import com.taller.repository.RepuestoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RepuestoService {

    private final RepuestoRepository repuestoRepository;

    public RepuestoService(RepuestoRepository repuestoRepository) {
        this.repuestoRepository = repuestoRepository;
    }

    public List<Repuesto> listarTodos() {
        return repuestoRepository.findAll();
    }

    public Optional<Repuesto> buscarPorId(Long id) {
        return repuestoRepository.findById(id);
    }

    public Repuesto guardar(Repuesto repuesto) {
        return repuestoRepository.save(repuesto);
    }

    public void eliminar(Long id) {
        repuestoRepository.deleteById(id);
    }
}
