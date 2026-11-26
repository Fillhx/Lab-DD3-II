package com.taller.controller.web;

import com.taller.service.ClienteService;
import com.taller.service.RepuestoService;
import com.taller.service.ServicioService;
import com.taller.service.VehiculoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final ClienteService clienteService;
    private final VehiculoService vehiculoService;
    private final ServicioService servicioService;
    private final RepuestoService repuestoService;

    public InicioController(ClienteService clienteService, VehiculoService vehiculoService,
                            ServicioService servicioService, RepuestoService repuestoService) {
        this.clienteService = clienteService;
        this.vehiculoService = vehiculoService;
        this.servicioService = servicioService;
        this.repuestoService = repuestoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalClientes", clienteService.listarTodos().size());
        model.addAttribute("totalVehiculos", vehiculoService.listarTodos().size());
        model.addAttribute("totalServicios", servicioService.listarTodos().size());
        model.addAttribute("totalRepuestos", repuestoService.listarTodos().size());
        return "index";
    }
}
