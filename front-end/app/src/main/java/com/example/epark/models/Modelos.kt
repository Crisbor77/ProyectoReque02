package com.example.epark.models

import com.google.gson.annotations.SerializedName

data class ConductorLoginDTO(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String
)



data class ConductorDTO(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido1") val apellido1: String,
    @SerializedName("apellido2") val apellido2: String,
    @SerializedName("cedula") val cedula: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String
)

data class RespuestaApi(
    val mensaje: String?,
    val error: String?
)