package com.example.smarthomeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smarthomeapp.database.DatabaseHelper
import com.example.smarthomeapp.database.crud.*
import com.example.smarthomeapp.database.seeders.SampleUserSeeder
import com.example.smarthomeapp.ui.aposento.AposentoScreen
import com.example.smarthomeapp.ui.aposento.AposentoViewModel
import com.example.smarthomeapp.ui.aposento.AposentoViewModelFactory
import com.example.smarthomeapp.ui.dispositivo.DispositivoScreen
import com.example.smarthomeapp.ui.dispositivo.DispositivoViewModel
import com.example.smarthomeapp.ui.dispositivo.DispositivoViewModelFactory
import com.example.smarthomeapp.ui.historial.HistorialScreen
import com.example.smarthomeapp.ui.historial.HistorialViewModel
import com.example.smarthomeapp.ui.historial.HistorialViewModelFactory
import com.example.smarthomeapp.ui.login.LoginScreen
import com.example.smarthomeapp.ui.login.LoginViewModel
import com.example.smarthomeapp.ui.login.LoginViewModelFactory
import com.example.smarthomeapp.ui.profile.ProfileScreen
import com.example.smarthomeapp.ui.theme.SmartHomeAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Instancias necesarias
        val dbHelper = DatabaseHelper(this)
        val userCRUD = UserCRUD(this)
        val aposentoCRUD = AposentoCRUD(this)
        val dispositivoCRUD = DispositivoCRUD(this)
        val transferenciaCRUD = TransferenciaDispositivoCRUD(this)
        val historialDispositivoCRUD = HistorialDispositivoCRUD(this)

        // Ejecutar el seeder para insertar los usuarios de ejemplo y luego imprimirlos
        val userSeeder = SampleUserSeeder(userCRUD)
        userSeeder.seedUsers()  // Esto ahora insertará solo usuarios que no existan en la base de datos

        setContent {
            SmartHomeAppTheme {
                val navController = rememberNavController()

                // ViewModels para las pantallas
                val loginViewModel: LoginViewModel = viewModel(factory = LoginViewModelFactory(userCRUD, historialDispositivoCRUD, aposentoCRUD, dispositivoCRUD))
                val aposentoViewModel: AposentoViewModel = viewModel(factory = AposentoViewModelFactory(aposentoCRUD))
                val dispositivoViewModel: DispositivoViewModel =
                    viewModel(factory = DispositivoViewModelFactory(dispositivoCRUD, userCRUD, transferenciaCRUD, historialDispositivoCRUD))
                val historialViewModel: HistorialViewModel =
                    viewModel(factory = HistorialViewModelFactory(historialDispositivoCRUD, transferenciaCRUD))

                NavHost(navController = navController, startDestination = "login") {

                    // Pantalla de Login
                    composable("login") {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onNavigateToAposento = {
                                navController.navigate("profile")
                            }
                        )
                    }

                    // Pantalla de Perfil
                    composable("profile") {
                        val loggedInUser = loginViewModel.getLoggedInUser()
                        if (loggedInUser != null) {
                            loggedInUser.id?.let { userId ->
                                aposentoCRUD.crearAposentosPorDefecto(userId)
                            }

                            ProfileScreen(
                                user = loggedInUser,
                                onNavigateToAposento = {
                                    navController.navigate("aposentos") {
                                        popUpTo("profile") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    // Pantalla de Aposentos
                    composable("aposentos") {
                        val loggedInUser = loginViewModel.getLoggedInUser()
                        if (loggedInUser != null) {
                            AposentoScreen(
                                viewModel = aposentoViewModel,
                                user = loggedInUser,
                                onNavigateToDispositivo = { aposentoId: Int ->
                                    navController.navigate("dispositivos/$aposentoId")
                                }
                            )
                        }
                    }

                    // Pantalla de Dispositivos
                    composable("dispositivos/{aposentoId}") { backStackEntry ->
                        val aposentoId = backStackEntry.arguments?.getString("aposentoId")?.toIntOrNull()
                        if (aposentoId != null) {
                            val aposento = aposentoCRUD.obtenerAposentoPorId(aposentoId)
                            val loggedInUser = loginViewModel.getLoggedInUser()  // Obtener usuario logueado
                            if (aposento != null && loggedInUser != null) {
                                DispositivoScreen(
                                    viewModel = dispositivoViewModel,
                                    aposento = aposento,
                                    usuarioId = loggedInUser.id!!,  // Pasar usuarioId
                                    onNavigateToHistorial = { dispositivoId: Int ->
                                        navController.navigate("historial/$dispositivoId")
                                    }
                                )
                            }
                        }
                    }

                    // Pantalla de Historial
                    composable("historial/{dispositivoId}") { backStackEntry ->
                        val dispositivoId = backStackEntry.arguments?.getString("dispositivoId")?.toIntOrNull()
                        if (dispositivoId != null) {
                            HistorialScreen(
                                dispositivoId = dispositivoId,
                                viewModel = historialViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
