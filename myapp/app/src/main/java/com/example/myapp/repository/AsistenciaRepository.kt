package com.example.myapp.repository

import android.content.Context
import com.example.myapp.model.Asistencia
import com.example.myapp.model.AsistenciaPeticion
import com.example.myapp.model.Fechas
import com.example.myapp.model.Ubicacion
import com.example.myapp.model.Usuario

/** Única puerta de entrada a las asistencias: los ViewModel le piden datos y no saben de dónde vienen. */
class AsistenciaRepository(context: Context) {

    private val api: ApiService = ApiCliente.servicio

    /** Historial de una persona, o de todo el equipo si no se indica RUN; del más reciente al más antiguo. */
    suspend fun historial(run: String? = null): Result<List<Asistencia>> =
        llamarApi {
            api.asistencias()
                .filter { run == null || it.run == run }
                .map { normalizar(it) }
                .sortedWith(compareByDescending<Asistencia> { it.fecha }.thenByDescending { it.entrada })
        }

    suspend fun registrarEntrada(usuario: Usuario, ubicacion: Ubicacion?): Result<Asistencia> =
        llamarApi {
            val peticion = AsistenciaPeticion(
                run = usuario.run, nombre = usuario.nombre, fecha = Fechas.hoy(), entrada = Fechas.horaActual(),
                salida = SIN_SALIDA, latitud = ubicacion?.latitud ?: SIN_UBICACION,
                longitud = ubicacion?.longitud ?: SIN_UBICACION, manual = false
            )
            normalizar(api.crearAsistencia(peticion))
        }

    suspend fun registrarSalida(registro: Asistencia): Result<Asistencia> =
        llamarApi {
            val peticion = peticionDesde(registro).copy(salida = Fechas.horaActual())
            normalizar(api.actualizarAsistencia(registro.id, peticion))
        }

    /** Si la persona ya tiene registro ese día se corrige (PATCH); si no, se crea (POST). */
    suspend fun registrarManual(
        persona: Usuario, fecha: String, entrada: String, salida: String?, existente: Asistencia?
    ): Result<Asistencia> =
        llamarApi {
            val peticion = AsistenciaPeticion(
                run = persona.run, nombre = persona.nombre, fecha = fecha, entrada = entrada,
                salida = salida ?: SIN_SALIDA, latitud = existente?.latitud ?: SIN_UBICACION,
                longitud = existente?.longitud ?: SIN_UBICACION, manual = true
            )
            val guardado = if (existente == null) api.crearAsistencia(peticion)
            else api.actualizarAsistencia(existente.id, peticion)
            normalizar(guardado)
        }

    suspend fun eliminar(idAsistencia: Long): Result<Unit> =
        llamarApi { api.eliminarAsistencia(idAsistencia) }

    private fun peticionDesde(registro: Asistencia) = AsistenciaPeticion(
        run = registro.run, nombre = registro.nombre, fecha = registro.fecha, entrada = registro.entrada,
        salida = registro.salida ?: SIN_SALIDA, latitud = registro.latitud ?: SIN_UBICACION,
        longitud = registro.longitud ?: SIN_UBICACION, manual = registro.manual
    )

    /** Al leer, los "" y 0 que guarda Xano se convierten en null para que la app los trate como "sin dato". */
    private fun normalizar(registro: Asistencia) = registro.copy(
        salida = registro.salida?.takeIf { it != SIN_SALIDA },
        latitud = registro.latitud?.takeIf { it != SIN_UBICACION },
        longitud = registro.longitud?.takeIf { it != SIN_UBICACION }
    )

    private companion object {
        // Xano exige todos los campos: "sin salida" viaja como "" y "sin ubicación" como 0
        const val SIN_SALIDA = ""
        const val SIN_UBICACION = 0.0
    }
}
