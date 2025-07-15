package com.example.smarthomeapp.database.crud

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.TransferenciaDispositivo
import java.text.SimpleDateFormat
import java.util.*

class TransferenciaDispositivoCRUD(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Función para obtener el historial de transferencias de un dispositivo
    fun obtenerHistorialDeTransferencias(dispositivoId: Int): List<TransferenciaDispositivo> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val historial = mutableListOf<TransferenciaDispositivo>()

        // Consulta SQL para obtener todas las transferencias asociadas a un dispositivo
        val cursor = db.rawQuery(
            "SELECT * FROM TransferenciaDispositivo WHERE dispositivoId = ?",
            arrayOf(dispositivoId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                // Crear objeto TransferenciaDispositivo con los datos del cursor
                val transferencia = TransferenciaDispositivo(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    dispositivoId = cursor.getInt(cursor.getColumnIndexOrThrow("dispositivoId")),
                    antiguoDueñoId = cursor.getInt(cursor.getColumnIndexOrThrow("antiguoDueñoId")),
                    nuevoDueñoId = cursor.getInt(cursor.getColumnIndexOrThrow("nuevoDueñoId")),
                    fechaTransferencia = cursor.getString(cursor.getColumnIndexOrThrow("fechaTransferencia"))
                )
                historial.add(transferencia)
            } while (cursor.moveToNext())
        }
        cursor.close()

        return historial  // Retornar la lista de transferencias
    }


    // Transferir dispositivo a otro usuario
    fun transferirDispositivo(dispositivoId: Int, nuevoUserId: Int, antiguoUserId: Int): Boolean {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        // Registrar el historial de transferencia
        val valuesHistorial = ContentValues().apply {
            put("dispositivoId", dispositivoId)
            put("antiguoDueñoId", antiguoUserId)
            put("nuevoDueñoId", nuevoUserId)
            put("fechaTransferencia", System.currentTimeMillis().toString())  // Guardar la fecha de transferencia
        }

        val resultadoTransferencia = db.insert("TransferenciaDispositivo", null, valuesHistorial)

        // Verificar si la inserción en la tabla de transferencias fue exitosa
        if (resultadoTransferencia != -1L) {
            // Actualizar el usuarioId en la tabla Dispositivo
            val valuesDispositivo = ContentValues().apply {
                put("usuarioId", nuevoUserId)
            }

            val result = db.update("Dispositivo", valuesDispositivo, "id = ?", arrayOf(dispositivoId.toString()))
            return result > 0  // Retorna true si se actualizó el dispositivo correctamente
        }

        return false  // Si la inserción en el historial falló
    }

    // Función para registrar una transferencia
    fun registrarTransferencia(
        dispositivoId: Int,
        antiguoDueñoId: Int,
        nuevoDueñoId: Int,
        fechaTransferencia: String
    ): Long {
        val db: SQLiteDatabase = dbHelper.writableDatabase

        // Verifica si el nuevo dueño es diferente del antiguo antes de insertar
        if (antiguoDueñoId != nuevoDueñoId) {
            val values = ContentValues().apply {
                put("dispositivoId", dispositivoId)
                put("antiguoDueñoId", antiguoDueñoId)  // Dueño antes de la transferencia
                put("nuevoDueñoId", nuevoDueñoId)      // Nuevo dueño después de la transferencia
                put("fechaTransferencia", fechaTransferencia)
            }

            // Inserta la transferencia en la base de datos
            return db.insert("TransferenciaDispositivo", null, values)
        } else {
            return -1L  // No insertes si el antiguo y nuevo dueño son iguales
        }
    }


    // Función para obtener la fecha actual en formato yyyy-MM-dd
    private fun obtenerFechaActual(): String {
        val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatoFecha.format(Date())
    }
}
