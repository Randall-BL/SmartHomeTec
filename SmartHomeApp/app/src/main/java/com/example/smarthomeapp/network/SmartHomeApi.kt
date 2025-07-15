package com.example.smarthomeapp.network

import com.example.smarthomeapp.models.ReporteConsumo
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface SmartHomeApi {
    @POST("api/Clientes/reportes")
    fun postReportes(
        @Query("email") email: String,
        @Body reportes: List<ReporteConsumo>
    ): Call<Void>
}
