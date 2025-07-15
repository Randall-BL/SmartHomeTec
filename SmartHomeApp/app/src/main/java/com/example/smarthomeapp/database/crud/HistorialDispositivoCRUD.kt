package com.example.smarthomeapp.database.crud

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.HistorialDispositivo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistorialDispositivoCRUD(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Registrar encendido de dispositivo
    fun registrarEventoEncendido(dispositivoId: Int, fechaEncendido: Long) {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("dispositivoId", dispositivoId)
            put("fechaEncendido", fechaEncendido)
        }
        db.insert("HistorialDispositivo", null, values)
    }

    // Función para registrar un evento de apagado y el tiempo total encendido
    fun registrarEventoApagado(dispositivoId: Int, fechaApagado: Long) {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        // Obtener el evento de encendido más reciente sin apagar
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM HistorialDispositivo WHERE dispositivoId = ? AND fechaApagado IS NULL ORDER BY fechaEncendido DESC LIMIT 1",
            arrayOf(dispositivoId.toString())
        )

        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val fechaEncendido = cursor.getLong(cursor.getColumnIndexOrThrow("fechaEncendido"))

            // Calcular el tiempo total encendido en segundos
            val tiempoEncendido = (fechaApagado - fechaEncendido) / 1000

            val values = ContentValues().apply {
                put("fechaApagado", fechaApagado)
                put("tiempoEncendido", tiempoEncendido)
            }

            db.update(
                "HistorialDispositivo",
                values,
                "id = ?",
                arrayOf(id.toString())
            )
        }
        cursor.close()
    }

    // Leer historial de encendido/apagado de un dispositivo
    fun obtenerHistorial(dispositivoId: Int): List<HistorialDispositivo> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val historialList = mutableListOf<HistorialDispositivo>()

        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM HistorialDispositivo WHERE dispositivoId = ?",
            arrayOf(dispositivoId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val historial = HistorialDispositivo(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    dispositivoId = cursor.getInt(cursor.getColumnIndexOrThrow("dispositivoId")),
                    fechaEncendido = cursor.getLong(cursor.getColumnIndexOrThrow("fechaEncendido")),
                    fechaApagado = cursor.getLong(cursor.getColumnIndexOrThrow("fechaApagado")),
                    tiempoEncendido = cursor.getLong(cursor.getColumnIndexOrThrow("tiempoEncendido"))
                )
                historialList.add(historial)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return historialList
    }

    // Nueva función para obtener el historial por usuario
    fun obtenerHistorialPorUsuario(userId: Int): List<HistorialDispositivo> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val historialList = mutableListOf<HistorialDispositivo>()

        // Consultar el historial de todos los dispositivos del usuario
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM HistorialDispositivo WHERE dispositivoId IN (SELECT id FROM Dispositivo WHERE usuarioId = ?)",
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val historial = HistorialDispositivo(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    dispositivoId = cursor.getInt(cursor.getColumnIndexOrThrow("dispositivoId")),
                    fechaEncendido = cursor.getLong(cursor.getColumnIndexOrThrow("fechaEncendido")),
                    fechaApagado = cursor.getLong(cursor.getColumnIndexOrThrow("fechaApagado")),
                    tiempoEncendido = cursor.getLong(cursor.getColumnIndexOrThrow("tiempoEncendido"))
                )
                historialList.add(historial)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return historialList
    }
}
