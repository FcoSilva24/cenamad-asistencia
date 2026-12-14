package com.example.myapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapp.model.Usuario

/** Guarda quién tiene la sesión abierta; MainActivity decide qué pantalla mostrar según este valor. */
class SesionViewModel : ViewModel() {
    var usuario by mutableStateOf<Usuario?>(null)
        private set

    /** Sin sesión: true muestra la pantalla de registro, false el login. */
    var mostrandoRegistro by mutableStateOf(false)
        private set

    fun iniciar(usuarioAutenticado: Usuario) {
        usuario = usuarioAutenticado
        mostrandoRegistro = false
    }

    fun cerrar() {
        usuario = null
    }

    fun abrirRegistro() {
        mostrandoRegistro = true
    }

    fun volverAlLogin() {
        mostrandoRegistro = false
    }
}
