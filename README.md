# TechStore - Sistema de Gestión de Tienda Física

## Descripción del Proyecto

TechStore es un sistema de gestión para tienda física especializada en productos tecnológicos. Permite gestionar inventario, clientes, procesar ventas y generar reportes. El sistema está desarrollado en Java utilizando programación orientada a objetos (POO) con interfaz gráfica JFrame y persistencia de datos en archivos JSON.

**Proyecto Académico**: Construcción de Software I - Segundo Semestre
**Institución**: Tecnológico de Antioquia
**Programa**: Ingeniería en Desarrollo de Software

---

## Características Principales

### 1. Gestión de Inventario
- ✅ Agregar productos físicos y servicios digitales
- ✅ Eliminar productos del inventario
- ✅ Buscar productos por código de barras, nombre o categoría
- ✅ Listar todos los productos disponibles
- ✅ Actualizar stock manualmente (entrada de mercancía)
- ✅ Consultar productos con stock bajo (alerta < 5 unidades)
- ✅ Marcar productos en oferta con descuento porcentual

### 2. Gestión de Clientes
- ✅ Registrar nuevos clientes con ID auto-generado (CLI-001, CLI-002...)
- ✅ Buscar clientes por ID, cédula o nombre
- ✅ Actualizar datos del cliente
- ✅ Ver historial de compras
- ✅ Sistema de puntos de fidelidad: $10 de compra = 1 punto
- ✅ Canjear puntos por descuentos: 100 puntos = $10
- ✅ Descuento de fidelidad automático:
  - 0-2 compras: 0%
  - 3-5 compras: 5%
  - 6+ compras: 10%

### 3. Proceso de Venta
- ✅ Iniciar nueva venta (crear ticket)
- ✅ Seleccionar cliente (opcional)
- ✅ Agregar productos/servicios al carrito
- ✅ Eliminar productos del carrito
- ✅ Validación de stock en tiempo real
- ✅ Cálculo automático de subtotal, descuentos, IVA y total
- ✅ Métodos de pago: Efectivo, Tarjeta de Crédito, Tarjeta de Débito, Transferencia
- ✅ Cálculo de cambio para pagos en efectivo
- ✅ Generación de factura única (FACT-YYYYMMDD-001)
- ✅ Actualización automática de inventario y puntos del cliente
- ✅ Impresión de factura/ticket

### 4. Reportes
- ✅ Ventas del día
- ✅ Productos con stock bajo
- ✅ Total de ventas del día
- ✅ Estadísticas generales (inventario, clientes, ventas)

### 5. Persistencia de Datos
- ✅ Guardado automático en archivos JSON
- ✅ Carga automática al iniciar la aplicación
- ✅ Datos de ejemplo incluidos para demostración

---

## Conceptos de Programación Orientada a Objetos (POO)

### 1. ENCAPSULAMIENTO
Los atributos de las clases son privados con acceso controlado mediante getters y setters.

**Ubicación**: Todas las clases del modelo (`com.techstore.model`)

### 2. HERENCIA
`ProductoFisico` y `ServicioDigital` heredan de la clase abstracta `Producto`.

**Ubicación**:
- `src/com/techstore/model/Producto.java` (clase abstracta)
- `src/com/techstore/model/ProductoFisico.java`
- `src/com/techstore/model/ServicioDigital.java`

### 3. POLIMORFISMO
Diferentes implementaciones del método `calcularPrecioFinal()` en cada subclase.

**Ubicación**: ProductoFisico.java y ServicioDigital.java

### 4. ABSTRACCIÓN
La clase `Producto` es abstracta y define métodos que deben ser implementados.

**Ubicación**: `src/com/techstore/model/Producto.java`

### 5. MANEJO DE EXCEPCIONES
Excepción personalizada `ArchivoException` y uso de try-catch.

**Ubicación**: `src/com/techstore/util/ArchivoException.java`

---

## Estructura del Proyecto

```
TechStore/
├── src/com/techstore/
│   ├── Main.java                    # Clase principal
│   ├── model/                       # Entidades
│   │   ├── Categoria.java
│   │   ├── Cliente.java
│   │   ├── EstadoVenta.java
│   │   ├── ItemVenta.java
│   │   ├── MetodoPago.java
│   │   ├── Producto.java
│   │   ├── ProductoFisico.java
│   │   ├── ServicioDigital.java
│   │   └── Venta.java
│   ├── service/                     # Lógica de negocio
│   │   ├── ClienteService.java
│   │   ├── InventarioService.java
│   │   └── VentaService.java
│   ├── util/                        # Utilidades
│   │   ├── ArchivoException.java
│   │   ├── GsonManager.java
│   │   └── Validaciones.java
│   └── gui/                         # Interfaz gráfica
│       ├── ClienteFrame.java
│       ├── InventarioFrame.java
│       ├── MenuPrincipalFrame.java
│       ├── ReporteFrame.java
│       └── VentaFrame.java
├── data/                            # Datos JSON
│   ├── clientes.json
│   ├── productos.json
│   └── ventas.json
├── pom.xml                          # Configuración Maven
└── README.md
```

