package repositorio

import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.model.Updates
import com.mongodb.client.result.UpdateResult
import modelo.Usuario
import org.bson.Document
import org.bson.types.ObjectId

/**
 * Repositorio para operaciones CRUD de usuarios en MongoDB.
 *
 * @property coleccion Colección de MongoDB para usuarios
 */
class UsuarioRepositorio(private val coleccion: MongoCollection<Document>) {

    /**
     * Inserta un nuevo usuario en la base de datos.
     *
     * @param usuario Usuario a insertar
     * @return ObjectId del documento insertado
     */
    fun insertar(usuario: Usuario): ObjectId {
        val documento = Document()
            .append("nombre", usuario.nombre)
            .append("email", usuario.email)
            .append("edad", usuario.edad)
            .append("fecha_registro", usuario.fechaRegistro)
            .append("activo", usuario.activo)
        coleccion.insertOne(documento)
        return documento.getObjectId("_id")
    }

    /**
     * Inserta múltiples usuarios en la base de datos.
     *
     * @param usuarios Lista de usuarios a insertar
     * @return Lista de ObjectId de los documentos insertados
     */
    fun insertarVarios(usuarios: List<Usuario>): List<ObjectId> {
        val documentos = usuarios.map { usuario ->
            Document()
                .append("nombre", usuario.nombre)
                .append("email", usuario.email)
                .append("edad", usuario.edad)
                .append("fecha_registro", usuario.fechaRegistro)
                .append("activo", usuario.activo)
        }
        val resultado = coleccion.insertMany(documentos)
        return resultado.insertedIds.values.map { it.asObjectId().value }
    }

