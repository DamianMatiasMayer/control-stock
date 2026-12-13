package ar.edu.davinci.controlstock.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ar.edu.davinci.controlstock.entity.TipoMovimiento;
import ar.edu.davinci.controlstock.service.InventarioService;

@Controller
public class HistorialController {

    private final InventarioService inventarioService;

    public HistorialController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/historial")
    public String verHistorial(@RequestParam(required = false) Long depositoId,
                               @RequestParam(required = false) TipoMovimiento tipo,
                               @RequestParam(required = false) String texto,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                               @PageableDefault(size = 15) Pageable pageable,
                               Model model) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            model.addAttribute("error", "La fecha desde no puede ser posterior a la fecha hasta");
        } else {
            model.addAttribute("pagina", inventarioService.listarMovimientos(depositoId, tipo, texto, desde, hasta, pageable));
        }
        model.addAttribute("depositos", inventarioService.listarDepositos());
        model.addAttribute("tipos", TipoMovimiento.values());

        // Los filtros elegidos, para mostrarlos en el formulario y mantenerlos al cambiar de página
        model.addAttribute("depositoId", depositoId);
        model.addAttribute("tipo", tipo);
        model.addAttribute("texto", texto);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "historial";
    }
}