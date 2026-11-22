package com.example.myapp.ui

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat

/** Muestra el diálogo del sistema para leer la huella. Requiere Android 9 (API 28) o superior. */
fun pedirHuella(context: Context, onExito: () -> Unit, onError: (String) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("La huella necesita Android 9 o superior")
        return
    }
    mostrarDialogoHuella(context, onExito, onError)
}

@RequiresApi(Build.VERSION_CODES.P)
private fun mostrarDialogoHuella(context: Context, onExito: () -> Unit, onError: (String) -> Unit) {
    val hiloPrincipal = ContextCompat.getMainExecutor(context)

    val dialogo = BiometricPrompt.Builder(context)
        .setTitle("Ingresar con huella")
        .setSubtitle("Apoya tu dedo en el sensor")
        .setNegativeButton("Cancelar", hiloPrincipal) { _, _ -> }
        .build()

    val respuesta = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
            onExito()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
            // Si el usuario canceló a propósito no se muestra ningún error
            val canceladoPorUsuario = errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED ||
                errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
            if (!canceladoPorUsuario) {
                onError(errString?.toString() ?: "No se pudo leer la huella")
            }
        }
    }

    dialogo.authenticate(CancellationSignal(), hiloPrincipal, respuesta)
}
