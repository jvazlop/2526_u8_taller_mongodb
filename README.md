# Taller MongoDB con Kotlin

Proyecto práctico de MongoDB utilizando el driver KMongo para Kotlin. Implementa operaciones CRUD completas sobre una base de datos "taller" con tres colecciones: usuarios, productos y pedidos.

## Estructura del Proyecto

```
src/
├── main/kotlin/
│   ├── Main.kt                      # Punto de entrada - Ejemplos de uso
│   ├── conexion/
│   │   └── MongoConnection.kt      # Gestor de conexión a MongoDB
│   ├── modelo/
│   │   ├── Usuario.kt               # Modelo de datos de usuario
│   │   ├── Producto.kt             # Modelo de datos de producto
│   │   └── Pedido.kt               # Modelo de datos de pedido
│   ├── repositorio/
│   │   ├── UsuarioRepositorio.kt   # CRUD de usuarios
│   │   ├── ProductoRepositorio.kt  # CRUD de productos
│   │   └── PedidoRepositorio.kt    # CRUD de pedidos
│   └── servicio/
│       └── TallerServicio.kt       # Servicio principal
└── test/kotlin/
    ├── TestMongoConnection.kt       # Tests de conexión
    ├── TestUsuarioRepositorio.kt    # Tests de repositorio usuario
    ├── TestProductoRepositorio.kt  # Tests de repositorio producto
    └── TestPedidoRepositorio.kt    # Tests de repositorio pedido
```

## Descripción Detallada de Componentes

### Modelo (`modelo/`)

#### Usuario.kt
Representa un usuario del sistema taller. Es un data class inmutable que mapea a documentos en la colección "usuarios" de MongoDB.
- **Propiedades**: id (ObjectId generado por MongoDB), nombre (String), email (String), edad (Int?, opcional), fechaRegistro (String?, fecha en formato ISO), activo (Boolean, por defecto true)
- **Uso**: Se utiliza para crear, actualizar y representar usuarios en la base de datos.

#### Producto.kt
Representa un producto del catálogo del taller. Data class que mapea a documentos en la colección "productos".
- **Propiedades**: id (ObjectId), nombre (String), precio (Double), categoria (String), stock (Int), descripcion (String?, opcional), activo (Boolean)
- **Uso**: Administra el inventario de productos, permite búsquedas por categoría y filtrado por precio.

#### Pedido.kt
Representa un pedido realizado por un usuario. Data class que representa documentos en la colección "pedidos".
- **Propiedades**: id (ObjectId), usuarioId (ObjectId referenciando al usuario), productos (List<ProductoCantidad>), total (Double), estado (String: pendiente, enviado, entregado, cancelado), fechaPedido (String?), fechaEntrega (String?)
- **Uso**: Gestiona el ciclo de vida de pedidos desde su creación hasta entrega o cancelación.

#### ProductoCantidad.kt (Clase auxiliar dentro de Pedido.kt)
Representa un producto dentro de un pedido con su cantidad y precio en el momento de la compra.
- **Propiedades**: productoId (ObjectId), cantidad (Int), precioUnitario (Double)
- **Uso**: Permite almacenar la información del producto al momento de realizar el pedido, permitiendo precios históricos.

### Conexión (`conexion/`)

#### MongoConnection.kt
Administrador de conexión a MongoDB. Esta clase es responsable de establecer y gestionar la conexión con el servidor MongoDB usando el driver KMongo.

**Responsabilidades principales**:
- Crear y mantener un cliente MongoDB con pool de conexiones
- Proporcionar acceso a la base de datos "taller"
- Gestionar operaciones de colecciones (crear, renombrar, eliminar)
- Listar bases de datos y colecciones disponibles

**Métodos principales**:
- `obtenerBaseDatos()`: Retorna la instancia de MongoDatabase para la base de datos "taller"
- `listarBasesDeDatos()`: Lista todas las bases de datos disponibles en el servidor MongoDB
- `obtenerColeccion(nombre)`: Obtiene una colección específica de la base de datos
- `listarColecciones()`: Lista todas las colecciones de la base de datos "taller"
- `crearColeccion(nombre)`: Crea una nueva colección en la base de datos
- `renombrarColeccion(actual, nuevo)`: Renombra una colección existente usando comando admin
- `eliminarColeccion(nombre)`: Elimina una colección de la base de datos
- `cerrar()`: Cierra la conexión al servidor MongoDB

**Configuración**:
- Connection String: `mongodb://localhost:27017`
- Base de datos: `taller`
- Pool de conexiones: maxPoolSize=50, minPoolSize=10

### Repositorios (`repositorio/`)

