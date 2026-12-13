package ar.edu.davinci.controlstock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TransferenciaForm {

    @NotNull
    private Long existenciaId;

    @NotNull(message = "Elegí el depósito de destino")
    private Long depositoDestinoId;

    @NotNull(message = "Ingresá la cantidad")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidad;

    public Long getExistenciaId() { return existenciaId; }
    public void setExistenciaId(Long existenciaId) { this.existenciaId = existenciaId; }
    public Long getDepositoDestinoId() { return depositoDestinoId; }
    public void setDepositoDestinoId(Long depositoDestinoId) { this.depositoDestinoId = depositoDestinoId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}