package com.example.smarthomeapp.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.smarthomeapp.models.ReporteConsumo
import com.example.smarthomeapp.models.PeriodoConsumo

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 4  // Aumenta la versión para forzar la actualización
        private const val DATABASE_NAME = "SmartHomeDB.db"

        // Tablas
        private const val TABLE_USER = "User"
        private const val TABLE_APOSENTO = "Aposento"
        private const val TABLE_DISPOSITIVO = "Dispositivo"
        private const val TABLE_TRANSFERENCIA_DISPOSITIVO = "TransferenciaDispositivo"
        private const val TABLE_HISTORIAL_DISPOSITIVO = "HistorialDispositivo"
        private const val TABLE_PERIODO_CONSUMO = "PeriodoConsumo"
        private const val TABLE_REPORTE_CONSUMO = "ReporteConsumo"

        // Columnas de User
        private const val KEY_USER_ID = "id"
        private const val KEY_USER_NOMBRE = "nombre"
        private const val KEY_USER_APELLIDOS = "apellidos"
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_PASSWORD = "contrasena"
        private const val KEY_USER_DIRECCION = "direccion"
        private const val KEY_USER_REGION = "region"

        // Columnas de Aposento
        private const val KEY_APOSENTO_ID = "id"
        private const val KEY_APOSENTO_USER_ID = "userId"
        private const val KEY_APOSENTO_NOMBRE = "nombre"

        // Columnas de Dispositivo
        private const val KEY_DISPOSITIVO_ID = "id"
        private const val KEY_DISPOSITIVO_APOSENTO_ID = "aposentoId"
        private const val KEY_DISPOSITIVO_NOMBRE = "nombre"
        private const val KEY_DISPOSITIVO_DESCRIPCION = "descripcion"
        private const val KEY_DISPOSITIVO_TIPO = "tipo"
        private const val KEY_DISPOSITIVO_MARCA = "marca"
        private const val KEY_DISPOSITIVO_NUMEROSERIE = "numeroSerie"
        private const val KEY_DISPOSITIVO_CONSUMO = "consumoElectrico"
        private const val KEY_DISPOSITIVO_FECHA_ASOCIACION = "fechaAsociacion"
        private const val KEY_DISPOSITIVO_GARANTIA = "garantia"
        private const val KEY_DISPOSITIVO_USUARIO_ID = "usuarioId"  // Campo para rastrear al usuario actual

        // Columnas de TransferenciaDispositivo
        private const val KEY_TRANSFERENCIA_ID = "id"
        private const val KEY_TRANSFERENCIA_DISPOSITIVO_ID = "dispositivoId"
        private const val KEY_TRANSFERENCIA_ANTIGUO_DUENO_ID = "antiguoDueñoId"
        private const val KEY_TRANSFERENCIA_NUEVO_DUENO_ID = "nuevoDueñoId"
        private const val KEY_TRANSFERENCIA_FECHA = "fechaTransferencia"

        // Columnas de HistorialDispositivo
        private const val KEY_HISTORIAL_ID = "id"
        private const val KEY_HISTORIAL_DISPOSITIVO_ID = "dispositivoId"
        private const val KEY_HISTORIAL_FECHA_ENCENDIDO = "fechaEncendido"
        private const val KEY_HISTORIAL_FECHA_APAGADO = "fechaApagado"
        private const val KEY_HISTORIAL_TIEMPO_ENCENDIDO = "tiempoEncendido"

        // Columnas de ReporteConsumo
        private const val KEY_REPORTE_ID = "id"
        private const val KEY_REPORTE_TIPO_DISPOSITIVO = "tipoDispositivo"
        private const val KEY_REPORTE_CONSUMO_MENSUAL = "consumoMensual"
        private const val KEY_REPORTE_CLIENTE_ID = "clienteId"

        // Columnas de PeriodoConsumo
        private const val KEY_PERIODO_ID = "id"
        private const val KEY_PERIODO_PERIODO = "periodo"
        private const val KEY_PERIODO_CONSUMO = "consumo"
        private const val KEY_PERIODO_REPORTE_CONSUMO_ID = "reporteConsumoId"

        // Crear tabla User
        private const val CREATE_USER_TABLE = (
                "CREATE TABLE $TABLE_USER (" +
                        "$KEY_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_USER_NOMBRE TEXT, " +
                        "$KEY_USER_APELLIDOS TEXT, " +
                        "$KEY_USER_EMAIL TEXT, " +
                        "$KEY_USER_PASSWORD TEXT, " +
                        "$KEY_USER_DIRECCION TEXT, " +
                        "$KEY_USER_REGION TEXT)"
                )

        // Crear tabla Aposento
        private const val CREATE_APOSENTO_TABLE = (
                "CREATE TABLE $TABLE_APOSENTO (" +
                        "$KEY_APOSENTO_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_APOSENTO_USER_ID INTEGER, " +
                        "$KEY_APOSENTO_NOMBRE TEXT, " +
                        "FOREIGN KEY ($KEY_APOSENTO_USER_ID) REFERENCES $TABLE_USER($KEY_USER_ID) ON DELETE CASCADE)"
                )

        // Crear tabla Dispositivo
        private const val CREATE_DISPOSITIVO_TABLE = (
                "CREATE TABLE $TABLE_DISPOSITIVO (" +
                        "$KEY_DISPOSITIVO_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_DISPOSITIVO_APOSENTO_ID INTEGER, " +
                        "$KEY_DISPOSITIVO_NOMBRE TEXT, " +
                        "$KEY_DISPOSITIVO_DESCRIPCION TEXT, " +
                        "$KEY_DISPOSITIVO_TIPO TEXT, " +
                        "$KEY_DISPOSITIVO_MARCA TEXT, " +
                        "$KEY_DISPOSITIVO_NUMEROSERIE TEXT, " +
                        "$KEY_DISPOSITIVO_CONSUMO INTEGER, " +
                        "$KEY_DISPOSITIVO_FECHA_ASOCIACION TEXT, " +
                        "$KEY_DISPOSITIVO_GARANTIA TEXT, " +
                        "$KEY_DISPOSITIVO_USUARIO_ID INTEGER, " +
                        "FOREIGN KEY ($KEY_DISPOSITIVO_APOSENTO_ID) REFERENCES $TABLE_APOSENTO($KEY_APOSENTO_ID) ON DELETE CASCADE, " +
                        "FOREIGN KEY ($KEY_DISPOSITIVO_USUARIO_ID) REFERENCES $TABLE_USER($KEY_USER_ID) ON DELETE CASCADE)"
                )

        // Crear tabla TransferenciaDispositivo
        private const val CREATE_TRANSFERENCIA_DISPOSITIVO_TABLE = (
                "CREATE TABLE $TABLE_TRANSFERENCIA_DISPOSITIVO (" +
                        "$KEY_TRANSFERENCIA_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_TRANSFERENCIA_DISPOSITIVO_ID INTEGER, " +
                        "$KEY_TRANSFERENCIA_ANTIGUO_DUENO_ID INTEGER, " +
                        "$KEY_TRANSFERENCIA_NUEVO_DUENO_ID INTEGER, " +
                        "$KEY_TRANSFERENCIA_FECHA TEXT, " +
                        "FOREIGN KEY ($KEY_TRANSFERENCIA_DISPOSITIVO_ID) REFERENCES $TABLE_DISPOSITIVO($KEY_DISPOSITIVO_ID) ON DELETE CASCADE, " +
                        "FOREIGN KEY ($KEY_TRANSFERENCIA_ANTIGUO_DUENO_ID) REFERENCES $TABLE_USER($KEY_USER_ID), " +
                        "FOREIGN KEY ($KEY_TRANSFERENCIA_NUEVO_DUENO_ID) REFERENCES $TABLE_USER($KEY_USER_ID))"
                )

        // Crear tabla HistorialDispositivo
        private const val CREATE_HISTORIAL_DISPOSITIVO_TABLE = (
                "CREATE TABLE $TABLE_HISTORIAL_DISPOSITIVO (" +
                        "$KEY_HISTORIAL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_HISTORIAL_DISPOSITIVO_ID INTEGER, " +
                        "$KEY_HISTORIAL_FECHA_ENCENDIDO TEXT, " +
                        "$KEY_HISTORIAL_FECHA_APAGADO TEXT, " +
                        "$KEY_HISTORIAL_TIEMPO_ENCENDIDO INTEGER, " +
                        "FOREIGN KEY ($KEY_HISTORIAL_DISPOSITIVO_ID) REFERENCES $TABLE_DISPOSITIVO($KEY_DISPOSITIVO_ID) ON DELETE CASCADE)"
                )

        // Crear tabla ReporteConsumo
        private const val CREATE_REPORTE_CONSUMO_TABLE = (
                "CREATE TABLE $TABLE_REPORTE_CONSUMO (" +
                        "$KEY_REPORTE_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_REPORTE_TIPO_DISPOSITIVO TEXT, " +
                        "$KEY_REPORTE_CONSUMO_MENSUAL REAL, " +
                        "$KEY_REPORTE_CLIENTE_ID INTEGER, " +
                        "FOREIGN KEY ($KEY_REPORTE_CLIENTE_ID) REFERENCES $TABLE_USER($KEY_USER_ID) ON DELETE CASCADE)"
                )

        // Crear tabla PeriodoConsumo
        private const val CREATE_PERIODO_CONSUMO_TABLE = (
                "CREATE TABLE $TABLE_PERIODO_CONSUMO (" +
                        "$KEY_PERIODO_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$KEY_PERIODO_PERIODO TEXT, " +
                        "$KEY_PERIODO_CONSUMO REAL, " +
                        "$KEY_PERIODO_REPORTE_CONSUMO_ID INTEGER, " +
                        "FOREIGN KEY ($KEY_PERIODO_REPORTE_CONSUMO_ID) REFERENCES $TABLE_REPORTE_CONSUMO($KEY_REPORTE_ID) ON DELETE CASCADE)"
                )
    }

    override fun onCreate(db: SQLiteDatabase) {
        try {
            db.execSQL(CREATE_USER_TABLE)
            db.execSQL(CREATE_APOSENTO_TABLE)
            db.execSQL(CREATE_DISPOSITIVO_TABLE)
            db.execSQL(CREATE_TRANSFERENCIA_DISPOSITIVO_TABLE)
            db.execSQL(CREATE_HISTORIAL_DISPOSITIVO_TABLE)
            db.execSQL(CREATE_REPORTE_CONSUMO_TABLE)
            db.execSQL(CREATE_PERIODO_CONSUMO_TABLE)
            println("Tablas creadas exitosamente.")
        } catch (e: Exception) {
            println("Error al crear las tablas: ${e.message}")
        }
    }


    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_APOSENTO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DISPOSITIVO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSFERENCIA_DISPOSITIVO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORIAL_DISPOSITIVO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REPORTE_CONSUMO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PERIODO_CONSUMO")
        println("Tablas eliminadas para la actualización.")
        onCreate(db)
    }

    // Método para obtener reportes de consumo por usuario
    fun getReportesByUserId(userId: Int): List<ReporteConsumo> {
        val reportes = mutableListOf<ReporteConsumo>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_REPORTE_CONSUMO WHERE $KEY_REPORTE_CLIENTE_ID = ?", arrayOf(userId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val tipoDispositivo = cursor.getString(cursor.getColumnIndexOrThrow(KEY_REPORTE_TIPO_DISPOSITIVO))
                val consumoMensual = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_REPORTE_CONSUMO_MENSUAL))
                val reporteId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_REPORTE_ID))

                val periodos = getPeriodosDeMayorUso(reporteId)

                val reporte = ReporteConsumo(
                    tipoDispositivo = tipoDispositivo,
                    consumoMensual = consumoMensual,
                    clienteId = userId,
                    periodosDeMayorUso = periodos
                )
                reportes.add(reporte)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return reportes
    }

    // Método para obtener los periodos de mayor uso por reporte de consumo
    fun getPeriodosDeMayorUso(reporteConsumoId: Int): List<PeriodoConsumo> {
        val periodos = mutableListOf<PeriodoConsumo>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PERIODO_CONSUMO WHERE $KEY_PERIODO_REPORTE_CONSUMO_ID = ?", arrayOf(reporteConsumoId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val periodo = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PERIODO_PERIODO))
                val consumo = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_PERIODO_CONSUMO))

                periodos.add(PeriodoConsumo(periodo, consumo))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return periodos
    }
}
