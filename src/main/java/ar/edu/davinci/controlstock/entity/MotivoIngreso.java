package ar.edu.davinci.controlstock.entity;

public enum MotivoIngreso {
    COMPRA("Compra a proveedor"),
    DEVOLUCION_CLIENTE("Devolución de cliente"),
    AJUSTE_INVENTARIO("Ajuste de inventario");

    private final String descripcion;

    MotivoIngreso(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}