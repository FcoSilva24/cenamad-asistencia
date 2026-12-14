package com.example.myapp.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Usuario
import com.example.myapp.model.Validators
import com.example.myapp.repository.CuentaRepository
import kotlinx.coroutines.launch

class RegistroViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = CuentaRepository(app)

    var run by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set
    var verPassword by mutableStateOf(false)
        private set
    var cargando by mutableStateOf(false)
        private set
    var errorGeneral by mutableStateOf<String?>(null)
        private set

    private var intentoEnviar by mutableStateOf(false)

    val runError: String?
        get() = if (run.isNotEmpty() || intentoEnviar) Validators.validarRun(run) else null
    val passwordError: String?
        get() = if (password.isNotEmpty() || intentoEnviar) Validators.validarPassword(password) else null
    val confirmacionError: String?
        get() = if (confirmacion.isNotEmpty() || intentoEnviar) Validators.validarConfirmacion(password, confirmacion) else null

    val runValido: Boolean
        get() = run.isNotEmpty() && Validators.validarRun(run) == null
    val passwordValida: Boolean
        get() = password.isNotEmpty() && Validators.validarPassword(password) == null
    val confirmacionValida: Boolean
        get() = confirmacion.isNotEmpty() && Validators.validarConfirmacion(password, confirmacion) == null

    fun escribirRun(texto: String) {
        run = texto.filter { it.isDigit() || it == 'k' || it == 'K' || it == '-' }.uppercase().take(10)
        errorGeneral = null
    }

    fun escribirPassword(texto: String) {
        password = texto
        errorGeneral = null
    }

    fun escribirConfirmacion(texto: String) {
        confirmacion = texto
        errorGeneral = null
    }

    fun alternarPassword() {
        verPassword = !verPassword
    }

    fun registrar(onExito: (Usuario) -> Unit) {
        intentoEnviar = true
        if (runError != null || passwordError != null || confirmacionError != null) return

        cargando = true
        viewModelScope.launch {
            repositorio.registrar(run, password)
                .onSuccess { usuario ->
                    repositorio.guardarUltimoUsuario(usuario.id)
                    onExito(usuario)
                }
                .onFailure { error -> errorGeneral = error.message }
            cargando = false
        }
    }
}