#### UsuarioRepositorio.kt
Repositorio que encapsula todas las operaciones CRUD para la colección de usuarios. Implementa el patrón Repository separando la lógica de acceso a datos.

**Responsabilidades**:
- Insertar usuarios (individual y múltiples)
- Buscar usuarios por diversos criterios
- Actualizar datos de usuarios
- Eliminar usuarios
- Contar documentos en la colección

**Métodos principales**:
- `insertar(usuario)`: Inserta un nuevo usuario y retorna su ObjectId
- `insertarVarios(usuarios)`: Inserta múltiples usuarios y retorna lista de ObjectIds
- `buscarTodos()`: Retorna todos los usuarios de la colección
- `buscarPorId(id)`: Busca un usuario específico por su ObjectId
- `buscarPorFiltro(filtro)`: Busca usuarios usando filtros Bson personalizados
- `buscarPorEmail(email)`: Busca un usuario específico por su email
- `actualizar(id, usuario)`: Actualiza todos los campos de un usuario
- `actualizarActivo(id, activo)`: Actualiza solo el campo activo de un usuario
- `eliminar(id)`: Elimina un usuario por su ObjectId
- `eliminarVarios(filtro)`: Elimina múltiples usuarios según filtro
- `contar(filtro)`: Cuenta documentos que cumplen el filtro
- `actualizarVarios(filtro, actualizaciones)`: Actualiza múltiples documentos

#### ProductoRepositorio.kt
Repositorio para operaciones CRUD sobre la colección de productos.

**Responsabilidades**:
- Gestionar el catálogo de productos
- Buscar productos por categoría, precio y otros criterios
- Administrar inventario (stock)
- Actualizar precios y disponibilidad

**Métodos principales**:
- `insertar(producto)`: Inserta un nuevo producto
- `insertarVarios(productos)`: Inserta múltiples productos
- `buscarTodos()`: Retorna todos los productos
- `buscarPorId(id)`: Busca producto por ObjectId
- `buscarPorFiltro(filtro)`: Búsqueda personalizada con filtros Bson
- `buscarPorCategoria(categoria)`: Busca todos los productos de una categoría específica
- `buscarPorPrecioMenor(precio)`: Busca productos con precio menor al especificado
- `buscarPorPrecioMayor(precio)`: Busca productos con precio mayor al especificado
- `actualizar(id, producto)`: Actualiza todos los campos de un producto
- `actualizarStock(id, stock)`: Actualiza el stock de un producto a un valor específico
- `modificarStock(id, cantidad)`: Incrementa (+) o decrementa (-) el stock
- `actualizarPrecio(id, precio)`: Actualiza el precio de un producto
- `eliminar(id)`: Elimina un producto
- `contar(filtro)`: Cuenta productos según filtro

#### PedidoRepositorio.kt
Repositorio para gestionar pedidos en MongoDB.

**Responsabilidades**:
- Crear pedidos con múltiples productos
- Buscar pedidos por usuario, estado
- Gestionar estados del pedido (pendiente, enviado, entregado, cancelado)
- Controlar entrega y cancelación

**Métodos principales**:
- `insertar(pedido)`: Crea un nuevo pedido
- `insertarVarios(pedidos)`: Inserta múltiples pedidos
- `buscarTodos()`: Retorna todos los pedidos
- `buscarPorId(id)`: Busca pedido por ObjectId
- `buscarPorFiltro(filtro)`: Búsqueda personalizada
- `buscarPorUsuarioId(usuarioId)`: Busca todos los pedidos de un usuario específico
- `buscarPorEstado(estado)`: Filtra pedidos por estado (pendiente, enviado, entregado, cancelado)
- `buscarNoEntregados()`: Retorna pedidos con estado pendiente o enviado
- `actualizar(id, pedido)`: Actualiza todos los campos de un pedido
- `actualizarEstado(id, estado)`: Cambia el estado de un pedido
- `marcarEntregado(id, fecha)`: Marca un pedido como entregado con fecha
- `cancelar(id)`: Cancela un pedido cambiando su estado a "cancelado"
- `eliminar(id)`: Elimina un pedido
- `contar(filtro)`: Cuenta pedidos según filtro

### Servicio (`servicio/`)

#### TallerServicio.kt
Fachada (Facade) que coordina todas las operaciones del taller. Esta clase actúa como punto de entrada único para todas las funcionalidades, delegando a los repositorios correspondientes.

**Responsabilidades**:
- Proveer una interfaz unificada para todas las operaciones
- Coordinar operaciones entre repositorios
- Gestionar la conexión a través de MongoConnection
- Exponer métodos de alto nivel para el Main

