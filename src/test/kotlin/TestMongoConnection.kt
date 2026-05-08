package test

import conexion.MongoConnection
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Disabled

/**
 * Tests para MongoConnection.
 *
 * Given: Configuración de conexión a MongoDB
 * When: Se crea una instancia de MongoConnection
 * Then: La conexión se establece correctamente y los métodos funcionan
 */
class TestMongoConnection {

    /**
     * Given: Servidor MongoDB disponible en localhost:27017
     * When: Se crea una instancia de MongoConnection
     * Then: La instancia se crea sin errores
     */
    @Test
    fun `deberia crear instancia de conexion exitosamente`() {
        val mongoConnection = MongoConnection()
        assertNotNull(mongoConnection)
        mongoConnection.cerrar()
    }

    /**
     * Given: Conexión a MongoDB establecida
     * When: Se llama a obtenerBaseDatos
     * Then: Retorna una instancia de MongoDatabase no nula
     */
    @Test
    fun `deberia obtener base de datos exitosamente`() {
        val mongoConnection = MongoConnection()
        val database = mongoConnection.obtenerBaseDatos()
        assertNotNull(database)
        mongoConnection.cerrar()
    }

    /**
     * Given: Conexión a MongoDB establecida
     * When: Se llama a listarBasesDeDatos
     * Then: Retorna una lista con los nombres de las bases de datos
     */
    @Test
    fun `deberia listar bases de datos`() {
        val mongoConnection = MongoConnection()
        val databases = mongoConnection.listarBasesDeDatos()
        assertTrue(databases.isNotEmpty())
        mongoConnection.cerrar()
    }

    /**
     * Given: Base de datos 'taller' seleccionada
     * When: Se llama a listarColecciones
     * Then: Retorna la lista de colecciones de la base de datos
     */
    @Test
    fun `deberia listar colecciones de la base de datos`() {
        val mongoConnection = MongoConnection()
        val colecciones = mongoConnection.listarColecciones()
        assertNotNull(colecciones)
        mongoConnection.cerrar()
    }

    /**
     * Given: Conexión activa a MongoDB
     * When: Se crea una colección con nombre único
     * Then: La colección se crea correctamente
     */
    @Test
    fun `deberia crear coleccion exitosamente`() {
        val mongoConnection = MongoConnection()
        val nombreColeccion = "test_${System.currentTimeMillis()}"
        val resultado = mongoConnection.crearColeccion(nombreColeccion)
        assertTrue(resultado)
        mongoConnection.eliminarColeccion(nombreColeccion)
        mongoConnection.cerrar()
    }

    /**
     * Given: Colección existente en la base de datos
     * When: Se renombra la colección
     * Then: La colección se renombra correctamente
     */
    @Test
    @Disabled("Requiere permisos de admin en MongoDB")
    fun `deberia renombrar coleccion exitosamente`() {
        val mongoConnection = MongoConnection()
        val nombreOriginal = "test_rename_${System.currentTimeMillis()}"
        val nombreNuevo = "test_rename_new_${System.currentTimeMillis()}"

        mongoConnection.crearColeccion(nombreOriginal)
        val resultado = mongoConnection.renombrarColeccion(nombreOriginal, nombreNuevo)
        assertTrue(resultado)

        mongoConnection.eliminarColeccion(nombreNuevo)
        mongoConnection.cerrar()
    }

    /**
     * Given: Colección existente en la base de datos
     * When: Se elimina la colección
     * Then: La colección se elimina correctamente
     */
    @Test
    fun `deberia eliminar coleccion exitosamente`() {
        val mongoConnection = MongoConnection()
        val nombreColeccion = "test_delete_${System.currentTimeMillis()}"

        mongoConnection.crearColeccion(nombreColeccion)
        val resultado = mongoConnection.eliminarColeccion(nombreColeccion)
        assertTrue(resultado)
        mongoConnection.cerrar()
    }

    /**
     * Given: Conexión activa a MongoDB
     * When: Se cierra la conexión
     * Then: La conexión se cierra sin errores
     */
    @Test
    fun `deberia cerrar conexion exitosamente`() {
        val mongoConnection = MongoConnection()
        mongoConnection.cerrar()
    }
}