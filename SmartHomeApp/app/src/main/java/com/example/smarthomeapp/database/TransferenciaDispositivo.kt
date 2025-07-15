package com.example.smarthomeapp.database

data class TransferenciaDispositivo(
    var id: Int,
    var dispositivoId: Int,
    var antiguoDueñoId: Int,
    var nuevoDueñoId: Int,
    var fechaTransferencia: String
)
