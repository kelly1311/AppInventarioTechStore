package com.techstore.model;

/**
 * Enumeración que representa las categorías válidas de productos en TechStore.
 * Según las reglas de negocio, todos los productos deben tener una categoría válida.
 */
public enum Categoria {
    COMPUTADORAS("Computadoras"),
    SMARTPHONES("Smartphones"),
    ACCESORIOS("Accesorios"),
    PERIFERICOS("Periféricos"),
    COMPONENTES("Componentes"),
    SERVICIOS_TECNICOS("Servicios Técnicos");

    private final String nombre;

    /**
     * Constructor del enum Categoria.
     * @param nombre Nombre descriptivo de la categoría
     */
    Categoria(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el nombre descriptivo de la categoría.
     * @return String con el nombre de la categoría
     */
    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
