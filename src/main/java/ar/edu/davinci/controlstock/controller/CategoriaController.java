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

import ar.edu.davinci.controlstock.dto.CategoriaForm;
import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.service.CategoriaRepetidaException;
import ar.edu.davinci.controlstock.service.CategoriaService;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarCategorias());
        return "categorias";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("categoriaForm", new CategoriaForm());
        return "categoria-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("categoriaForm") CategoriaForm form,
            BindingResult resultado,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "categoria-form";
        }
        try {
            Categoria categoria = categoriaService.crearCategoria(form.getNombre(), form.getDescripcion());
            redirect.addFlashAttribute("mensaje", "Categoría " + categoria.getNombre() + " creada");
        } catch (CategoriaRepetidaException e) {
            resultado.rejectValue("nombre", "repetido", e.getMessage());
            return "categoria-form";
        }
        return "redirect:/categorias";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Categoria categoria = categoriaService.buscarCategoria(id);
        CategoriaForm form = new CategoriaForm();
        form.setNombre(categoria.getNombre());
        form.setDescripcion(categoria.getDescripcion());
        model.addAttribute("categoriaForm", form);
        model.addAttribute("categoriaId", id);
        return "categoria-form";
    }

    @PostMapping("/{id}")
    public String guardarCambios(@PathVariable Long id,
            @Valid @ModelAttribute("categoriaForm") CategoriaForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("categoriaId", id);
            return "categoria-form";
        }
        try {
            Categoria categoria = categoriaService.editarCategoria(id, form.getNombre(), form.getDescripcion());
            redirect.addFlashAttribute("mensaje", "Categoría " + categoria.getNombre() + " actualizada");
        } catch (CategoriaRepetidaException e) {
            resultado.rejectValue("nombre", "repetido", e.getMessage());
            model.addAttribute("categoriaId", id);
            return "categoria-form";
        }
        return "redirect:/categorias";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Categoria categoria = categoriaService.eliminarCategoria(id);
            redirect.addFlashAttribute("mensaje", "Categoría " + categoria.getNombre() + " eliminada");
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }
}