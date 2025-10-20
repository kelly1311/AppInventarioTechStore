package com.techstore.gui;

import com.techstore.model.*;
import com.techstore.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Ventana para procesar ventas.
 */
public class VentaFrame extends JFrame {
    private InventarioService inventarioService;
    private ClienteService clienteService;
    private VentaService ventaService;
    private Venta ventaActual;
    private Cliente clienteActual;

    private JTable tablaItems;
    private DefaultTableModel modeloTabla;
    private JLabel lblSubtotal, lblDescuentos, lblIVA, lblTotal;
    private JLabel lblCliente;

    public VentaFrame(InventarioService inventarioService, ClienteService clienteService, VentaService ventaService) {
        this.inventarioService = inventarioService;
        this.clienteService = clienteService;
        this.ventaService = ventaService;
        inicializarVenta();
        inicializarComponentes();
    }

    private void inicializarVenta() {
        ventaActual = ventaService.crearNuevaVenta("Cajero Principal");
    }

    private void inicializarComponentes() {
        setTitle("Proceso de Venta");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("NUEVA VENTA");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCliente.add(new JLabel("Cliente:"));
        lblCliente = new JLabel("Sin cliente");
        lblCliente.setFont(new Font("Arial", Font.BOLD, 12));
        panelCliente.add(lblCliente);
        JButton btnSeleccionarCliente = new JButton("Seleccionar Cliente");
        btnSeleccionarCliente.addActionListener(e -> seleccionarCliente());
        panelCliente.add(btnSeleccionarCliente);
        panelSuperior.add(panelCliente, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);

        // Panel central con tabla de items
        JPanel panelCentro = new JPanel(new BorderLayout());
        String[] columnas = {"Producto", "Precio Unit.", "Cantidad", "Subtotal"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaItems = new JTable(modeloTabla);
        panelCentro.add(new JScrollPane(tablaItems), BorderLayout.CENTER);

        // Botones de agregar/quitar productos
        JPanel panelAcciones = new JPanel(new FlowLayout());
        JButton btnAgregarProducto = new JButton("Agregar Producto");
        btnAgregarProducto.addActionListener(e -> agregarProducto());
        panelAcciones.add(btnAgregarProducto);

        JButton btnQuitarProducto = new JButton("Quitar Producto");
        btnQuitarProducto.addActionListener(e -> quitarProducto());
        panelAcciones.add(btnQuitarProducto);

        panelCentro.add(panelAcciones, BorderLayout.SOUTH);
        add(panelCentro, BorderLayout.CENTER);

        // Panel derecho con totales
        JPanel panelTotales = new JPanel();
        panelTotales.setLayout(new BoxLayout(panelTotales, BoxLayout.Y_AXIS));
        panelTotales.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelTotales.setPreferredSize(new Dimension(200, 0));

        lblSubtotal = new JLabel("Subtotal: $0.00");
        lblDescuentos = new JLabel("Descuentos: $0.00");
        lblIVA = new JLabel("IVA: $0.00");
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));

        panelTotales.add(lblSubtotal);
        panelTotales.add(Box.createVerticalStrut(5));
        panelTotales.add(lblDescuentos);
        panelTotales.add(Box.createVerticalStrut(5));
        panelTotales.add(lblIVA);
        panelTotales.add(Box.createVerticalStrut(10));
        panelTotales.add(lblTotal);
        panelTotales.add(Box.createVerticalStrut(20));

        JButton btnProcesarPago = new JButton("Procesar Pago");
        btnProcesarPago.setBackground(new Color(46, 204, 113));
        btnProcesarPago.setForeground(Color.BLACK);
        btnProcesarPago.addActionListener(e -> procesarPago());
        panelTotales.add(btnProcesarPago);

        panelTotales.add(Box.createVerticalStrut(10));

        JButton btnCancelar = new JButton("Cancelar Venta");
        btnCancelar.setBackground(new Color(231, 76, 60));
        btnCancelar.setForeground(Color.BLACK);
        btnCancelar.addActionListener(e -> cancelarVenta());
        panelTotales.add(btnCancelar);

        panelTotales.add(Box.createVerticalStrut(10));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelTotales.add(btnCerrar);

