package ar.edu.davinci.controlstock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AsignacionForm {

    @NotNull(message = "Elegí el depósito")
    private Long depositoId;

    @NotNull(message = "Ingresá el stock mínimo")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    public Long getDepositoId() { return depositoId; }
    public void setDepositoId(Long depositoId) { this.depositoId = depositoId; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }
}