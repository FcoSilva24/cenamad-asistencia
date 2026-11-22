package com.example.myapp.repository

import android.content.Context
import android.util.Log
import com.example.myapp.model.Asistencia
import com.example.myapp.model.AsistenciaPeticion
import com.example.myapp.model.ErrorApi
import com.example.myapp.model.Fechas
import com.example.myapp.model.LoginPeticion
import com.example.myapp.model.Rol
import com.example.myapp.model.Ubicacion
import com.example.myapp.model.Usuario
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Única puerta de entrada a los datos: los ViewModel le piden datos y no saben si vienen
 * de Xano o del teléfono. Cada llamada devuelve un Result con el dato o con el error.
 */
class AsistenciaRepository(context: Context) {

    private val api: ApiService = ApiCliente.servicio
    private val preferencias = context.getSharedPreferences(ARCHIVO_PREFERENCIAS, Context.MODE_PRIVATE)

    suspend fun autenticar(run: String, password: String): Result<Usuario> =
        llamar { api.login(LoginPeticion(run, password)) }

    suspend fun trabajadores(): Result<List<Usuario>> =
        llamar { api.usuarios().filter { it.rol == Rol.TRABAJADOR }.sortedBy { it.nombre } }

    /** Historial de un trabajador, o de todo el equipo si no se indica RUN; del más reciente al más antiguo. */
    suspend fun historial(run: String? = null): Result<List<Asistencia>> =
        llamar {
            api.asistencias()
                .filter { run == null || it.run == run }
                .map { normalizar(it) }
                .sortedWith(compareByDescending<Asistencia> { it.fecha }.thenByDescending { it.entrada })
        }

    suspend fun registrarEntrada(usuario: Usuario, ubicacion: Ubicacion?): Result<Asistencia> =
        llamar {
            val peticion = AsistenciaPeticion(
                run = usuario.run, nombre = usuario.nombre, fecha = Fechas.hoy(), entrada = Fechas.horaActual(),
                salida = SIN_SALIDA, latitud = ubicacion?.latitud ?: SIN_UBICACION,
                longitud = ubicacion?.longitud ?: SIN_UBICACION, manual = false
            )
            normalizar(api.crearAsistencia(peticion))
        }

    suspend fun registrarSalida(registro: Asistencia): Result<Asistencia> =
        llamar {
            val peticion = peticionDesde(registro).copy(salida = Fechas.horaActual())
            normalizar(api.actualizarAsistencia(registro.id, peticion))
        }

    /** Si el trabajador ya tiene registro ese día se corrige (PATCH); si no, se crea (POST). */
    suspend fun registrarManual(
        trabajador: Usuario, fecha: String, entrada: String, salida: String?, existente: Asistencia?
    ): Result<Asistencia> =
        llamar {
            val peticion = AsistenciaPeticion(
                run = trabajador.run, nombre = trabajador.nombre, fecha = fecha, entrada = entrada,
                salida = salida ?: SIN_SALIDA, latitud = existente?.latitud ?: SIN_UBICACION,
                longitud = existente?.longitud ?: SIN_UBICACION, manual = true
            )
            val guardado = if (existente == null) api.crearAsistencia(peticion)
            else api.actualizarAsistencia(existente.id, peticion)
            normalizar(guardado)
        }

    suspend fun eliminar(idAsistencia: Long): Result<Unit> =
        llamar { api.eliminarAsistencia(idAsistencia) }

    /** Recuerda quién fue el último en entrar, para el ingreso con huella. */
    fun guardarUltimoUsuario(idUsuario: Long) {
        preferencias.edit().putLong(CLAVE_ULTIMO_USUARIO, idUsuario).apply()
    }

    suspend fun ultimoUsuario(): Result<Usuario> {
        val idUsuario = preferencias.getLong(CLAVE_ULTIMO_USUARIO, SIN_USUARIO)
        if (idUsuario == SIN_USUARIO) {
            return Result.failure(Exception("Primero ingresa una vez con tu RUN y contraseña"))
        }
        return llamar { api.usuario(idUsuario) }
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

    /** Ejecuta una llamada a la API y convierte las excepciones en mensajes para el usuario. */
    private suspend fun <T> llamar(peticion: suspend () -> T): Result<T> =
        try {
            Result.success(peticion())
        } catch (error: HttpException) {
            Result.failure(Exception(mensajeDelServidor(error)))
        } catch (error: IOException) {
            Log.e(ETIQUETA_LOG, "Sin conexión con la API", error)
            Result.failure(Exception("No se pudo conectar con el servidor. Revisa tu conexión a internet"))
        } catch (error: CancellationException) {
            // Si la pantalla se cerró, la corrutina debe cancelarse normalmente
            throw error
        } catch (error: Exception) {
            // Por ejemplo, el servidor respondió null o un JSON con otra forma
            Log.e(ETIQUETA_LOG, "Respuesta inesperada de la API", error)
            Result.failure(Exception("El servidor respondió con datos inesperados"))
        }

    private fun mensajeDelServidor(error: HttpException): String {
        if (error.code() == CODIGO_DEMASIADAS_SOLICITUDES) {
            return "Demasiadas solicitudes seguidas. Espera unos segundos e intenta de nuevo"
        }
        val cuerpo = error.response()?.errorBody()?.string()
        val mensaje = try {
            Gson().fromJson(cuerpo, ErrorApi::class.java)?.message
        } catch (formatoInvalido: JsonSyntaxException) {
            null
        }
        return mensaje ?: "Error del servidor (código ${error.code()})"
    }

    private companion object {
        // Etiqueta para filtrar los errores en el Logcat de Android Studio
        const val ETIQUETA_LOG = "CENAMAD"
        const val ARCHIVO_PREFERENCIAS = "cenamad"
        const val CLAVE_ULTIMO_USUARIO = "ultimo_usuario"
        const val SIN_USUARIO = -1L
        // Xano exige todos los campos: "sin salida" viaja como "" y "sin ubicación" como 0
        const val SIN_SALIDA = ""
        const val SIN_UBICACION = 0.0
        // El plan gratuito de Xano permite 10 solicitudes cada 20 segundos; si se supera responde 429
        const val CODIGO_DEMASIADAS_SOLICITUDES = 429
    }
}
