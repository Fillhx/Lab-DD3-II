package com.taller.controller;

import com.taller.entity.Repuesto;
import com.taller.entity.Servicio;
import com.taller.service.RepuestoService;
import com.taller.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repuestos")
public class RepuestoRestController {

    private final RepuestoService repuestoService;
    private final ServicioService servicioService;

    public RepuestoRestController(RepuestoService repuestoService, ServicioService servicioService) {
        this.repuestoService = repuestoService;
        this.servicioService = servicioService;
    }

    @GetMapping
    public ResponseEntity<List<Repuesto>> listar() {
        return ResponseEntity.ok(repuestoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Repuesto> buscar(@PathVariable Long id) {
        return repuestoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // El JSON trae el servicio así: "servicio": {"id": 1}
    @PostMapping
    public ResponseEntity<Repuesto> crear(@Valid @RequestBody Repuesto repuesto) {
        repuesto.setId(null);
        repuesto.setServicio(servicioDe(repuesto));
        return ResponseEntity.status(HttpStatus.CREATED).body(repuestoService.guardar(repuesto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Repuesto> actualizar(@PathVariable Long id, @Valid @RequestBody Repuesto datos) {
        return repuestoService.buscarPorId(id)
                .map(existente -> {
                    existente.setNombre(datos.getNombre());
                    existente.setPrecio(datos.getPrecio());
                    existente.setServicio(servicioDe(datos));
                    return ResponseEntity.ok(repuestoService.guardar(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (repuestoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        repuestoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Servicio servicioDe(Repuesto repuesto) {
        if (repuesto.getServicio() == null || repuesto.getServicio().getId() == null) {
            return null;
        }
        return servicioService.buscarPorId(repuesto.getServicio().getId()).orElse(null);
    }
}
