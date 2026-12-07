package ar.edu.davinci.controlstock.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.davinci.controlstock.dto.UsuarioForm;
import ar.edu.davinci.controlstock.entity.Rol;
import ar.edu.davinci.controlstock.entity.Usuario;
import ar.edu.davinci.controlstock.service.OperacionNoPermitidaException;
import ar.edu.davinci.controlstock.service.UsuarioRepetidoException;
import ar.edu.davinci.controlstock.service.UsuarioService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", Rol.values());
        return "usuario-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("roles", Rol.values());
            return "usuario-form";
        }
        try {
            usuarioService.crearUsuario(form.getUsername(), form.getPassword(), form.getRol());
        } catch (UsuarioRepetidoException e) {
            resultado.rejectValue("username", "repetido", e.getMessage());
            model.addAttribute("roles", Rol.values());
            return "usuario-form";
        }
        redirect.addFlashAttribute("mensaje", "Usuario " + form.getUsername().trim() + " creado");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
            Principal principal,
            RedirectAttributes redirect) {
        try {
            Usuario usuario = usuarioService.cambiarEstado(id, principal.getName());
            if (usuario.isActivo()) {
                redirect.addFlashAttribute("mensaje", "Usuario " + usuario.getUsername() + " activado");
            } else {
                redirect.addFlashAttribute("mensaje", "Usuario " + usuario.getUsername() + " desactivado");
            }
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}