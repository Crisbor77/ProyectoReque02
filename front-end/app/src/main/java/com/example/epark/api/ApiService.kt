package com.example.epark.api

import com.example.epark.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // --- Autenticación ---
    @POST("api/Conductores/login")
    suspend fun login(@Body loginData: ConductorLoginDTO): Response<ConductorDTO>

    @POST("api/Conductores/registrar")
    suspend fun registrar(@Body nuevoConductor: ConductorDTO): Response<RespuestaApi>

    // --- Gestión de Perfil ---
    @GET("api/Conductores/perfil/{id}")
    suspend fun getPerfil(@Path("id") id: Int): Response<ConductorDTO>

    @PUT("api/Conductores/perfil/{id}")
    suspend fun updatePerfil(@Path("id") id: Int, @Body perfil: ConductorDTO): Response<RespuestaApi>

    // --- Vehículos ---
    @DELETE("api/Vehiculos/eliminar/{numeroPlaca}")
    suspend fun eliminarVehiculo(@Path("numeroPlaca") numeroPlaca: String): Response<Unit>

    @POST("api/Vehiculos/registrar")
    suspend fun registrarVehiculo(@Body vehiculo: VehiculoDTO): Response<Unit>

    // --- Tarjetas ---
    @POST("api/Tarjetas/registrar")
    suspend fun registrarTarjeta(@Body tarjeta: TarjetaDTO): Response<Unit>

    @GET("api/Tarjetas/usuario/{id}")
    suspend fun getTarjetasUsuario(@Path("id") id: Int): Response<List<TarjetaDTO>>

    @DELETE("api/Tarjetas/eliminar/{tarjetaId}")
    suspend fun eliminarTarjeta(@Path("tarjetaId") tarjetaId: Int): Response<Unit>

    // --- Zonas y Municipalidades ---
    @GET("api/Zonas/municipalidades")
    suspend fun getMunicipalidades(): Response<List<MunicipalityDTO>>

    @GET("api/Zonas/municipalidad/{id}")
    suspend fun getZonasPorMunicipalidad(@Path("id") id: Int): Response<List<ZonaDTO>>

    @PUT("api/Zonas/editar/{zonaId}")
    suspend fun editarZona(@Path("zonaId") zonaId: Int, @Body zona: ZonaDTO): Response<Unit>

    // --- Sesiones (Historial) ---
    @GET("api/Sesiones/usuario/{id}")
    suspend fun getHistorialSesiones(@Path("id") id: Int): Response<List<SesionHistorialDTO>>
}