    /**
     * Busca todos los usuarios en la colección.
     *
     * @return Lista de usuarios encontrados
     */
    fun buscarTodos(): List<Usuario> {
        return coleccion.find().map { it.toUsuario() }.toList()
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param id ObjectId del usuario
     * @return Usuario encontrado o null
     */
    fun buscarPorId(id: ObjectId): Usuario? {
        val documento = coleccion.find(Filters.eq("_id", id)).first()
        return documento?.toUsuario()
    }

    /**
     * Busca usuarios por filtro específico.
     *
     * @param filtro Filtro de búsqueda (puede ser Document o Bson)
     * @return Lista de usuarios que cumplen el filtro
     */
    fun buscarPorFiltro(filtro: org.bson.conversions.Bson): List<Usuario> {
        return coleccion.find(filtro).map { it.toUsuario() }.toList()
    }

    /**
     * Busca un usuario por email.
     *
     * @param email Email del usuario
     * @return Usuario encontrado o null
     */
    fun buscarPorEmail(email: String): Usuario? {
        val documento = coleccion.find(Filters.eq("email", email)).first()
        return documento?.toUsuario()
    }

    /**
     * Actualiza un usuario por su ID.
     *
     * @param id ObjectId del usuario
     * @param usuario Usuario con los nuevos datos
     * @return true si se actualizó correctamente
     */
    fun actualizar(id: ObjectId, usuario: Usuario): Boolean {
        val updates = mutableListOf<org.bson.conversions.Bson>()
        updates.add(Updates.set("nombre", usuario.nombre))
        updates.add(Updates.set("email", usuario.email))
        updates.add(Updates.set("activo", usuario.activo))
        usuario.edad?.let { updates.add(Updates.set("edad", it)) }
        usuario.fechaRegistro?.let { updates.add(Updates.set("fecha_registro", it)) }

        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.combine(updates)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Actualiza el campo activo de un usuario.
     *
     * @param id ObjectId del usuario
     * @param activo Nuevo estado activo
     * @return true si se actualizó correctamente
     */
    fun actualizarActivo(id: ObjectId, activo: Boolean): Boolean {
        val resultado: UpdateResult = coleccion.updateOne(
            Filters.eq("_id", id),
            Updates.set("activo", activo)
        )
        return resultado.modifiedCount > 0
    }

    /**
     * Elimina un usuario por su ID.
     *
     * @param id ObjectId del usuario
     * @return true si se eliminó correctamente
     */
    fun eliminar(id: ObjectId): Boolean {
        val resultado = coleccion.deleteOne(Filters.eq("_id", id))
        return resultado.deletedCount > 0
    }

    /**
     * Elimina usuarios que coincidan con el filtro.
     *
     * @param filtro Filtro para identificar usuarios a eliminar
     * @return Número de documentos eliminados
     */
    fun eliminarVarios(filtro: org.bson.conversions.Bson): Long {
        val resultado = coleccion.deleteMany(filtro)
        return resultado.deletedCount
    }

    /**
     * Cuenta el número de usuarios que cumplen el filtro.
     *
     * @param filtro Filtro para contar (por defecto vacío = todos)
     * @return Número de documentos
     */
    fun contar(filtro: org.bson.conversions.Bson = Document()): Long {
        return coleccion.countDocuments(filtro)
    }

    /**
     * Actualiza múltiples usuarios según el filtro.
     *
     * @param filtro Filtro para identificar documentos
     * @param actualizaciones Actualizaciones a aplicar
     * @return Número de documentos modificados
     */
    fun actualizarVarios(filtro: org.bson.conversions.Bson, actualizaciones: org.bson.conversions.Bson): Long {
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
    fun upsert(filtro: org.bson.conversions.Bson, actualizaciones: org.bson.conversions.Bson): Boolean {
        val opciones = UpdateOptions().upsert(true)
        val resultado = coleccion.updateOne(filtro, actualizaciones, opciones)
        return resultado.modifiedCount > 0 || resultado.upsertedId != null
    }

    /**
     * Busca usuarios con proyección de campos.
     *
     * @param filtro Filtro de búsqueda
     * @param camposIncluir Campos a incluir en la proyección (null para incluir todos)
     * @param camposExcluir Campos a excluir en la proyección
     * @return Lista de usuarios (solo con campos seleccionados)
     */
    fun buscarConProyeccion(
        filtro: org.bson.conversions.Bson,
        camposIncluir: List<String>? = null,
        camposExcluir: List<String>? = null
    ): List<Usuario> {
        var proyeccion = org.bson.Document()
        camposIncluir?.forEach { proyeccion.append(it, 1) }
        camposExcluir?.forEach { proyeccion.append(it, 0) }

        val resultados = if (proyeccion.isEmpty()) {
            coleccion.find(filtro)
        } else {
            coleccion.find(filtro).projection(proyeccion)
        }
        return resultados.map { it.toUsuario() }.toList()
    }

    /**
     * Busca usuarios con orden y límite.
     *
     * @param filtro Filtro de búsqueda
     * @param campoOrden Campo por el cual ordenar
     * @param ascendente Orden ascendente (true) o descendente (false)
     * @param limite Número máximo de resultados
     * @return Lista de usuarios ordenados y limitados
     */
    fun buscarConOrdenYLimite(
        filtro: org.bson.conversions.Bson,
        campoOrden: String,
        ascendente: Boolean = true,
        limite: Int? = null
    ): List<Usuario> {
        val resultados = coleccion.find(filtro).let { iterable ->
            if (ascendente) iterable.sort(org.bson.Document(campoOrden, 1))
            else iterable.sort(org.bson.Document(campoOrden, -1))
        }.let { sorted ->
            limite?.let { sorted.limit(it) } ?: sorted
        }
        return resultados.map { it.toUsuario() }.toList()
    }

    /**
     * Elimina un campo de documentos usando $unset.
     *
     * @param filtro Filtro para identificar documentos
     * @param campo Campo a eliminar
     * @return Número de documentos modificados
     */
    fun eliminarCampo(filtro: org.bson.conversions.Bson, campo: String): Long {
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
    fun multiplicarCampo(filtro: org.bson.conversions.Bson, campo: String, multiplicador: Double): Long {
        val resultado = coleccion.updateMany(filtro, Updates.mul(campo, multiplicador))
        return resultado.modifiedCount
    }

    private fun Document.toUsuario(): Usuario {
        return Usuario(
            id = getObjectId("_id"),
            nombre = getString("nombre"),
            email = getString("email"),
            edad = getInteger("edad"),
            fechaRegistro = getString("fecha_registro"),
            activo = getBoolean("activo", true)
        )
    }
}