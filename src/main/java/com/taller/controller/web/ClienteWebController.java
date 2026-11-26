package com.taller.controller.web;

import com.taller.entity.Cliente;
import com.taller.service.ClienteService;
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
@RequestMapping("/clientes")
public class ClienteWebController {

    private final ClienteService clienteService;

    public ClienteWebController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.listarTodos());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return clienteService.buscarPorId(id)
                .map(cliente -> {
                    model.addAttribute("cliente", cliente);
                    return "clientes/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "El cliente no existe");
                    return "redirect:/clientes";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("cliente") Cliente cliente, BindingResult result,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "clientes/formulario";
        }
        Cliente aGuardar = cliente;
        // En edición se copian los campos sobre el registro existente para no perder sus vehículos
        if (cliente.getId() != null) {
            aGuardar = clienteService.buscarPorId(cliente.getId()).orElse(cliente);
            aGuardar.setNombre(cliente.getNombre());
            aGuardar.setTelefono(cliente.getTelefono());
            aGuardar.setCorreo(cliente.getCorreo());
            aGuardar.setDireccion(cliente.getDireccion());
        }
        clienteService.guardar(aGuardar);
        flash.addFlashAttribute("mensaje", "Cliente guardado correctamente");
        return "redirect:/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        clienteService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Cliente eliminado correctamente");
        return "redirect:/clientes";
    }
}
