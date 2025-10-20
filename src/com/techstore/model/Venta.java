package com.techstore.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa una venta/ticket en TechStore.
 *
 * Reglas de negocio implementadas:
 * - Cada venta genera un ticket temporal antes de confirmar
 * - Se pueden agregar múltiples unidades del mismo producto
 * - No se puede agregar más unidades de las disponibles en stock
 * - Los servicios digitales no tienen límite de cantidad
 * - Calcula automáticamente: subtotal, descuentos, IVA y total
 * - Genera número de factura único (formato: FACT-YYYYMMDD-001)
 */
public class Venta {
    private static int contadorFacturas = 1;

    private String numeroFactura;
    private Cliente cliente;
    private List<ItemVenta> items;
    private EstadoVenta estado;
    private LocalDateTime fecha;
    private String cajero;
    private double descuentoAdicional; // Descuentos especiales autorizados
    private double porcentajeIVA;
    private MetodoPago metodoPago;
    private int cuotas; // Para tarjeta de crédito
    private double montoPagado; // Para efectivo

    /**
     * Constructor para crear una nueva venta.
     *
     * @param cajero Nombre del cajero que procesa la venta
     */
    public Venta(String cajero) {
        this.items = new ArrayList<>();
        this.estado = EstadoVenta.EN_PROCESO;
        this.fecha = LocalDateTime.now();
        this.cajero = cajero;
        this.descuentoAdicional = 0;
        this.porcentajeIVA = 19; // IVA Colombia por defecto
        this.cuotas = 1;
    }

    /**
     * Constructor completo para cargar venta desde JSON.
     */
    public Venta(String numeroFactura, Cliente cliente, List<ItemVenta> items,
                EstadoVenta estado, LocalDateTime fecha, String cajero,
                double descuentoAdicional, double porcentajeIVA) {
        this.numeroFactura = numeroFactura;
        this.cliente = cliente;
        this.items = items;
        this.estado = estado;
        this.fecha = fecha;
        this.cajero = cajero;
        this.descuentoAdicional = descuentoAdicional;
        this.porcentajeIVA = porcentajeIVA;
    }

    /**
     * Genera un número de factura único (formato: FACT-YYYYMMDD-001).
     * @return String con el número de factura
     */
    public static String generarNumeroFactura() {
        LocalDateTime ahora = LocalDateTime.now();
        String fecha = ahora.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("FACT-%s-%03d", fecha, contadorFacturas++);
    }

    /**
     * Agrega un producto al ticket de venta.
     * Valida stock disponible para productos físicos.
     *
     * @param producto Producto a agregar
     * @param cantidad Cantidad a agregar
     * @return true si se agregó correctamente, false si no hay suficiente stock
     */
    public boolean agregarItem(Producto producto, int cantidad) {
        // Validar stock para productos físicos
        if (producto instanceof ProductoFisico) {
            ProductoFisico pf = (ProductoFisico) producto;
            if (pf.getStock() < cantidad) {
                return false; // No hay suficiente stock
            }
        }

        // Verificar si el producto ya está en el carrito
        for (ItemVenta item : items) {
            if (item.getProducto().getCodigoBarras().equals(producto.getCodigoBarras())) {
                int nuevaCantidad = item.getCantidad() + cantidad;
                // Validar stock nuevamente para la nueva cantidad
                if (producto instanceof ProductoFisico) {
                    ProductoFisico pf = (ProductoFisico) producto;
                    if (pf.getStock() < nuevaCantidad) {
                        return false;
                    }
                }
                item.setCantidad(nuevaCantidad);
                return true;
            }
        }

        // Agregar nuevo item
        items.add(new ItemVenta(producto, cantidad));
        return true;
    }

