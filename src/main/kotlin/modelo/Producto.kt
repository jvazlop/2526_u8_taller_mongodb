package modelo

import org.bson.types.ObjectId

/**
 * Representa un producto del catálogo del taller.
 *
 * @property id Identificador único del producto (generado por MongoDB)
 * @property nombre Nombre del producto
 * @property precio Precio del producto
 * @property categoria Categoría del producto (electrónica, ropa, libros, etc.)
 * @property stock Cantidad disponible en inventario
 * @property descripcion Descripción del producto (opcional)
 * @property activo Indica si el producto está disponible para venta
 */
data class Producto(
    val id: ObjectId = ObjectId(),
    val nombre: String,
    val precio: Double,
    val categoria: String,
    val stock: Int,
    val descripcion: String? = null,
    val activo: Boolean = true
)