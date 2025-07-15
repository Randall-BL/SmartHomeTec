package com.example.smarthomeapp.ui.aposento

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.smarthomeapp.database.Aposento
import com.example.smarthomeapp.database.crud.AposentoCRUD

class AposentoViewModel(private val aposentoCRUD: AposentoCRUD) : ViewModel() {

    private val _nombreAposento = MutableStateFlow("")
    val nombreAposento: StateFlow<String> = _nombreAposento

    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje

    // Función para cambiar el nombre del aposento (se usa en el TextField)
    fun onNombreAposentoChanged(newName: String) {
        _nombreAposento.value = newName
    }

    // Función para insertar un nuevo aposento
    fun insertarAposento(userId: Int) {
        val nombre = _nombreAposento.value
        if (nombre.isEmpty()) {
            _mensaje.value = "El nombre del aposento no puede estar vacío"
            return
        }

        val result = aposentoCRUD.insertarAposento(userId, nombre)
        if (result == -1L) {
            _mensaje.value = "Ya existe un aposento con este nombre para este usuario"
        } else {
            _mensaje.value = "Aposento añadido con éxito"
            _nombreAposento.value = ""  // Limpiar el campo después de insertar
        }
    }

    // Función para obtener los aposentos del usuario logueado
    fun obtenerAposentosPorUsuario(userId: Int): List<Aposento> {
        return aposentoCRUD.obtenerAposentosPorUsuario(userId)
    }
}
