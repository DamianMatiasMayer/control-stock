package ar.edu.davinci.controlstock.dto;

import ar.edu.davinci.controlstock.entity.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UsuarioForm {

    @NotBlank(message = "Ingresá el nombre de usuario")
    @Size(max = 30, message = "El usuario puede tener hasta 30 caracteres")
    private String username;

    @NotNull(message = "Ingresá la contraseña")
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    private String password;

    @NotNull(message = "Elegí el rol")
    private Rol rol;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}