---

## Requisitos del Sistema

- **Java JDK 8 o superior**
- **Maven 3.6+**
- **IDE recomendado**: NetBeans, IntelliJ IDEA, Eclipse o VS Code

### Dependencias
- **Gson 2.10.1** - Para manejo de archivos JSON

---

## Instalación y Ejecución

### Opción 1: Usando Maven (Recomendado)

```bash
# 1. Ir a la carpeta del proyecto
cd TechStore

# 2. Compilar
mvn clean compile

# 3. Ejecutar
mvn exec:java -Dexec.mainClass="com.techstore.Main"

# 4. Crear JAR ejecutable
mvn clean package
java -jar target/TechStore-1.0-SNAPSHOT.jar
```

### Opción 2: Usando un IDE

1. Abrir el proyecto en NetBeans, IntelliJ IDEA o Eclipse
2. Importar como proyecto Maven
3. Esperar a que Maven descargue las dependencias
4. Ejecutar la clase `Main.java`

---

## Uso de la Aplicación

### 1. Primera Ejecución
Al ejecutar por primera vez, el sistema carga datos de ejemplo automáticamente.

### 2. Gestión de Inventario
1. Clic en "Gestión de Inventario"
2. Agregar, editar o eliminar productos
3. Actualizar stock
4. Aplicar ofertas

### 3. Gestión de Clientes
1. Clic en "Gestión de Clientes"
2. Registrar nuevos clientes
3. Ver información y puntos de fidelidad
4. Canjear puntos

### 4. Proceso de Venta
1. Clic en "Proceso de Venta"
2. Seleccionar cliente (opcional)
3. Agregar productos al carrito
4. Procesar pago
5. Ver factura generada

### 5. Reportes
1. Clic en "Reportes"
2. Seleccionar tipo de reporte

---

## Reglas de Negocio Implementadas

### Productos
- Precio entre $0.01 y $99,999.99
- Stock no negativo
- Código de barras único
- Servicios digitales NO aplican descuentos

### Clientes
- ID auto-generado (CLI-001...)
- Cédula única
- Sistema de puntos: $10 = 1 punto
- Descuento de fidelidad según compras

### Ventas
- Stock validado en tiempo real
- IVA del 19%
- Factura única generada
- Múltiples métodos de pago
- Pago mínimo $1,000

---

## Datos de Ejemplo

### Productos
- Laptop Dell Inspiron 15
- Samsung Galaxy S23
- Mouse Logitech MX Master 3
- Instalación de Windows 11
- Licencia Office 365

### Clientes
- María González (CLI-001)
- Carlos Rodríguez (CLI-002)
- Ana Martínez (CLI-003)

---

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| Java | 8+ | Lenguaje de programación |
| Maven | 3.6+ | Gestión de dependencias |
| Gson | 2.10.1 | Serialización JSON |
| Swing | JDK | Interfaz gráfica |

---

## Explicación Detallada de Conceptos POO

### ENCAPSULAMIENTO
Todos los atributos son privados y se accede mediante métodos públicos. Esto protege los datos y permite validaciones.

**Ejemplo en Cliente.java:**
```java
private String cedula;  // Atributo privado

public String getCedula() {  // Método público
    return cedula;
}
```

### HERENCIA
ProductoFisico y ServicioDigital comparten código de Producto pero tienen características específicas.

**Ejemplo:**
- Producto (padre): nombre, precio, código
- ProductoFisico (hijo): + stock, ubicación
- ServicioDigital (hijo): + duración, técnico

### POLIMORFISMO
El mismo método `calcularPrecioFinal()` se comporta diferente según el tipo:
- ProductoFisico: aplica descuentos
- ServicioDigital: NO aplica descuentos

### ABSTRACCIÓN
La clase Producto define QUÉ debe hacer (calcularPrecioFinal) pero no CÓMO. Cada subclase decide el CÓMO.

### MANEJO DE EXCEPCIONES
Se capturan errores para que la aplicación no se cierre inesperadamente.

**Ejemplo:**
```java
try {
    inventarioService.guardarEnArchivo();
} catch (ArchivoException e) {
    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
}
```

---

## Autor

**Estudiante de Ingeniería en Desarrollo de Software**
Tecnológico de Antioquia - Institución Universitaria
Segundo Semestre - Construcción de Software I
Profesor: Ricardo Jose Montes Barba
Año: 2025

---

## Licencia

Proyecto de uso académico y educativo.

---

**¡Gracias por usar TechStore!**
