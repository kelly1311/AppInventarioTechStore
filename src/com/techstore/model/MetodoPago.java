package com.techstore.model;

/**
 * Enumeración que representa los métodos de pago aceptados.
 *
 * Métodos según reglas de negocio:
 * - EFECTIVO: Debe calcular el cambio a devolver
 * - TARJETA_CREDITO: Requiere validación de número (16 dígitos), puede ser en cuotas
 * - TARJETA_DEBITO: Requiere validación de número (16 dígitos), pago único
 * - TRANSFERENCIA: Requiere número de referencia y confirmación
 */
public enum MetodoPago {
    EFECTIVO("Efectivo"),
    TARJETA_CREDITO("Tarjeta de Crédito"),
    TARJETA_DEBITO("Tarjeta de Débito"),
    TRANSFERENCIA("Transferencia Bancaria");

    private final String descripcion;

    MetodoPago(String descripcion) {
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
