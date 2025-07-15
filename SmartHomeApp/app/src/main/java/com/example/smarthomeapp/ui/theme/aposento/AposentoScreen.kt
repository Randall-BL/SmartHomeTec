package com.example.smarthomeapp.ui.aposento

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomeapp.database.User
import com.example.smarthomeapp.database.Aposento

@Composable
fun AposentoScreen(
    viewModel: AposentoViewModel,
    user: User,
    onNavigateToDispositivo: (Int) -> Unit  // Callback para navegar a la pantalla de dispositivos
) {
    val nombreAposento by viewModel.nombreAposento.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    // Estado para almacenar la lista de aposentos
    var listaAposentos by remember { mutableStateOf<List<Aposento>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Gestión de Aposentos", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de texto para el nombre del nuevo aposento
        TextField(
            value = nombreAposento,
            onValueChange = { viewModel.onNombreAposentoChanged(it) },
            label = { Text("Nombre del Aposento") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para agregar un nuevo aposento
        Button(
            onClick = {
                viewModel.insertarAposento(user.id ?: -1)  // Verificación de user.id
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar Aposento")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para ver los aposentos del usuario
        Button(
            onClick = {
                listaAposentos = viewModel.obtenerAposentosPorUsuario(user.id ?: -1)  // Verificación de user.id
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver mis Aposentos")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar la lista de aposentos del usuario
        listaAposentos.forEach { aposento ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToDispositivo(aposento.id) }  // Navegar a la pantalla de dispositivos
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = aposento.nombre, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar mensaje de éxito o error
        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = if (mensaje.contains("éxito")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}
