package ar.edu.davinci.controlstock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.davinci.controlstock.entity.AlertaStock;
import ar.edu.davinci.controlstock.service.AlertaService;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;

@Controller
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("alertas", alertaService.listarPendientes());
        return "alertas";
    }

    @PostMapping("/{id}/atender")
    public String atender(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            AlertaStock alerta = alertaService.atender(id);
            redirect.addFlashAttribute("mensaje", "Alerta de " + alerta.getExistencia().getProducto().getNombre()
                    + " en " + alerta.getExistencia().getDeposito().getNombre() + " atendida");
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/alertas";
    }
}