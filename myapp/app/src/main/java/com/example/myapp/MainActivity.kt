package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.model.Rol
import com.example.myapp.ui.AdminScreen
import com.example.myapp.ui.LoginScreen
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

                // Sin sesión se muestra el login; con sesión, la pantalla que corresponde al rol
                Crossfade(targetState = sesion.usuario, animationSpec = tween(300), label = "navegacion") { usuario ->
                    when {
                        usuario == null -> LoginScreen(onLoginExitoso = sesion::iniciar)
                        usuario.rol == Rol.ADMINISTRADOR -> AdminScreen(usuario, onCerrarSesion = sesion::cerrar)
                        else -> TrabajadorScreen(usuario, onCerrarSesion = sesion::cerrar)
                    }
                }
            }
        }
    }
}
