package repositorio

import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.model.Updates
import com.mongodb.client.result.UpdateResult
import modelo.Producto
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.ObjectId

/**
 * Repositorio para operaciones CRUD de productos en MongoDB.
 *
 * @property coleccion Colección de MongoDB para productos
 */
class ProductoRepositorio(private val coleccion: MongoCollection<Document>) {

    /**
     * Inserta un nuevo producto en la base de datos.
     *
     * @param producto Producto a insertar
     * @return ObjectId del documento insertado
     */
    fun insertar(producto: Producto): ObjectId {
        val documento = Document()
            .append("nombre", producto.nombre)
            .append("precio", producto.precio)
            .append("categoria", producto.categoria)
            .append("stock", producto.stock)
            .append("descripcion", producto.descripcion)
            .append("activo", producto.activo)
        coleccion.insertOne(documento)
        return documento.getObjectId("_id")
    }

    /**
     * Inserta múltiples productos en la base de datos.
     *
     * @param productos Lista de productos a insertar
     * @return Lista de ObjectId de los documentos insertados
     */
    fun insertarVarios(productos: List<Producto>): List<ObjectId> {
        val documentos = productos.map { producto ->
            Document()
                .append("nombre", producto.nombre)
                .append("precio", producto.precio)
                .append("categoria", producto.categoria)
                .append("stock", producto.stock)
                .append("descripcion", producto.descripcion)
                .append("activo", producto.activo)
        }
        val resultado = coleccion.insertMany(documentos)
        return resultado.insertedIds.values.map { it.asObjectId().value }
    }

    /**
     * Busca todos los productos en la colección.
     *
     * @return Lista de productos encontrados
     */
    fun buscarTodos(): List<Producto> {
        return coleccion.find().map { it.toProducto() }.toList()
    }

    /**
     * Busca un producto por su ID.
     *
     * @param id ObjectId del producto
     * @return Producto encontrado o null
     */
    fun buscarPorId(id: ObjectId): Producto? {
        val documento = coleccion.find(Filters.eq("_id", id)).first()
        return documento?.toProducto()
    }

    /**
     * Busca productos por filtro específico.
     *
     * @param filtro Filtro de búsqueda (puede ser Document o Bson)
     * @return Lista de productos que cumplen el filtro
     */
    fun buscarPorFiltro(filtro: Bson): List<Producto> {
        return coleccion.find(filtro).map { it.toProducto() }.toList()
    }

    /**
     * Busca productos por categoría.
     *
     * @param categoria Categoría a buscar
     * @return Lista de productos de esa categoría
     */
    fun buscarPorCategoria(categoria: String): List<Producto> {
        return buscarPorFiltro(Filters.eq("categoria", categoria))
    }

    /**
     * Busca productos con precio menor al especificado.
     *
     * @param precio Precio máximo
     * @return Lista de productos con precio menor
     */
    fun buscarPorPrecioMenor(precio: Double): List<Producto> {
        return buscarPorFiltro(Filters.lt("precio", precio))
    }

    /**
     * Busca productos con precio mayor al especificado.
     *
     * @param precio Precio mínimo
     * @return Lista de productos con precio mayor
     */
    fun buscarPorPrecioMayor(precio: Double): List<Producto> {
        return buscarPorFiltro(Filters.gt("precio", precio))
    }

    /**
     * Actualiza un producto por su ID.
     *
     * @param id ObjectId del producto
     * @param producto Producto con los nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizar(id: ObjectId, producto: Producto): Boolean {
        val actualizaciones = Updates.combine(
            Updates.set("nombre", producto.nombre),
            Updates.set("precio", producto.precio),
            Updates.set("categoria", producto.categoria),
            Updates.set("stock", producto.stock),
            Updates.set("descripcion", producto.descripcion),
            Updates.set("activo", producto.activo)
        )
        val resultado: UpdateResult = coleccion.updateOne(Filters.eq("_id", id), actualizaciones)
        return resultado.modifiedCount > 0
    }

    /**
     * Actualiza el stock de un producto.
     *
     * @param id ObjectId del producto
     * @param stock Nuevo valor de stock
     * @return true si se actualizó correctamente
     */
    fun actualizarStock(id: ObjectId, stock: Int): Boolean {
        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.set("stock", stock)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Incrementa o decrementa el stock de un producto.
     *
     * @param id ObjectId del producto
     * @param cantidad Cantidad a incrementar (negativo para decrementar)
     * @return true si se actualizó correctamente
     */
    fun modificarStock(id: ObjectId, cantidad: Int): Boolean {
        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.inc("stock", cantidad)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Actualiza el precio de un producto.
     *
     * @param id ObjectId del producto
     * @param precio Nuevo precio
     * @return true si se actualizó correctamente
     */
    fun actualizarPrecio(id: ObjectId, precio: Double): Boolean {
        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.set("precio", precio)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Elimina un producto por su ID.
     *
     * @param id ObjectId del producto
     * @return true si se eliminó correctamente
     */
    fun eliminar(id: ObjectId): Boolean {
        val resultado = coleccion.deleteOne(Filters.eq("_id", id))
        return resultado.deletedCount > 0
    }

    /**
     * Elimina productos que coincidan con el filtro.
     *
     * @param filtro Filtro para identificar productos a eliminar
     * @return Número de documentos eliminados
     */
    fun eliminarVarios(filtro: Bson): Long {
        val resultado = coleccion.deleteMany(filtro)
        return resultado.deletedCount
    }

    /**
     * Cuenta el número de productos que cumplen el filtro.
     *
     * @param filtro Filtro para contar (por defecto vacío = todos)
     * @return Número de documentos
     */
    fun contar(filtro: Bson = Document()): Long {
        return coleccion.countDocuments(filtro)
    }

    /**
     * Actualiza múltiples productos según el filtro.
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
        val opciones = UpdateOptions().upsert(true)
        val resultado = coleccion.updateOne(filtro, actualizaciones, opciones)
        return resultado.modifiedCount > 0 || resultado.upsertedId != null
    }

    /**
     * Busca productos con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir en la proyección
     * @param camposExcluir Campos a excluir en la proyección
     * @return Lista de productos con campos seleccionados
     */
    fun buscarConProyeccion(
        filtro: Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Producto> {
        var proyeccion = Document()
        camposIncluir?.forEach { proyeccion.append(it, 1) }
        camposExcluir?.forEach { proyeccion.append(it, 0) }

        val resultados = if (proyeccion.isEmpty()) {
            coleccion.find(filtro)
        } else {
            coleccion.find(filtro).projection(proyeccion)
        }
        return resultados.map { it.toProducto() }.toList()
    }

    /**
     * Busca productos con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente o descendente
     * @param limite Número máximo de resultados
     * @return Lista de productos ordenados y limitados
     */
    fun buscarConOrdenYLimite(
        filtro: Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Producto> {
        val resultados = coleccion.find(filtro).let { iterable ->
            if (ascendente) iterable.sort(Document(campoOrden, 1))
            else iterable.sort(Document(campoOrden, -1))
        }.let { sorted ->
            limite?.let { sorted.limit(it) } ?: sorted
        }
        return resultados.map { it.toProducto() }.toList()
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

    private fun Document.toProducto(): Producto {
        return Producto(
            id = getObjectId("_id"),
            nombre = getString("nombre"),
            precio = getDouble("precio"),
            categoria = getString("categoria"),
            stock = getInteger("stock"),
            descripcion = getString("descripcion"),
            activo = getBoolean("activo", true)
        )
    }
}