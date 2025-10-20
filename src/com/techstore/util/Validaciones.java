package com.techstore.util;

/**
 * Clase de utilidad para validaciones comunes en el sistema.
 * Implementa las reglas de negocio de validación centralizadas.
 */
public class Validaciones {

    /**
     * Valida que un número de tarjeta tenga 16 dígitos.
     * @param numeroTarjeta Número de tarjeta a validar
     * @return true si es válido
     */
    public static boolean validarNumeroTarjeta(String numeroTarjeta) {
        if (numeroTarjeta == null) {
            return false;
        }
        // Remover espacios y guiones
        String numero = numeroTarjeta.replaceAll("[\\s-]", "");
        return numero.matches("\\d{16}");
    }

    /**
     * Valida que un monto de pago sea mayor o igual a $1000.
     * Regla de negocio: No se aceptan pagos menores a $1000.
     *
     * @param monto Monto a validar
     * @return true si es válido
     */
    public static boolean validarMontoPago(double monto) {
        return monto >= 1000;
    }

    /**
     * Valida que el efectivo recibido sea suficiente.
     * @param efectivo Efectivo recibido
     * @param total Total de la compra
     * @return true si es suficiente
     */
    public static boolean validarEfectivoSuficiente(double efectivo, double total) {
        return efectivo >= total;
    }

    /**
     * Valida que una cédula no esté vacía y tenga formato válido.
     * @param cedula Cédula a validar
     * @return true si es válida
     */
    public static boolean validarCedula(String cedula) {
        if (cedula == null || cedula.trim().isEmpty()) {
            return false;
        }
        // Debe tener solo números y longitud razonable
        return cedula.matches("\\d{6,15}");
    }

    /**
     * Valida que un teléfono tenga formato válido.
     * @param telefono Teléfono a validar
     * @return true si es válido
     */
    public static boolean validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            return false;
        }
        // Acepta números con espacios, guiones o paréntesis
        String numero = telefono.replaceAll("[\\s()-]", "");
        return numero.matches("\\d{7,15}");
    }

    /**
     * Valida que un email tenga formato básico válido.
     * @param email Email a validar
     * @return true si es válido
     */
    public static boolean validarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Valida que un código de barras no esté vacío.
     * @param codigoBarras Código a validar
     * @return true si es válido
     */
    public static boolean validarCodigoBarras(String codigoBarras) {
        return codigoBarras != null && !codigoBarras.trim().isEmpty();
    }

    /**
     * Valida que una cantidad sea positiva.
     * @param cantidad Cantidad a validar
     * @return true si es válida
     */
    public static boolean validarCantidadPositiva(int cantidad) {
        return cantidad > 0;
    }

    /**
     * Valida que un porcentaje esté entre 0 y 100.
     * @param porcentaje Porcentaje a validar
     * @return true si es válido
     */
    public static boolean validarPorcentaje(double porcentaje) {
        return porcentaje >= 0 && porcentaje <= 100;
    }
}
