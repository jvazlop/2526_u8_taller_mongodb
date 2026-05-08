package repositorio

import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import com.mongodb.client.result.UpdateResult
import modelo.Pedido
import modelo.ProductoCantidad
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.ObjectId

/**
 * Repositorio para operaciones CRUD de pedidos en MongoDB.
 *
 * @property coleccion Colección de MongoDB para pedidos
 */
class PedidoRepositorio(private val coleccion: MongoCollection<Document>) {

    /**
     * Inserta un nuevo pedido en la base de datos.
     *
     * @param pedido Pedido a insertar
     * @return ObjectId del documento insertado
     */
    fun insertar(pedido: Pedido): ObjectId {
        val documento = Document()
            .append("usuario_id", pedido.usuarioId)
            .append("productos", pedido.productos.map { it.toDocument() })
            .append("total", pedido.total)
            .append("estado", pedido.estado)
            .append("fecha_pedido", pedido.fechaPedido)
            .append("fecha_entrega", pedido.fechaEntrega)
        coleccion.insertOne(documento)
        return documento.getObjectId("_id")
    }

    /**
     * Inserta múltiples pedidos en la base de datos.
     *
     * @param pedidos Lista de pedidos a insertar
     * @return Lista de ObjectId de los documentos insertados
     */
    fun insertarVarios(pedidos: List<Pedido>): List<ObjectId> {
        val documentos = pedidos.map { pedido ->
            Document()
                .append("usuario_id", pedido.usuarioId)
                .append("productos", pedido.productos.map { it.toDocument() })
                .append("total", pedido.total)
                .append("estado", pedido.estado)
                .append("fecha_pedido", pedido.fechaPedido)
                .append("fecha_entrega", pedido.fechaEntrega)
        }
        val resultado = coleccion.insertMany(documentos)
        return resultado.insertedIds.values.map { it.asObjectId().value }
    }

    /**
     * Busca todos los pedidos en la colección.
     *
     * @return Lista de pedidos encontrados
     */
    fun buscarTodos(): List<Pedido> {
        return coleccion.find().map { it.toPedido() }.toList()
    }

    /**
     * Busca un pedido por su ID.
     *
     * @param id ObjectId del pedido
     * @return Pedido encontrado o null
     */
    fun buscarPorId(id: ObjectId): Pedido? {
        val documento = coleccion.find(Filters.eq("_id", id)).first()
        return documento?.toPedido()
    }

    /**
     * Busca pedidos por filtro específico.
     *
     * @param filtro Filtro de búsqueda (puede ser Document o Bson)
     * @return Lista de pedidos que cumplen el filtro
     */
    fun buscarPorFiltro(filtro: Bson): List<Pedido> {
        return coleccion.find(filtro).map { it.toPedido() }.toList()
    }

    /**
     * Busca pedidos por ID de usuario.
     *
     * @param usuarioId ID del usuario
     * @return Lista de pedidos del usuario
     */
    fun buscarPorUsuarioId(usuarioId: ObjectId): List<Pedido> {
        return buscarPorFiltro(Filters.eq("usuario_id", usuarioId))
    }

    /**
     * Busca pedidos por estado.
     *
     * @param estado Estado del pedido (pendiente, enviado, entregado, cancelado)
     * @return Lista de pedidos con ese estado
     */
    fun buscarPorEstado(estado: String): List<Pedido> {
        return buscarPorFiltro(Filters.eq("estado", estado))
    }

    /**
     * Busca pedidos no finalizados (pendiente o enviado).
     *
     * @return Lista de pedidos no entregados
     */
    fun buscarNoEntregados(): List<Pedido> {
        val filtro = Filters.or(
            Filters.eq("estado", "pendiente"),
            Filters.eq("estado", "enviado")
        )
        return buscarPorFiltro(filtro)
    }

