package com.example.smarthomeapp.ui.aposento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smarthomeapp.database.crud.AposentoCRUD

class AposentoViewModelFactory(
    private val aposentoCRUD: AposentoCRUD
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AposentoViewModel::class.java)) {
            return AposentoViewModel(aposentoCRUD) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
