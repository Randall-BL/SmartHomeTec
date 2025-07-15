package com.example.smarthomeapp.models

data class ReporteConsumo(
    val tipoDispositivo: String,
    val consumoMensual: Float,
    val clienteId: Int,
    val periodosDeMayorUso: List<PeriodoConsumo>
)

data class PeriodoConsumo(
    val periodo: String,
    val consumo: Float
)
