package com.example.myapp.model

import com.google.gson.annotations.SerializedName

enum class Rol(val etiqueta: String) {
    TRABAJADOR("Trabajador"),
    ADMINISTRADOR("Administrador");

    val esAdministrador: Boolean
        get() = this != TRABAJADOR
}

data class Usuario(
    val id: Long,
    // En Xano las columnas se llaman "rut" porque Xano no permite guardar en un campo llamado "run"
    @SerializedName(value = "rut", alternate = ["run"])
    val run: String,
    val nombre: String,
    val cargo: String,
    val rol: Rol
) {
    val iniciales: String
        get() = nombre.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    val primerNombre: String
        get() = nombre.substringBefore(" ")
}

data class Asistencia(
    val id: Long,
    // En Xano la columna se llama "rut" porque Xano no permite guardar en un campo llamado "run"
    @SerializedName(value = "rut", alternate = ["run"])
    val run: String,
    val nombre: String,
    val fecha: String,
    val entrada: String,
    val salida: String?,
    val latitud: Double?,
    val longitud: Double?,
    val manual: Boolean
)

/** Historial leído por el repositorio; desdeCopiaLocal = true si no hubo internet y viene de Room. */
data class Historial(val registros: List<Asistencia>, val desdeCopiaLocal: Boolean)

data class Ubicacion(val latitud: Double, val longitud: Double)
