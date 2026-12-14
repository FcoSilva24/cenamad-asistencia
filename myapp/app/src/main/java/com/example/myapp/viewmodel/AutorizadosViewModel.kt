package com.example.myapp.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Rol
import com.example.myapp.model.RutAutorizado
import com.example.myapp.model.Validators
import com.example.myapp.repository.CuentaRepository
import kotlinx.coroutines.launch

/** Lista de RUTs habilitados para crear cuenta. Solo la usa Jefatura. */
class AutorizadosViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = CuentaRepository(app)

    var autorizados by mutableStateOf<List<RutAutorizado>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var porQuitar by mutableStateOf<RutAutorizado?>(null)
        private set

    // Formulario para habilitar un RUT nuevo
    var run by mutableStateOf("")
        private set
    var nombre by mutableStateOf("")
        private set
    var cargo by mutableStateOf("")
        private set
    var rol by mutableStateOf(Rol.TRABAJADOR)
        private set

    private var intentoGuardar by mutableStateOf(false)

    val runError: String?
        get() = when {
            run.isEmpty() && !intentoGuardar -> null
            Validators.validarRun(run) != null -> Validators.validarRun(run)
            autorizados.any { it.run == run } -> "Este RUT ya está en la lista"
            else -> null
        }
    val nombreError: String?
        get() = if (nombre.isNotEmpty() || intentoGuardar) Validators.validarNombre(nombre) else null
    val cargoError: String?
        get() = if (cargo.isNotEmpty() || intentoGuardar) Validators.validarCargo(cargo) else null

    val runValido: Boolean
        get() = run.isNotEmpty() && runError == null
    val nombreValido: Boolean
        get() = nombre.isNotEmpty() && Validators.validarNombre(nombre) == null
    val cargoValido: Boolean
        get() = cargo.isNotEmpty() && Validators.validarCargo(cargo) == null

    fun escribirRun(texto: String) {
        run = texto.filter { it.isDigit() || it == 'k' || it == 'K' || it == '-' }.uppercase().take(10)
    }

    fun escribirNombre(texto: String) {
        nombre = texto.take(60)
    }

    fun escribirCargo(texto: String) {
        cargo = texto.take(40)
    }

    fun elegirRol(nuevoRol: Rol) {
        rol = nuevoRol
    }

    fun mensajeVisto() {
        mensaje = null
    }

    fun cargar() {
        cargando = true
        viewModelScope.launch {
            repositorio.autorizados()
                .onSuccess { autorizados = it }
                .onFailure { error -> mensaje = error.message }
            cargando = false
        }
    }

    fun guardar() {
        intentoGuardar = true
        if (runError != null || nombreError != null || cargoError != null) return

        viewModelScope.launch {
            repositorio.autorizar(run, nombre.trim(), cargo.trim(), rol)
                .onSuccess { nuevo ->
                    autorizados = (autorizados + nuevo).sortedBy { it.nombre }
                    mensaje = "${nuevo.nombre} ya puede crear su cuenta"
                    limpiarFormulario()
                }
                .onFailure { error -> mensaje = error.message }
        }
    }

    fun pedirQuitar(autorizado: RutAutorizado) {
        porQuitar = autorizado
    }

    fun cancelarQuitar() {
        porQuitar = null
    }

    fun confirmarQuitar() {
        val autorizado = porQuitar ?: return
        porQuitar = null
        viewModelScope.launch {
            repositorio.quitar(autorizado.id)
                .onSuccess {
                    autorizados = autorizados.filter { it.id != autorizado.id }
                    mensaje = "${autorizado.nombre} fue quitado de la lista"
                }
                .onFailure { error -> mensaje = error.message }
        }
    }

    private fun limpiarFormulario() {
        run = ""
        nombre = ""
        cargo = ""
        rol = Rol.TRABAJADOR
        intentoGuardar = false
    }
}
