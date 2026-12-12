package ar.edu.davinci.controlstock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductoForm {

    @NotBlank(message = "Ingresá el código")
    @Size(max = 20, message = "El código puede tener hasta 20 caracteres")
    private String codigo;

    @NotBlank(message = "Ingresá el nombre")
    @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
    private String nombre;

    @NotNull(message = "Elegí la categoría")
    private Long categoriaId;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
}