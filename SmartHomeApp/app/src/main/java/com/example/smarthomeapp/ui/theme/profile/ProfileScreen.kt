package com.example.smarthomeapp.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomeapp.database.User

@Composable
fun ProfileScreen(user: User, onNavigateToAposento: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Perfil de Usuario", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Nombre: ${user.nombre} ${user.apellidos}")
        Text(text = "Email: ${user.email}")
        Text(text = "Dirección: ${user.direccion}")
        Text(text = "Región: ${user.region}")

        Spacer(modifier = Modifier.height(32.dp))

        // Botón para navegar a la pantalla de Aposentos
        Button(
            onClick = {
                println("Botón Aposentos presionado")
                onNavigateToAposento()  // Llamamos a la función de navegación
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Aposentos")
        }
    }
}
