package com.example.smarthomeapp.database.crud

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.User
import com.example.smarthomeapp.models.PeriodoConsumo
import com.example.smarthomeapp.models.ReporteConsumo

class UserCRUD(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Función para autenticar usuario usando email y contraseña
    fun autenticarUsuario(email: String, password: String): User? {
        val db: SQLiteDatabase = dbHelper.readableDatabase

        // Buscar al usuario por email y contraseña
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM User WHERE email = ? AND contrasena = ?",
            arrayOf(email, password)
        )

        return if (cursor.moveToFirst()) {
            // Si se encuentra el usuario, creamos el objeto User
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                contrasena = cursor.getString(cursor.getColumnIndexOrThrow("contrasena")),
                direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                region = cursor.getString(cursor.getColumnIndexOrThrow("region"))
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null  // Retornamos null si el usuario no se encuentra
        }
    }

    fun obtenerTodosLosUsuarios(): List<User> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val usuarios = mutableListOf<User>()

        val cursor: Cursor = db.rawQuery("SELECT * FROM User", null)
        if (cursor.moveToFirst()) {
            do {
                val user = User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                    email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    contrasena = cursor.getString(cursor.getColumnIndexOrThrow("contrasena")),
                    direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                    region = cursor.getString(cursor.getColumnIndexOrThrow("region"))
                )
                usuarios.add(user)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return usuarios
    }

    // Función para insertar un nuevo usuario
    fun insertarUsuario(user: User): Long {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        // Contenido a insertar
        val values = ContentValues().apply {
            put("nombre", user.nombre)
            put("apellidos", user.apellidos)
            put("email", user.email)
            put("contrasena", user.contrasena)
            put("direccion", user.direccion)
            put("region", user.region)
        }

        // Insertamos en la tabla User
        return db.insert("User", null, values)
    }

    // Función para obtener un usuario por ID
    fun obtenerUsuarioPorId(userId: Int): User? {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM User WHERE id = ?",
            arrayOf(userId.toString())
        )

        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                contrasena = cursor.getString(cursor.getColumnIndexOrThrow("contrasena")),
                direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                region = cursor.getString(cursor.getColumnIndexOrThrow("region"))
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    // Función para actualizar un usuario
    fun actualizarUsuario(user: User): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("nombre", user.nombre)
            put("apellidos", user.apellidos)
            put("email", user.email)
            put("contrasena", user.contrasena)
            put("direccion", user.direccion)
            put("region", user.region)
        }

        // Actualizar el usuario por su ID
        return db.update("User", values, "id = ?", arrayOf(user.id.toString()))
    }
    // Función para obtener un usuario por email
    fun obtenerUsuarioPorEmail(email: String): User? {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM User WHERE email = ?",
            arrayOf(email)
        )

        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                contrasena = cursor.getString(cursor.getColumnIndexOrThrow("contrasena")),
                direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                region = cursor.getString(cursor.getColumnIndexOrThrow("region"))
            )
            cursor.close()
            println("Usuario encontrado: ${user.email}")
            user
        } else {
            cursor.close()
            println("Usuario no encontrado para el email: $email")
            null
        }
    }


    // Función para eliminar un usuario por ID
    fun eliminarUsuario(userId: Int): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        return db.delete("User", "id = ?", arrayOf(userId.toString()))
    }
    // Agrega la función para obtener los reportes de consumo de un usuario
    // Nueva función para obtener los reportes de consumo de un usuario
    fun obtenerReportesDeConsumo(userId: Int): List<ReporteConsumo> {
        return dbHelper.getReportesByUserId(userId)
    }

    // Nueva función para obtener los periodos de mayor uso por reporte de consumo de un usuario
    fun obtenerPeriodosDeMayorUso(reporteConsumoId: Int): List<PeriodoConsumo> {
        return dbHelper.getPeriodosDeMayorUso(reporteConsumoId)
    }
}
