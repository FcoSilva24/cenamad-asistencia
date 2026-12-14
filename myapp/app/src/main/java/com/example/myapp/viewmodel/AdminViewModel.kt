package com.example.myapp.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Asistencia
import com.example.myapp.model.Fechas
import com.example.myapp.model.Indicadores
import com.example.myapp.model.Usuario
import com.example.myapp.model.Validators
import com.example.myapp.repository.AsistenciaRepository
import com.example.myapp.repository.CuentaRepository
import kotlinx.coroutines.launch

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = AsistenciaRepository(app)
    private val cuentas = CuentaRepository(app)

    var historial by mutableStateOf<List<Asistencia>>(emptyList())
        private set
    var equipo by mutableStateOf<List<Usuario>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var sinConexion by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    /** Registro que el administrador pidió eliminar; mientras no sea null se muestra la confirmación. */
    var registroPorEliminar by mutableStateOf<Asistencia?>(null)
        private set

    /** Personas con entrada marcada hoy y sin salida todavía. */
    val presentes: Int
        get() = historial.count { it.fecha == Fechas.hoy() && it.salida == null }

    val totalEquipo: Int
        get() = equipo.size

    // Indicadores de la semana actual (lunes a domingo)
    private val registrosSemana: List<Asistencia>
        get() = Indicadores.deLaSemana(historial, Fechas.inicioDeSemana(Fechas.hoy()))

    val asistenciaPorDia: List<Indicadores.DiaSemana>
        get() = Indicadores.asistenciaPorDia(historial, Fechas.inicioDeSemana(Fechas.hoy()))

    val minutosSemana: Int
        get() = Indicadores.minutosTrabajados(registrosSemana)

    val atrasosSemana: Int
        get() = Indicadores.atrasos(registrosSemana)

    val promedioEntradaSemana: String?
        get() = Indicadores.promedioEntrada(registrosSemana)

    // Campos del formulario de registro manual
    var runSeleccionado by mutableStateOf<String?>(null)
        private set
    var fecha by mutableStateOf(Fechas.hoy())
        private set
    var entrada by mutableStateOf("")
        private set
    var salida by mutableStateOf("")
        private set

    private var intentoGuardar by mutableStateOf(false)

    val trabajadorError: String?
        get() = if (intentoGuardar) Validators.validarTrabajador(runSeleccionado) else null
    val fechaError: String?
        get() = if (fecha.isNotEmpty() || intentoGuardar) Validators.validarFecha(fecha) else null
    val entradaError: String?
        get() = if (entrada.isNotEmpty() || intentoGuardar) Validators.validarHora(entrada) else null
    val salidaError: String?
        get() = if (salida.isNotEmpty() || intentoGuardar) Validators.validarSalida(entrada, salida) else null

    val fechaValida: Boolean
        get() = fecha.isNotEmpty() && Validators.validarFecha(fecha) == null
    val entradaValida: Boolean
        get() = entrada.isNotEmpty() && Validators.validarHora(entrada) == null
    val salidaValida: Boolean
        get() = salida.isNotEmpty() && Validators.validarSalida(entrada, salida) == null

    fun seleccionarTrabajador(run: String) {
        runSeleccionado = run
    }

    fun escribirFecha(texto: String) {
        fecha = texto.filter { it.isDigit() || it == '-' }.take(10)
    }

    fun escribirEntrada(texto: String) {
        entrada = texto.filter { it.isDigit() || it == ':' }.take(5)
    }

    fun escribirSalida(texto: String) {
        salida = texto.filter { it.isDigit() || it == ':' }.take(5)
    }

    fun mensajeVisto() {
        mensaje = null
    }

    fun cargar() {
        cargando = true
        viewModelScope.launch {
            repositorio.historial()
                .onSuccess { resultado ->
                    historial = resultado.registros
                    sinConexion = resultado.desdeCopiaLocal
                }
                .onFailure { error -> mensaje = error.message }
            cuentas.equipo()
                .onSuccess { equipo = it }
            cargando = false
        }
    }

    fun guardar() {
        intentoGuardar = true
        val persona = equipo.firstOrNull { it.run == runSeleccionado }
        if (persona == null || fechaError != null || entradaError != null || salidaError != null) return
        val existente = historial.firstOrNull { it.run == persona.run && it.fecha == fecha }

        viewModelScope.launch {
            repositorio.registrarManual(persona, fecha, entrada, salida.ifBlank { null }, existente)
                .onSuccess { registro ->
                    mensaje = "Asistencia de ${registro.nombre} registrada"
                    limpiarFormulario()
                    cargar()
                }
                .onFailure { error -> mensaje = error.message }
        }
    }

    fun pedirEliminar(registro: Asistencia) {
        registroPorEliminar = registro
    }

    fun cancelarEliminar() {
        registroPorEliminar = null
    }

    fun confirmarEliminar() {
        val registro = registroPorEliminar ?: return
        registroPorEliminar = null
        viewModelScope.launch {
            repositorio.eliminar(registro.id)
                .onSuccess {
                    historial = historial.filter { it.id != registro.id }
                    mensaje = "Registro de ${registro.nombre} eliminado"
                }
                .onFailure { error -> mensaje = error.message }
        }
    }

    private fun limpiarFormulario() {
        runSeleccionado = null
        fecha = Fechas.hoy()
        entrada = ""
        salida = ""
        intentoGuardar = false
    }
}
