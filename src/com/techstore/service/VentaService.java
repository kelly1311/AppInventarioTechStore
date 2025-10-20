package com.techstore.service;

import com.techstore.model.*;
import com.techstore.util.ArchivoException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar ventas (CAPA DE SERVICIO).
 * Implementa las funcionalidades del proceso de venta:
 * 1. Iniciar nueva venta (crear ticket)
 * 2. Agregar productos/servicios al ticket
 * 3. Eliminar productos del ticket
 * 4. Aplicar descuentos especiales
 * 5. Ver resumen del ticket
 * 6. Calcular total (con impuestos y descuentos)
 * 7. Procesar pago (uno o múltiples métodos)
 * 8. Generar e imprimir factura
 * 9. Registrar entrega de productos
 *
 * Esta clase maneja la PERSISTENCIA en JSON de las ventas.
 */
public class VentaService {
    private List<Venta> ventas;
    private String archivoVentas;
    private Gson gson;

    /**
     * Constructor que inicializa el servicio de ventas.
     * @param archivoVentas Ruta del archivo JSON para guardar ventas
     */
    public VentaService(String archivoVentas) {
        this.ventas = new ArrayList<>();
        this.archivoVentas = archivoVentas;
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
    }

    /**
     * 1. Crea una nueva venta (ticket).
     * @param cajero Nombre del cajero que procesa la venta
     * @return Nueva venta creada
     */
    public Venta crearNuevaVenta(String cajero) {
        return new Venta(cajero);
    }

    /**
     * Registra una venta completada en el historial.
     * @param venta Venta a registrar
     */
    public void registrarVenta(Venta venta) {
        if (venta.getEstado() != EstadoVenta.EN_PROCESO) {
            ventas.add(venta);
        }
    }

    /**
     * Busca una venta por número de factura.
     * @param numeroFactura Número de factura
     * @return Venta encontrada o null
     */
    public Venta buscarPorFactura(String numeroFactura) {
        return ventas.stream()
            .filter(v -> v.getNumeroFactura().equals(numeroFactura))
            .findFirst()
            .orElse(null);
    }

    /**
     * Obtiene todas las ventas de un cliente.
     * @param clienteId ID del cliente
     * @return Lista de ventas del cliente
     */
    public List<Venta> obtenerVentasCliente(String clienteId) {
        return ventas.stream()
            .filter(v -> v.getCliente() != null && v.getCliente().getId().equals(clienteId))
            .collect(Collectors.toList());
    }

    /**
     * Obtiene las ventas del día actual.
     * @return Lista de ventas del día
     */
    public List<Venta> obtenerVentasDelDia() {
        LocalDate hoy = LocalDate.now();
        return ventas.stream()
            .filter(v -> v.getFecha().toLocalDate().equals(hoy))
            .collect(Collectors.toList());
    }

    /**
     * Obtiene las ventas de un cajero específico.
     * @param cajero Nombre del cajero
     * @return Lista de ventas del cajero
     */
    public List<Venta> obtenerVentasPorCajero(String cajero) {
        return ventas.stream()
            .filter(v -> v.getCajero().equalsIgnoreCase(cajero))
            .collect(Collectors.toList());
    }

    /**
     * Obtiene las ventas del día por cajero.
     * Usado para reportes.
     *
     * @param cajero Nombre del cajero
     * @return Lista de ventas del día del cajero
     */
    public List<Venta> obtenerVentasDelDiaPorCajero(String cajero) {
        LocalDate hoy = LocalDate.now();
        return ventas.stream()
            .filter(v -> v.getFecha().toLocalDate().equals(hoy))
            .filter(v -> v.getCajero().equalsIgnoreCase(cajero))
            .collect(Collectors.toList());
    }

    /**
     * Calcula el total de ventas del día.
     * @return Total de ventas del día
     */
    public double calcularTotalVentasDelDia() {
        return obtenerVentasDelDia().stream()
            .filter(v -> v.getEstado() == EstadoVenta.PAGADA ||
                        v.getEstado() == EstadoVenta.ENTREGADA)
            .mapToDouble(Venta::calcularTotal)
            .sum();
    }

    /**
     * Calcula el total de ventas de un cajero.
     * @param cajero Nombre del cajero
     * @return Total de ventas del cajero
     */
    public double calcularTotalVentasCajero(String cajero) {
        return obtenerVentasPorCajero(cajero).stream()
            .filter(v -> v.getEstado() == EstadoVenta.PAGADA ||
                        v.getEstado() == EstadoVenta.ENTREGADA)
            .mapToDouble(Venta::calcularTotal)
            .sum();
    }

    /**
     * Lista todas las ventas.
     * @return Lista de todas las ventas
     */
    public List<Venta> listarTodas() {
        return new ArrayList<>(ventas);
    }

    /**
     * Guarda todas las ventas en el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al guardar
     */
    public void guardarEnArchivo() throws ArchivoException {
        try {
            String json = gson.toJson(ventas);

            File archivo = new File(archivoVentas);
            archivo.getParentFile().mkdirs(); // Crear directorio si no existe

            try (FileWriter writer = new FileWriter(archivo)) {
                writer.write(json);
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al guardar ventas en archivo", e);
        }
    }

    /**
     * Carga las ventas desde el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al cargar
     */
    public void cargarDesdeArchivo() throws ArchivoException {
        File archivo = new File(archivoVentas);
        if (!archivo.exists()) {
            return; // No hay archivo, lista vacía
        }

        try (FileReader reader = new FileReader(archivo)) {
            Type listType = new TypeToken<List<Venta>>(){}.getType();
            List<Venta> ventasCargadas = gson.fromJson(reader, listType);

            if (ventasCargadas != null) {
                ventas.clear();
                ventas.addAll(ventasCargadas);
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al cargar ventas desde archivo", e);
        }
    }

    /**
     * Obtiene la cantidad total de ventas.
     * @return Cantidad de ventas
     */
    public int cantidadVentas() {
        return ventas.size();
    }

    /**
     * Adaptador para serializar LocalDateTime en JSON.
     */
    private static class LocalDateTimeAdapter implements com.google.gson.JsonSerializer<LocalDateTime>,
                                                         com.google.gson.JsonDeserializer<LocalDateTime> {
        @Override
        public com.google.gson.JsonElement serialize(LocalDateTime src, Type typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public LocalDateTime deserialize(com.google.gson.JsonElement json, Type typeOfT,
                                         com.google.gson.JsonDeserializationContext context) {
            return LocalDateTime.parse(json.getAsString());
        }
    }
}
