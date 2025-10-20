package com.techstore.model;

/**
 * Clase que representa un servicio digital (HERENCIA).
 * Extiende de Producto y agrega atributos específicos:
 * - Duración estimada en minutos
 * - Descripción del servicio
 *
 * Reglas de negocio implementadas:
 * - No tienen stock físico (disponibilidad según personal)
 * - Requieren asignación de técnico
 * - No aplican descuentos de ofertas
 * - Ejemplos: instalación de Windows, configuración de equipos, licencias
 */
public class ServicioDigital extends Producto {
    private int duracionMinutos;
    private String descripcion;
    private String tecnicoAsignado;

    /**
     * Constructor para ServicioDigital.
     *
     * @param nombre Nombre del servicio
     * @param precio Precio del servicio
     * @param codigoBarras Código único (puede ser null, se generará automáticamente)
     * @param categoria Categoría (debe ser SERVICIOS_TECNICOS)
     * @param duracionMinutos Duración estimada del servicio
     * @param descripcion Descripción detallada del servicio
     * @param tecnicoAsignado Nombre del técnico asignado al servicio
     */
    public ServicioDigital(String nombre, double precio, String codigoBarras,
                          Categoria categoria, int duracionMinutos, String descripcion, String tecnicoAsignado) {
        super(nombre, precio, codigoBarras != null && !codigoBarras.trim().isEmpty() ? codigoBarras : "SERV-" + System.currentTimeMillis(), categoria);
        this.duracionMinutos = duracionMinutos;
        this.descripcion = descripcion;
        this.tecnicoAsignado = tecnicoAsignado;
    }

    /**
     * Constructor alternativo sin código de barras (se genera automáticamente).
     *
     * @param nombre Nombre del servicio
     * @param precio Precio del servicio
     * @param categoria Categoría (debe ser SERVICIOS_TECNICOS)
     * @param duracionMinutos Duración estimada del servicio
     * @param descripcion Descripción detallada del servicio
     * @param tecnicoAsignado Nombre del técnico asignado al servicio
     */
    public ServicioDigital(String nombre, double precio, Categoria categoria,
                          int duracionMinutos, String descripcion, String tecnicoAsignado) {
        this(nombre, precio, null, categoria, duracionMinutos, descripcion, tecnicoAsignado);
    }

    /**
     * Implementación del método abstracto calcularPrecioFinal.
     * Los servicios digitales NO aplican descuentos por ofertas (regla de negocio).
     *
     * @return Precio sin descuentos
     */
    @Override
    public double calcularPrecioFinal() {
        // Los servicios digitales no tienen descuentos por ofertas
        return precio;
    }

    /**
     * Implementación del método abstracto obtenerInformacion.
     * @return Información completa del servicio digital
     */
    @Override
    public String obtenerInformacion() {
        StringBuilder info = new StringBuilder();
        info.append("Servicio Digital: ").append(nombre).append("\n");
        info.append("Código: ").append(codigoBarras).append("\n");
        info.append("Categoría: ").append(categoria).append("\n");
        info.append("Precio: $").append(String.format("%.2f", precio)).append("\n");
        info.append("Duración estimada: ").append(duracionMinutos).append(" minutos\n");
        info.append("Descripción: ").append(descripcion).append("\n");
        if (tecnicoAsignado != null) {
            info.append("Técnico asignado: ").append(tecnicoAsignado);
        } else {
            info.append("Sin técnico asignado");
        }
        return info.toString();
    }

    /**
     * Asigna un técnico al servicio.
     * @param nombreTecnico Nombre del técnico
     */
    public void asignarTecnico(String nombreTecnico) {
        this.tecnicoAsignado = nombreTecnico;
    }

    /**
     * Verifica si el servicio tiene técnico disponible.
     * @return true si hay técnico asignado
     */
    public boolean tieneTecnicoDisponible() {
        return tecnicoAsignado != null && !tecnicoAsignado.isEmpty();
    }

    // Getters y Setters
    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTecnicoAsignado() {
        return tecnicoAsignado;
    }

    public void setTecnicoAsignado(String tecnicoAsignado) {
        this.tecnicoAsignado = tecnicoAsignado;
    }
}
