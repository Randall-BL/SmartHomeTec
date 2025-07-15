package com.example.smarthomeapp.ui.dispositivo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smarthomeapp.database.crud.DispositivoCRUD
import com.example.smarthomeapp.database.crud.HistorialDispositivoCRUD  // Añadir esta importación
import com.example.smarthomeapp.database.crud.TransferenciaDispositivoCRUD
import com.example.smarthomeapp.database.crud.UserCRUD

class DispositivoViewModelFactory(
    private val dispositivoCRUD: DispositivoCRUD,
    private val userCRUD: UserCRUD,
    private val transferenciaCRUD: TransferenciaDispositivoCRUD,
    private val historialDispositivoCRUD: HistorialDispositivoCRUD  // Añadir el parámetro
) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DispositivoViewModel::class.java)) {
            return DispositivoViewModel(dispositivoCRUD, userCRUD, transferenciaCRUD, historialDispositivoCRUD) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
