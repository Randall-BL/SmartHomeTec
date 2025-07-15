package com.example.smarthomeapp.database

data class User(
    var id: Int? = null,  // id opcional, ya que será autogenerado por la base de datos
    var nombre: String,
    var apellidos: String,
    var email: String,
    var contrasena: String,
    var direccion: String,
    var region: String
)
