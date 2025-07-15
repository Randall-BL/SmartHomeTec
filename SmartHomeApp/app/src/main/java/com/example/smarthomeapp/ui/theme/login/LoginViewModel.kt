package com.example.smarthomeapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.smarthomeapp.database.User
import com.example.smarthomeapp.database.crud.UserCRUD
import com.example.smarthomeapp.database.crud.HistorialDispositivoCRUD
import com.example.smarthomeapp.database.crud.AposentoCRUD
import com.example.smarthomeapp.database.crud.DispositivoCRUD
import com.example.smarthomeapp.models.ReporteConsumo
import com.example.smarthomeapp.models.PeriodoConsumo
import com.example.smarthomeapp.network.ApiService
import com.example.smarthomeapp.network.RetrofitInstance
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class LoginViewModel(
    private val userCRUD: UserCRUD,
    private val historialDispositivoCRUD: HistorialDispositivoCRUD,
    private val aposentoCRUD: AposentoCRUD,
    private val dispositivoCRUD: DispositivoCRUD
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    private var loggedInUser: User? = null  // Variable para almacenar el usuario logueado

    fun onEmailChanged(newEmail: String) {
        _email.value = newEmail
    }

    fun onPasswordChanged(newPassword: String) {
        _password.value = newPassword
    }

    // Modificamos esta función para retornar el objeto User?, en lugar de un Boolean
    fun onLoginClicked(): User? {
        if (_email.value.isEmpty() || _password.value.isEmpty()) {
            _errorMessage.value = "Por favor, completa todos los campos"
            return null
        } else {
            val user = autenticarUsuario(_email.value, _password.value)
            if (user != null) {
                _errorMessage.value = "Login exitoso"
                loggedInUser = user  // Guardamos el usuario logueado en la variable
                sincronizarDatos(user)  // Sincronizamos los datos después del login exitoso
                return user  // Retornamos el objeto User
            } else {
                _errorMessage.value = "Credenciales incorrectas"
                return null  // Retornamos null si las credenciales no coinciden
            }
        }
    }

    // Simulación de autenticación de usuario
    private fun autenticarUsuario(email: String, password: String): User? {
        return userCRUD.autenticarUsuario(email, password)  // Autenticamos contra la base de datos
    }

    // Función para obtener el usuario logueado
    fun getLoggedInUser(): User? {
        return loggedInUser  // Devolvemos el usuario logueado si existe
    }

    // Función para sincronizar los datos del usuario con la API web
// Función para sincronizar los datos del usuario con la API web
    private fun sincronizarDatos(user: User) {
        viewModelScope.launch {
            val apiService = RetrofitInstance.getRetrofitInstance().create(ApiService::class.java)
            try {
                val aposentos = aposentoCRUD.obtenerAposentosPorUsuario(user.id ?: return@launch)
                val reportesConsumo = mutableListOf<ReporteConsumo>()

                // Recopilar todos los dispositivos y sus historiales
                for (aposento in aposentos) {
                    val dispositivos = dispositivoCRUD.obtenerDispositivosPorAposento(aposento.id ?: continue)
                    for (dispositivo in dispositivos) {
                        val historial = historialDispositivoCRUD.obtenerHistorial(dispositivo.id ?: continue)

                        val consumoMensual = historial.sumOf { it.tiempoEncendido }  // Sumar el tiempo total encendido
                        val periodosDeMayorUso = historial.map {
                            val fechaEncendido = convertirMilisegundosAFecha(it.fechaEncendido)
                            val fechaApagado = convertirMilisegundosAFecha(it.fechaApagado)
                            PeriodoConsumo(
                                periodo = "$fechaEncendido - $fechaApagado",
                                consumo = it.tiempoEncendido.toFloat()
                            )
                        }

                        val reporte = ReporteConsumo(
                            tipoDispositivo = dispositivo.tipo,
                            consumoMensual = consumoMensual.toFloat(),
                            clienteId = user.id!!,
                            periodosDeMayorUso = periodosDeMayorUso
                        )
                        reportesConsumo.add(reporte)
                    }
                }

                if (reportesConsumo.isEmpty()) {
                    println("No se encontraron reportes de consumo para el usuario con email: ${user.email}")
                } else {
                    println("Sincronizando los siguientes reportes de consumo para el usuario con email ${user.email}: ${reportesConsumo}")
                }

                // Realizar la llamada a la API para sincronizar los reportes de consumo
                val response = apiService.postReporteConsumo(user.email, reportesConsumo)
                if (response.isSuccessful) {
                    _errorMessage.value = "Sincronización exitosa"
                } else {
                    _errorMessage.value = "Error en la sincronización: ${response.message()}"
                }
            } catch (e: HttpException) {
                _errorMessage.value = "Error en la sincronización: ${e.message()}"
            } catch (e: IOException) {
                _errorMessage.value = "Error de red: ${e.message}"
            }
        }
    }

    // Función para convertir milisegundos a una fecha legible
    private fun convertirMilisegundosAFecha(milisegundos: Long?): String {
        val formatoFecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return milisegundos?.let {
            formatoFecha.format(Date(it))
        } ?: "N/A"
    }

}
