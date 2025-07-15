package com.example.smarthomeapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smarthomeapp.database.crud.*

class LoginViewModelFactory(
    private val userCRUD: UserCRUD,
    private val historialDispositivoCRUD: HistorialDispositivoCRUD,
    private val aposentoCRUD: AposentoCRUD,
    private val dispositivoCRUD: DispositivoCRUD
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(userCRUD, historialDispositivoCRUD, aposentoCRUD, dispositivoCRUD) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
