package com.example.smarthomeapp.database

data class HistorialDispositivo(
    var id: Int,
    var dispositivoId: Int,  // Relación con el dispositivo
    var fechaEncendido: Long,  // Ahora almacenamos como Long para facilitar cálculos
    var fechaApagado: Long?,  // Puede ser nulo si el dispositivo no se ha apagado aún
    var tiempoEncendido: Long  // Tiempo total que estuvo encendido
)
