package com.techstore.util;

/**
 * Excepción personalizada para manejar errores de archivos.
 * Demuestra el uso de MANEJO DE EXCEPCIONES personalizado.
 */
public class ArchivoException extends Exception {

    /**
     * Constructor con mensaje.
     * @param mensaje Mensaje descriptivo del error
     */
    public ArchivoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Constructor con mensaje y causa.
     * @param mensaje Mensaje descriptivo del error
     * @param causa Excepción que causó este error
     */
    public ArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
