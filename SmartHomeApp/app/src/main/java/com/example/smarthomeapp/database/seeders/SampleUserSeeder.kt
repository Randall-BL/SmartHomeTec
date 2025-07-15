package com.example.smarthomeapp.database.seeders

import com.example.smarthomeapp.database.User
import com.example.smarthomeapp.database.crud.UserCRUD

class SampleUserSeeder(private val userCRUD: UserCRUD) {

    // Función para insertar usuarios de ejemplo en la base de datos
    fun seedUsers() {
        // Creamos usuarios de ejemplo
        val sampleUsers = listOf(
            User(
                id = 0,  // La base de datos generará el ID automáticamente si es autoincremental
                nombre = "Juan",
                apellidos = "Pérez",
                email = "juan@hotmail.com",
                contrasena = "12345",
                direccion = "Calle Falsa 123",
                region = "Centro"
            ),
            User(
                id = 0,
                nombre = "María",
                apellidos = "Gómez",
                email = "maria.gomez@example.com",
                contrasena = "password456",
                direccion = "Avenida Siempre Viva 456",
                region = "Norte"
            ),
            User(
                id = 0,
                nombre = "Carlos",
                apellidos = "Sánchez",
                email = "carlos.sanchez@example.com",
                contrasena = "password789",
                direccion = "Calle del Sol 789",
                region = "Sur"
            ),
            User(
                id = 0,
                nombre = "Yitan",
                apellidos = "Roth",
                email = "yitanr@hotmail.com",
                contrasena = "12345",
                direccion = "Calle de la Luna 101",
                region = "Oeste"
            )
        )

        // Insertar los usuarios solo si no existen en la base de datos
        sampleUsers.forEach { user ->
            val existingUser = userCRUD.obtenerUsuarioPorEmail(user.email)
            if (existingUser == null) {
                val result = userCRUD.insertarUsuario(user)
                if (result != -1L) {
                    println("Usuario de ejemplo insertado correctamente: ${user.email}")
                } else {
                    println("Error al insertar el usuario: ${user.email}")
                }
            } else {
                println("El usuario con email ${user.email} ya existe en la base de datos con ID: ${existingUser.id}")
            }
        }
    }
}
