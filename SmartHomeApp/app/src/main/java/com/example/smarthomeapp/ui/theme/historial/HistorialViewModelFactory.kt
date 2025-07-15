package com.example.smarthomeapp.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smarthomeapp.database.crud.HistorialDispositivoCRUD
import com.example.smarthomeapp.database.crud.TransferenciaDispositivoCRUD

class HistorialViewModelFactory(
    private val historialDispositivoCRUD: HistorialDispositivoCRUD,
    private val transferenciaDispositivoCRUD: TransferenciaDispositivoCRUD
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistorialViewModel::class.java)) {
            return HistorialViewModel(historialDispositivoCRUD, transferenciaDispositivoCRUD) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
