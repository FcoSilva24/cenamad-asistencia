package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.ui.AdminScreen
import com.example.myapp.ui.LoginScreen
import com.example.myapp.ui.RegistroScreen
import com.example.myapp.ui.TrabajadorScreen
import com.example.myapp.ui.theme.CenamadTheme
import com.example.myapp.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CenamadTheme {
                val sesion: SesionViewModel = viewModel()

                // Sin sesión: login o registro. Con sesión: la pantalla que corresponde al rol del RUT
                val estado = sesion.usuario to sesion.mostrandoRegistro
                Crossfade(targetState = estado, animationSpec = tween(300), label = "navegacion") { (usuario, registro) ->
                    when {
                        usuario == null && registro -> RegistroScreen(onRegistrado = sesion::iniciar, onVolver = sesion::volverAlLogin)
                        usuario == null -> LoginScreen(onLoginExitoso = sesion::iniciar, onCrearCuenta = sesion::abrirRegistro)
                        usuario.rol.esAdministrador -> AdminScreen(usuario, onCerrarSesion = sesion::cerrar)
                        else -> TrabajadorScreen(usuario, onCerrarSesion = sesion::cerrar)
                    }
                }
            }
        }
    }
}
