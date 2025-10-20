package com.techstore.model;

import java.time.LocalDate;

/**
 * Clase que representa un producto físico en la tienda (HERENCIA).
 * Extiende de Producto y agrega atributos específicos:
 * - Stock en tienda
 * - Ubicación física (pasillo, estante)
 * - Fecha de ingreso al inventario
 *
 * Reglas de negocio implementadas:
 * - El stock no puede ser negativo
 * - Cada producto tiene una ubicación física
 * - Se registra la fecha de ingreso
 * - Los productos pueden estar en oferta
 */
public class ProductoFisico extends Producto {
    private int stock;
    private String ubicacionTienda; // Ejemplo: "Pasillo 3, Estante A"
    private LocalDate fechaIngreso;

    /**
     * Constructor completo para ProductoFisico.
     *
     * @param nombre Nombre del producto
     * @param precio Precio del producto
     * @param codigoBarras Código único
     * @param categoria Categoría del producto
     * @param stock Cantidad en inventario (no puede ser negativo)
     * @param ubicacionTienda Ubicación física en la tienda
     */
    public ProductoFisico(String nombre, double precio, String codigoBarras,
                         Categoria categoria, int stock, String ubicacionTienda) {
        super(nombre, precio, codigoBarras, categoria);
        validarStock(stock);
        this.stock = stock;
        this.ubicacionTienda = ubicacionTienda;
        this.fechaIngreso = LocalDate.now();
    }

    /**
     * Valida que el stock no sea negativo (regla de negocio).
     */
    private void validarStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    /**
     * Implementación del método abstracto calcularPrecioFinal.
     * Aplica el descuento por oferta si existe.
     *
     * @return Precio final después de aplicar descuentos
     */
    @Override
    public double calcularPrecioFinal() {
        if (descuentoPorcentaje > 0) {
            return precio - (precio * descuentoPorcentaje / 100);
        }
        return precio;
    }

    /**
     * Implementación del método abstracto obtenerInformacion.
     * @return Información completa del producto físico
     */
    @Override
    public String obtenerInformacion() {
        StringBuilder info = new StringBuilder();
        info.append("Producto Físico: ").append(nombre).append("\n");
        info.append("Código: ").append(codigoBarras).append("\n");
        info.append("Categoría: ").append(categoria).append("\n");
        info.append("Precio: $").append(String.format("%.2f", precio)).append("\n");
        if (descuentoPorcentaje > 0) {
            info.append("Descuento: ").append(descuentoPorcentaje).append("%\n");
            info.append("Precio con descuento: $").append(String.format("%.2f", calcularPrecioFinal())).append("\n");
        }
        info.append("Stock: ").append(stock).append(" unidades\n");
        info.append("Ubicación: ").append(ubicacionTienda).append("\n");
        info.append("Fecha ingreso: ").append(fechaIngreso);
        return info.toString();
    }

    /**
     * Reduce el stock al realizar una venta.
     * @param cantidad Cantidad a reducir
     * @return true si se pudo reducir, false si no hay suficiente stock
     */
    public boolean reducirStock(int cantidad) {
        if (cantidad <= stock) {
            stock -= cantidad;
            return true;
        }
        return false;
    }

    /**
     * Aumenta el stock al recibir mercancía.
     * @param cantidad Cantidad a agregar
     */
    public void aumentarStock(int cantidad) {
        if (cantidad > 0) {
            stock += cantidad;
        }
    }

    /**
     * Verifica si el producto tiene stock bajo (menos de 5 unidades).
     * @return true si el stock es bajo
     */
    public boolean tieneStockBajo() {
        return stock < 5;
    }

    /**
     * Verifica si el producto está agotado.
     * @return true si el stock es 0
     */
    public boolean estaAgotado() {
        return stock == 0;
    }

    // Getters y Setters
    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        validarStock(stock);
        this.stock = stock;
    }

    public String getUbicacionTienda() {
        return ubicacionTienda;
    }

    public void setUbicacionTienda(String ubicacionTienda) {
        this.ubicacionTienda = ubicacionTienda;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
}
