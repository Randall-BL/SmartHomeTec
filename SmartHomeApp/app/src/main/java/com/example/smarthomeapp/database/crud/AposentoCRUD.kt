package com.example.smarthomeapp.database.crud

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.Aposento

class AposentoCRUD(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Función para insertar un nuevo aposento
    fun insertarAposento(userId: Int, nombre: String): Long {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("userId", userId)
            put("nombre", nombre)
        }

        // Verificamos si ya existe un aposento con el mismo nombre para este usuario
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM Aposento WHERE userId = ? AND nombre = ?",
            arrayOf(userId.toString(), nombre)
        )
        return if (cursor.moveToFirst()) {
            cursor.close()
            -1L  // Ya existe un aposento con este nombre
        } else {
            cursor.close()
            db.insert("Aposento", null, values)  // Insertamos si no existe
        }
    }

    fun obtenerAposentoPorId(aposentoId: Int): Aposento? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM Aposento WHERE id = ?", arrayOf(aposentoId.toString()))

        return if (cursor.moveToFirst()) {
            val aposento = Aposento(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
            )
            cursor.close()
            aposento
        } else {
            cursor.close()
            null
        }
    }


    // Función para obtener todos los aposentos de un usuario
    fun obtenerAposentosPorUsuario(userId: Int): List<Aposento> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val aposentos = mutableListOf<Aposento>()

        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM Aposento WHERE userId = ?",
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val aposento = Aposento(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                )
                aposentos.add(aposento)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return aposentos
    }

    // Función para actualizar un aposento
    fun actualizarAposento(aposentoId: Int, nombre: String): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("nombre", nombre)
        }

        // Actualizamos el aposento por su ID
        return db.update("Aposento", values, "id = ?", arrayOf(aposentoId.toString()))
    }

    // Función para eliminar un aposento por ID
    fun eliminarAposento(aposentoId: Int): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        return db.delete("Aposento", "id = ?", arrayOf(aposentoId.toString()))
    }

    fun eliminarAposentosPorUsuario(userId: Int): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        return db.delete("Aposento", "userId = ?", arrayOf(userId.toString()))
    }
    // Función para crear los aposentos por defecto para un usuario nuevo
    fun crearAposentosPorDefecto(userId: Int) {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        // Verificar si ya existen aposentos para este usuario
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM Aposento WHERE userId = ?",
            arrayOf(userId.toString())
        )

        // Si ya existen aposentos, no hacer nada
        if (cursor.moveToFirst()) {
            cursor.close()
            return
        }

        // Si no existen, proceder a crear los aposentos por defecto
        cursor.close()

        val aposentosPorDefecto = listOf("Dormitorio", "Cocina", "Sala", "Comedor")

        aposentosPorDefecto.forEach { nombreAposento ->
            val values = ContentValues().apply {
                put("userId", userId)
                put("nombre", nombreAposento)
            }
            db.insert("Aposento", null, values)
        }
    }
}