        add(panelTotales, BorderLayout.EAST);
    }

    private void seleccionarCliente() {
        List<Cliente> clientes = clienteService.listarTodos();
        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay clientes registrados");
            return;
        }

        String[] opciones = clientes.stream()
            .map(c -> c.getId() + " - " + c.getNombre())
            .toArray(String[]::new);

        String seleccion = (String) JOptionPane.showInputDialog(this,
            "Seleccione un cliente:", "Clientes",
            JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

        if (seleccion != null) {
            String id = seleccion.split(" - ")[0];
            clienteActual = clienteService.buscarPorId(id);
            ventaActual.setCliente(clienteActual);
            lblCliente.setText(clienteActual.getNombre() + " (Desc. fidelidad: " +
                clienteActual.obtenerDescuentoFidelidad() + "%)");
            actualizarTotales();
        }
    }

    private void agregarProducto() {
        List<Producto> productos = inventarioService.listarTodos();
        if (productos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos disponibles");
            return;
        }

        String[] opciones = productos.stream()
            .map(p -> p.getCodigoBarras() + " - " + p.getNombre() + " ($" + p.getPrecio() + ")")
            .toArray(String[]::new);

        String seleccion = (String) JOptionPane.showInputDialog(this,
            "Seleccione un producto:", "Productos",
            JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

        if (seleccion != null) {
            String codigo = seleccion.split(" - ")[0];
            Producto producto = inventarioService.buscarPorCodigoBarras(codigo);

            String cantidadStr = JOptionPane.showInputDialog(this, "Cantidad:");
            if (cantidadStr != null) {
                try {
                    int cantidad = Integer.parseInt(cantidadStr);
                    if (ventaActual.agregarItem(producto, cantidad)) {
                        actualizarTablaItems();
                        actualizarTotales();
                    } else {
                        JOptionPane.showMessageDialog(this, "Stock insuficiente");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida");
                }
            }
        }
    }

    private void quitarProducto() {
        int fila = tablaItems.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        String nombreProducto = (String) modeloTabla.getValueAt(fila, 0);
        // Buscar el código del producto en los items
        for (ItemVenta item : ventaActual.getItems()) {
            if (item.getProducto().getNombre().equals(nombreProducto)) {
                ventaActual.eliminarItem(item.getProducto().getCodigoBarras());
                actualizarTablaItems();
                actualizarTotales();
                break;
            }
        }
    }

    private void actualizarTablaItems() {
        modeloTabla.setRowCount(0);
        for (ItemVenta item : ventaActual.getItems()) {
            modeloTabla.addRow(new Object[]{
                item.getProducto().getNombre(),
                String.format("$%.2f", item.getProducto().calcularPrecioFinal()),
                item.getCantidad(),
                String.format("$%.2f", item.calcularSubtotal())
            });
        }
    }

    private void actualizarTotales() {
        lblSubtotal.setText(String.format("Subtotal: $%.2f", ventaActual.calcularSubtotal()));
        double descuentos = ventaActual.calcularDescuentosProductos() +
                           ventaActual.calcularDescuentoFidelidad();
        lblDescuentos.setText(String.format("Descuentos: -$%.2f", descuentos));
        lblIVA.setText(String.format("IVA (19%%): $%.2f", ventaActual.calcularIVA()));
        lblTotal.setText(String.format("TOTAL: $%.2f", ventaActual.calcularTotal()));
    }

    private void procesarPago() {
        if (!ventaActual.tieneItems()) {
            JOptionPane.showMessageDialog(this, "Agregue productos a la venta");
            return;
        }

        String[] metodos = {"Efectivo", "Tarjeta de Crédito", "Tarjeta de Débito", "Transferencia"};
        String metodoStr = (String) JOptionPane.showInputDialog(this,
            "Seleccione método de pago:", "Pago",
            JOptionPane.QUESTION_MESSAGE, null, metodos, metodos[0]);

        if (metodoStr == null) return;

        MetodoPago metodo = MetodoPago.values()[java.util.Arrays.asList(metodos).indexOf(metodoStr)];
        ventaActual.setMetodoPago(metodo);

        if (metodo == MetodoPago.EFECTIVO) {
            String montoStr = JOptionPane.showInputDialog(this,
                String.format("Total: $%.2f\nEfectivo recibido:", ventaActual.calcularTotal()));
            if (montoStr != null) {
                try {
                    double monto = Double.parseDouble(montoStr);
                    if (monto < ventaActual.calcularTotal()) {
                        JOptionPane.showMessageDialog(this, "Efectivo insuficiente");
                        return;
                    }
                    ventaActual.setMontoPagado(monto);
                    double cambio = ventaActual.calcularCambio();
                    JOptionPane.showMessageDialog(this, String.format("Cambio: $%.2f", cambio));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Monto inválido");
                    return;
                }
            } else {
                return;
            }
        }

        String numeroFactura = ventaActual.confirmarPago();
        if (numeroFactura != null) {
            ventaService.registrarVenta(ventaActual);
            JTextArea textArea = new JTextArea(ventaActual.generarResumen());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 500));
            JOptionPane.showMessageDialog(this, scrollPane, "Factura", JOptionPane.INFORMATION_MESSAGE);

            // Reiniciar venta
            inicializarVenta();
            clienteActual = null;
            lblCliente.setText("Sin cliente");
            actualizarTablaItems();
            actualizarTotales();
        }
    }

    private void cancelarVenta() {
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Cancelar la venta actual?", "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            inicializarVenta();
            clienteActual = null;
            lblCliente.setText("Sin cliente");
            actualizarTablaItems();
            actualizarTotales();
        }
    }
}
