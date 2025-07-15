package com.example.smarthomeapp.network

import com.example.smarthomeapp.models.ReporteConsumo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("Clientes/reportes")
    suspend fun postReporteConsumo(
        @Query("email") email: String,
        @Body reportes: List<ReporteConsumo>
    ): Response<Void>
}
