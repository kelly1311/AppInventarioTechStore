package com.techstore.gui;

import com.techstore.model.*;
import com.techstore.service.InventarioService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Ventana para gestionar el inventario de productos.
 * Permite agregar, eliminar, buscar y actualizar productos.
 */
public class InventarioFrame extends JFrame {
    private InventarioService inventarioService;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;

    public InventarioFrame(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
        inicializarComponentes();
        cargarProductos();
    }

    private void inicializarComponentes() {
        setTitle("Gestión de Inventario");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel superior con título y búsqueda
        JPanel panelSuperior = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("INVENTARIO DE PRODUCTOS");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarProducto());
        panelBusqueda.add(btnBuscar);
        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        btnMostrarTodos.addActionListener(e -> cargarProductos());
        panelBusqueda.add(btnMostrarTodos);
        panelSuperior.add(panelBusqueda, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);

        // Tabla de productos
        String[] columnas = {"Código", "Nombre", "Categoría", "Precio", "Stock", "Descuento", "Ubicación/Técnico"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        add(scrollTabla, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAgregar = new JButton("Agregar Producto");
        btnAgregar.addActionListener(e -> agregarProducto());
        panelBotones.add(btnAgregar);

        JButton btnActualizarStock = new JButton("Actualizar Stock");
        btnActualizarStock.addActionListener(e -> actualizarStock());
        panelBotones.add(btnActualizarStock);

        JButton btnOferta = new JButton("Aplicar Oferta");
        btnOferta.addActionListener(e -> aplicarOferta());
        panelBotones.add(btnOferta);

        JButton btnStockBajo = new JButton("Stock Bajo");
        btnStockBajo.addActionListener(e -> mostrarStockBajo());
        panelBotones.add(btnStockBajo);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.BLACK);
        btnEliminar.addActionListener(e -> eliminarProducto());
        panelBotones.add(btnEliminar);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnCerrar);

        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarProductos() {
        modeloTabla.setRowCount(0);
        List<Producto> productos = inventarioService.listarTodos();
        for (Producto p : productos) {
            Object[] fila = new Object[7];
            fila[0] = p.getCodigoBarras();
            fila[1] = p.getNombre();
            fila[2] = p.getCategoria();
            fila[3] = String.format("$%.2f", p.getPrecio());

            if (p instanceof ProductoFisico) {
                ProductoFisico pf = (ProductoFisico) p;
                fila[4] = pf.getStock();
                fila[6] = pf.getUbicacionTienda();
            } else if (p instanceof ServicioDigital) {
                ServicioDigital sd = (ServicioDigital) p;
                fila[4] = "N/A";
                fila[6] = sd.getTecnicoAsignado() != null ? sd.getTecnicoAsignado() : "Sin asignar";
            } else {
                fila[4] = "N/A";
                fila[6] = "N/A";
            }

            fila[5] = p.getDescuentoPorcentaje() > 0 ? p.getDescuentoPorcentaje() + "%" : "-";

            modeloTabla.addRow(fila);
        }
    }

