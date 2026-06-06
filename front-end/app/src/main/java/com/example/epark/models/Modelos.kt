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
    @SerializedName("contrasena") val contrasena: String? = null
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
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double,
    @SerializedName("idMunicipalidad") val idMunicipalidad: Int? = null
)

data class SesionHistorialDTO(
    val id: Int,
    val fecha: String,
    val placa: String,
    val zona: String,
    val tiempo: String,
    val total: Double
)
