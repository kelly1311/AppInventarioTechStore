package com.techstore.service;

import com.techstore.model.*;
import com.techstore.util.ArchivoException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar el inventario de productos (CAPA DE SERVICIO).
 * Implementa las funcionalidades mínimas requeridas:
 * 1. Agregar productos al inventario
 * 2. Eliminar productos del inventario
 * 3. Buscar productos por código de barras, nombre o categoría
 * 4. Listar todos los productos disponibles
 * 5. Actualizar stock manualmente
 * 6. Consultar productos con stock bajo
 * 7. Marcar productos en oferta con descuento
 *
 * Esta clase maneja la PERSISTENCIA en JSON de los productos.
 */
public class InventarioService {
    private List<Producto> productos;
    private String archivoProductos;
    private Gson gson;

    /**
     * Constructor que inicializa el servicio de inventario.
     * @param archivoProductos Ruta del archivo JSON para guardar productos
     */
    public InventarioService(String archivoProductos) {
        this.productos = new ArrayList<>();
        this.archivoProductos = archivoProductos;
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();
    }

    /**
     * 1. Agrega un producto al inventario.
     * Valida que el código de barras sea único.
     *
     * @param producto Producto a agregar
     * @return true si se agregó correctamente
     * @throws IllegalArgumentException si el código ya existe
     */
    public boolean agregarProducto(Producto producto) {
        // Validar que el código de barras sea único
        if (buscarPorCodigoBarras(producto.getCodigoBarras()) != null) {
            throw new IllegalArgumentException("Ya existe un producto con ese código de barras");
        }
        return productos.add(producto);
    }

    /**
     * 2. Elimina un producto del inventario.
     * @param codigoBarras Código del producto a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminarProducto(String codigoBarras) {
        return productos.removeIf(p -> p.getCodigoBarras().equals(codigoBarras));
    }

    /**
     * 3. Busca un producto por código de barras.
     * @param codigoBarras Código a buscar
     * @return Producto encontrado o null
     */
    public Producto buscarPorCodigoBarras(String codigoBarras) {
        return productos.stream()
            .filter(p -> p.getCodigoBarras().equalsIgnoreCase(codigoBarras))
            .findFirst()
            .orElse(null);
    }

    /**
     * 3. Busca productos por nombre (búsqueda parcial).
     * @param nombre Nombre a buscar
     * @return Lista de productos que coinciden
     */
    public List<Producto> buscarPorNombre(String nombre) {
        return productos.stream()
            .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
            .collect(Collectors.toList());
    }

    /**
     * 3. Busca productos por categoría.
     * @param categoria Categoría a buscar
     * @return Lista de productos de esa categoría
     */
    public List<Producto> buscarPorCategoria(Categoria categoria) {
        return productos.stream()
            .filter(p -> p.getCategoria() == categoria)
            .collect(Collectors.toList());
    }

    /**
     * 4. Lista todos los productos disponibles.
     * @return Lista de todos los productos
     */
    public List<Producto> listarTodos() {
        return new ArrayList<>(productos);
    }

    /**
     * 4. Lista solo productos físicos disponibles (stock > 0).
     * @return Lista de productos físicos disponibles
     */
    public List<ProductoFisico> listarProductosFisicosDisponibles() {
        return productos.stream()
            .filter(p -> p instanceof ProductoFisico)
            .map(p -> (ProductoFisico) p)
            .filter(pf -> pf.getStock() > 0)
            .collect(Collectors.toList());
    }

    /**
     * 5. Actualiza el stock de un producto físico manualmente.
     * Usado para registrar entrada de mercancía.
     *
     * @param codigoBarras Código del producto
     * @param nuevoStock Nuevo stock
     * @return true si se actualizó correctamente
     */
    public boolean actualizarStock(String codigoBarras, int nuevoStock) {
        Producto producto = buscarPorCodigoBarras(codigoBarras);
        if (producto instanceof ProductoFisico) {
            ProductoFisico pf = (ProductoFisico) producto;
            pf.setStock(nuevoStock);
            return true;
        }
        return false;
    }

    /**
     * 5. Aumenta el stock de un producto (entrada de mercancía).
     * @param codigoBarras Código del producto
     * @param cantidad Cantidad a agregar
     * @return true si se actualizó correctamente
     */
    public boolean aumentarStock(String codigoBarras, int cantidad) {
        Producto producto = buscarPorCodigoBarras(codigoBarras);
        if (producto instanceof ProductoFisico) {
            ProductoFisico pf = (ProductoFisico) producto;
            pf.aumentarStock(cantidad);
            return true;
        }
        return false;
    }

    /**
     * 6. Consulta productos con stock bajo (menos de 5 unidades).
     * @return Lista de productos con stock bajo
     */
    public List<ProductoFisico> consultarStockBajo() {
        return productos.stream()
            .filter(p -> p instanceof ProductoFisico)
            .map(p -> (ProductoFisico) p)
            .filter(ProductoFisico::tieneStockBajo)
            .collect(Collectors.toList());
    }

