package com.taller.controller.web;

import com.taller.entity.Repuesto;
import com.taller.entity.Servicio;
import com.taller.service.RepuestoService;
import com.taller.service.ServicioService;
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
@RequestMapping("/repuestos")
public class RepuestoWebController {

    private final RepuestoService repuestoService;
    private final ServicioService servicioService;

    public RepuestoWebController(RepuestoService repuestoService, ServicioService servicioService) {
        this.repuestoService = repuestoService;
        this.servicioService = servicioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("repuestos", repuestoService.listarTodos());
        return "repuestos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Repuesto repuesto = new Repuesto();
        repuesto.setServicio(new Servicio());
        model.addAttribute("repuesto", repuesto);
        model.addAttribute("servicios", servicioService.listarTodos());
        return "repuestos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return repuestoService.buscarPorId(id)
                .map(repuesto -> {
                    model.addAttribute("repuesto", repuesto);
                    model.addAttribute("servicios", servicioService.listarTodos());
                    return "repuestos/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "El repuesto no existe");
                    return "redirect:/repuestos";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("repuesto") Repuesto repuesto, BindingResult result,
                          Model model, RedirectAttributes flash) {
        Servicio servicio = null;
        if (repuesto.getServicio() != null && repuesto.getServicio().getId() != null) {
            servicio = servicioService.buscarPorId(repuesto.getServicio().getId()).orElse(null);
        }
        if (servicio == null) {
            result.rejectValue("servicio.id", "requerido", "Seleccione un servicio");
        }
        if (result.hasErrors()) {
            model.addAttribute("servicios", servicioService.listarTodos());
            return "repuestos/formulario";
        }

        repuesto.setServicio(servicio);
        repuestoService.guardar(repuesto);
        flash.addFlashAttribute("mensaje", "Repuesto guardado correctamente");
        return "redirect:/repuestos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        repuestoService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Repuesto eliminado correctamente");
        return "redirect:/repuestos";
    }
}
