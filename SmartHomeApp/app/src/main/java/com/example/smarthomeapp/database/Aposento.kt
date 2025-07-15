package com.example.smarthomeapp.database

data class Aposento(
    var id: Int,
    var userId: Int,  // Relación con el usuario
    var nombre: String
)
