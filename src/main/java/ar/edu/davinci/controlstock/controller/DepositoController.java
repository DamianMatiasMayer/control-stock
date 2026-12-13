package ar.edu.davinci.controlstock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.davinci.controlstock.dto.DepositoForm;
import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.service.DepositoRepetidoException;
import ar.edu.davinci.controlstock.service.DepositoService;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/depositos")
public class DepositoController {

    private final DepositoService depositoService;

    public DepositoController(DepositoService depositoService) {
        this.depositoService = depositoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("depositos", depositoService.listarDepositos());
        return "depositos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("depositoForm", new DepositoForm());
        return "deposito-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("depositoForm") DepositoForm form,
            BindingResult resultado,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "deposito-form";
        }
        try {
            Deposito deposito = depositoService.crearDeposito(form.getNombre(), form.getDireccion());
            redirect.addFlashAttribute("mensaje", "Depósito " + deposito.getNombre() + " creado");
        } catch (DepositoRepetidoException e) {
            resultado.rejectValue("nombre", "repetido", e.getMessage());
            return "deposito-form";
        }
        return "redirect:/depositos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Deposito deposito = depositoService.buscarDeposito(id);
        DepositoForm form = new DepositoForm();
        form.setNombre(deposito.getNombre());
        form.setDireccion(deposito.getDireccion());
        model.addAttribute("depositoForm", form);
        model.addAttribute("depositoId", id);
        return "deposito-form";
    }

    @PostMapping("/{id}")
    public String guardarCambios(@PathVariable Long id,
            @Valid @ModelAttribute("depositoForm") DepositoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("depositoId", id);
            return "deposito-form";
        }
        try {
            Deposito deposito = depositoService.editarDeposito(id, form.getNombre(), form.getDireccion());
            redirect.addFlashAttribute("mensaje", "Depósito " + deposito.getNombre() + " actualizado");
        } catch (DepositoRepetidoException e) {
            resultado.rejectValue("nombre", "repetido", e.getMessage());
            model.addAttribute("depositoId", id);
            return "deposito-form";
        }
        return "redirect:/depositos";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Deposito deposito = depositoService.cambiarEstado(id);
            if (deposito.isActivo()) {
                redirect.addFlashAttribute("mensaje", "Depósito " + deposito.getNombre() + " activado");
            } else {
                redirect.addFlashAttribute("mensaje", "Depósito " + deposito.getNombre() + " dado de baja");
            }
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/depositos";
    }
}