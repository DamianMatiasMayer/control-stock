package ar.edu.davinci.controlstock.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Rol;
import ar.edu.davinci.controlstock.entity.Usuario;
import ar.edu.davinci.controlstock.service.UsuarioService;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioService usuarioService;

    private Usuario operador;

    @BeforeEach
    void crearUsuarios() {
        usuarioService.crearUsuario("admin", "admin12345", Rol.ADMIN);
        operador = usuarioService.crearUsuario("operador", "operador123", Rol.OPERADOR);
    }

    @Test
    void sinLogin_redirigeAlLogin() throws Exception {
        mockMvc.perform(get("/stock"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginConContrasenaCorrecta_entra() throws Exception {
        mockMvc.perform(formLogin().user("operador").password("operador123"))
                .andExpect(authenticated().withUsername("operador"));
    }

    @Test
    void loginConContrasenaIncorrecta_vuelveConError() throws Exception {
        mockMvc.perform(formLogin().user("operador").password("otraClave"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void usuarioDesactivado_noPuedeEntrar() throws Exception {
        usuarioService.cambiarEstado(operador.getId(), "admin");

        mockMvc.perform(formLogin().user("operador").password("operador123"))
                .andExpect(unauthenticated());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void operador_puedeVerElStock() throws Exception {
        mockMvc.perform(get("/stock"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void operador_noPuedeEntrarAUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void operador_noPuedeEntrarAProductos() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_puedeEntrarAProductos() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk());
    }



    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_puedeEntrarAUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void operador_noPuedeCrearUsuariosAunqueMandeElFormulario() throws Exception {
        mockMvc.perform(post("/usuarios").with(csrf())
                        .param("username", "intruso")
                        .param("password", "intruso123")
                        .param("rol", "ADMIN"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void operador_noPuedeEntrarALaConsolaH2() throws Exception {
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void lasPaginasMandanCabecerasDeSeguridad() throws Exception {
        mockMvc.perform(get("/stock"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(header().string("Referrer-Policy", "same-origin"));
    }

    @Test
    void elLoginTambienMandaLaPoliticaDeContenido() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Security-Policy"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void crearUsuarioSinContrasena_vuelveAlFormularioSinError500() throws Exception {
        mockMvc.perform(post("/usuarios").with(csrf())
                        .param("username", "sinclave")
                        .param("rol", "OPERADOR"))
                .andExpect(status().isOk())
                .andExpect(view().name("usuario-form"));
    }

    @Test
    @WithMockUser(username = "operador", roles = "OPERADOR")
    void postSinCodigoCsrf_seRechaza() throws Exception {
        mockMvc.perform(post("/egresos")
                        .param("existenciaId", "1")
                        .param("cantidad", "1")
                        .param("motivo", "VENTA"))
                .andExpect(status().isForbidden());
    }
}