package com.techstore.service;

import com.techstore.model.Cliente;
import com.techstore.util.ArchivoException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar clientes (CAPA DE SERVICIO).
 * Implementa las funcionalidades mínimas requeridas:
 * 1. Registrar nuevo cliente
 * 2. Buscar cliente por ID, cédula o nombre
 * 3. Actualizar datos del cliente
 * 4. Ver historial de compras
 * 5. Consultar puntos de fidelidad acumulados
 * 6. Canjear puntos por descuentos
 *
 * Esta clase maneja la PERSISTENCIA en JSON de los clientes.
 */
public class ClienteService {
    private List<Cliente> clientes;
    private String archivoClientes;
    private Gson gson;

    /**
     * Constructor que inicializa el servicio de clientes.
     * @param archivoClientes Ruta del archivo JSON para guardar clientes
     */
    public ClienteService(String archivoClientes) {
        this.clientes = new ArrayList<>();
        this.archivoClientes = archivoClientes;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * 1. Registra un nuevo cliente.
     * Valida que la cédula sea única (regla de negocio).
     *
     * @param cliente Cliente a registrar
     * @return true si se registró correctamente
     * @throws IllegalArgumentException si la cédula ya existe
     */
    public boolean registrarCliente(Cliente cliente) {
        // Validar que la cédula sea única
        if (buscarPorCedula(cliente.getCedula()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con esa cédula");
        }
        return clientes.add(cliente);
    }

    /**
     * 2. Busca un cliente por ID.
     * @param id ID del cliente
     * @return Cliente encontrado o null
     */
    public Cliente buscarPorId(String id) {
        return clientes.stream()
            .filter(c -> c.getId().equalsIgnoreCase(id))
            .findFirst()
            .orElse(null);
    }

    /**
     * 2. Busca un cliente por cédula.
     * @param cedula Cédula del cliente
     * @return Cliente encontrado o null
     */
    public Cliente buscarPorCedula(String cedula) {
        return clientes.stream()
            .filter(c -> c.getCedula().equals(cedula))
            .findFirst()
            .orElse(null);
    }

    /**
     * 2. Busca clientes por nombre (búsqueda parcial).
     * @param nombre Nombre a buscar
     * @return Lista de clientes que coinciden
     */
    public List<Cliente> buscarPorNombre(String nombre) {
        return clientes.stream()
            .filter(c -> c.getNombre().toLowerCase().contains(nombre.toLowerCase()))
            .collect(Collectors.toList());
    }

    /**
     * 3. Actualiza los datos de un cliente.
     * @param cliente Cliente con datos actualizados
     * @return true si se actualizó correctamente
     */
    public boolean actualizarCliente(Cliente cliente) {
        Cliente existente = buscarPorId(cliente.getId());
        if (existente != null) {
            existente.setNombre(cliente.getNombre());
            existente.setTelefono(cliente.getTelefono());
            existente.setDireccion(cliente.getDireccion());
            return true;
        }
        return false;
    }

    /**
     * 4. Obtiene el historial de compras de un cliente.
     * @param clienteId ID del cliente
     * @return Lista de IDs de facturas
     */
    public List<String> obtenerHistorialCompras(String clienteId) {
        Cliente cliente = buscarPorId(clienteId);
        if (cliente != null) {
            return cliente.getHistorialCompras();
        }
        return new ArrayList<>();
    }

    /**
     * 5. Consulta los puntos de fidelidad de un cliente.
     * @param clienteId ID del cliente
     * @return Puntos acumulados
     */
    public int consultarPuntos(String clienteId) {
        Cliente cliente = buscarPorId(clienteId);
        if (cliente != null) {
            return cliente.getPuntosFidelidad();
        }
        return 0;
    }

    /**
     * 6. Canjea puntos de un cliente por descuento.
     * 100 puntos = $10 de descuento.
     *
     * @param clienteId ID del cliente
     * @param puntos Puntos a canjear
     * @return Monto del descuento obtenido
     */
    public double canjearPuntos(String clienteId, int puntos) {
        Cliente cliente = buscarPorId(clienteId);
        if (cliente != null) {
            return cliente.canjearPuntos(puntos);
        }
        return 0;
    }

    /**
     * Lista todos los clientes.
     * @return Lista de todos los clientes
     */
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }

    /**
     * Elimina un cliente.
     * @param clienteId ID del cliente a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminarCliente(String clienteId) {
        return clientes.removeIf(c -> c.getId().equals(clienteId));
    }

    /**
     * Guarda todos los clientes en el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al guardar
     */
    public void guardarEnArchivo() throws ArchivoException {
        try {
            String json = gson.toJson(clientes);

            File archivo = new File(archivoClientes);
            archivo.getParentFile().mkdirs(); // Crear directorio si no existe

            try (FileWriter writer = new FileWriter(archivo)) {
                writer.write(json);
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al guardar clientes en archivo", e);
        }
    }

    /**
     * Carga los clientes desde el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al cargar
     */
    public void cargarDesdeArchivo() throws ArchivoException {
        File archivo = new File(archivoClientes);
        if (!archivo.exists()) {
            return; // No hay archivo, lista vacía
        }

        try (FileReader reader = new FileReader(archivo)) {
            Type listType = new TypeToken<List<Cliente>>(){}.getType();
            List<Cliente> clientesCargados = gson.fromJson(reader, listType);

            if (clientesCargados != null) {
                clientes.clear();
                // Cargar clientes usando el constructor que actualiza el contador
                for (Cliente c : clientesCargados) {
                    Cliente clienteConContador = new Cliente(
                        c.getId(),
                        c.getNombre(),
                        c.getCedula(),
                        c.getTelefono(),
                        c.getDireccion(),
                        c.getPuntosFidelidad(),
                        c.getHistorialCompras()
                    );
                    clientes.add(clienteConContador);
                }
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al cargar clientes desde archivo", e);
        }
    }

    /**
     * Obtiene la cantidad total de clientes.
     * @return Cantidad de clientes
     */
    public int cantidadClientes() {
        return clientes.size();
    }
}
