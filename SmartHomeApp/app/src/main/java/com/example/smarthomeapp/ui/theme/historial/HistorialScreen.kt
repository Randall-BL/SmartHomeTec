package com.example.smarthomeapp.ui.historial

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomeapp.database.HistorialDispositivo
import com.example.smarthomeapp.database.TransferenciaDispositivo
import com.example.smarthomeapp.ui.historial.HistorialViewModel
import java.text.SimpleDateFormat
import java.util.*


@Composable
fun HistorialScreen(
    dispositivoId: Int,
    viewModel: HistorialViewModel
) {
    // Obtener los datos del historial de transferencias y del historial de encendido/apagado
    val historialTransferencias by remember { mutableStateOf(viewModel.obtenerHistorialTransferencias(dispositivoId)) }
    val historialDispositivo by remember { mutableStateOf(viewModel.obtenerHistorialDispositivo(dispositivoId)) }

    // Extraer lista de antiguos dueños sin duplicados
    val antiguosDuenoIds = historialTransferencias.map { it.antiguoDueñoId }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = "Historial de Dispositivo", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar el historial de transferencias
        Text(text = "Historial de Transferencias", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (historialTransferencias.isEmpty()) {
            Text(text = "No se encontraron transferencias para este dispositivo")
        } else {
            // Mostrar la lista de antiguos dueños únicos
            Text(text = "Antiguos Dueños", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(antiguosDuenoIds.toList()) { antiguoDueñoId ->
                    Text(text = "Antiguo Dueño ID: $antiguoDueñoId")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mostrar cada transferencia
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historialTransferencias) { transferencia ->
                    TransferenciaItem(transferencia = transferencia)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar el historial de encendido/apagado
        Text(text = "Historial de Encendido/Apagado", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (historialDispositivo.isEmpty()) {
            Text(text = "No se encontraron eventos de encendido/apagado para este dispositivo")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historialDispositivo) { historial ->
                    HistorialItem(historial = historial)
                }
            }
        }
    }
}

@Composable
fun TransferenciaItem(transferencia: TransferenciaDispositivo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(text = "Transferido de ID: ${transferencia.antiguoDueñoId}")
        Text(text = "Transferido a ID: ${transferencia.nuevoDueñoId}")
        Text(text = "Fecha de Transferencia: ${transferencia.fechaTransferencia}")
    }
}

@Composable
fun HistorialItem(historial: HistorialDispositivo) {
    // Convertir las fechas de tipo Long a un formato legible
    val formatoFecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val fechaEncendidoString = formatoFecha.format(Date(historial.fechaEncendido))
    val fechaApagadoString = historial.fechaApagado?.let {
        formatoFecha.format(Date(it))
    } ?: "N/A"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(text = "Fecha de Encendido: $fechaEncendidoString")
        Text(text = "Fecha de Apagado: $fechaApagadoString")
        Text(text = "Tiempo Total Encendido: ${historial.tiempoEncendido} ms")
    }
}