    /**
     * Elimina un producto del ticket.
     * @param codigoBarras Código del producto a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminarItem(String codigoBarras) {
        return items.removeIf(item ->
            item.getProducto().getCodigoBarras().equals(codigoBarras));
    }

    /**
     * Calcula el subtotal (suma de precios * cantidad).
     * @return Subtotal de la venta
     */
    public double calcularSubtotal() {
        return items.stream()
                   .mapToDouble(ItemVenta::calcularSubtotal)
                   .sum();
    }

    /**
     * Calcula el monto total de descuentos por ofertas de productos.
     * @return Monto de descuentos
     */
    public double calcularDescuentosProductos() {
        return items.stream()
                   .mapToDouble(ItemVenta::obtenerMontoDescuento)
                   .sum();
    }

    /**
     * Calcula el descuento de fidelidad del cliente.
     * @return Monto del descuento de fidelidad
     */
    public double calcularDescuentoFidelidad() {
        if (cliente != null) {
            double porcentaje = cliente.obtenerDescuentoFidelidad();
            return calcularSubtotal() * (porcentaje / 100);
        }
        return 0;
    }

    /**
     * Calcula el IVA sobre el subtotal después de descuentos.
     * @return Monto del IVA
     */
    public double calcularIVA() {
        double subtotalConDescuentos = calcularSubtotal() -
                                       calcularDescuentosProductos() -
                                       calcularDescuentoFidelidad() -
                                       descuentoAdicional;
        return subtotalConDescuentos * (porcentajeIVA / 100);
    }

    /**
     * Calcula el total final de la venta.
     * Incluye: subtotal - descuentos + IVA.
     *
     * @return Total final
     */
    public double calcularTotal() {
        double subtotal = calcularSubtotal();
        double descuentos = calcularDescuentosProductos() +
                           calcularDescuentoFidelidad() +
                           descuentoAdicional;
        double iva = calcularIVA();
        return subtotal - descuentos + iva;
    }

    /**
     * Calcula el recargo por cuotas (5% por cuota).
     * @return Monto del recargo
     */
    public double calcularRecargoCuotas() {
        if (metodoPago == MetodoPago.TARJETA_CREDITO && cuotas > 1) {
            return calcularTotal() * (0.05 * cuotas);
        }
        return 0;
    }

    /**
     * Calcula el total final incluyendo recargos por cuotas.
     * @return Total con recargos
     */
    public double calcularTotalConRecargos() {
        return calcularTotal() + calcularRecargoCuotas();
    }

    /**
     * Confirma el pago y genera la factura.
     * Actualiza el stock y los puntos del cliente.
     *
     * @return Número de factura generado
     */
    public String confirmarPago() {
        if (estado == EstadoVenta.EN_PROCESO && !items.isEmpty()) {
            // Generar número de factura
            this.numeroFactura = generarNumeroFactura();

            // Reducir stock de productos físicos
            for (ItemVenta item : items) {
                if (item.getProducto() instanceof ProductoFisico) {
                    ProductoFisico pf = (ProductoFisico) item.getProducto();
                    pf.reducirStock(item.getCantidad());
                }
            }

            // Actualizar puntos del cliente
            if (cliente != null) {
                int puntosGanados = cliente.calcularPuntosGanados(calcularTotal());
                cliente.agregarPuntos(puntosGanados);
                cliente.registrarCompra(numeroFactura);
            }

            // Cambiar estado
            this.estado = EstadoVenta.PAGADA;
            return numeroFactura;
        }
        return null;
    }

    /**
     * Cancela la venta.
     */
    public void cancelar() {
        if (estado == EstadoVenta.EN_PROCESO) {
            this.estado = EstadoVenta.CANCELADA;
        }
    }

    /**
     * Marca la venta como entregada.
     */
    public void marcarComoEntregada() {
        if (estado == EstadoVenta.PAGADA) {
            this.estado = EstadoVenta.ENTREGADA;
        }
    }

    /**
     * Valida que el ticket no esté vacío.
     * @return true si tiene items
     */
    public boolean tieneItems() {
        return !items.isEmpty();
    }

