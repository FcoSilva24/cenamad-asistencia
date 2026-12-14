package com.example.myapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla de Room (SQLite) con la copia local de las asistencias, para verlas sin internet. */
@Entity(tableName = "asistencia_local")
data class AsistenciaLocal(
    @PrimaryKey val id: Long,
    val run: String,
    val nombre: String,
    val fecha: String,
    val entrada: String,
    val salida: String?,
    val latitud: Double?,
    val longitud: Double?,
    val manual: Boolean
)

fun Asistencia.aLocal() = AsistenciaLocal(id, run, nombre, fecha, entrada, salida, latitud, longitud, manual)

fun AsistenciaLocal.aModelo() = Asistencia(id, run, nombre, fecha, entrada, salida, latitud, longitud, manual)
