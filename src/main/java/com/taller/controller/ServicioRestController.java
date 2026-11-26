package com.taller.controller;

import com.taller.entity.Servicio;
import com.taller.entity.Vehiculo;
import com.taller.service.ServicioService;
import com.taller.service.VehiculoService;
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
@RequestMapping("/api/servicios")
public class ServicioRestController {

    private final ServicioService servicioService;
    private final VehiculoService vehiculoService;

    public ServicioRestController(ServicioService servicioService, VehiculoService vehiculoService) {
        this.servicioService = servicioService;
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public ResponseEntity<List<Servicio>> listar() {
        return ResponseEntity.ok(servicioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servicio> buscar(@PathVariable Long id) {
        return servicioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // El JSON trae el vehículo así: "vehiculo": {"id": 1}
    @PostMapping
    public ResponseEntity<Servicio> crear(@Valid @RequestBody Servicio servicio) {
        servicio.setId(null);
        servicio.setVehiculo(vehiculoDe(servicio));
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioService.guardar(servicio));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servicio> actualizar(@PathVariable Long id, @Valid @RequestBody Servicio datos) {
        return servicioService.buscarPorId(id)
                .map(existente -> {
                    existente.setFecha(datos.getFecha());
                    existente.setDescripcion(datos.getDescripcion());
                    existente.setCosto(datos.getCosto());
                    existente.setVehiculo(vehiculoDe(datos));
                    return ResponseEntity.ok(servicioService.guardar(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (servicioService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Vehiculo vehiculoDe(Servicio servicio) {
        if (servicio.getVehiculo() == null || servicio.getVehiculo().getId() == null) {
            return null;
        }
        return vehiculoService.buscarPorId(servicio.getVehiculo().getId()).orElse(null);
    }
}