    /**
     * Genera el resumen del ticket.
     * @return String con el resumen
     */
    public String generarResumen() {
        StringBuilder resumen = new StringBuilder();
        resumen.append("========== TICKET DE VENTA ==========\n");
        if (numeroFactura != null) {
            resumen.append("Factura: ").append(numeroFactura).append("\n");
        }
        resumen.append("Fecha: ").append(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        resumen.append("Cajero: ").append(cajero).append("\n");
        if (cliente != null) {
            resumen.append("Cliente: ").append(cliente.getNombre()).append(" [").append(cliente.getId()).append("]\n");
        }
        resumen.append("Estado: ").append(estado).append("\n");
        resumen.append("=====================================\n\n");

        resumen.append("PRODUCTOS:\n");
        for (ItemVenta item : items) {
            resumen.append(String.format("%-30s x%d\n", item.getProducto().getNombre(), item.getCantidad()));
            resumen.append(String.format("  $%.2f x %d = $%.2f\n",
                item.getProducto().calcularPrecioFinal(),
                item.getCantidad(),
                item.calcularSubtotal()));
        }

        resumen.append("\n=====================================\n");
        resumen.append(String.format("Subtotal:              $%.2f\n", calcularSubtotal()));

        double descProductos = calcularDescuentosProductos();
        if (descProductos > 0) {
            resumen.append(String.format("Desc. ofertas:        -$%.2f\n", descProductos));
        }

        double descFidelidad = calcularDescuentoFidelidad();
        if (descFidelidad > 0) {
            resumen.append(String.format("Desc. fidelidad:      -$%.2f\n", descFidelidad));
        }

        if (descuentoAdicional > 0) {
            resumen.append(String.format("Desc. adicional:      -$%.2f\n", descuentoAdicional));
        }

        resumen.append(String.format("IVA (%d%%):              $%.2f\n", (int)porcentajeIVA, calcularIVA()));

        if (calcularRecargoCuotas() > 0) {
            resumen.append(String.format("Recargo cuotas:        $%.2f\n", calcularRecargoCuotas()));
        }

        resumen.append("=====================================\n");
        resumen.append(String.format("TOTAL:                 $%.2f\n", calcularTotalConRecargos()));

        if (metodoPago != null) {
            resumen.append("\nMétodo de pago: ").append(metodoPago).append("\n");
            if (metodoPago == MetodoPago.TARJETA_CREDITO && cuotas > 1) {
                resumen.append("Cuotas: ").append(cuotas).append("\n");
                double valorCuota = calcularTotalConRecargos() / cuotas;
                resumen.append(String.format("Valor por cuota: $%.2f\n", valorCuota));
            }
        }

        resumen.append("=====================================\n");

        return resumen.toString();
    }

    // Getters y Setters
    public String getNumeroFactura() {
        return numeroFactura;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<ItemVenta> getItems() {
        return new ArrayList<>(items);
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getCajero() {
        return cajero;
    }

    public double getDescuentoAdicional() {
        return descuentoAdicional;
    }

    public void setDescuentoAdicional(double descuentoAdicional) {
        this.descuentoAdicional = descuentoAdicional;
    }

    public double getPorcentajeIVA() {
        return porcentajeIVA;
    }

    public void setPorcentajeIVA(double porcentajeIVA) {
        this.porcentajeIVA = porcentajeIVA;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public int getCuotas() {
        return cuotas;
    }

    public void setCuotas(int cuotas) {
        this.cuotas = cuotas;
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(double montoPagado) {
        this.montoPagado = montoPagado;
    }

    /**
     * Calcula el cambio a devolver (para pagos en efectivo).
     * @return Cambio a devolver
     */
    public double calcularCambio() {
        if (metodoPago == MetodoPago.EFECTIVO) {
            return montoPagado - calcularTotalConRecargos();
        }
        return 0;
    }
}
