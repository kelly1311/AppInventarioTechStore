package com.techstore.gui;

import com.techstore.model.Cliente;
import com.techstore.service.ClienteService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana para gestionar clientes.
 */
public class ClienteFrame extends JFrame {
    private ClienteService clienteService;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    public ClienteFrame(ClienteService clienteService) {
        this.clienteService = clienteService;
        inicializarComponentes();
        cargarClientes();
    }

    private void inicializarComponentes() {
        setTitle("Gestión de Clientes");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Título
        JLabel lblTitulo = new JLabel("CLIENTES");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblTitulo, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"ID", "Nombre", "Cédula", "Teléfono", "Puntos", "Desc. Fidelidad", "Compras"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaClientes = new JTable(modeloTabla);
        add(new JScrollPane(tablaClientes), BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnAgregar = new JButton("Agregar Cliente");
        btnAgregar.addActionListener(e -> agregarCliente());
        panelBotones.add(btnAgregar);

        JButton btnEditar = new JButton("Editar Cliente");
        btnEditar.addActionListener(e -> editarCliente());
        panelBotones.add(btnEditar);

        JButton btnVerInfo = new JButton("Ver Información");
        btnVerInfo.addActionListener(e -> verInformacion());
        panelBotones.add(btnVerInfo);

        JButton btnCanjearPuntos = new JButton("Canjear Puntos");
        btnCanjearPuntos.addActionListener(e -> canjearPuntos());
        panelBotones.add(btnCanjearPuntos);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnCerrar);

        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarClientes() {
        modeloTabla.setRowCount(0);
        for (Cliente c : clienteService.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                c.getId(),
                c.getNombre(),
                c.getCedula(),
                c.getTelefono(),
                c.getPuntosFidelidad(),
                String.format("%.0f%%", c.obtenerDescuentoFidelidad()),
                c.getHistorialCompras().size()
            });
        }
    }

    private void agregarCliente() {
        JDialog dialogo = new JDialog(this, "Nuevo Cliente", true);
        dialogo.setSize(350, 250);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelForm.add(new JLabel("Nombre:"));
        JTextField txtNombre = new JTextField();
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Cédula:"));
        JTextField txtCedula = new JTextField();
        panelForm.add(txtCedula);

        panelForm.add(new JLabel("Teléfono:"));
        JTextField txtTelefono = new JTextField();
        panelForm.add(txtTelefono);

        panelForm.add(new JLabel("Dirección:"));
        JTextField txtDireccion = new JTextField();
        panelForm.add(txtDireccion);

        dialogo.add(panelForm, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> {
            try {
                Cliente cliente = new Cliente(
                    txtNombre.getText().trim(),
                    txtCedula.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtDireccion.getText().trim()
                );
                clienteService.registrarCliente(cliente);
                JOptionPane.showMessageDialog(dialogo, "Cliente registrado con ID: " + cliente.getId());
                cargarClientes();
                dialogo.dispose();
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

    private void verInformacion() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente");
            return;
        }

        String id = (String) modeloTabla.getValueAt(fila, 0);
        Cliente cliente = clienteService.buscarPorId(id);
        if (cliente != null) {
            JOptionPane.showMessageDialog(this, cliente.obtenerInformacion(),
                "Información del Cliente", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void canjearPuntos() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente");
            return;
        }

        String id = (String) modeloTabla.getValueAt(fila, 0);
        Cliente cliente = clienteService.buscarPorId(id);

        String input = JOptionPane.showInputDialog(this,
            "Puntos disponibles: " + cliente.getPuntosFidelidad() + "\n100 puntos = $10\n\nPuntos a canjear:");

        if (input != null) {
            try {
                int puntos = Integer.parseInt(input);
                double descuento = clienteService.canjearPuntos(id, puntos);
                if (descuento > 0) {
                    JOptionPane.showMessageDialog(this,
                        String.format("Se canjearon %d puntos por $%.2f de descuento", puntos, descuento));
                    cargarClientes();
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudieron canjear los puntos");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
            }
        }
    }

    private void editarCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente para editar");
            return;
        }

        String id = (String) modeloTabla.getValueAt(fila, 0);
        Cliente cliente = clienteService.buscarPorId(id);

        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Crear diálogo de edición
        JDialog dialogo = new JDialog(this, "Editar Cliente", true);
        dialogo.setSize(350, 250);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelForm.add(new JLabel("Nombre:"));
        JTextField txtNombre = new JTextField(cliente.getNombre());
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Cédula:"));
        JTextField txtCedula = new JTextField(cliente.getCedula());
        panelForm.add(txtCedula);

        panelForm.add(new JLabel("Teléfono:"));
        JTextField txtTelefono = new JTextField(cliente.getTelefono());
        panelForm.add(txtTelefono);

        panelForm.add(new JLabel("Dirección:"));
        JTextField txtDireccion = new JTextField(cliente.getDireccion());
        panelForm.add(txtDireccion);

        dialogo.add(panelForm, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> {
            try {
                cliente.setNombre(txtNombre.getText().trim());
                cliente.setCedula(txtCedula.getText().trim());
                cliente.setTelefono(txtTelefono.getText().trim());
                cliente.setDireccion(txtDireccion.getText().trim());

                clienteService.actualizarCliente(cliente);
                JOptionPane.showMessageDialog(dialogo, "Cliente actualizado correctamente");
                cargarClientes();
                dialogo.dispose();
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
}
