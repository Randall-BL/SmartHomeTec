package com.example.smarthomeapp.database.crud

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.Dispositivo
import java.text.SimpleDateFormat
import java.util.*

class DispositivoCRUD(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Función para asociar un dispositivo con cálculo de garantía
    fun insertarDispositivo(
        aposentoId: Int,
        nombre: String,
        descripcion: String,
        tipo: String,
        marca: String,
        numeroSerie: String,
        consumo: Int,
        fechaAsociacion: String,  // Fecha de asociación
        garantiaMeses: Int,
        usuarioId: Int  // ID del usuario dueño
    ): Long {
        val db = dbHelper.writableDatabase

        // Calcular la fecha límite de garantía usando Calendar
        val calendar = Calendar.getInstance()
        calendar.time = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(fechaAsociacion)
        calendar.add(Calendar.MONTH, garantiaMeses)
        val fechaLimiteGarantia = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        val values = ContentValues().apply {
            put("aposentoId", aposentoId)
            put("nombre", nombre)
            put("descripcion", descripcion)
            put("tipo", tipo)
            put("marca", marca)
            put("numeroSerie", numeroSerie)
            put("consumoElectrico", consumo)
            put("fechaAsociacion", fechaAsociacion)
            put("garantia", fechaLimiteGarantia)
            put("usuarioId", usuarioId)  // Guardar el usuario dueño del dispositivo
        }

        return db.insert("Dispositivo", null, values)
    }


    // Función para obtener dispositivos por aposento
    fun obtenerDispositivosPorAposento(aposentoId: Int): List<Dispositivo> {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val dispositivos = mutableListOf<Dispositivo>()

        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM Dispositivo WHERE aposentoId = ?",
            arrayOf(aposentoId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val dispositivo = Dispositivo(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    aposentoId = cursor.getInt(cursor.getColumnIndexOrThrow("aposentoId")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                    marca = cursor.getString(cursor.getColumnIndexOrThrow("marca")),
                    numeroSerie = cursor.getString(cursor.getColumnIndexOrThrow("numeroSerie")),
                    consumoElectrico = cursor.getInt(cursor.getColumnIndexOrThrow("consumoElectrico")),
                    fechaAsociacion = cursor.getString(cursor.getColumnIndexOrThrow("fechaAsociacion")),
                    garantia = cursor.getString(cursor.getColumnIndexOrThrow("garantia")),
                    usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow("usuarioId"))  // Obtener el usuario actual
                )
                dispositivos.add(dispositivo)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return dispositivos
    }

    // Función para transferir un dispositivo usando el correo electrónico del nuevo usuario
    fun transferirDispositivoPorCorreo(
        dispositivoId: Int,
        nuevoUsuarioEmail: String,
        userCRUD: UserCRUD,
        transferenciaCRUD: TransferenciaDispositivoCRUD
    ): Boolean {
        // Buscar al nuevo usuario por correo
        val nuevoUsuario = userCRUD.obtenerUsuarioPorEmail(nuevoUsuarioEmail)
        println("Buscando nuevo usuario por email: $nuevoUsuarioEmail")

        // Verificar que el usuario y su id no sean nulos
        if (nuevoUsuario != null && nuevoUsuario.id != null) {
            val nuevoUsuarioId = nuevoUsuario.id!!
            println("Nuevo Usuario ID: $nuevoUsuarioId")  // Print para verificar el ID

            // Obtener el dispositivo antes de la transferencia para extraer el antiguo dueño
            val dispositivo = obtenerDispositivoPorId(dispositivoId)
            if (dispositivo == null) {
                println("No se encontró el dispositivo con ID: $dispositivoId")
                return false
            }
            val antiguoDueñoId = dispositivo.usuarioId
            println("Antiguo Dueño ID: $antiguoDueñoId")  // Print para verificar el antiguo dueño

            // Verificar que el antiguo dueño y el nuevo dueño no sean los mismos
            if (antiguoDueñoId == nuevoUsuarioId) {
                println("El antiguo dueño y el nuevo dueño son iguales, no se realiza la transferencia.")
                return false
            }

            // Buscar un aposento por defecto del nuevo usuario para transferir el dispositivo
            val db: SQLiteDatabase = dbHelper.writableDatabase
            val cursor: Cursor = db.rawQuery(
                "SELECT * FROM Aposento WHERE userId = ? LIMIT 1",
                arrayOf(nuevoUsuarioId.toString())  // Usar el nuevoUsuarioId no nulo
            )

            if (cursor.moveToFirst()) {
                val nuevoAposentoId = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                println("Nuevo Aposento ID: $nuevoAposentoId")  // Print para verificar el aposento del usuario
                cursor.close()

                // Actualizar el dispositivo con el nuevo aposentoId y el nuevo usuarioId
                val values = ContentValues().apply {
                    put("aposentoId", nuevoAposentoId)
                    put("usuarioId", nuevoUsuarioId)  // Usar el nuevoUsuarioId no nulo
                }
                val result = db.update("Dispositivo", values, "id = ?", arrayOf(dispositivoId.toString()))
                println("Dispositivo actualizado, resultado: $result")

                if (result > 0) {
                    // Registrar la transferencia en la tabla de historial
                    val fechaTransferencia = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    println("Registrando transferencia, antiguo dueño: $antiguoDueñoId, nuevo dueño: $nuevoUsuarioId, fecha: $fechaTransferencia")

                    val resultadoTransferencia = transferenciaCRUD.registrarTransferencia(dispositivoId, antiguoDueñoId, nuevoUsuarioId, fechaTransferencia)
                    println("Resultado de registrar la transferencia: $resultadoTransferencia")
                    return resultadoTransferencia > 0  // Verifica si la transferencia fue exitosa
                }
            } else {
                cursor.close()
                println("No se encontró un aposento para el nuevo usuario.")
                return false // No se encontró un aposento para el nuevo usuario
            }
        } else {
            println("No se encontró el nuevo usuario o su ID es nulo.")
            return false // No se encontró el nuevo usuario o su ID es nulo
        }
        return false
    }




    // Función para desactivar un dispositivo
    fun desactivarDispositivo(dispositivoId: Int): Int {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("aposentoId", -1)  // -1 indica que el dispositivo está desactivado
        }
        return db.update("Dispositivo", values, "id = ?", arrayOf(dispositivoId.toString()))
    }

    // Función para calcular tiempo restante de garantía
    fun calcularTiempoRestante(fechaLimiteGarantia: String): Long {
        val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaLimite = formatoFecha.parse(fechaLimiteGarantia)
        val hoy = Date()
        return (fechaLimite!!.time - hoy.time) / (1000 * 60 * 60 * 24)  // Devolver días restantes
    }

    // Función para obtener un dispositivo por ID
    fun obtenerDispositivoPorId(dispositivoId: Int): Dispositivo? {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM Dispositivo WHERE id = ?", arrayOf(dispositivoId.toString()))

        return if (cursor.moveToFirst()) {
            val dispositivo = Dispositivo(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                aposentoId = cursor.getInt(cursor.getColumnIndexOrThrow("aposentoId")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                marca = cursor.getString(cursor.getColumnIndexOrThrow("marca")),
                numeroSerie = cursor.getString(cursor.getColumnIndexOrThrow("numeroSerie")),
                consumoElectrico = cursor.getInt(cursor.getColumnIndexOrThrow("consumoElectrico")),
                fechaAsociacion = cursor.getString(cursor.getColumnIndexOrThrow("fechaAsociacion")),
                garantia = cursor.getString(cursor.getColumnIndexOrThrow("garantia")),
                usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow("usuarioId"))  // Obtener el usuario actual
            )
            cursor.close()
            dispositivo
        } else {
            cursor.close()
            null
        }
    }
}
