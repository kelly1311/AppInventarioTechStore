package com.techstore;

import com.techstore.gui.MenuPrincipalFrame;
import com.techstore.model.*;
import com.techstore.service.*;
import com.techstore.util.ArchivoException;
import javax.swing.*;

/**
 * Clase principal de la aplicación TechStore.
 * Punto de entrada del sistema de gestión de tienda.
 *
 * Este proyecto demuestra los conceptos de POO:
 * - ENCAPSULAMIENTO: Atributos privados con getters/setters
 * - HERENCIA: ProductoFisico y ServicioDigital heredan de Producto
 * - POLIMORFISMO: Métodos abstractos implementados de diferentes formas
 * - ABSTRACCIÓN: Clase abstracta Producto
 * - INTERFACES: Uso de interfaces para diferentes comportamientos
 * - MANEJO DE EXCEPCIONES: Try-catch y excepciones personalizadas
 *
 * @author Estudiante de Ingeniería en Desarrollo de Software
 * @version 1.0
 * @since 2025
 */
public class Main {
    // Rutas de archivos JSON para persistencia de datos
    private static final String ARCHIVO_PRODUCTOS = "data/productos.json";
    private static final String ARCHIVO_CLIENTES = "data/clientes.json";
    private static final String ARCHIVO_VENTAS = "data/ventas.json";

    /**
     * Método principal que inicia la aplicación.
     * @param args Argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        // Configurar Look and Feel de Java Swing para mejor apariencia
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("No se pudo establecer el Look and Feel: " + e.getMessage());
        }

        // Ejecutar la aplicación en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            try {
                iniciarAplicacion();
            } catch (Exception e) {
                mostrarErrorFatal(e);
            }
        });
    }

    /**
     * Inicializa y carga los servicios de la aplicación.
     * Implementa la CAPA DE SERVICIO del patrón de arquitectura en capas.
     */
    private static void iniciarAplicacion() {
        // Crear servicios
        InventarioService inventarioService = new InventarioService(ARCHIVO_PRODUCTOS);
        ClienteService clienteService = new ClienteService(ARCHIVO_CLIENTES);
        VentaService ventaService = new VentaService(ARCHIVO_VENTAS);

        // Cargar datos desde archivos JSON
        try {
            inventarioService.cargarDesdeArchivo();
            clienteService.cargarDesdeArchivo();
            ventaService.cargarDesdeArchivo();
            System.out.println("Datos cargados correctamente desde archivos JSON");
        } catch (ArchivoException e) {
            System.out.println("Primera ejecución o archivos no encontrados. Iniciando con datos de ejemplo...");
            cargarDatosEjemplo(inventarioService, clienteService);
        }

        // Crear y mostrar la ventana principal
        MenuPrincipalFrame ventanaPrincipal = new MenuPrincipalFrame(
            inventarioService,
            clienteService,
            ventaService
        );
        ventanaPrincipal.setVisible(true);

        // Agregar hook para guardar datos al cerrar
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                inventarioService.guardarEnArchivo();
                clienteService.guardarEnArchivo();
                ventaService.guardarEnArchivo();
                System.out.println("Datos guardados correctamente");
            } catch (ArchivoException e) {
                System.err.println("Error al guardar datos: " + e.getMessage());
            }
        }));
    }

    /**
     * Carga datos de ejemplo para demostración.
     * Esto se ejecuta solo la primera vez que se inicia la aplicación.
     */
    private static void cargarDatosEjemplo(InventarioService inventarioService,
                                          ClienteService clienteService) {
        try {
            // Productos Físicos de ejemplo
            ProductoFisico laptop = new ProductoFisico(
                "Laptop Dell Inspiron 15",
                3500000.0,
                "LAP001",
                Categoria.COMPUTADORAS,
                10,
                "Pasillo 1, Estante A"
            );
            laptop.setDescuentoPorcentaje(10); // Oferta del 10%
            inventarioService.agregarProducto(laptop);

            ProductoFisico smartphone = new ProductoFisico(
                "Samsung Galaxy S23",
                2800000.0,
                "PHONE001",
                Categoria.SMARTPHONES,
                15,
                "Pasillo 2, Estante B"
            );
            inventarioService.agregarProducto(smartphone);

            ProductoFisico mouse = new ProductoFisico(
                "Mouse Logitech MX Master 3",
                350000.0,
                "ACC001",
                Categoria.ACCESORIOS,
                25,
                "Pasillo 3, Estante C"
            );
            inventarioService.agregarProducto(mouse);

            ProductoFisico teclado = new ProductoFisico(
                "Teclado Mecánico Corsair K95",
                650000.0,
                "PER001",
                Categoria.PERIFERICOS,
                12,
                "Pasillo 3, Estante D"
            );
            inventarioService.agregarProducto(teclado);

            ProductoFisico ram = new ProductoFisico(
                "Memoria RAM DDR4 16GB",
                280000.0,
                "COMP001",
                Categoria.COMPONENTES,
                30,
                "Pasillo 4, Estante A"
            );
            inventarioService.agregarProducto(ram);

            // Servicios Digitales de ejemplo
            ServicioDigital instalacionWindows = new ServicioDigital(
                "Instalación de Windows 11",
                150000.0,
                Categoria.SERVICIOS_TECNICOS,
                120,
                "Instalación completa del sistema operativo Windows 11 con drivers",
                "Juan Pérez"
            );
            inventarioService.agregarProducto(instalacionWindows);

            ServicioDigital licenciaOffice = new ServicioDigital(
                "Licencia Microsoft Office 365",
                320000.0,
                Categoria.SERVICIOS_TECNICOS,
                15,
                "Licencia anual de Microsoft Office 365",
                "Sin asignar"
            );
            inventarioService.agregarProducto(licenciaOffice);

            // Clientes de ejemplo
            Cliente cliente1 = new Cliente(
                "María González",
                "1234567890",
                "3001234567",
                "Calle 123 #45-67"
            );
            clienteService.registrarCliente(cliente1);

            Cliente cliente2 = new Cliente(
                "Carlos Rodríguez",
                "9876543210",
                "3109876543",
                "Avenida 45 #12-34"
            );
            clienteService.registrarCliente(cliente2);

            Cliente cliente3 = new Cliente(
                "Ana Martínez",
                "5555555555",
                "3155555555",
                "Carrera 78 #90-12"
            );
            clienteService.registrarCliente(cliente3);

            System.out.println("Datos de ejemplo cargados correctamente");
            System.out.println("- " + inventarioService.cantidadProductos() + " productos");
            System.out.println("- " + clienteService.cantidadClientes() + " clientes");

        } catch (Exception e) {
            System.err.println("Error al cargar datos de ejemplo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Muestra un mensaje de error fatal y cierra la aplicación.
     * Implementa MANEJO DE EXCEPCIONES a nivel de aplicación.
     *
     * @param e Excepción que causó el error fatal
     */
    private static void mostrarErrorFatal(Exception e) {
        String mensaje = "Error fatal al iniciar la aplicación:\n" + e.getMessage();
        System.err.println(mensaje);
        e.printStackTrace();

        JOptionPane.showMessageDialog(
            null,
            mensaje,
            "Error Fatal",
            JOptionPane.ERROR_MESSAGE
        );

        System.exit(1);
    }
}
