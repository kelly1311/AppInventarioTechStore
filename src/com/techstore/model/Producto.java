package com.techstore.model;

import java.time.LocalDate;

/**
 * Clase abstracta que representa un producto genérico en TechStore.
 * Implementa las reglas de negocio comunes a todos los productos:
 * - El precio debe ser mayor a 0
 * - El nombre no puede estar vacío
 * - Precio mínimo: $0.01, máximo: $99,999.99
 * - Todos los productos deben tener una categoría válida
 *
 * Esta clase usa ABSTRACCIÓN y ENCAPSULAMIENTO (conceptos POO).
 */
public abstract class Producto {
    protected String nombre;
    protected double precio;
    protected String codigoBarras;
    protected Categoria categoria;
    protected double descuentoPorcentaje; // Para ofertas

    /**
     * Constructor base para todos los productos.
     * Valida las reglas de negocio al crear un producto.
     *
     * @param nombre Nombre del producto (no puede estar vacío)
     * @param precio Precio del producto (debe estar entre 0.01 y 99,999.99)
     * @param codigoBarras Código único del producto
     * @param categoria Categoría del producto
     * @throws IllegalArgumentException si las validaciones fallan
     */
    public Producto(String nombre, double precio, String codigoBarras, Categoria categoria) {
        validarNombre(nombre);
        validarPrecio(precio);
        this.nombre = nombre;
        this.precio = precio;
        this.codigoBarras = codigoBarras;
        this.categoria = categoria;
        this.descuentoPorcentaje = 0.0;
    }

    /**
     * Valida que el nombre no esté vacío (regla de negocio).
     */
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
    }

    /**
     * Valida que el precio esté en el rango permitido (reglas de negocio).
     */
    private void validarPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (precio < 0.01 || precio > 999999.99) {
            throw new IllegalArgumentException("El precio debe estar entre $0.01 y $999,999.99");
        }
    }

    /**
     * Método abstracto para calcular el precio final (POLIMORFISMO).
     * Cada tipo de producto implementará su propia lógica.
     *
     * @return Precio final después de aplicar descuentos
     */
    public abstract double calcularPrecioFinal();

    /**
     * Método abstracto para obtener información del producto (POLIMORFISMO).
     * @return String con la información del producto
     */
    public abstract String obtenerInformacion();

    // Getters y Setters con ENCAPSULAMIENTO
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        validarNombre(nombre);
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        validarPrecio(precio);
        this.precio = precio;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public double getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    /**
     * Establece un descuento por oferta.
     * @param descuentoPorcentaje Porcentaje de descuento (0-100)
     */
    public void setDescuentoPorcentaje(double descuentoPorcentaje) {
        if (descuentoPorcentaje < 0 || descuentoPorcentaje > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    @Override
    public String toString() {
        return String.format("%s - $%.2f [%s]", nombre, precio, codigoBarras);
    }
}
