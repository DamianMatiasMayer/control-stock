package ar.edu.davinci.controlstock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoriaForm {

    @NotBlank(message = "Ingresá el nombre")
    @Size(max = 50, message = "El nombre puede tener hasta 50 caracteres")
    private String nombre;

    @Size(max = 200, message = "La descripción puede tener hasta 200 caracteres")
    private String descripcion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}