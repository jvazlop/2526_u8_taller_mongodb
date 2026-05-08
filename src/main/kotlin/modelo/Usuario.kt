package modelo

import org.bson.types.ObjectId

/**
 * Representa un usuario del sistema taller.
 *
 * @property id Identificador único del usuario (generado por MongoDB)
 * @property nombre Nombre completo del usuario
 * @property email Correo electrónico del usuario
 * @property edad Edad del usuario (opcional)
 * @property fechaRegistro Fecha de registro en formato ISO
 * @property activo Indica si el usuario está activo
 */
data class Usuario(
    val id: ObjectId = ObjectId(),
    val nombre: String,
    val email: String,
    val edad: Int? = null,
    val fechaRegistro: String? = null,
    val activo: Boolean = true
)