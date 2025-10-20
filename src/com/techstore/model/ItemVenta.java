package com.techstore.model;

/**
 * Clase que representa un ítem en el carrito de compras/ticket de venta.
 * Almacena un producto y la cantidad seleccionada.
 *
 * Reglas de negocio:
 * - No se puede agregar más unidades de las disponibles en stock (productos físicos)
 * - Los servicios digitales no tienen límite de cantidad
 */
public class ItemVenta {
    private Producto producto;
    private int cantidad;

    /**
     * Constructor para crear un ítem de venta.
     *
     * @param producto Producto a vender
     * @param cantidad Cantidad a vender
     */
    public ItemVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    /**
     * Calcula el subtotal del ítem (precio * cantidad).
     * Considera descuentos si el producto los tiene.
     *
     * @return Subtotal del ítem
     */
    public double calcularSubtotal() {
        return producto.calcularPrecioFinal() * cantidad;
    }

    /**
     * Obtiene el monto del descuento aplicado a este ítem.
     * @return Monto del descuento
     */
    public double obtenerMontoDescuento() {
        double precioOriginal = producto.getPrecio() * cantidad;
        double precioConDescuento = calcularSubtotal();
        return precioOriginal - precioConDescuento;
    }

    // Getters y Setters
    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    @Override
    public String toString() {
        return String.format("%s x%d = $%.2f",
            producto.getNombre(), cantidad, calcularSubtotal());
    }
}
