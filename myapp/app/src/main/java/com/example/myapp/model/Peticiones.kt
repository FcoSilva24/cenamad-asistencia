package com.example.myapp.model

import com.google.gson.annotations.SerializedName

// Cuerpos JSON que la app envía a Xano y formato de los errores que recibe

data class LoginPeticion(val run: String, val password: String)

data class RegistroPeticion(val run: String, val password: String)

data class RutAutorizadoPeticion(
    @SerializedName("rut") val run: String,
    val nombre: String,
    val cargo: String,
    val rol: Rol
)

/**
 * Datos de una asistencia para crearla (POST) o actualizarla (PATCH).
 * Xano exige recibir todos los campos, así que "sin salida" se envía como "" y "sin ubicación" como 0.
 */
data class AsistenciaPeticion(
    val run: String,
    val nombre: String,
    val fecha: String,
    val entrada: String,
    val salida: String,
    val latitud: Double,
    val longitud: Double,
    val manual: Boolean
)

/** Xano responde los errores como {"code": "...", "message": "..."}. */
data class ErrorApi(val message: String?)
