package ar.edu.davinci.controlstock.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Rol;
import ar.edu.davinci.controlstock.entity.Usuario;
import ar.edu.davinci.controlstock.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAllByOrderByUsernameAsc();
    }

    @Transactional
    public Usuario crearUsuario(String username, String password, Rol rol) {
        String nombre = username.trim();
        if (usuarioRepository.findByUsername(nombre) != null) {
            throw new UsuarioRepetidoException(nombre);
        }
        Usuario usuario = new Usuario(nombre, passwordEncoder.encode(password), rol);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario cambiarEstado(Long id, String usernameConectado) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            throw new DatoNoEncontradoException("El usuario no existe");
        }
        if (usuario.getUsername().equals(usernameConectado)) {
            throw new OperacionNoPermitidaException("No podés desactivar tu propio usuario");
        }
        usuario.setActivo(!usuario.isActivo());
        return usuarioRepository.save(usuario);
    }
}