    private void agregarProducto() {
        JDialog dialogo = new JDialog(this, "Agregar Producto", true);
        dialogo.setSize(400, 450);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JPanel panelFormulario = new JPanel(new GridLayout(10, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tipo de producto
        panelFormulario.add(new JLabel("Tipo:"));
        JComboBox<String> cboTipo = new JComboBox<>(new String[]{"Producto Físico", "Servicio Digital"});
        panelFormulario.add(cboTipo);

        // Campos comunes
        panelFormulario.add(new JLabel("Código de Barras (solo físico):"));
        JTextField txtCodigo = new JTextField();
        panelFormulario.add(txtCodigo);

        panelFormulario.add(new JLabel("Nombre:"));
        JTextField txtNombre = new JTextField();
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Precio:"));
        JTextField txtPrecio = new JTextField();
        panelFormulario.add(txtPrecio);

        panelFormulario.add(new JLabel("Categoría:"));
        JComboBox<Categoria> cboCategoria = new JComboBox<>(Categoria.values());
        panelFormulario.add(cboCategoria);

        // Campos para producto físico
        panelFormulario.add(new JLabel("Stock (solo físico):"));
        JTextField txtStock = new JTextField();
        panelFormulario.add(txtStock);

        panelFormulario.add(new JLabel("Ubicación (solo físico):"));
        JTextField txtUbicacion = new JTextField();
        panelFormulario.add(txtUbicacion);

        // Campos para servicio digital
        panelFormulario.add(new JLabel("Duración min. (solo servicio):"));
        JTextField txtDuracion = new JTextField();
        panelFormulario.add(txtDuracion);

        panelFormulario.add(new JLabel("Descripción (solo servicio):"));
        JTextField txtDescripcion = new JTextField();
        panelFormulario.add(txtDescripcion);

        panelFormulario.add(new JLabel("Técnico (solo servicio):"));
        JTextField txtTecnico = new JTextField();
        panelFormulario.add(txtTecnico);

        dialogo.add(panelFormulario, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> {
            try {
                String codigo = txtCodigo.getText().trim();
                String nombre = txtNombre.getText().trim();
                double precio = Double.parseDouble(txtPrecio.getText().trim());
                Categoria categoria = (Categoria) cboCategoria.getSelectedItem();

                Producto producto;
                if (cboTipo.getSelectedIndex() == 0) {
                    // Producto Físico
                    int stock = Integer.parseInt(txtStock.getText().trim());
                    String ubicacion = txtUbicacion.getText().trim();
                    producto = new ProductoFisico(nombre, precio, codigo, categoria, stock, ubicacion);
                } else {
                    // Servicio Digital
                    int duracion = Integer.parseInt(txtDuracion.getText().trim());
                    String descripcion = txtDescripcion.getText().trim();
                    String tecnico = txtTecnico.getText().trim();
                    // No se requiere código de barras para servicios digitales
                    producto = new ServicioDigital(nombre, precio, categoria, duracion, descripcion, tecnico);
                }

                inventarioService.agregarProducto(producto);
                JOptionPane.showMessageDialog(dialogo, "Producto agregado correctamente");
                cargarProductos();
                dialogo.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "Error: Verifique los datos numéricos", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        panelBotones.add(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dialogo.dispose());
        panelBotones.add(btnCancelar);

        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private void actualizarStock() {
        int filaSeleccionada = tablaProductos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(filaSeleccionada, 0);
        Producto producto = inventarioService.buscarPorCodigoBarras(codigo);

        if (!(producto instanceof ProductoFisico)) {
            JOptionPane.showMessageDialog(this, "Los servicios digitales no tienen stock");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Ingrese el nuevo stock:");
        if (input != null) {
            try {
                int nuevoStock = Integer.parseInt(input);
                inventarioService.actualizarStock(codigo, nuevoStock);
                JOptionPane.showMessageDialog(this, "Stock actualizado correctamente");
                cargarProductos();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Stock inválido", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aplicarOferta() {
        int filaSeleccionada = tablaProductos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(filaSeleccionada, 0);
        String input = JOptionPane.showInputDialog(this, "Ingrese el porcentaje de descuento (0-100):");

        if (input != null) {
            try {
                double descuento = Double.parseDouble(input);
                if (inventarioService.aplicarOferta(codigo, descuento)) {
                    JOptionPane.showMessageDialog(this, "Oferta aplicada correctamente");
                    cargarProductos();
                } else {
                    JOptionPane.showMessageDialog(this, "No se puede aplicar oferta a servicios digitales");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Descuento inválido", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarStockBajo() {
        List<ProductoFisico> productosBajo = inventarioService.consultarStockBajo();
        if (productosBajo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos con stock bajo");
            return;
        }

        StringBuilder sb = new StringBuilder("Productos con stock bajo:\n\n");
        for (ProductoFisico p : productosBajo) {
            sb.append(String.format("%s - %s: %d unidades\n",
                p.getCodigoBarras(), p.getNombre(), p.getStock()));
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Stock Bajo", JOptionPane.WARNING_MESSAGE);
    }

    private void eliminarProducto() {
        int filaSeleccionada = tablaProductos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(filaSeleccionada, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar este producto?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            inventarioService.eliminarProducto(codigo);
            JOptionPane.showMessageDialog(this, "Producto eliminado");
            cargarProductos();
        }
    }

    private void buscarProducto() {
        String busqueda = txtBuscar.getText().trim();
        if (busqueda.isEmpty()) {
            cargarProductos();
            return;
        }

        modeloTabla.setRowCount(0);
        List<Producto> encontrados = inventarioService.buscarPorNombre(busqueda);

        // También buscar por código
        Producto porCodigo = inventarioService.buscarPorCodigoBarras(busqueda);
        if (porCodigo != null && !encontrados.contains(porCodigo)) {
            encontrados.add(porCodigo);
        }

        for (Producto p : encontrados) {
            Object[] fila = new Object[7];
            fila[0] = p.getCodigoBarras();
            fila[1] = p.getNombre();
            fila[2] = p.getCategoria();
            fila[3] = String.format("$%.2f", p.getPrecio());

            if (p instanceof ProductoFisico) {
                ProductoFisico pf = (ProductoFisico) p;
                fila[4] = pf.getStock();
                fila[6] = pf.getUbicacionTienda();
            } else if (p instanceof ServicioDigital) {
                ServicioDigital sd = (ServicioDigital) p;
                fila[4] = "N/A";
                fila[6] = sd.getTecnicoAsignado() != null ? sd.getTecnicoAsignado() : "Sin asignar";
            } else {
                fila[4] = "N/A";
                fila[6] = "N/A";
            }

            fila[5] = p.getDescuentoPorcentaje() > 0 ? p.getDescuentoPorcentaje() + "%" : "-";
            modeloTabla.addRow(fila);
        }
    }
}
