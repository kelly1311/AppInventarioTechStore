package com.techstore.gui;

import com.techstore.model.*;
import com.techstore.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Ventana para mostrar reportes básicos.
 */
public class ReporteFrame extends JFrame {
    private InventarioService inventarioService;
    private ClienteService clienteService;
    private VentaService ventaService;

    public ReporteFrame(InventarioService inventarioService, ClienteService clienteService, VentaService ventaService) {
        this.inventarioService = inventarioService;
        this.clienteService = clienteService;
        this.ventaService = ventaService;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Reportes");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("REPORTES");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JButton btnVentasDelDia = new JButton("Ventas del Día");
        btnVentasDelDia.addActionListener(e -> mostrarVentasDelDia());
        panelBotones.add(btnVentasDelDia);

        JButton btnStockBajo = new JButton("Productos con Stock Bajo");
        btnStockBajo.addActionListener(e -> mostrarStockBajo());
        panelBotones.add(btnStockBajo);

        JButton btnTotalVentas = new JButton("Total de Ventas del Día");
        btnTotalVentas.addActionListener(e -> mostrarTotalVentas());
        panelBotones.add(btnTotalVentas);

        JButton btnEstadisticas = new JButton("Estadísticas Generales");
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());
        panelBotones.add(btnEstadisticas);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnCerrar);

        add(panelBotones, BorderLayout.CENTER);
    }

    private void mostrarVentasDelDia() {
        List<Venta> ventas = ventaService.obtenerVentasDelDia();
        StringBuilder sb = new StringBuilder("VENTAS DEL DÍA\n\n");

        if (ventas.isEmpty()) {
            sb.append("No hay ventas registradas hoy.");
        } else {
            for (Venta v : ventas) {
                sb.append(String.format("Factura: %s\n", v.getNumeroFactura()));
                sb.append(String.format("Cajero: %s\n", v.getCajero()));
                if (v.getCliente() != null) {
                    sb.append(String.format("Cliente: %s\n", v.getCliente().getNombre()));
                }
                sb.append(String.format("Total: $%.2f\n", v.calcularTotal()));
                sb.append(String.format("Estado: %s\n\n", v.getEstado()));
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Ventas del Día", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarStockBajo() {
        List<ProductoFisico> productos = inventarioService.consultarStockBajo();
        StringBuilder sb = new StringBuilder("PRODUCTOS CON STOCK BAJO\n\n");

        if (productos.isEmpty()) {
            sb.append("Todos los productos tienen stock suficiente.");
        } else {
            for (ProductoFisico p : productos) {
                sb.append(String.format("%s - %s\n", p.getCodigoBarras(), p.getNombre()));
                sb.append(String.format("Stock actual: %d unidades\n", p.getStock()));
                sb.append(String.format("Ubicación: %s\n\n", p.getUbicacionTienda()));
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Stock Bajo", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarTotalVentas() {
        double total = ventaService.calcularTotalVentasDelDia();
        int cantidad = ventaService.obtenerVentasDelDia().size();

        String mensaje = String.format("Total de ventas del día: $%.2f\nCantidad de ventas: %d",
            total, cantidad);

        JOptionPane.showMessageDialog(this, mensaje, "Total Ventas", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarEstadisticas() {
        StringBuilder sb = new StringBuilder("ESTADÍSTICAS GENERALES\n\n");

        // Inventario
        sb.append("INVENTARIO:\n");
        sb.append(String.format("Total productos: %d\n", inventarioService.cantidadProductos()));
        sb.append(String.format("Productos con stock bajo: %d\n\n",
            inventarioService.consultarStockBajo().size()));

        // Clientes
        sb.append("CLIENTES:\n");
        sb.append(String.format("Total clientes: %d\n\n", clienteService.cantidadClientes()));

        // Ventas
        sb.append("VENTAS:\n");
        sb.append(String.format("Total ventas registradas: %d\n", ventaService.cantidadVentas()));
        sb.append(String.format("Ventas del día: %d\n", ventaService.obtenerVentasDelDia().size()));
        sb.append(String.format("Total del día: $%.2f\n", ventaService.calcularTotalVentasDelDia()));

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }
}
