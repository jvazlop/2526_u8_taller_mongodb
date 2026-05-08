package servicio

import conexion.MongoConnection
import modelo.Pedido
import modelo.Producto
import modelo.Usuario
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.ObjectId
import repositorio.PedidoRepositorio
import repositorio.ProductoRepositorio
import repositorio.UsuarioRepositorio

/**
 * Servicio principal del taller que coordina todas las operaciones.
 * Gestiona bases de datos, colecciones y operaciones CRUD.
 *
 * @property mongoConnection Administrador de conexión a MongoDB
 */
class TallerServicio(private val mongoConnection: MongoConnection) {

    private val usuarioRepositorio by lazy {
        UsuarioRepositorio(mongoConnection.obtenerColeccion("usuarios"))
    }

    private val productoRepositorio by lazy {
        ProductoRepositorio(mongoConnection.obtenerColeccion("productos"))
    }

    private val pedidoRepositorio by lazy {
        PedidoRepositorio(mongoConnection.obtenerColeccion("pedidos"))
    }

    /**
     * Lista todas las bases de datos disponibles.
     *
     * @return Lista de nombres de bases de datos
     */
    fun listarBasesDeDatos(): List<String> = mongoConnection.listarBasesDeDatos()

    /**
     * Elimina una base de datos completa.
     *
     * @param nombre Nombre de la base de datos a eliminar
     * @return true si se eliminó correctamente
     */
    fun eliminarBaseDatos(nombre: String): Boolean = mongoConnection.eliminarBaseDatos(nombre)

    /**
     * Lista todas las colecciones de la base de datos taller.
     *
     * @return Lista de nombres de colecciones
     */
    fun listarColecciones(): List<String> = mongoConnection.listarColecciones()

    /**
     * Crea una nueva colección en la base de datos.
     *
     * @param nombre Nombre de la colección
     * @return true si se creó correctamente
     */
    fun crearColeccion(nombre: String): Boolean = mongoConnection.crearColeccion(nombre)

    /**
     * Renombra una colección existente.
     *
     * @param nombreActual Nombre actual
     * @param nombreNuevo Nuevo nombre
     * @return true si se renombró correctamente
     */
    fun renombrarColeccion(nombreActual: String, nombreNuevo: String): Boolean =
        mongoConnection.renombrarColeccion(nombreActual, nombreNuevo)

    /**
     * Elimina una colección.
     *
     * @param nombre Nombre de la colección
     * @return true si se eliminó correctamente
     */
    fun eliminarColeccion(nombre: String): Boolean = mongoConnection.eliminarColeccion(nombre)

    // ==================== OPERACIONES USUARIOS ====================

    /**
     * Inserta un nuevo usuario.
     *
     * @param usuario Usuario a insertar
     * @return ObjectId del usuario insertado
     */
    fun insertarUsuario(usuario: Usuario): ObjectId = usuarioRepositorio.insertar(usuario)

    /**
     * Inserta múltiples usuarios.
     *
     * @param usuarios Lista de usuarios
     * @return Lista de ObjectIds
     */
    fun insertarUsuarios(usuarios: List<Usuario>): List<ObjectId> =
        usuarioRepositorio.insertarVarios(usuarios)

    /**
     * Busca todos los usuarios.
     *
     * @return Lista de usuarios
     */
    fun buscarTodosUsuarios(): List<Usuario> = usuarioRepositorio.buscarTodos()

    /**
     * Busca un usuario por ID.
     *
     * @param id ObjectId del usuario
     * @return Usuario encontrado o null
     */
    fun buscarUsuarioPorId(id: ObjectId): Usuario? = usuarioRepositorio.buscarPorId(id)

    /**
     * Busca usuarios por filtro.
     *
     * @param filtro Filtro de búsqueda
     * @return Lista de usuarios
     */
    fun buscarUsuariosPorFiltro(filtro: Bson): List<Usuario> =
        usuarioRepositorio.buscarPorFiltro(filtro)

    /**
     * Busca un usuario por email.
     *
     * @param email Email del usuario
     * @return Usuario encontrado o null
     */
    fun buscarUsuarioPorEmail(email: String): Usuario? =
        usuarioRepositorio.buscarPorEmail(email)

    /**
     * Actualiza un usuario.
     *
     * @param id ObjectId del usuario
     * @param usuario Nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizarUsuario(id: ObjectId, usuario: Usuario): Boolean =
        usuarioRepositorio.actualizar(id, usuario)

    /**
     * Activa o desactiva un usuario.
     *
     * @param id ObjectId del usuario
     * @param activo Estado activo
     * @return true si se actualizó correctamente
     */
    fun actualizarActivoUsuario(id: ObjectId, activo: Boolean): Boolean =
        usuarioRepositorio.actualizarActivo(id, activo)

