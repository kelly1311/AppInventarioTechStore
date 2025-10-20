package com.techstore.gui;

import com.techstore.service.*;
import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal de la aplicación TechStore.
 * Muestra el menú principal con acceso a todas las funcionalidades.
 *
 * Esta clase usa SWING (JFrame) para la interfaz gráfica.
 */
public class MenuPrincipalFrame extends JFrame {
    private InventarioService inventarioService;
    private ClienteService clienteService;
    private VentaService ventaService;

    /**
     * Constructor del menú principal.
     * Recibe los servicios necesarios para la aplicación.
     */
    public MenuPrincipalFrame(InventarioService inventarioService,
                             ClienteService clienteService,
                             VentaService ventaService) {
        this.inventarioService = inventarioService;
        this.clienteService = clienteService;
        this.ventaService = ventaService;

        inicializarComponentes();
    }

    /**
     * Inicializa los componentes de la ventana.
     */
    private void inicializarComponentes() {
        setTitle("TechStore - Sistema de Gestión");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel superior con título
        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(new Color(41, 128, 185));
        JLabel lblTitulo = new JLabel("TECHSTORE - Sistema de Gestión de Tienda");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);
        panelTitulo.add(lblTitulo);
        add(panelTitulo, BorderLayout.NORTH);

        // Panel central con botones del menú
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new GridLayout(5, 1, 10, 10));
        panelMenu.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        // Botón: Gestión de Inventario
        JButton btnInventario = crearBotonMenu("Gestión de Inventario");
        btnInventario.addActionListener(e -> abrirGestionInventario());
        panelMenu.add(btnInventario);

        // Botón: Gestión de Clientes
        JButton btnClientes = crearBotonMenu("Gestión de Clientes");
        btnClientes.addActionListener(e -> abrirGestionClientes());
        panelMenu.add(btnClientes);

        // Botón: Proceso de Venta
        JButton btnVentas = crearBotonMenu("Proceso de Venta");
        btnVentas.addActionListener(e -> abrirProcesoVenta());
        panelMenu.add(btnVentas);

        // Botón: Reportes
        JButton btnReportes = crearBotonMenu("Reportes");
        btnReportes.addActionListener(e -> abrirReportes());
        panelMenu.add(btnReportes);

        // Botón: Salir
        JButton btnSalir = crearBotonMenu("Salir");
        btnSalir.setBackground(new Color(231, 76, 60));
        btnSalir.addActionListener(e -> salir());
        panelMenu.add(btnSalir);

        add(panelMenu, BorderLayout.CENTER);

        // Panel inferior con información
        JPanel panelInfo = new JPanel();
        panelInfo.setBackground(new Color(236, 240, 241));
        JLabel lblInfo = new JLabel("Versión 1.0 - Proyecto de Construcción de Software");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        panelInfo.add(lblInfo);
        add(panelInfo, BorderLayout.SOUTH);
    }

    /**
     * Crea un botón del menú con estilo consistente.
     */
    private JButton crearBotonMenu(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 16));
        boton.setFocusPainted(false);
        boton.setBackground(new Color(52, 152, 219));
        boton.setForeground(Color.BLACK);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /**
     * Abre la ventana de gestión de inventario.
     */
    private void abrirGestionInventario() {
        InventarioFrame ventana = new InventarioFrame(inventarioService);
        ventana.setVisible(true);
    }

    /**
     * Abre la ventana de gestión de clientes.
     */
    private void abrirGestionClientes() {
        ClienteFrame ventana = new ClienteFrame(clienteService);
        ventana.setVisible(true);
    }

    /**
     * Abre la ventana de proceso de venta.
     */
    private void abrirProcesoVenta() {
        VentaFrame ventana = new VentaFrame(inventarioService, clienteService, ventaService);
        ventana.setVisible(true);
    }

    /**
     * Abre la ventana de reportes.
     */
    private void abrirReportes() {
        ReporteFrame ventana = new ReporteFrame(inventarioService, clienteService, ventaService);
        ventana.setVisible(true);
    }

    /**
     * Cierra la aplicación guardando los datos.
     */
    private void salir() {
        int opcion = JOptionPane.showConfirmDialog(
            this,
            "¿Desea salir de la aplicación?",
            "Confirmar salida",
            JOptionPane.YES_NO_OPTION
        );

        if (opcion == JOptionPane.YES_OPTION) {
            // Guardar datos antes de salir
            try {
                inventarioService.guardarEnArchivo();
                clienteService.guardarEnArchivo();
                ventaService.guardarEnArchivo();
                JOptionPane.showMessageDialog(
                    this,
                    "Datos guardados correctamente.",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar datos: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
            System.exit(0);
        }
    }
}
