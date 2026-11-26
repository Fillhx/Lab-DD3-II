package com.taller.controller;

import com.taller.entity.Cliente;
import com.taller.entity.Vehiculo;
import com.taller.service.ClienteService;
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
@RequestMapping("/api/vehiculos")
public class VehiculoRestController {

    private final VehiculoService vehiculoService;
    private final ClienteService clienteService;

    public VehiculoRestController(VehiculoService vehiculoService, ClienteService clienteService) {
        this.vehiculoService = vehiculoService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<Vehiculo>> listar() {
        return ResponseEntity.ok(vehiculoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> buscar(@PathVariable Long id) {
        return vehiculoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // El JSON trae el cliente así: "cliente": {"id": 1}
    @PostMapping
    public ResponseEntity<Vehiculo> crear(@Valid @RequestBody Vehiculo vehiculo) {
        vehiculo.setId(null);
        vehiculo.setCliente(clienteDe(vehiculo));
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoService.guardar(vehiculo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehiculo> actualizar(@PathVariable Long id, @Valid @RequestBody Vehiculo datos) {
        return vehiculoService.buscarPorId(id)
                .map(existente -> {
                    existente.setPlaca(datos.getPlaca());
                    existente.setMarca(datos.getMarca());
                    existente.setModelo(datos.getModelo());
                    existente.setTipo(datos.getTipo());
                    existente.setCliente(clienteDe(datos));
                    return ResponseEntity.ok(vehiculoService.guardar(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (vehiculoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Busca el cliente real a partir del id que llega en el JSON (o null si no viene)
    private Cliente clienteDe(Vehiculo vehiculo) {
        if (vehiculo.getCliente() == null || vehiculo.getCliente().getId() == null) {
            return null;
        }
        return clienteService.buscarPorId(vehiculo.getCliente().getId()).orElse(null);
    }
}
