package org.example

import conexion.MongoConnection
import modelo.Pedido
import modelo.Producto
import modelo.ProductoCantidad
import modelo.Usuario
import servicio.TallerServicio
import org.bson.types.ObjectId
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Punto de entrada del Taller MongoDB con Kotlin.
 * Ejecuta ejemplos de todas las operaciones CRUD.
 */
fun main() {
    println("===========================================")
    println("  Taller MongoDB - Kotlin")
    println("===========================================\n")

    val mongoConnection = MongoConnection()
    val taller = TallerServicio(mongoConnection)

    try {
        println("--- GESTION DE BASES DE DATOS ---\n")

        // Listar bases de datos
        val basesDeDatos = taller.listarBasesDeDatos()
        println("Bases de datos disponibles: $basesDeDatos")

        // Listar colecciones
        val colecciones = taller.listarColecciones()
        println("Colecciones en 'taller': $colecciones\n")

        println("--- GESTION DE COLECCIONES ---\n")

        // Verificar si las colecciones existen, si no crearlas
        val coleccionesNecesarias = listOf("usuarios", "productos", "pedidos")
        coleccionesNecesarias.forEach { col ->
            if (!colecciones.contains(col)) {
                taller.crearColeccion(col)
                println("Colección '$col' creada")
            }
        }
        println("Colecciones actualizadas: ${taller.listarColecciones()}\n")

        println("--- OPERACIONES USUARIOS ---\n")

        // Insertar usuarios
        val usuario1 = Usuario(
            nombre = "Juan Pérez",
            email = "juan@example.com",
            edad = 28,
            fechaRegistro = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
            activo = true
        )
        val usuarioId1 = taller.insertarUsuario(usuario1)
        println("Usuario insertado con ID: $usuarioId1")

        val usuario2 = Usuario(
            nombre = "María García",
            email = "maria@example.com",
            edad = 32,
            fechaRegistro = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
            activo = true
        )
        val usuarioId2 = taller.insertarUsuario(usuario2)
        println("Usuario insertado con ID: $usuarioId2")

        // Insertar varios usuarios
        val usuarios = listOf(
            Usuario(nombre = "Carlos López", email = "carlos@example.com", edad = 25),
            Usuario(nombre = "Ana Martínez", email = "ana@example.com", edad = 30)
        )
        val idsUsuarios = taller.insertarUsuarios(usuarios)
        println("Usuarios insertados: ${idsUsuarios.size}\n")

        // Buscar todos los usuarios
        val todosUsuarios = taller.buscarTodosUsuarios()
        println("Total usuarios: ${todosUsuarios.size}")
        todosUsuarios.forEach { println("  - ${it.nombre} (${it.email})") }

        // Buscar por email
        val usuarioPorEmail = taller.buscarUsuarioPorEmail("juan@example.com")
        println("\nUsuario por email: ${usuarioPorEmail?.nombre}")

        // Actualizar usuario
        val usuarioActualizado = usuario1.copy(nombre = "Juan Pérez Actualizado")
        taller.actualizarUsuario(usuarioId1, usuarioActualizado)
        println("Usuario actualizado\n")

        // Contar usuarios
        println("Total usuarios en BD: ${taller.contarUsuarios()}\n")

        println("--- OPERACIONES PRODUCTOS ---\n")

        // Insertar productos
        val producto1 = Producto(
            nombre = "Laptop",
            precio = 999.99,
            categoria = "electrónica",
            stock = 10,
            descripcion = "Laptop de alta gama",
            activo = true
        )
        val productoId1 = taller.insertarProducto(producto1)
        println("Producto insertado: ${producto1.nombre}")

        val producto2 = Producto(
            nombre = "Mouse",
            precio = 29.99,
            categoria = "electrónica",
            stock = 50,
            activo = true
        )
        val productoId2 = taller.insertarProducto(producto2)
        println("Producto insertado: ${producto2.nombre}")

        // Insertar varios productos
        val productos = listOf(
            Producto(nombre = "Teclado", precio = 49.99, categoria = "electrónica", stock = 30),
            Producto(nombre = "Monitor", precio = 299.99, categoria = "electrónica", stock = 15),
            Producto(nombre = "Libro Kotlin", precio = 34.95, categoria = "libros", stock = 100),
            Producto(nombre = "Camiseta", precio = 19.99, categoria = "ropa", stock = 200)
        )
        val idsProductos = taller.insertarProductos(productos)
        println("Productos insertados: ${idsProductos.size}\n")

        // Buscar todos los productos
        val todosProductos = taller.buscarTodosProductos()
        println("Total productos: ${todosProductos.size}")
        todosProductos.forEach { println("  - ${it.nombre}: \$${it.precio} (${it.categoria})") }

        // Buscar por categoría
        val productosElectronica = taller.buscarProductosPorCategoria("electrónica")
        println("\nProductos de electrónica: ${productosElectronica.size}")

        // Buscar por precio
        val productosBaratos = taller.buscarProductosPorPrecioMenor(50.0)
        println("Productos menores a \$50: ${productosBaratos.size}\n")

        // Actualizar stock
        taller.modificarStockProducto(productoId1, -1)
        println("Stock de laptop reducido a: ${taller.buscarProductoPorId(productoId1)?.stock}\n")

        // Contar productos
        println("Total productos en BD: ${taller.contarProductos()}\n")

        println("--- OPERACIONES PEDIDOS ---\n")

        // Crear un pedido
        val pedido1 = Pedido(
            usuarioId = usuarioId1,
            productos = listOf(
                ProductoCantidad(productoId = productoId1, cantidad = 1, precioUnitario = 999.99),
                ProductoCantidad(productoId = productoId2, cantidad = 2, precioUnitario = 29.99)
            ),
            total = 1059.97,
            estado = "pendiente",
            fechaPedido = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
        val pedidoId1 = taller.insertarPedido(pedido1)
        println("Pedido creado con ID: $pedidoId1")

        // Crear otro pedido
        val pedido2 = Pedido(
            usuarioId = usuarioId2,
            productos = listOf(
                ProductoCantidad(productoId = productoId2, cantidad = 1, precioUnitario = 29.99)
            ),
            total = 29.99,
            estado = "enviado",
            fechaPedido = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
        val pedidoId2 = taller.insertarPedido(pedido2)
        println("Pedido creado con ID: $pedidoId2\n")

        // Buscar todos los pedidos
        val todosPedidos = taller.buscarTodosPedidos()
        println("Total pedidos: ${todosPedidos.size}")
        todosPedidos.forEach { println("  - Pedido ${it.id}: \$${it.total} (${it.estado})") }

        // Buscar por estado
        val pedidosPendientes = taller.buscarPedidosPorEstado("pendiente")
        println("\nPedidos pendientes: ${pedidosPendientes.size}")

        // Buscar no entregados
        val pedidosNoEntregados = taller.buscarPedidosNoEntregados()
        println("Pedidos no entregados: ${pedidosNoEntregados.size}\n")

        // Marcar pedido como entregado
        taller.marcarPedidoEntregado(
            pedidoId1,
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
        println("Pedido $pedidoId1 marcado como entregado")

        // Cancelar pedido
        taller.cancelarPedido(pedidoId2)
        println("Pedido $pedidoId2 cancelado\n")

        // Contar pedidos
        println("Total pedidos en BD: ${taller.contarPedidos()}\n")

        println("--- RESUMEN FINAL ---\n")
        println("Usuarios: ${taller.contarUsuarios()}")
        println("Productos: ${taller.contarProductos()}")
        println("Pedidos: ${taller.contarPedidos()}")
        println("Colecciones: ${taller.listarColecciones()}")

    } catch (e: Exception) {
        println("Error: ${e.message}")
        e.printStackTrace()
    } finally {
        println("\n--- CERRANDO CONEXION ---\n")
        taller.cerrar()
        println("Conexión cerrada correctamente")
    }
}