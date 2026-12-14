package com.example.myapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.model.Usuario
import com.example.myapp.ui.theme.FondoPantalla
import com.example.myapp.ui.theme.MaderaCenamad
import com.example.myapp.ui.theme.MaderaSuave
import com.example.myapp.ui.theme.TextoPrincipal
import com.example.myapp.ui.theme.TextoSecundario
import com.example.myapp.ui.theme.VerdeCenamad
import com.example.myapp.viewmodel.RegistroViewModel

/** Creación de cuenta: solo funciona si Jefatura habilitó el RUT en la lista de autorizados. */
@Composable
fun RegistroScreen(onRegistrado: (Usuario) -> Unit, onVolver: () -> Unit, vm: RegistroViewModel = viewModel()) {
    val transformacion = if (vm.verPassword) VisualTransformation.None else PasswordVisualTransformation()
    val botonVerPassword: @Composable () -> Unit = {
        IconButton(onClick = vm::alternarPassword) {
            Icon(
                if (vm.verPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = "Mostrar u ocultar contraseña",
                tint = TextoSecundario,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        TextButton(onClick = onVolver, modifier = Modifier.padding(bottom = 8.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = VerdeCenamad, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Volver al inicio de sesión", color = VerdeCenamad, fontSize = 13.sp)
        }
        EncabezadoCenamad()

        Spacer(Modifier.height(32.dp))
        Sobretitulo("NUEVA CUENTA")
        Spacer(Modifier.height(8.dp))
        Text("Crea tu cuenta", fontSize = 28.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().background(MaderaSuave, RoundedCornerShape(10.dp)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Info, null, tint = MaderaCenamad, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                "Solo puedes registrarte si tu RUT está en la lista de personal de CENAMAD. Tu nombre y rol se cargan desde esa lista.",
                fontSize = 11.sp, color = MaderaCenamad
            )
        }

        Spacer(Modifier.height(20.dp))
        EtiquetaCampo("RUN")
        CampoFormulario(
            valor = vm.run, onCambio = vm::escribirRun, placeholder = "12345678-5",
            icono = Icons.Outlined.PersonOutline, error = vm.runError, valido = vm.runValido,
            ayuda = "Con guion y sin puntos, ej: 12345678-5", teclado = KeyboardType.Ascii
        )
        Spacer(Modifier.height(12.dp))
        EtiquetaCampo("Contraseña")
        CampoFormulario(
            valor = vm.password, onCambio = vm::escribirPassword, placeholder = "Mínimo 6 caracteres",
            icono = Icons.Outlined.LockOpen, error = vm.passwordError, valido = vm.passwordValida,
            teclado = KeyboardType.Password, transformacion = transformacion, iconoDerecho = botonVerPassword
        )
        Spacer(Modifier.height(12.dp))
        EtiquetaCampo("Repite la contraseña")
        CampoFormulario(
            valor = vm.confirmacion, onCambio = vm::escribirConfirmacion, placeholder = "••••••••",
            icono = Icons.Outlined.Lock, error = vm.confirmacionError, valido = vm.confirmacionValida,
            teclado = KeyboardType.Password, transformacion = transformacion
        )

        AnimatedVisibility(
            visible = vm.errorGeneral != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            MensajeError(vm.errorGeneral ?: "")
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.registrar(onRegistrado) },
            enabled = !vm.cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeCenamad)
        ) {
            if (vm.cargando) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Crear cuenta", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}
