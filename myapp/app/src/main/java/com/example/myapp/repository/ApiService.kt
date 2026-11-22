package com.example.myapp.repository

import com.example.myapp.model.Asistencia
import com.example.myapp.model.AsistenciaPeticion
import com.example.myapp.model.LoginPeticion
import com.example.myapp.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/** Los 7 endpoints de la API en Xano. Retrofit genera la implementación de esta interfaz. */
interface ApiService {

    @POST("login")
    suspend fun login(@Body peticion: LoginPeticion): Usuario

    @GET("usuario")
    suspend fun usuarios(): List<Usuario>

    @GET("usuario/{id}")
    suspend fun usuario(@Path("id") idUsuario: Long): Usuario

    @GET("asistencia")
    suspend fun asistencias(): List<Asistencia>

    @POST("asistencia")
    suspend fun crearAsistencia(@Body peticion: AsistenciaPeticion): Asistencia

    @PATCH("asistencia/{id}")
    suspend fun actualizarAsistencia(@Path("id") idAsistencia: Long, @Body peticion: AsistenciaPeticion): Asistencia

    @DELETE("asistencia/{id}")
    suspend fun eliminarAsistencia(@Path("id") idAsistencia: Long)
}
