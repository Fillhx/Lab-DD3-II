package com.taller.controller.web;

import com.taller.entity.Cliente;
import com.taller.entity.Vehiculo;
import com.taller.service.ClienteService;
import com.taller.service.VehiculoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehiculos")
public class VehiculoWebController {

    private final VehiculoService vehiculoService;
    private final ClienteService clienteService;

    public VehiculoWebController(VehiculoService vehiculoService, ClienteService clienteService) {
        this.vehiculoService = vehiculoService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("vehiculos", vehiculoService.listarTodos());
        return "vehiculos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setCliente(new Cliente());
        model.addAttribute("vehiculo", vehiculo);
        model.addAttribute("clientes", clienteService.listarTodos());
        return "vehiculos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return vehiculoService.buscarPorId(id)
                .map(vehiculo -> {
                    model.addAttribute("vehiculo", vehiculo);
                    model.addAttribute("clientes", clienteService.listarTodos());
                    return "vehiculos/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "El vehículo no existe");
                    return "redirect:/vehiculos";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("vehiculo") Vehiculo vehiculo, BindingResult result,
                          Model model, RedirectAttributes flash) {
        // El <select> solo envía cliente.id; se busca el cliente real en la base de datos
        Cliente cliente = null;
        if (vehiculo.getCliente() != null && vehiculo.getCliente().getId() != null) {
            cliente = clienteService.buscarPorId(vehiculo.getCliente().getId()).orElse(null);
        }
        if (cliente == null) {
            result.rejectValue("cliente.id", "requerido", "Seleccione un cliente");
        }
        if (result.hasErrors()) {
            model.addAttribute("clientes", clienteService.listarTodos());
            return "vehiculos/formulario";
        }

        Vehiculo aGuardar = vehiculo;
        // En edición se actualiza el registro existente para no perder sus servicios
        if (vehiculo.getId() != null) {
            aGuardar = vehiculoService.buscarPorId(vehiculo.getId()).orElse(vehiculo);
            aGuardar.setPlaca(vehiculo.getPlaca());
            aGuardar.setMarca(vehiculo.getMarca());
            aGuardar.setModelo(vehiculo.getModelo());
            aGuardar.setTipo(vehiculo.getTipo());
        }
        aGuardar.setCliente(cliente);
        vehiculoService.guardar(aGuardar);
        flash.addFlashAttribute("mensaje", "Vehículo guardado correctamente");
        return "redirect:/vehiculos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        vehiculoService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Vehículo eliminado correctamente");
        return "redirect:/vehiculos";
    }
}
