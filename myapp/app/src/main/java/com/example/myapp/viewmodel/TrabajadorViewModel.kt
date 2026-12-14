package com.example.myapp.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Asistencia
import com.example.myapp.model.Fechas
import com.example.myapp.model.Indicadores
import com.example.myapp.model.Usuario
import com.example.myapp.repository.AsistenciaRepository
import com.example.myapp.repository.RecursosNativos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Jornada personal: lo usa el trabajador y también el administrador en su pestaña "Mi jornada". */
class TrabajadorViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = AsistenciaRepository(app)
    private var usuario: Usuario? = null

    var historial by mutableStateOf<List<Asistencia>>(emptyList())
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var registrando by mutableStateOf(false)
        private set
    var sinConexion by mutableStateOf(false)
        private set

    val asistenciaDeHoy: Asistencia?
        get() = historial.firstOrNull { it.fecha == Fechas.hoy() }

    val minutosTrabajadosSemana: Int
        get() = Indicadores.minutosTrabajados(registrosDeLaSemana())

    val diasTrabajadosSemana: Int
        get() = registrosDeLaSemana().size

    /** Días registrados sobre los días hábiles transcurridos de la semana (máximo 5). */
    val porcentajeAsistencia: Int
        get() {
            val diasEsperados = minOf(5, Fechas.diaDeLaSemana(Fechas.hoy()))
            return minOf(100, diasTrabajadosSemana * 100 / diasEsperados)
        }

    private fun registrosDeLaSemana(): List<Asistencia> =
        Indicadores.deLaSemana(historial, Fechas.inicioDeSemana(Fechas.hoy()))

    fun cargar(nuevoUsuario: Usuario) {
        if (usuario?.run != nuevoUsuario.run) historial = emptyList()
        usuario = nuevoUsuario
        cargarHistorial()
    }

    fun avisar(texto: String) {
        mensaje = texto
    }

    fun mensajeVisto() {
        mensaje = null
    }

    private fun cargarHistorial() {
        val run = usuario?.run ?: return
        viewModelScope.launch {
            repositorio.historial(run)
                .onSuccess { resultado ->
                    historial = resultado.registros
                    sinConexion = resultado.desdeCopiaLocal
                }
                .onFailure { error -> mensaje = error.message }
        }
    }

    /** Marca la entrada si hoy no hay registro, o la salida si la jornada sigue abierta. */
    fun marcar(foto: Bitmap) {
        val persona = usuario ?: return
        if (registrando) return
        registrando = true

        viewModelScope.launch {
            // Se lee el historial de nuevo para decidir con datos frescos y no duplicar la entrada del día
            repositorio.historial(persona.run)
                .onSuccess { resultado ->
                    historial = resultado.registros
                    sinConexion = resultado.desdeCopiaLocal
                    if (resultado.desdeCopiaLocal) {
                        mensaje = "Sin conexión: la marca necesita internet"
                    } else {
                        guardarFotoYRegistrar(persona, foto)
                    }
                }
                .onFailure { error -> mensaje = error.message }
            registrando = false
        }
    }

    private suspend fun guardarFotoYRegistrar(persona: Usuario, foto: Bitmap) {
        val contexto = getApplication<Application>()
        val registroDeHoy = asistenciaDeHoy
        if (registroDeHoy?.salida != null) {
            mensaje = "Tu jornada de hoy ya está completa"
            return
        }
        val tipoDeMarca = if (registroDeHoy == null) "entrada" else "salida"

        withContext(Dispatchers.IO) {
            RecursosNativos.guardarFoto(contexto, foto, "${persona.run}_${Fechas.hoy()}_$tipoDeMarca")
        }

        if (registroDeHoy == null) {
            val ubicacion = RecursosNativos.ubicacionActual(contexto)
            val avisoUbicacion = if (ubicacion == null) " (sin ubicación)" else ""
            repositorio.registrarEntrada(persona, ubicacion)
                .onSuccess { nuevo ->
                    historial = listOf(nuevo) + historial
                    mensaje = "Entrada registrada a las ${nuevo.entrada}$avisoUbicacion"
                }
                .onFailure { error -> mensaje = error.message }
        } else {
            repositorio.registrarSalida(registroDeHoy)
                .onSuccess { cerrado ->
                    historial = historial.map { if (it.id == cerrado.id) cerrado else it }
                    mensaje = "Salida registrada a las ${cerrado.salida}"
                }
                .onFailure { error -> mensaje = error.message }
        }
    }
}
