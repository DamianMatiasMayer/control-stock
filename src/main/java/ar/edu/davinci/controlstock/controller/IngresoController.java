package ar.edu.davinci.controlstock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ar.edu.davinci.controlstock.dto.IngresoForm;
import ar.edu.davinci.controlstock.entity.MotivoIngreso;
import ar.edu.davinci.controlstock.entity.MovimientoStock;
import ar.edu.davinci.controlstock.service.InventarioService;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import jakarta.validation.Valid;

@Controller
public class IngresoController {

    private final InventarioService inventarioService;

    public IngresoController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/ingresos/nuevo")
    public String mostrarFormulario(@RequestParam Long existenciaId, Model model) {
        IngresoForm form = new IngresoForm();
        form.setExistenciaId(existenciaId);

        model.addAttribute("ingresoForm", form);
        prepararFormulario(existenciaId, model);
        return "ingreso";
    }

    @PostMapping("/ingresos")
    public String registrarIngreso(@Valid @ModelAttribute("ingresoForm") IngresoForm form,
                                   BindingResult resultado,
                                   Model model) {
        // Errores de validación: vuelvo al formulario con los mensajes de cada campo
        if (resultado.hasErrors()) {
            prepararFormulario(form.getExistenciaId(), model);
            return "ingreso";
        }

        try {
            MovimientoStock movimiento = inventarioService.registrarIngreso(
                    form.getExistenciaId(), form.getCantidad(), form.getMotivo().getDescripcion());
            return "redirect:/movimientos/" + movimiento.getId();
        } catch (OperacionNoPermitidaException e) {
            // Producto o depósito dado de baja: vuelvo al formulario con el mensaje
            model.addAttribute("error", e.getMessage());
            prepararFormulario(form.getExistenciaId(), model);
            return "ingreso";
        }
    }

    // Los datos que necesita la pantalla del formulario, además del formulario en sí
    private void prepararFormulario(Long existenciaId, Model model) {
        model.addAttribute("existencia", inventarioService.buscarExistencia(existenciaId));
        model.addAttribute("motivos", MotivoIngreso.values());
    }
}