**Métodos de gestión de bases de datos**:
- `listarBasesDeDatos()`: Lista todas las bases de datos del servidor
- `listarColecciones()`: Lista colecciones de la base de datos "taller"
- `crearColeccion(nombre)`: Crea una nueva colección
- `renombrarColeccion(actual, nuevo)`: Renombra una colección
- `eliminarColeccion(nombre)`: Elimina una colección

**Métodos de operaciones de usuarios** (delegados a UsuarioRepositorio):
- `insertarUsuario()`, `insertarUsuarios()`, `buscarTodosUsuarios()`
- `buscarUsuarioPorId()`, `buscarUsuariosPorFiltro()`, `buscarUsuarioPorEmail()`
- `actualizarUsuario()`, `actualizarActivoUsuario()`, `eliminarUsuario()`
- `eliminarUsuariosPorFiltro()`, `contarUsuarios()`

**Métodos de operaciones de productos** (delegados a ProductoRepositorio):
- `insertarProducto()`, `insertarProductos()`, `buscarTodosProductos()`
- `buscarProductoPorId()`, `buscarProductosPorFiltro()`, `buscarProductosPorCategoria()`
- `buscarProductosPorPrecioMenor()`, `buscarProductosPorPrecioMayor()`
- `actualizarProducto()`, `actualizarStockProducto()`, `modificarStockProducto()`
- `actualizarPrecioProducto()`, `eliminarProducto()`, `eliminarProductosPorFiltro()`
- `contarProductos()`

**Métodos de operaciones de pedidos** (delegados a PedidoRepositorio):
- `insertarPedido()`, `insertarPedidos()`, `buscarTodosPedidos()`
- `buscarPedidoPorId()`, `buscarPedidosPorFiltro()`, `buscarPedidosPorUsuario()`
- `buscarPedidosPorEstado()`, `buscarPedidosNoEntregados()`
- `actualizarPedido()`, `actualizarEstadoPedido()`, `marcarPedidoEntregado()`
- `cancelarPedido()`, `eliminarPedido()`, `eliminarPedidosPorFiltro()`
- `contarPedidos()`

**Método de cierre**:
- `cerrar()`: Cierra la conexión a MongoDB

### Main.kt (Entry Point)

Punto de entrada de la aplicación que ejecuta ejemplos prácticos de todas las operaciones disponibles en el taller.

**Funcionalidades que demuestra**:
- Gestión de bases de datos (listar)
- Gestión de colecciones (crear, verificar)
- Operaciones CRUD completas de usuarios
- Operaciones CRUD completas de productos
- Operaciones CRUD completas de pedidos
- Resumen final de datos insertados
- Cierre correcto de la conexión

## Configuración

- **MongoDB**: `mongodb://localhost:27017`
- **Base de datos**: `taller`
- **Colecciones**: `usuarios`, `productos`, `pedidos`
- **Pool de conexiones**: maxPoolSize=50, minPoolSize=10

## Uso

### Compilar

```bash
./gradlew build
```

### Ejecutar Tests

```bash
./gradlew test
```

### Ejecutar Aplicación

```bash
./gradlew run
```

## Dependencias

- **KMongo**: Driver MongoDB para Kotlin (v4.11.0)
- **Kotlin Coroutines**: Para operaciones asíncronas (v1.7.3)
- **SLF4J Simple**: Para logging del driver MongoDB (v2.0.9)
- **MockK**: Para tests con mocking (v1.13.9)
- **Kotlin Test**: Framework de testing
- **Kotlin Coroutines Test**: Para testing de coroutines (v1.7.3)

## Convenciones

- Nombres en camelCase para funciones y variables
- Clases en PascalCase
- Una clase por archivo
- Data classes para modelos inmutables
- Documentación KDoc en todas las clases y métodos públicos
- Tests con estructura Given-When-Then y KDoc

## MongoDB Local (Docker)

Para ejecutar MongoDB localmente con Docker:

```bash
docker run -d --name mongodb-local -p 27017:27017 mongo:latest
```

Verificar que está funcionando:

```bash
docker ps | grep mongodb
```

## Colecciones del Taller

| Colección | Descripción | Ejemplo de documento |
|-----------|-------------|---------------------|
| **usuarios** | Datos de usuarios registrados | {"nombre": "Juan", "email": "juan@test.com", "activo": true} |
| **productos** | Catálogo de productos | {"nombre": "Laptop", "precio": 999.99, "categoria": "electrónica", "stock": 10} |
| **pedidos** | Pedidos realizados | {"usuario_id": "...", "productos": [...], "total": 1059.97, "estado": "pendiente"} |