package com.taller.controller.web;

import com.taller.entity.Servicio;
import com.taller.entity.Vehiculo;
import com.taller.service.ServicioService;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/servicios")
public class ServicioWebController {

    private final ServicioService servicioService;
    private final VehiculoService vehiculoService;

    public ServicioWebController(ServicioService servicioService, VehiculoService vehiculoService) {
        this.servicioService = servicioService;
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicios", servicioService.listarTodos());
        return "servicios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Servicio servicio = new Servicio();
        servicio.setFecha(LocalDate.now());
        servicio.setVehiculo(new Vehiculo());
        model.addAttribute("servicio", servicio);
        model.addAttribute("vehiculos", vehiculoService.listarTodos());
        return "servicios/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicioService.buscarPorId(id)
                .map(servicio -> {
                    model.addAttribute("servicio", servicio);
                    model.addAttribute("vehiculos", vehiculoService.listarTodos());
                    return "servicios/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "El servicio no existe");
                    return "redirect:/servicios";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("servicio") Servicio servicio, BindingResult result,
                          Model model, RedirectAttributes flash) {
        Vehiculo vehiculo = null;
        if (servicio.getVehiculo() != null && servicio.getVehiculo().getId() != null) {
            vehiculo = vehiculoService.buscarPorId(servicio.getVehiculo().getId()).orElse(null);
        }
        if (vehiculo == null) {
            result.rejectValue("vehiculo.id", "requerido", "Seleccione un vehículo");
        }
        if (result.hasErrors()) {
            model.addAttribute("vehiculos", vehiculoService.listarTodos());
            return "servicios/formulario";
        }

        Servicio aGuardar = servicio;
        // En edición se actualiza el registro existente para no perder sus repuestos
        if (servicio.getId() != null) {
            aGuardar = servicioService.buscarPorId(servicio.getId()).orElse(servicio);
            aGuardar.setFecha(servicio.getFecha());
            aGuardar.setDescripcion(servicio.getDescripcion());
            aGuardar.setCosto(servicio.getCosto());
        }
        aGuardar.setVehiculo(vehiculo);
        servicioService.guardar(aGuardar);
        flash.addFlashAttribute("mensaje", "Servicio guardado correctamente");
        return "redirect:/servicios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicioService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Servicio eliminado correctamente");
        return "redirect:/servicios";
    }
}
