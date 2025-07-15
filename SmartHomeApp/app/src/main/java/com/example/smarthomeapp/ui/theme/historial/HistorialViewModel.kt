package com.example.smarthomeapp.ui.historial

import androidx.lifecycle.ViewModel
import com.example.smarthomeapp.database.HistorialDispositivo
import com.example.smarthomeapp.database.TransferenciaDispositivo
import com.example.smarthomeapp.database.crud.HistorialDispositivoCRUD
import com.example.smarthomeapp.database.crud.TransferenciaDispositivoCRUD

class HistorialViewModel(
    private val historialDispositivoCRUD: HistorialDispositivoCRUD,
    private val transferenciaDispositivoCRUD: TransferenciaDispositivoCRUD
) : ViewModel() {

    // Función para obtener el historial de encendido/apagado de un dispositivo
    fun obtenerHistorialDispositivo(dispositivoId: Int): List<HistorialDispositivo> {
        return historialDispositivoCRUD.obtenerHistorial(dispositivoId)
    }

    // Función para obtener el historial de transferencias de un dispositivo
    fun obtenerHistorialTransferencias(dispositivoId: Int): List<TransferenciaDispositivo> {
        return transferenciaDispositivoCRUD.obtenerHistorialDeTransferencias(dispositivoId)  // Corregido el nombre
    }
}
