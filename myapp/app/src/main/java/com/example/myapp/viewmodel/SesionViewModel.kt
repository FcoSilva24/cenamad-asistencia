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

    fun iniciar(usuarioAutenticado: Usuario) {
        usuario = usuarioAutenticado
    }

    fun cerrar() {
        usuario = null
    }
}
