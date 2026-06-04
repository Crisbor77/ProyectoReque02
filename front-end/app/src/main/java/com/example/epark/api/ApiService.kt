package com.example.epark.api

import com.example.epark.models.ConductorDTO
import com.example.epark.models.ConductorLoginDTO
import com.example.epark.models.RespuestaApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/Conductores/login")
    suspend fun login(@Body loginData: ConductorLoginDTO): Response<ConductorDTO>

    @POST("api/Conductores/registrar")
    suspend fun registrar(@Body nuevoConductor: ConductorDTO): Response<RespuestaApi>
}