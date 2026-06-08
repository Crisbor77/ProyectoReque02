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
    @GET("api/Vehiculos/usuario/{id}")
    suspend fun getVehiculos(@Path("id") id: Int): Response<List<VehiculoDTO>>

    @POST("api/Vehiculos/registrar")
    suspend fun registrarVehiculo(@Body vehiculo: VehiculoDTO): Response<Unit>

    @PUT("api/Vehiculos/editar/{numeroPlaca}")
    suspend fun editarVehiculo(@Path("numeroPlaca") placa: String, @Body vehiculo: VehiculoDTO): Response<Unit>

    @DELETE("api/Vehiculos/eliminar/{numeroPlaca}")
    suspend fun eliminarVehiculo(@Path("numeroPlaca") numeroPlaca: String): Response<Unit>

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

    @POST("api/Zonas/registrar")
    suspend fun registrarZona(@Body zona: ZonaDTO): Response<Unit>

    @PUT("api/Zonas/editar/{zonaId}")
    suspend fun editarZona(@Path("zonaId") zonaId: Int, @Body zona: ZonaDTO): Response<Unit>

    @PUT("api/Zonas/tarifa/{zonaId}")
    suspend fun actualizarTarifa(@Path("zonaId") zonaId: Int, @Body nuevaTarifa: Double): Response<Unit>

    @PUT("api/Zonas/desactivar/{zonaId}")
    suspend fun desactivarZona(@Path("zonaId") zonaId: Int): Response<Unit>

    @PUT("api/Zonas/activar/{zonaId}")
    suspend fun activarZona(@Path("zonaId") zonaId: Int): Response<Unit>

    @GET("api/Zonas/historial-tarifa/{zonaId}")
    suspend fun getHistorialTarifa(@Path("zonaId") zonaId: Int): Response<List<HistorialTarifaDTO>>

    // --- Sesiones de Parqueo ---
    @POST("api/Sesiones/iniciar")
    suspend fun iniciarSesion(@Body sesion: SesionDTO): Response<Unit>

    @GET("api/Sesiones/activa/{id}")
    suspend fun getSesionActiva(@Path("id") id: Int): Response<SesionDTO>

    @PUT("api/Sesiones/finalizar/{sesionId}")
    suspend fun finalizarSesion(@Path("sesionId") sesionId: Int): Response<Unit>

    @GET("api/Sesiones/historial/{id}")
    suspend fun getHistorialSesiones(@Path("id") id: Int): Response<List<SesionHistorialDTO>>

    // --- Pagos ---
    @POST("api/Pagos/realizar")
    suspend fun realizarPago(@Body pago: PagoDTO): Response<ComprobanteResponse>

    @GET("api/Pagos/historial/{id}")
    suspend fun getHistorialPagos(@Path("id") id: Int): Response<List<PagoDTO>>

    // --- Multas ---
    @GET("api/Multas/usuario/{id}")
    suspend fun getMultas(@Path("id") id: Int): Response<List<MultaDTO>>

    // --- Reportes (Admin) ---
    @POST("api/Reportes/resumen")
    suspend fun getReporteResumen(@Body filtro: ReporteFiltroDTO): Response<ReporteResumenDTO>

    @POST("api/Reportes/zonas")
    suspend fun getReporteZonas(@Body filtro: ReporteFiltroDTO): Response<List<ReporteZonaDTO>>
}
