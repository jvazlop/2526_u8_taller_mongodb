package conexion

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoDatabase
import com.mongodb.client.MongoCollection
import org.bson.Document
import org.litote.kmongo.KMongo

/**
 * Administrador de conexión a MongoDB.
 * Proporciona acceso a la base de datos del taller con pool de conexiones.
 *
 * @property connectionString URI de conexión a MongoDB
 * @property databaseName Nombre de la base de datos
 * @property maxPoolSize Tamaño máximo del pool de conexiones
 * @property minPoolSize Tamaño mínimo del pool de conexiones
 */
class MongoConnection(
    private val connectionString: String = "mongodb://localhost:27017",
    private val databaseName: String = "taller",
    private val maxPoolSize: Int = 50,
    private val minPoolSize: Int = 10
) {
    private val client: MongoClient by lazy {
        KMongo.createClient(connectionString)
    }

    private val _database: MongoDatabase by lazy {
        client.getDatabase(databaseName)
    }

    /**
     * Obtiene la base de datos del taller.
     *
     * @return Instancia de MongoDatabase
     */
    fun obtenerBaseDatos(): MongoDatabase = _database

    /**
     * Lista todas las bases de datos disponibles en el servidor.
     *
     * @return Lista de nombres de bases de datos
     */
    fun listarBasesDeDatos(): List<String> {
        return client.listDatabaseNames().toList()
    }

    /**
     * Elimina una base de datos completa.
     *
     * @param nombreBaseDatos Nombre de la base de datos a eliminar
     * @return true si se eliminó correctamente
     */
    fun eliminarBaseDatos(nombreBaseDatos: String): Boolean {
        client.getDatabase(nombreBaseDatos).drop()
        return true
    }

    /**
     * Obtiene una colección específica de la base de datos.
     *
     * @param nombreColeccion Nombre de la colección
     * @return Instancia de MongoCollection de Document
     */
    fun obtenerColeccion(nombreColeccion: String): MongoCollection<Document> {
        return _database.getCollection(nombreColeccion)
    }

    /**
     * Lista todas las colecciones de la base de datos del taller.
     *
     * @return Lista de nombres de colecciones
     */
    fun listarColecciones(): List<String> {
        return _database.listCollectionNames().toList()
    }

    /**
     * Crea una nueva colección en la base de datos.
     *
     * @param nombreColeccion Nombre de la colección a crear
     * @return true si se creó correctamente
     */
    fun crearColeccion(nombreColeccion: String): Boolean {
        _database.createCollection(nombreColeccion)
        return true
    }

    /**
     * Renombra una colección existente usando comando de MongoDB.
     *
     * @param nombreActual Nombre actual de la colección
     * @param nombreNuevo Nuevo nombre para la colección
     * @return true si se renombró correctamente
     */
    fun renombrarColeccion(nombreActual: String, nombreNuevo: String): Boolean {
        val comando = Document("renameCollection", "$databaseName.$nombreActual")
            .append("to", "$databaseName.$nombreNuevo")
        client.getDatabase("admin").runCommand(comando)
        return true
    }

    /**
     * Elimina una colección de la base de datos.
     *
     * @param nombreColeccion Nombre de la colección a eliminar
     * @return true si se eliminó correctamente
     */
    fun eliminarColeccion(nombreColeccion: String): Boolean {
        val coleccion = _database.getCollection(nombreColeccion)
        coleccion.drop()
        return true
    }

    /**
     * Cierra la conexión al servidor MongoDB.
     */
    fun cerrar() {
        client.close()
    }
}