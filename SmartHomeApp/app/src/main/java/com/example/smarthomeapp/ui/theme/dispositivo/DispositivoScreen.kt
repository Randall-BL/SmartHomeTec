package com.example.smarthomeapp.ui.dispositivo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomeapp.database.Aposento

@Composable
fun DispositivoScreen(
    viewModel: DispositivoViewModel,
    aposento: Aposento,
    usuarioId: Int,  // Añadimos el usuarioId como parámetro
    onNavigateToHistorial: (Int) -> Unit  // Añadir el callback para navegar al historial
) {
    val dispositivos = viewModel.obtenerDispositivosPorAposento(aposento.id)

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var numeroSerie by remember { mutableStateOf("") }
    var consumo by remember { mutableStateOf("") }
    var garantia by remember { mutableStateOf("") }
    var nuevoUsuarioEmail by remember { mutableStateOf("") }
    var transferenciaMensaje by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        item {
            Text(
                text = "Gestión de Dispositivos en: ${aposento.nombre}",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Formulario para agregar un dispositivo
            TextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Dispositivo") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text("Tipo") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = marca,
                onValueChange = { marca = it },
                label = { Text("Marca") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = numeroSerie,
                onValueChange = { numeroSerie = it },
                label = { Text("Número de Serie") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = consumo,
                onValueChange = { consumo = it },
                label = { Text("Consumo Eléctrico (W)") },
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = garantia,
                onValueChange = { garantia = it },
                label = { Text("Garantía (Meses)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para agregar el dispositivo
            Button(
                onClick = {
                    if (consumo.isNotEmpty() && garantia.isNotEmpty()) {
                        viewModel.agregarDispositivo(
                            usuarioId = usuarioId,  // Pasamos el usuarioId aquí
                            aposentoId = aposento.id,
                            nombre = nombre,
                            descripcion = descripcion,
                            tipo = tipo,
                            marca = marca,
                            numeroSerie = numeroSerie,
                            consumo = consumo.toInt(),
                            garantia = garantia.toInt()
                        )
                        transferenciaMensaje = "Dispositivo agregado exitosamente"
                    } else {
                        transferenciaMensaje = "Por favor, completa todos los campos antes de agregar un dispositivo."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar Dispositivo")
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "Dispositivos registrados:", style = MaterialTheme.typography.headlineSmall)
        }

        items(dispositivos) { dispositivo ->
            var isEncendido by remember { mutableStateOf(false) }  // Estado del dispositivo encendido/apagado
            var mensajeEncendido by remember { mutableStateOf("") }

            if (dispositivo.garantia.isNotEmpty() && dispositivo.fechaAsociacion.isNotEmpty()) {
                val diasRestantes = viewModel.calcularTiempoRestante(dispositivo.garantia)

                Text(text = "${dispositivo.nombre} (${dispositivo.tipo}) - Consumo: ${dispositivo.consumoElectrico}W")
                Text(text = "Garantía restante: $diasRestantes días")
            } else {
                Text("Datos del dispositivo inválidos o incompletos.")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón para encender/apagar el dispositivo
            Button(
                onClick = {
                    isEncendido = !isEncendido
                    val resultado = if (isEncendido) {
                        viewModel.registrarEncendido(dispositivo.id)
                        "Dispositivo encendido"
                    } else {
                        val tiempoEncendido = viewModel.registrarApagado(dispositivo.id)
                        "Dispositivo apagado. Tiempo encendido: $tiempoEncendido ms"
                    }
                    mensajeEncendido = resultado
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEncendido) "Apagar" else "Encender")
            }

            if (mensajeEncendido.isNotEmpty()) {
                Text(text = mensajeEncendido)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón para ir al historial del dispositivo
            Button(onClick = {
                onNavigateToHistorial(dispositivo.id)
            }) {
                Text("Ver Historial")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = nuevoUsuarioEmail,
                onValueChange = { nuevoUsuarioEmail = it },
                label = { Text("Email del nuevo usuario") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = {
                val exito = viewModel.transferirDispositivoPorCorreo(dispositivo.id, nuevoUsuarioEmail)
                transferenciaMensaje = if (exito) {
                    "Dispositivo transferido con éxito"
                } else {
                    "Error al transferir el dispositivo"
                }
            }) {
                Text("Transferir Dispositivo")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            if (transferenciaMensaje.isNotEmpty()) {
                Text(text = transferenciaMensaje)
            }
        }
    }
}

