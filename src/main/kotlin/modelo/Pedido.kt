package modelo

import org.bson.types.ObjectId

/**
 * Representa un pedido realizado por un usuario.
 *
 * @property id Identificador único del pedido (generado por MongoDB)
 * @property usuarioId ID del usuario que realizó el pedido
 * @property productos Lista de productos en el pedido con cantidad
 * @property total Monto total del pedido
 * @property estado Estado del pedido (pendiente, enviado, entregado, cancelado)
 * @property fechaPedido Fecha de realización del pedido en formato ISO
 * @property fechaEntrega Fecha de entrega estimada (opcional)
 */
data class Pedido(
    val id: ObjectId = ObjectId(),
    val usuarioId: ObjectId,
    val productos: List<ProductoCantidad>,
    val total: Double,
    val estado: String = "pendiente",
    val fechaPedido: String? = null,
    val fechaEntrega: String? = null
)

/**
 * Representa un producto dentro de un pedido con su cantidad.
 *
 * @property productoId ID del producto
 * @property cantidad Cantidad solicitada
 * @property precioUnitario Precio por unidad al momento del pedido
 */
data class ProductoCantidad(
    val productoId: ObjectId,
    val cantidad: Int,
    val precioUnitario: Double
)