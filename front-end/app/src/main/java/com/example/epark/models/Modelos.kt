package com.example.epark.models

import com.google.gson.annotations.SerializedName

data class ConductorLoginDTO(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String
)

data class ConductorDTO(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido1") val apellido1: String,
    @SerializedName("apellido2") val apellido2: String,
    @SerializedName("cedula") val cedula: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String? = null,
    @SerializedName("rol") val rol: String? = null,
    @SerializedName("token") val token: String? = null
)

data class RespuestaApi(
    val mensaje: String?,
    val error: String?
)

data class VehiculoDTO(
    @SerializedName("numeroPlaca") val numeroPlaca: String,
    @SerializedName("marca") val marca: String,
    @SerializedName("modelo") val modelo: String,
    @SerializedName("idUsuario") val idUsuario: Int? = null
)

data class TarjetaDTO(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("numero") val numero: String,
    @SerializedName("fechaExpiracion") val fechaExpiracion: String,
    @SerializedName("cvv") val cvv: String,
    @SerializedName("idUsuario") val idUsuario: Int
)

data class ZonaDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("espaciosTotales") val espaciosTotales: Int,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null,
    @SerializedName("idMunicipalidad") val idMunicipalidad: Int? = null,
    @SerializedName("precioPorHora") val precioPorHora: Double? = null,
    @SerializedName("horario") val horario: String? = null,
    @SerializedName("activa") val activa: Boolean? = null
)

data class MunicipalityDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cantidadZonas") val cantidadZonas: Int,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class SesionHistorialDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("placa") val placa: String,
    @SerializedName("zona") val zona: String,
    @SerializedName("tiempo") val tiempo: String,
    @SerializedName("total") val total: Double,
    @SerializedName("municipalidad") val municipalidad: String? = null,
    @SerializedName("espacio") val espacio: String? = null
)

// Sesión activa — se usa para iniciar y consultar la sesión en curso
data class SesionDTO(
    @SerializedName("sesionId") val sesionId: Int? = null,
    @SerializedName("numeroEspacio") val numeroEspacio: Int,
    @SerializedName("numeroPlaca") val numeroPlaca: String,
    @SerializedName("usuarioConductorId") val usuarioConductorId: Int,
    @SerializedName("zonaId") val zonaId: Int,
    @SerializedName("horaInicio") val horaInicio: String? = null,
    @SerializedName("tarifaAplicada") val tarifaAplicada: Double? = null,
    @SerializedName("costoActual") val costoActual: Double? = null,
    @SerializedName("estado") val estado: String? = null
)

// Multa de parqueo
data class MultaDTO(
    @SerializedName("multaId") val multaId: Int? = null,
    @SerializedName("numeroEspacio") val numeroEspacio: Int? = null,
    @SerializedName("numeroPlaca") val numeroPlaca: String? = null,
    @SerializedName("usuarioConductorId") val usuarioConductorId: Int? = null,
    @SerializedName("fechaHora") val fechaHora: String? = null,
    @SerializedName("monto") val monto: Double,
    @SerializedName("estado") val estado: String? = null
)

// Pago — se envía al backend para procesar una sesión o multa
data class PagoDTO(
    @SerializedName("usuarioConductorId") val usuarioConductorId: Int,
    @SerializedName("tipoReferencia") val tipoReferencia: String,   // "Sesion" o "Multa"
    @SerializedName("referenciaId") val referenciaId: Int,
    @SerializedName("monto") val monto: Double,
    @SerializedName("metodoPago") val metodoPago: String            // "Credito" o "Debito"
)

// Comprobante que devuelve el backend al pagar
data class ComprobanteResponse(
    @SerializedName("mensaje") val mensaje: String?,
    @SerializedName("comprobante") val comprobante: ComprobanteDTO?
)

data class ComprobanteDTO(
    @SerializedName("pagoId") val pagoId: Int,
    @SerializedName("tipoReferencia") val tipoReferencia: String?,
    @SerializedName("monto") val monto: Double,
    @SerializedName("metodoPago") val metodoPago: String?,
    @SerializedName("fechaPago") val fechaPago: String?,
    @SerializedName("numeroPlaca") val numeroPlaca: String?,
    @SerializedName("nombreZona") val nombreZona: String?,
    @SerializedName("numeroEspacio") val numeroEspacio: Int?,
    @SerializedName("estado") val estado: String?
)

// Filtro para reportes administrativos
data class ReporteFiltroDTO(
    @SerializedName("administradorId") val administradorId: Int,
    @SerializedName("fechaInicio") val fechaInicio: String,
    @SerializedName("fechaFin") val fechaFin: String
)

// Resumen general del reporte
data class ReporteResumenDTO(
    @SerializedName("totalSesiones") val totalSesiones: Int,
    @SerializedName("totalIngresos") val totalIngresos: Double,
    @SerializedName("totalMultas") val totalMultas: Int
)

// Ingresos por zona en el reporte
data class ReporteZonaDTO(
    @SerializedName("zonaId") val zonaId: Int,
    @SerializedName("nombreZona") val nombreZona: String,
    @SerializedName("totalSesiones") val totalSesiones: Int,
    @SerializedName("ingresosPorZona") val ingresosPorZona: Double
)

// Historial de cambios de tarifa por zona
data class HistorialTarifaDTO(
    @SerializedName("historialId") val historialId: Int,
    @SerializedName("zonaId") val zonaId: Int,
    @SerializedName("tarifaAnterior") val tarifaAnterior: Double,
    @SerializedName("tarifaNueva") val tarifaNueva: Double,
    @SerializedName("fechaCambio") val fechaCambio: String
)