    /**
     * Actualiza un pedido por su ID.
     *
     * @param id ObjectId del pedido
     * @param pedido Pedido con los nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizar(id: ObjectId, pedido: Pedido): Boolean {
        val actualizaciones = Updates.combine(
            Updates.set("usuario_id", pedido.usuarioId),
            Updates.set("productos", pedido.productos.map { it.toDocument() }),
            Updates.set("total", pedido.total),
            Updates.set("estado", pedido.estado),
            Updates.set("fecha_pedido", pedido.fechaPedido),
            Updates.set("fecha_entrega", pedido.fechaEntrega)
        )
        val resultado: UpdateResult = coleccion.updateOne(Filters.eq("_id", id), actualizaciones)
        return resultado.modifiedCount > 0
    }

    /**
     * Actualiza el estado de un pedido.
     *
     * @param id ObjectId del pedido
     * @param estado Nuevo estado
     * @return true si se actualizó correctamente
     */
    fun actualizarEstado(id: ObjectId, estado: String): Boolean {
        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.set("estado", estado)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Marca un pedido como entregado.
     *
     * @param id ObjectId del pedido
     * @param fechaEntrega Fecha de entrega
     * @return true si se actualizó correctamente
     */
    fun marcarEntregado(id: ObjectId, fechaEntrega: String): Boolean {
        val actualizaciones = Updates.combine(
            Updates.set("estado", "entregado"),
            Updates.set("fecha_entrega", fechaEntrega)
        )
        val resultado: UpdateResult = coleccion.updateOne(Filters.eq("_id", id), actualizaciones)
        return resultado.modifiedCount > 0
    }

    /**
     * Cancela un pedido.
     *
     * @param id ObjectId del pedido
     * @return true si se canceló correctamente
     */
    fun cancelar(id: ObjectId): Boolean {
        return actualizarEstado(id, "cancelado")
    }

    /**
     * Elimina un pedido por su ID.
     *
     * @param id ObjectId del pedido
     * @return true si se eliminó correctamente
     */
    fun eliminar(id: ObjectId): Boolean {
        val resultado = coleccion.deleteOne(Filters.eq("_id", id))
        return resultado.deletedCount > 0
    }

    /**
     * Elimina pedidos que coincidan con el filtro.
     *
     * @param filtro Filtro para identificar pedidos a eliminar
     * @return Número de documentos eliminados
     */
    fun eliminarVarios(filtro: Bson): Long {
        val resultado = coleccion.deleteMany(filtro)
        return resultado.deletedCount
    }

    /**
     * Cuenta el número de pedidos que cumplen el filtro.
     *
     * @param filtro Filtro para contar (por defecto vacío = todos)
     * @return Número de documentos
     */
    fun contar(filtro: Bson = Document()): Long {
        return coleccion.countDocuments(filtro)
    }

    /**
     * Actualiza múltiples pedidos según el filtro.
     *
     * @param filtro Filtro para identificar documentos
     * @param actualizaciones Actualizaciones a aplicar
     * @return Número de documentos modificados
     */
    fun actualizarVarios(filtro: Bson, actualizaciones: Bson): Long {
        val resultado = coleccion.updateMany(filtro, actualizaciones)
        return resultado.modifiedCount
    }

    /**
     * Actualiza o inserta un documento (upsert).
     *
     * @param filtro Filtro para buscar el documento
     * @param actualizaciones Actualizaciones a aplicar
     * @return true si se insertó o actualizó correctamente
     */
    fun upsert(filtro: Bson, actualizaciones: Bson): Boolean {
        val opciones = com.mongodb.client.model.UpdateOptions().upsert(true)
        val resultado = coleccion.updateOne(filtro, actualizaciones, opciones)
        return resultado.modifiedCount > 0 || resultado.upsertedId != null
    }

    /**
     * Busca pedidos con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir
     * @param camposExcluir Campos a excluir
     * @return Lista de pedidos con campos seleccionados
     */
    fun buscarConProyeccion(
        filtro: Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Pedido> {
        var proyeccion = Document()
        camposIncluir?.forEach { proyeccion.append(it, 1) }
        camposExcluir?.forEach { proyeccion.append(it, 0) }

        val resultados = if (proyeccion.isEmpty()) {
            coleccion.find(filtro)
        } else {
            coleccion.find(filtro).projection(proyeccion)
        }
        return resultados.map { it.toPedido() }.toList()
    }

    /**
     * Busca pedidos con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente o descendente
     * @param limite Número máximo de resultados
     * @return Lista de pedidos ordenados y limitados
     */
    fun buscarConOrdenYLimite(
        filtro: Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Pedido> {
        val resultados = coleccion.find(filtro).let { iterable ->
            if (ascendente) iterable.sort(Document(campoOrden, 1))
            else iterable.sort(Document(campoOrden, -1))
        }.let { sorted ->
            limite?.let { sorted.limit(it) } ?: sorted
        }
        return resultados.map { it.toPedido() }.toList()
    }

    /**
     * Elimina un campo de documentos usando $unset.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a eliminar
     * @return Número de documentos modificados
     */
    fun eliminarCampo(filtro: Bson, campo: String): Long {
        val resultado = coleccion.updateMany(filtro, Updates.unset(campo))
        return resultado.modifiedCount
    }

    /**
     * Multiplica un campo numérico por un valor usando $mul.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a multiplicar
     * @param multiplicador Valor por el cual multiplicar
     * @return Número de documentos modificados
     */
    fun multiplicarCampo(filtro: Bson, campo: String, multiplicador: Double): Long {
        val resultado = coleccion.updateMany(filtro, Updates.mul(campo, multiplicador))
        return resultado.modifiedCount
    }

    private fun Document.toPedido(): Pedido {
        val productosDocs = getList("productos", Document::class.java)
        val productos = productosDocs?.map { it.toProductoCantidad() } ?: emptyList()

        return Pedido(
            id = getObjectId("_id"),
            usuarioId = getObjectId("usuario_id"),
            productos = productos,
            total = getDouble("total"),
            estado = getString("estado"),
            fechaPedido = getString("fecha_pedido"),
            fechaEntrega = getString("fecha_entrega")
        )
    }

    private fun Document.toProductoCantidad(): ProductoCantidad {
        return ProductoCantidad(
            productoId = getObjectId("producto_id"),
            cantidad = getInteger("cantidad"),
            precioUnitario = getDouble("precio_unitario")
        )
    }

    private fun ProductoCantidad.toDocument(): Document {
        return Document()
            .append("producto_id", productoId)
            .append("cantidad", cantidad)
            .append("precio_unitario", precioUnitario)
    }
}