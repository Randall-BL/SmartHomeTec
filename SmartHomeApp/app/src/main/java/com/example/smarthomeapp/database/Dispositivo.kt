package com.example.smarthomeapp.database

data class Dispositivo(
    var id: Int,
    var aposentoId: Int,
    var nombre: String,
    var descripcion: String,
    var tipo: String,
    var marca: String,
    var numeroSerie: String,
    var consumoElectrico: Int,
    var fechaAsociacion: String,
    var garantia: String,
    var usuarioId: Int  // Nuevo campo para el dueño actual
)
