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

import ar.edu.davinci.controlstock.dto.AsignacionForm;
import ar.edu.davinci.controlstock.dto.ProductoForm;
import ar.edu.davinci.controlstock.entity.Existencia;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.service.CodigoRepetidoException;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import ar.edu.davinci.controlstock.service.ProductoService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("productos", productoService.listarProductos());
        return "productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        model.addAttribute("categorias", productoService.listarCategorias());
        return "producto-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("productoForm") ProductoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("categorias", productoService.listarCategorias());
            return "producto-form";
        }
        try {
            Producto producto = productoService.crearProducto(form.getCodigo(), form.getNombre(), form.getCategoriaId());
            redirect.addFlashAttribute("mensaje", "Producto " + producto.getCodigo() + " creado");
        } catch (CodigoRepetidoException e) {
            resultado.rejectValue("codigo", "repetido", e.getMessage());
            model.addAttribute("categorias", productoService.listarCategorias());
            return "producto-form";
        }
        return "redirect:/productos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Producto producto = productoService.buscarProducto(id);
        ProductoForm form = new ProductoForm();
        form.setCodigo(producto.getCodigo());
        form.setNombre(producto.getNombre());
        form.setCategoriaId(producto.getCategoria().getId());
        model.addAttribute("productoForm", form);
        model.addAttribute("productoId", id);
        model.addAttribute("categorias", productoService.listarCategorias());
        return "producto-form";
    }

    @PostMapping("/{id}")
    public String guardarCambios(@PathVariable Long id,
            @Valid @ModelAttribute("productoForm") ProductoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("productoId", id);
            model.addAttribute("categorias", productoService.listarCategorias());
            return "producto-form";
        }
        Producto producto = productoService.editarProducto(id, form.getNombre(), form.getCategoriaId());
        redirect.addFlashAttribute("mensaje", "Producto " + producto.getCodigo() + " actualizado");
        return "redirect:/productos";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Producto producto = productoService.cambiarEstado(id);
            if (producto.isActivo()) {
                redirect.addFlashAttribute("mensaje", "Producto " + producto.getCodigo() + " activado");
            } else {
                redirect.addFlashAttribute("mensaje", "Producto " + producto.getCodigo() + " dado de baja");
            }
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @GetMapping("/{id}/depositos")
    public String verDepositos(@PathVariable Long id, Model model) {
        model.addAttribute("asignacionForm", new AsignacionForm());
        prepararPantallaDepositos(id, model);
        return "producto-depositos";
    }

    @PostMapping("/{id}/depositos")
    public String asignarDeposito(@PathVariable Long id,
            @Valid @ModelAttribute("asignacionForm") AsignacionForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            prepararPantallaDepositos(id, model);
            return "producto-depositos";
        }
        try {
            Existencia existencia = productoService.asignarDeposito(id, form.getDepositoId(), form.getStockMinimo());
            redirect.addFlashAttribute("mensaje", "Asignado a " + existencia.getDeposito().getNombre());
        } catch (OperacionNoPermitidaException e) {
            resultado.rejectValue("depositoId", "noPermitido", e.getMessage());
            prepararPantallaDepositos(id, model);
            return "producto-depositos";
        }
        return "redirect:/productos/" + id + "/depositos";
    }

    private void prepararPantallaDepositos(Long id, Model model) {
        model.addAttribute("producto", productoService.buscarProducto(id));
        model.addAttribute("existencias", productoService.listarExistenciasDelProducto(id));
        model.addAttribute("depositos", productoService.listarDepositos());
    }
}