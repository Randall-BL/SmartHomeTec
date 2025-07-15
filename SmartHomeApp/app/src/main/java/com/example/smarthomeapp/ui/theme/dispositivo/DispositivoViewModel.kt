package com.example.smarthomeapp.ui.dispositivo

import androidx.lifecycle.ViewModel
import com.example.smarthomeapp.database.crud.DispositivoCRUD
import com.example.smarthomeapp.database.crud.UserCRUD
import com.example.smarthomeapp.database.crud.TransferenciaDispositivoCRUD
import com.example.smarthomeapp.database.Dispositivo
import com.example.smarthomeapp.database.TransferenciaDispositivo
import com.example.smarthomeapp.database.crud.HistorialDispositivoCRUD
import java.text.SimpleDateFormat
import java.util.*

class DispositivoViewModel(
    private val dispositivoCRUD: DispositivoCRUD,
    private val userCRUD: UserCRUD,
    private val transferenciaCRUD: TransferenciaDispositivoCRUD,
    private val historialDispositivoCRUD: HistorialDispositivoCRUD
) : ViewModel() {
    private var fechaEncendido: Long = 0L

    // Función para agregar un nuevo dispositivo
    fun agregarDispositivo(
        aposentoId: Int,
        nombre: String,
        descripcion: String,
        tipo: String,
        marca: String,
        numeroSerie: String,
        consumo: Int,
        garantia: Int,  // Garantía en meses
        usuarioId: Int  // ID del usuario dueño del dispositivo
    ) {
        val fechaAsociacion: Long = System.currentTimeMillis()  // Usar la fecha/hora actual en milisegundos
        dispositivoCRUD.insertarDispositivo(
            aposentoId, nombre, descripcion, tipo, marca, numeroSerie, consumo, convertirMilisegundosAFecha(fechaAsociacion), garantia, usuarioId
        )
    }

    // Función para obtener los dispositivos de un aposento
    fun obtenerDispositivosPorAposento(aposentoId: Int): List<Dispositivo> {
        return dispositivoCRUD.obtenerDispositivosPorAposento(aposentoId)
    }

    // Función para transferir un dispositivo usando el correo del nuevo usuario
    fun transferirDispositivoPorCorreo(dispositivoId: Int, nuevoUsuarioEmail: String): Boolean {
        return dispositivoCRUD.transferirDispositivoPorCorreo(dispositivoId, nuevoUsuarioEmail, userCRUD, transferenciaCRUD)
    }

    // Función para calcular el tiempo restante de garantía basado en la fecha de asociación y los meses de garantía
    fun calcularTiempoRestante(fechaLimiteGarantia: String): Long {
        val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val fechaLimite = formatoFecha.parse(fechaLimiteGarantia)
            val hoy = Date()
            (fechaLimite!!.time - hoy.time) / (1000 * 60 * 60 * 24)  // Días restantes
        } catch (e: Exception) {
            e.printStackTrace()
            0  // Si hay un error, devolver 0 días restantes
        }
    }

    // Función para registrar el encendido del dispositivo
    fun registrarEncendido(dispositivoId: Int) {
        fechaEncendido = System.currentTimeMillis()  // Guardar la fecha/hora actual como tiempo de encendido
        historialDispositivoCRUD.registrarEventoEncendido(dispositivoId, fechaEncendido)
    }

    // Función para registrar el apagado del dispositivo
    fun registrarApagado(dispositivoId: Int): Long {
        val fechaApagado: Long = System.currentTimeMillis()
        val tiempoEncendido: Long = fechaApagado - fechaEncendido  // Calcular el tiempo total que estuvo encendido
        historialDispositivoCRUD.registrarEventoApagado(dispositivoId, fechaApagado)
        return tiempoEncendido
    }

    // Función para obtener el historial de transferencias de un dispositivo
    fun obtenerHistorialDeTransferencias(dispositivoId: Int): List<TransferenciaDispositivo> {
        return transferenciaCRUD.obtenerHistorialDeTransferencias(dispositivoId)  // Nombre correcto de la función
    }

    // Función para obtener un dispositivo por ID
    fun obtenerDispositivoPorId(dispositivoId: Int): Dispositivo? {
        return dispositivoCRUD.obtenerDispositivoPorId(dispositivoId)
    }

    // Función para convertir milisegundos a formato de fecha legible
    private fun convertirMilisegundosAFecha(milisegundos: Long): String {
        val formatoFecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formatoFecha.format(Date(milisegundos))
    }
}
