package com.techstore.model;

/**
 * Enumeración que representa los estados posibles de una venta.
 *
 * Estados según reglas de negocio:
 * - EN_PROCESO: Se están agregando productos al ticket
 * - PAGADA: El pago ha sido confirmado
 * - ENTREGADA: Los productos fueron entregados al cliente
 * - CANCELADA: La venta fue cancelada antes de confirmar el pago
 */
public enum EstadoVenta {
    EN_PROCESO("En Proceso"),
    PAGADA("Pagada"),
    ENTREGADA("Entregada"),
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoVenta(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
