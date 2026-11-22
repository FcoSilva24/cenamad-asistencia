package com.example.myapp.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Rol
import com.example.myapp.model.Usuario
import com.example.myapp.model.Validators
import com.example.myapp.repository.AsistenciaRepository
import kotlinx.coroutines.launch

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = AsistenciaRepository(app)

    var rol by mutableStateOf(Rol.TRABAJADOR)
        private set
    var run by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var verPassword by mutableStateOf(false)
        private set
    var cargando by mutableStateOf(false)
        private set
    var errorGeneral by mutableStateOf<String?>(null)
        private set

    // Se activa al presionar "Ingresar" para mostrar los errores de los campos vacíos
    private var intentoEnviar by mutableStateOf(false)

    val runError: String?
        get() = if (run.isNotEmpty() || intentoEnviar) Validators.validarRun(run) else null
    val passwordError: String?
        get() = if (password.isNotEmpty() || intentoEnviar) Validators.validarPassword(password) else null

    val runValido: Boolean
        get() = run.isNotEmpty() && Validators.validarRun(run) == null
    val passwordValida: Boolean
        get() = password.isNotEmpty() && Validators.validarPassword(password) == null

    fun cambiarRol(nuevoRol: Rol) {
        rol = nuevoRol
        errorGeneral = null
    }

    fun escribirRun(texto: String) {
        run = texto.filter { it.isDigit() || it == 'k' || it == 'K' || it == '-' }.uppercase().take(10)
        errorGeneral = null
    }

    fun escribirPassword(texto: String) {
        password = texto
        errorGeneral = null
    }

    fun alternarPassword() {
        verPassword = !verPassword
    }

    fun mostrarError(texto: String) {
        errorGeneral = texto
    }

    fun ingresar(onExito: (Usuario) -> Unit) {
        intentoEnviar = true
        if (runError != null || passwordError != null) return

        cargando = true
        viewModelScope.launch {
            repositorio.autenticar(run, password)
                .onSuccess { usuario ->
                    if (usuario.rol != rol) {
                        errorGeneral = "Esta cuenta no tiene acceso como ${rol.etiqueta}"
                    } else {
                        repositorio.guardarUltimoUsuario(usuario.id)
                        limpiarFormulario()
                        onExito(usuario)
                    }
                }
                .onFailure { error -> errorGeneral = error.message }
            cargando = false
        }
    }

    fun entrarConHuella(onExito: (Usuario) -> Unit) {
        cargando = true
        viewModelScope.launch {
            repositorio.ultimoUsuario()
                .onSuccess { usuario ->
                    limpiarFormulario()
                    onExito(usuario)
                }
                .onFailure { error -> errorGeneral = error.message }
            cargando = false
        }
    }

    private fun limpiarFormulario() {
        run = ""
        password = ""
        verPassword = false
        intentoEnviar = false
        errorGeneral = null
    }
}
