package com.techstore.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa un cliente de TechStore.
 *
 * Reglas de negocio implementadas:
 * - ID único generado automáticamente (formato: CLI-001, CLI-002...)
 * - Cédula/DNI debe ser única
 * - Historial de compras
 * - Sistema de puntos de fidelidad: Por cada $10 de compra = 1 punto
 * - 100 puntos = $10 de descuento
 * - Descuento por fidelidad según cantidad de compras:
 *   * 0-2 compras: 0% descuento
 *   * 3-5 compras: 5% descuento
 *   * 6+ compras: 10% descuento
 */
public class Cliente {
    private static int contadorId = 1;

    private String id;
    private String nombre;
    private String cedula;
    private String telefono;
    private String direccion;
    private int puntosFidelidad;
    private List<String> historialCompras; // IDs de las facturas

    /**
     * Constructor para crear un nuevo cliente.
     * El ID se genera automáticamente.
     *
     * @param nombre Nombre del cliente
     * @param cedula Cédula/DNI (debe ser única)
     * @param telefono Teléfono del cliente
     * @param direccion Dirección (opcional)
     */
    public Cliente(String nombre, String cedula, String telefono, String direccion) {
        this.id = generarId();
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.direccion = direccion;
        this.puntosFidelidad = 0;
        this.historialCompras = new ArrayList<>();
    }

    /**
     * Constructor para cargar cliente desde JSON (con ID existente).
     */
    public Cliente(String id, String nombre, String cedula, String telefono,
                  String direccion, int puntosFidelidad, List<String> historialCompras) {
        this.id = id;
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.direccion = direccion;
        this.puntosFidelidad = puntosFidelidad;
        this.historialCompras = historialCompras != null ? historialCompras : new ArrayList<>();

        // Actualizar contador si es necesario
        try {
            if (id != null && id.startsWith("CLI-") && id.length() > 4) {
                String numeroStr = id.substring(4);
                int numero = Integer.parseInt(numeroStr);
                if (numero >= contadorId) {
                    contadorId = numero + 1;
                }
            }
        } catch (NumberFormatException e) {
            // Ignorar si el formato no es válido
            System.err.println("Advertencia: No se pudo actualizar contador de Cliente con ID: " + id);
        }
    }

    /**
     * Genera un ID único para el cliente (formato: CLI-001).
     * @return String con el ID generado
     */
    private static String generarId() {
        return String.format("CLI-%03d", contadorId++);
    }

    /**
     * Calcula los puntos ganados por una compra.
     * Por cada $10 de compra = 1 punto.
     *
     * @param montoCompra Monto total de la compra
     * @return Puntos ganados
     */
    public int calcularPuntosGanados(double montoCompra) {
        return (int) (montoCompra / 10);
    }

    /**
     * Agrega puntos de fidelidad al cliente.
     * @param puntos Cantidad de puntos a agregar
     */
    public void agregarPuntos(int puntos) {
        this.puntosFidelidad += puntos;
    }

    /**
     * Canjea puntos por descuento.
     * 100 puntos = $10 de descuento.
     *
     * @param puntos Puntos a canjear
     * @return Monto del descuento obtenido
     */
    public double canjearPuntos(int puntos) {
        if (puntos <= puntosFidelidad && puntos > 0) {
            puntosFidelidad -= puntos;
            return puntos / 10.0; // 100 puntos = $10
        }
        return 0;
    }

    /**
     * Calcula el descuento de fidelidad según cantidad de compras.
     * - 0-2 compras: 0%
     * - 3-5 compras: 5%
     * - 6+ compras: 10%
     *
     * @return Porcentaje de descuento (0-10)
     */
    public double obtenerDescuentoFidelidad() {
        int cantidadCompras = historialCompras.size();
        if (cantidadCompras <= 2) {
            return 0;
        } else if (cantidadCompras <= 5) {
            return 5;
        } else {
            return 10;
        }
    }

    /**
     * Registra una compra en el historial del cliente.
     * @param facturaId ID de la factura
     */
    public void registrarCompra(String facturaId) {
        historialCompras.add(facturaId);
    }

    /**
     * Obtiene información completa del cliente.
     * @return String con la información
     */
    public String obtenerInformacion() {
        StringBuilder info = new StringBuilder();
        info.append("ID: ").append(id).append("\n");
        info.append("Nombre: ").append(nombre).append("\n");
        info.append("Cédula: ").append(cedula).append("\n");
        info.append("Teléfono: ").append(telefono).append("\n");
        if (direccion != null && !direccion.isEmpty()) {
            info.append("Dirección: ").append(direccion).append("\n");
        }
        info.append("Puntos de fidelidad: ").append(puntosFidelidad).append("\n");
        info.append("Total de compras: ").append(historialCompras.size()).append("\n");
        info.append("Descuento de fidelidad: ").append(obtenerDescuentoFidelidad()).append("%");
        return info.toString();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public int getPuntosFidelidad() {
        return puntosFidelidad;
    }

    public List<String> getHistorialCompras() {
        return new ArrayList<>(historialCompras);
    }

    @Override
    public String toString() {
        return String.format("%s - %s [%s]", id, nombre, cedula);
    }
}
