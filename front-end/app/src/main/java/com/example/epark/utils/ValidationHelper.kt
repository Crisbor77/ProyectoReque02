package com.example.epark.utils

object ValidationHelper {

    /**
     * Valida que la tarjeta tenga exactamente 8 caracteres numéricos.
     */
    fun esTarjetaValida(numero: String): Boolean {
        val regex = Regex("^[0-9]{8}$")
        return numero.matches(regex)
    }

    /**
     * Valida formato MM/YY y que el mes sea válido (01-12).
     */
    fun esFechaValida(fecha: String): Boolean {
        val regex = Regex("^(0[1-9]|1[0-2])/[0-9]{2}$")
        return fecha.matches(regex)
    }

    /**
     * Valida que el CVC tenga exactamente 3 o 4 dígitos.
     */
    fun esCvcValido(cvc: String): Boolean {
        val regex = Regex("^[0-9]{3,4}$")
        return cvc.matches(regex)
    }

    /**
     * Valida placa de vehículo: alfanumérica de 4 a 7 caracteres.
     */
    fun esPlacaValida(placa: String): Boolean {
        val regex = Regex("^[A-Z0-9]{4,7}$")
        return placa.uppercase().matches(regex)
    }
}
