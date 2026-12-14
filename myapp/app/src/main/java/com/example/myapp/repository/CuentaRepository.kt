package com.example.myapp.repository

import android.content.Context
import com.example.myapp.model.LoginPeticion
import com.example.myapp.model.RegistroPeticion
import com.example.myapp.model.Rol
import com.example.myapp.model.RutAutorizado
import com.example.myapp.model.RutAutorizadoPeticion
import com.example.myapp.model.Usuario

/** Cuentas de usuario: login, registro con RUT autorizado y la lista de RUTs que administra Jefatura. */
class CuentaRepository(context: Context) {

    private val api: ApiService = ApiCliente.servicio
    private val preferencias = context.getSharedPreferences(ARCHIVO_PREFERENCIAS, Context.MODE_PRIVATE)

    suspend fun autenticar(run: String, password: String): Result<Usuario> =
        llamarApi { api.login(LoginPeticion(run, password)) }

    /** Xano revisa que el RUT esté en la lista de autorizados; el nombre, cargo y rol salen de esa lista. */
    suspend fun registrar(run: String, password: String): Result<Usuario> =
        llamarApi { api.registro(RegistroPeticion(run, password)) }

    /** Todas las personas con cuenta (trabajadores y administradores), ordenadas por nombre. */
    suspend fun equipo(): Result<List<Usuario>> =
        llamarApi { api.usuarios().sortedBy { it.nombre } }

    suspend fun autorizados(): Result<List<RutAutorizado>> =
        llamarApi { api.rutsAutorizados().sortedBy { it.nombre } }

    suspend fun autorizar(run: String, nombre: String, cargo: String, rol: Rol): Result<RutAutorizado> =
        llamarApi { api.autorizarRut(RutAutorizadoPeticion(run, nombre, cargo, rol)) }

    /** Quita el RUT de la lista; Xano también borra la cuenta de esa persona. */
    suspend fun quitar(idAutorizado: Long): Result<Unit> =
        llamarApi { api.quitarRut(idAutorizado) }

    /** Recuerda quién fue el último en entrar, para el ingreso con huella. */
    fun guardarUltimoUsuario(idUsuario: Long) {
        preferencias.edit().putLong(CLAVE_ULTIMO_USUARIO, idUsuario).apply()
    }

    suspend fun ultimoUsuario(): Result<Usuario> {
        val idUsuario = preferencias.getLong(CLAVE_ULTIMO_USUARIO, SIN_USUARIO)
        if (idUsuario == SIN_USUARIO) {
            return Result.failure(Exception("Primero ingresa una vez con tu RUN y contraseña"))
        }
        return llamarApi { api.usuario(idUsuario) }
    }

    private companion object {
        const val ARCHIVO_PREFERENCIAS = "cenamad"
        const val CLAVE_ULTIMO_USUARIO = "ultimo_usuario"
        const val SIN_USUARIO = -1L
    }
}