    /**
     * 7. Marca un producto en oferta con descuento.
     * Los servicios digitales no aplican descuentos (regla de negocio).
     *
     * @param codigoBarras Código del producto
     * @param porcentajeDescuento Porcentaje de descuento (0-100)
     * @return true si se aplicó el descuento
     */
    public boolean aplicarOferta(String codigoBarras, double porcentajeDescuento) {
        Producto producto = buscarPorCodigoBarras(codigoBarras);
        if (producto != null && !(producto instanceof ServicioDigital)) {
            producto.setDescuentoPorcentaje(porcentajeDescuento);
            return true;
        }
        return false;
    }

    /**
     * Guarda todos los productos en el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al guardar
     */
    public void guardarEnArchivo() throws ArchivoException {
        try {
            // Crear lista para serialización con información de tipo
            List<ProductoSerializable> productosSerializables = new ArrayList<>();
            for (Producto p : productos) {
                productosSerializables.add(new ProductoSerializable(p));
            }

            String json = gson.toJson(productosSerializables);

            File archivo = new File(archivoProductos);
            archivo.getParentFile().mkdirs(); // Crear directorio si no existe

            try (FileWriter writer = new FileWriter(archivo)) {
                writer.write(json);
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al guardar productos en archivo", e);
        }
    }

    /**
     * Carga los productos desde el archivo JSON.
     * Implementa PERSISTENCIA DE DATOS.
     *
     * @throws ArchivoException si hay error al cargar
     */
    public void cargarDesdeArchivo() throws ArchivoException {
        File archivo = new File(archivoProductos);
        if (!archivo.exists()) {
            return; // No hay archivo, lista vacía
        }

        try (FileReader reader = new FileReader(archivo)) {
            Type listType = new TypeToken<List<ProductoSerializable>>(){}.getType();
            List<ProductoSerializable> productosSerializables = gson.fromJson(reader, listType);

            if (productosSerializables != null) {
                productos.clear();
                for (ProductoSerializable ps : productosSerializables) {
                    productos.add(ps.toProducto());
                }
            }
        } catch (IOException e) {
            throw new ArchivoException("Error al cargar productos desde archivo", e);
        }
    }

    /**
     * Obtiene la cantidad total de productos.
     * @return Cantidad de productos
     */
    public int cantidadProductos() {
        return productos.size();
    }

    /**
     * Clase interna para serializar productos con información de tipo.
     * Necesaria porque Gson no maneja bien la herencia por defecto.
     */
    private static class ProductoSerializable {
        private String tipo; // "FISICO" o "DIGITAL"
        private String nombre;
        private double precio;
        private String codigoBarras;
        private Categoria categoria;
        private double descuentoPorcentaje;

        // Campos específicos de ProductoFisico
        private Integer stock;
        private String ubicacionTienda;
        private LocalDate fechaIngreso;

        // Campos específicos de ServicioDigital
        private Integer duracionMinutos;
        private String descripcion;
        private String tecnicoAsignado;

        public ProductoSerializable(Producto p) {
            this.nombre = p.getNombre();
            this.precio = p.getPrecio();
            this.codigoBarras = p.getCodigoBarras();
            this.categoria = p.getCategoria();
            this.descuentoPorcentaje = p.getDescuentoPorcentaje();

            if (p instanceof ProductoFisico) {
                this.tipo = "FISICO";
                ProductoFisico pf = (ProductoFisico) p;
                this.stock = pf.getStock();
                this.ubicacionTienda = pf.getUbicacionTienda();
                this.fechaIngreso = pf.getFechaIngreso();
            } else if (p instanceof ServicioDigital) {
                this.tipo = "DIGITAL";
                ServicioDigital sd = (ServicioDigital) p;
                this.duracionMinutos = sd.getDuracionMinutos();
                this.descripcion = sd.getDescripcion();
                this.tecnicoAsignado = sd.getTecnicoAsignado();
            }
        }

        public Producto toProducto() {
            Producto p;
            if ("FISICO".equals(tipo)) {
                p = new ProductoFisico(nombre, precio, codigoBarras, categoria,
                    stock != null ? stock : 0, ubicacionTienda);
                if (fechaIngreso != null) {
                    ((ProductoFisico) p).setFechaIngreso(fechaIngreso);
                }
            } else {
                p = new ServicioDigital(nombre, precio, codigoBarras, categoria,
                    duracionMinutos != null ? duracionMinutos : 0, descripcion, tecnicoAsignado);
            }
            p.setDescuentoPorcentaje(descuentoPorcentaje);
            return p;
        }
    }

    /**
     * Adaptador para serializar LocalDate en JSON.
     */
    private static class LocalDateAdapter implements com.google.gson.JsonSerializer<LocalDate>,
                                                      com.google.gson.JsonDeserializer<LocalDate> {
        @Override
        public com.google.gson.JsonElement serialize(LocalDate src, Type typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        @Override
        public LocalDate deserialize(com.google.gson.JsonElement json, Type typeOfT,
                                     com.google.gson.JsonDeserializationContext context) {
            return LocalDate.parse(json.getAsString());
        }
    }
}
