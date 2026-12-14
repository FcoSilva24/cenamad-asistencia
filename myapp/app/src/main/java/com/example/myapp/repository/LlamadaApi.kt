package com.example.myapp.repository

import android.util.Log
import com.example.myapp.model.ErrorApi
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

// Etiqueta para filtrar los errores en el Logcat de Android Studio
private const val ETIQUETA_LOG = "CENAMAD"

// El plan gratuito de Xano permite 10 solicitudes cada 20 segundos; si se supera responde 429
private const val CODIGO_DEMASIADAS_SOLICITUDES = 429

/** Ejecuta una llamada a la API y convierte las excepciones en mensajes para el usuario. */
suspend fun <T> llamarApi(peticion: suspend () -> T): Result<T> =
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
