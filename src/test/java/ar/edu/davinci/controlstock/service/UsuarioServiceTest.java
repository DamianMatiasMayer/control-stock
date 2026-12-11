package ar.edu.davinci.controlstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Rol;
import ar.edu.davinci.controlstock.entity.Usuario;
import ar.edu.davinci.controlstock.repository.UsuarioRepository;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@ActiveProfiles("test")
@Transactional
class UsuarioServiceTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void crearUsuario_guardaLaContrasenaComoHash() {
        usuarioService.crearUsuario("maria", "maria12345", Rol.OPERADOR);

        Usuario guardado = usuarioRepository.findByUsername("maria");
        assertNotEquals("maria12345", guardado.getPassword());
        assertTrue(passwordEncoder.matches("maria12345", guardado.getPassword()));
    }

    @Test
    void crearUsuarioConNombreRepetido_lanzaExcepcion() {
        usuarioService.crearUsuario("maria", "maria12345", Rol.OPERADOR);

        assertThrows(UsuarioRepetidoException.class,
                () -> usuarioService.crearUsuario(" maria ", "otraClave123", Rol.ADMIN));
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void adminNoPuedeDesactivarseASiMismo() {
        Usuario admin = usuarioService.crearUsuario("admin", "admin12345", Rol.ADMIN);

        assertThrows(OperacionNoPermitidaException.class,
                () -> usuarioService.cambiarEstado(admin.getId(), "admin"));
        assertTrue(usuarioRepository.findByUsername("admin").isActivo());
    }

    @Test
    void cambiarEstado_desactivaYVuelveAActivar() {
        Usuario operador = usuarioService.crearUsuario("operador", "operador123", Rol.OPERADOR);

        usuarioService.cambiarEstado(operador.getId(), "admin");
        assertFalse(usuarioRepository.findByUsername("operador").isActivo());

        usuarioService.cambiarEstado(operador.getId(), "admin");
        assertTrue(usuarioRepository.findByUsername("operador").isActivo());
    }
}