package com.example.myapp.repository

import android.content.Context
import com.example.myapp.model.Asistencia
import com.example.myapp.model.AsistenciaPeticion
import com.example.myapp.model.Fechas
import com.example.myapp.model.Historial
import com.example.myapp.model.Ubicacion
import com.example.myapp.model.Usuario
import com.example.myapp.model.aLocal
import com.example.myapp.model.aModelo

/**
 * Única puerta de entrada a las asistencias: los ViewModel le piden datos y no saben si vienen
 * de Xano (Retrofit) o de la copia guardada en el teléfono (Room).
 */
class AsistenciaRepository(context: Context) {

    private val api: ApiService = ApiCliente.servicio
    private val dao: AsistenciaDao = BaseDatosLocal.obtener(context).asistenciaDao()

    /**
     * Historial de una persona, o de todo el equipo si no se indica RUN; del más reciente al más antiguo.
     * Si Xano responde se actualiza la copia local; si no hay conexión se devuelve la copia guardada.
     */
    suspend fun historial(run: String? = null): Result<Historial> {
        val remoto = llamarApi {
            api.asistencias()
                .filter { run == null || it.run == run }
                .map { normalizar(it) }
                .sortedWith(compareByDescending<Asistencia> { it.fecha }.thenByDescending { it.entrada })
        }
        remoto.onSuccess { registros ->
            guardarCopia(run, registros)
            return Result.success(Historial(registros, desdeCopiaLocal = false))
        }

        val copia = leerCopia(run)
        if (copia.isNotEmpty()) return Result.success(Historial(copia, desdeCopiaLocal = true))
        return Result.failure(remoto.exceptionOrNull() ?: Exception("No se pudo cargar el historial"))
    }

    suspend fun registrarEntrada(usuario: Usuario, ubicacion: Ubicacion?): Result<Asistencia> =
        llamarApi {
            val peticion = AsistenciaPeticion(
                run = usuario.run, nombre = usuario.nombre, fecha = Fechas.hoy(), entrada = Fechas.horaActual(),
                salida = SIN_SALIDA, latitud = ubicacion?.latitud ?: SIN_UBICACION,
                longitud = ubicacion?.longitud ?: SIN_UBICACION, manual = false
            )
            normalizar(api.crearAsistencia(peticion)).also { dao.guardar(listOf(it.aLocal())) }
        }

    suspend fun registrarSalida(registro: Asistencia): Result<Asistencia> =
        llamarApi {
            val peticion = peticionDesde(registro).copy(salida = Fechas.horaActual())
            normalizar(api.actualizarAsistencia(registro.id, peticion)).also { dao.guardar(listOf(it.aLocal())) }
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

    private suspend fun guardarCopia(run: String?, registros: List<Asistencia>) {
        val locales = registros.map { it.aLocal() }
        if (run == null) dao.reemplazarTodas(locales) else dao.reemplazarDelTrabajador(run, locales)
    }

    private suspend fun leerCopia(run: String?): List<Asistencia> {
        val locales = if (run == null) dao.todas() else dao.delTrabajador(run)
        return locales.map { it.aModelo() }
    }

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