    /**
     * Elimina un usuario.
     *
     * @param id ObjectId del usuario
     * @return true si se eliminó correctamente
     */
    fun eliminarUsuario(id: ObjectId): Boolean = usuarioRepositorio.eliminar(id)

    /**
     * Elimina usuarios por filtro.
     *
     * @param filtro Filtro de eliminación
     * @return Número de usuarios eliminados
     */
    fun eliminarUsuariosPorFiltro(filtro: Bson): Long =
        usuarioRepositorio.eliminarVarios(filtro)

    /**
     * Cuenta usuarios.
     *
     * @param filtro Filtro (opcional)
     * @return Número de usuarios
     */
    fun contarUsuarios(filtro: Bson = Document()): Long =
        usuarioRepositorio.contar(filtro)

    /**
     * Actualiza o inserta un usuario (upsert).
     *
     * @param filtro Filtro para buscar
     * @param actualizaciones Actualizaciones a aplicar
     * @return true si se insertó o actualizó correctamente
     */
    fun upsertUsuario(filtro: Bson, actualizaciones: Bson): Boolean =
        usuarioRepositorio.upsert(filtro, actualizaciones)

    /**
     * Busca usuarios con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir
     * @param camposExcluir Campos a excluir
     * @return Lista de usuarios con campos seleccionados
     */
    fun buscarUsuariosConProyeccion(
        filtro: Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Usuario> = usuarioRepositorio.buscarConProyeccion(filtro, camposIncluir, camposExcluir)

    /**
     * Busca usuarios con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente o descendente
     * @param limite Número máximo de resultados
     * @return Lista de usuarios ordenados y limitados
     */
    fun buscarUsuariosConOrdenYLimite(
        filtro: Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Usuario> = usuarioRepositorio.buscarConOrdenYLimite(filtro, campoOrden, ascendente, limite)

    /**
     * Elimina un campo de usuarios.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a eliminar
     * @return Número de documentos modificados
     */
    fun eliminarCampoUsuario(filtro: Bson, campo: String): Long =
        usuarioRepositorio.eliminarCampo(filtro, campo)

    /**
     * Multiplica un campo numérico de usuarios.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a multiplicar
     * @param multiplicador Valor por el cual multiplicar
     * @return Número de documentos modificados
     */
    fun multiplicarCampoUsuario(filtro: Bson, campo: String, multiplicador: Double): Long =
        usuarioRepositorio.multiplicarCampo(filtro, campo, multiplicador)

    // ==================== OPERACIONES PRODUCTOS ====================

    /**
     * Inserta un nuevo producto.
     *
     * @param producto Producto a insertar
     * @return ObjectId del producto insertado
     */
    fun insertarProducto(producto: Producto): ObjectId = productoRepositorio.insertar(producto)

    /**
     * Inserta múltiples productos.
     *
     * @param productos Lista de productos
     * @return Lista de ObjectIds
     */
    fun insertarProductos(productos: List<Producto>): List<ObjectId> =
        productoRepositorio.insertarVarios(productos)

    /**
     * Busca todos los productos.
     *
     * @return Lista de productos
     */
    fun buscarTodosProductos(): List<Producto> = productoRepositorio.buscarTodos()

    /**
     * Busca un producto por ID.
     *
     * @param id ObjectId del producto
     * @return Producto encontrado o null
     */
    fun buscarProductoPorId(id: ObjectId): Producto? = productoRepositorio.buscarPorId(id)

    /**
     * Busca productos por filtro.
     *
     * @param filtro Filtro de búsqueda
     * @return Lista de productos
     */
    fun buscarProductosPorFiltro(filtro: Bson): List<Producto> =
        productoRepositorio.buscarPorFiltro(filtro)

    /**
     * Busca productos por categoría.
     *
     * @param categoria Categoría a buscar
     * @return Lista de productos
     */
    fun buscarProductosPorCategoria(categoria: String): List<Producto> =
        productoRepositorio.buscarPorCategoria(categoria)

    /**
     * Busca productos por precio (menor que).
     *
     * @param precio Precio máximo
     * @return Lista de productos
     */
    fun buscarProductosPorPrecioMenor(precio: Double): List<Producto> =
        productoRepositorio.buscarPorPrecioMenor(precio)

    /**
     * Busca productos por precio (mayor que).
     *
     * @param precio Precio mínimo
     * @return Lista de productos
     */
    fun buscarProductosPorPrecioMayor(precio: Double): List<Producto> =
        productoRepositorio.buscarPorPrecioMayor(precio)

    /**
     * Actualiza un producto.
     *
     * @param id ObjectId del producto
     * @param producto Nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizarProducto(id: ObjectId, producto: Producto): Boolean =
        productoRepositorio.actualizar(id, producto)

    /**
     * Actualiza el stock de un producto.
     *
     * @param id ObjectId del producto
     * @param stock Nuevo stock
     * @return true si se actualizó correctamente
     */
    fun actualizarStockProducto(id: ObjectId, stock: Int): Boolean =
        productoRepositorio.actualizarStock(id, stock)

    /**
     * Modifica el stock (incrementa/decrementa).
     *
     * @param id ObjectId del producto
     * @param cantidad Cantidad a modificar
     * @return true si se actualizó correctamente
     */
    fun modificarStockProducto(id: ObjectId, cantidad: Int): Boolean =
        productoRepositorio.modificarStock(id, cantidad)

    /**
     * Actualiza el precio de un producto.
     *
     * @param id ObjectId del producto
     * @param precio Nuevo precio
     * @return true si se actualizó correctamente
     */
    fun actualizarPrecioProducto(id: ObjectId, precio: Double): Boolean =
        productoRepositorio.actualizarPrecio(id, precio)

    /**
     * Elimina un producto.
     *
     * @param id ObjectId del producto
     * @return true si se eliminó correctamente
     */
    fun eliminarProducto(id: ObjectId): Boolean = productoRepositorio.eliminar(id)

    /**
     * Elimina productos por filtro.
     *
     * @param filtro Filtro de eliminación
     * @return Número de productos eliminados
     */
    fun eliminarProductosPorFiltro(filtro: Bson): Long =
        productoRepositorio.eliminarVarios(filtro)

    /**
     * Cuenta productos.
     *
     * @param filtro Filtro (opcional)
     * @return Número de productos
     */
    fun contarProductos(filtro: Bson = Document()): Long =
        productoRepositorio.contar(filtro)

    /**
     * Actualiza o inserta un producto (upsert).
     *
     * @param filtro Filtro para buscar
     * @param actualizaciones Actualizaciones a aplicar
     * @return true si se insertó o actualizó correctamente
     */
    fun upsertProducto(filtro: Bson, actualizaciones: Bson): Boolean =
        productoRepositorio.upsert(filtro, actualizaciones)

    /**
     * Busca productos con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir
     * @param camposExcluir Campos a excluir
     * @return Lista de productos con campos seleccionados
     */
    fun buscarProductosConProyeccion(
        filtro: Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Producto> = productoRepositorio.buscarConProyeccion(filtro, camposIncluir, camposExcluir)

    /**
     * Busca productos con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente o descendente
     * @param limite Número máximo de resultados
     * @return Lista de productos ordenados y limitados
     */
    fun buscarProductosConOrdenYLimite(
        filtro: Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Producto> = productoRepositorio.buscarConOrdenYLimite(filtro, campoOrden, ascendente, limite)

    /**
     * Elimina un campo de productos.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a eliminar
     * @return Número de documentos modificados
     */
    fun eliminarCampoProducto(filtro: Bson, campo: String): Long =
        productoRepositorio.eliminarCampo(filtro, campo)

    /**
     * Multiplica un campo numérico de productos.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a multiplicar
     * @param multiplicador Valor por el cual multiplicar
     * @return Número de documentos modificados
     */
    fun multiplicarCampoProducto(filtro: Bson, campo: String, multiplicador: Double): Long =
        productoRepositorio.multiplicarCampo(filtro, campo, multiplicador)

    // ==================== OPERACIONES PEDIDOS ====================

    /**
     * Inserta un nuevo pedido.
     *
     * @param pedido Pedido a insertar
     * @return ObjectId del pedido insertado
     */
    fun insertarPedido(pedido: Pedido): ObjectId = pedidoRepositorio.insertar(pedido)

    /**
     * Inserta múltiples pedidos.
     *
     * @param pedidos Lista de pedidos
     * @return Lista de ObjectIds
     */
    fun insertarPedidos(pedidos: List<Pedido>): List<ObjectId> =
        pedidoRepositorio.insertarVarios(pedidos)

    /**
     * Busca todos los pedidos.
     *
     * @return Lista de pedidos
     */
    fun buscarTodosPedidos(): List<Pedido> = pedidoRepositorio.buscarTodos()

    /**
     * Busca un pedido por ID.
     *
     * @param id ObjectId del pedido
     * @return Pedido encontrado o null
     */
    fun buscarPedidoPorId(id: ObjectId): Pedido? = pedidoRepositorio.buscarPorId(id)

    /**
     * Busca pedidos por filtro.
     *
     * @param filtro Filtro de búsqueda
     * @return Lista de pedidos
     */
    fun buscarPedidosPorFiltro(filtro: Bson): List<Pedido> =
        pedidoRepositorio.buscarPorFiltro(filtro)

    /**
     * Busca pedidos por usuario.
     *
     * @param usuarioId ID del usuario
     * @return Lista de pedidos
     */
    fun buscarPedidosPorUsuario(usuarioId: ObjectId): List<Pedido> =
        pedidoRepositorio.buscarPorUsuarioId(usuarioId)

    /**
     * Busca pedidos por estado.
     *
     * @param estado Estado del pedido
     * @return Lista de pedidos
     */
    fun buscarPedidosPorEstado(estado: String): List<Pedido> =
        pedidoRepositorio.buscarPorEstado(estado)

    /**
     * Busca pedidos no entregados.
     *
     * @return Lista de pedidos pendientes
     */
    fun buscarPedidosNoEntregados(): List<Pedido> = pedidoRepositorio.buscarNoEntregados()

    /**
     * Actualiza un pedido.
     *
     * @param id ObjectId del pedido
     * @param pedido Nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizarPedido(id: ObjectId, pedido: Pedido): Boolean =
        pedidoRepositorio.actualizar(id, pedido)

    /**
     * Actualiza el estado de un pedido.
     *
     * @param id ObjectId del pedido
     * @param estado Nuevo estado
     * @return true si se actualizó correctamente
     */
    fun actualizarEstadoPedido(id: ObjectId, estado: String): Boolean =
        pedidoRepositorio.actualizarEstado(id, estado)

    /**
     * Marca un pedido como entregado.
     *
     * @param id ObjectId del pedido
     * @param fechaEntrega Fecha de entrega
     * @return true si se actualizó correctamente
     */
    fun marcarPedidoEntregado(id: ObjectId, fechaEntrega: String): Boolean =
        pedidoRepositorio.marcarEntregado(id, fechaEntrega)

    /**
     * Cancela un pedido.
     *
     * @param id ObjectId del pedido
     * @return true si se canceló correctamente
     */
    fun cancelarPedido(id: ObjectId): Boolean = pedidoRepositorio.cancelar(id)

    /**
     * Elimina un pedido.
     *
     * @param id ObjectId del pedido
     * @return true si se eliminó correctamente
     */
    fun eliminarPedido(id: ObjectId): Boolean = pedidoRepositorio.eliminar(id)

    /**
     * Elimina pedidos por filtro.
     *
     * @param filtro Filtro de eliminación
     * @return Número de pedidos eliminados
     */
    fun eliminarPedidosPorFiltro(filtro: Bson): Long =
        pedidoRepositorio.eliminarVarios(filtro)

    /**
     * Cuenta pedidos.
     *
     * @param filtro Filtro (opcional)
     * @return Número de pedidos
     */
    fun contarPedidos(filtro: Bson = Document()): Long =
        pedidoRepositorio.contar(filtro)

    /**
     * Actualiza o inserta un pedido (upsert).
     *
     * @param filtro Filtro para buscar
     * @param actualizaciones Actualizaciones a aplicar
     * @return true si se insertó o actualizó correctamente
     */
    fun upsertPedido(filtro: Bson, actualizaciones: Bson): Boolean =
        pedidoRepositorio.upsert(filtro, actualizaciones)

    /**
     * Busca pedidos con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir
     * @param camposExcluir Campos a excluir
     * @return Lista de pedidos con campos seleccionados
     */
    fun buscarPedidosConProyeccion(
        filtro: Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Pedido> = pedidoRepositorio.buscarConProyeccion(filtro, camposIncluir, camposExcluir)

    /**
     * Busca pedidos con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente o descendente
     * @param limite Número máximo de resultados
     * @return Lista de pedidos ordenados y limitados
     */
    fun buscarPedidosConOrdenYLimite(
        filtro: Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Pedido> = pedidoRepositorio.buscarConOrdenYLimite(filtro, campoOrden, ascendente, limite)

    /**
     * Elimina un campo de pedidos.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a eliminar
     * @return Número de documentos modificados
     */
    fun eliminarCampoPedido(filtro: Bson, campo: String): Long =
        pedidoRepositorio.eliminarCampo(filtro, campo)

    /**
     * Multiplica un campo numérico de pedidos.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a multiplicar
     * @param multiplicador Valor por el cual multiplicar
     * @return Número de documentos modificados
     */
    fun multiplicarCampoPedido(filtro: Bson, campo: String, multiplicador: Double): Long =
        pedidoRepositorio.multiplicarCampo(filtro, campo, multiplicador)

    /**
     * Cierra la conexión a MongoDB.
     */
    fun cerrar() = mongoConnection.cerrar()
}