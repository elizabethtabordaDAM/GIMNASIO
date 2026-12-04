package com.example.gimnasio.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GimnasioApiService {

    // ----- CRUD de ocupaciones -----
    @GET("ocupaciones")
    suspend fun getOcupaciones(): List<OcupacionDto>

    @POST("ocupaciones")
    suspend fun crearOcupacion(@Body body: OcupacionRequest): OcupacionDto

    @PUT("ocupaciones/{id}")
    suspend fun actualizarOcupacion(
        @Path("id") id: String,
        @Body body: OcupacionRequest
    ): OcupacionDto

    @DELETE("ocupaciones/{id}")
    suspend fun eliminarOcupacion(@Path("id") id: String): OcupacionDto

    // ----- Alternativas por músculo -----
    @GET("alternativas")
    suspend fun getAlternativas(@Query("musculo") musculo: String): List<AlternativaDto>

    // Alternativas del mismo tipo de movimiento (más precisas que por músculo)
    @GET("alternativas")
    suspend fun getAlternativasPorMovimiento(
        @Query("movimiento") movimiento: String
    ): List<AlternativaDto>
}