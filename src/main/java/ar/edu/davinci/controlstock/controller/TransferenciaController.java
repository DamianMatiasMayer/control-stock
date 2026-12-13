package ar.edu.davinci.controlstock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ar.edu.davinci.controlstock.dto.TransferenciaForm;
import ar.edu.davinci.controlstock.entity.MovimientoStock;
import ar.edu.davinci.controlstock.service.InventarioService;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import ar.edu.davinci.controlstock.service.StockInsuficienteException;
import jakarta.validation.Valid;

@Controller
public class TransferenciaController {

    private final InventarioService inventarioService;

    public TransferenciaController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/transferencias/nueva")
    public String mostrarFormulario(@RequestParam Long existenciaId, Model model) {
        TransferenciaForm form = new TransferenciaForm();
        form.setExistenciaId(existenciaId);

        model.addAttribute("transferenciaForm", form);
        prepararFormulario(existenciaId, model);
        return "transferencia";
    }

    @PostMapping("/transferencias")
    public String registrarTransferencia(@Valid @ModelAttribute("transferenciaForm") TransferenciaForm form,
                                         BindingResult resultado,
                                         Model model) {
        // Errores de validación: vuelvo al formulario con los mensajes de cada campo
        if (resultado.hasErrors()) {
            prepararFormulario(form.getExistenciaId(), model);
            return "transferencia";
        }

        try {
            MovimientoStock salida = inventarioService.registrarTransferencia(
                    form.getExistenciaId(), form.getDepositoDestinoId(), form.getCantidad());
            return "redirect:/movimientos/" + salida.getId();
        } catch (StockInsuficienteException | OperacionNoPermitidaException e) {
            // Errores de negocio: vuelvo al formulario con el mensaje
            model.addAttribute("error", e.getMessage());
            prepararFormulario(form.getExistenciaId(), model);
            return "transferencia";
        }
    }

    // Los datos que necesita la pantalla del formulario, además del formulario en sí
    private void prepararFormulario(Long existenciaId, Model model) {
        model.addAttribute("existencia", inventarioService.buscarExistencia(existenciaId));
        model.addAttribute("destinos", inventarioService.listarDestinosDeTransferencia(existenciaId));
    }
}