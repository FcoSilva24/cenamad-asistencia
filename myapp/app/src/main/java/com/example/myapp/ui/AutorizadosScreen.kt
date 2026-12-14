package com.example.myapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.model.Rol
import com.example.myapp.model.RutAutorizado
import com.example.myapp.model.Usuario
import com.example.myapp.ui.theme.ErrorRojo
import com.example.myapp.ui.theme.MaderaCenamad
import com.example.myapp.ui.theme.MaderaSuave
import com.example.myapp.ui.theme.TextoPrincipal
import com.example.myapp.ui.theme.TextoSecundario
import com.example.myapp.ui.theme.VerdeCenamad
import com.example.myapp.ui.theme.VerdeSuave
import com.example.myapp.viewmodel.AutorizadosViewModel

/** Jefatura habilita los RUTs del personal y define su rol; solo esas personas pueden registrarse. */
@Composable
fun AutorizadosScreen(usuario: Usuario, vm: AutorizadosViewModel) {
    LaunchedEffect(Unit) { vm.cargar() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Sobretitulo("JEFATURA")
        Text("Personal autorizado", fontSize = 24.sp, color = TextoPrincipal)
        Text("Solo los RUTs de esta lista pueden crear su cuenta", fontSize = 12.sp, color = TextoSecundario)
        Spacer(Modifier.height(20.dp))

        EtiquetaCampo("RUN")
        CampoFormulario(
            vm.run, vm::escribirRun, "12345678-5", Icons.Outlined.PersonOutline,
            vm.runError, vm.runValido, teclado = KeyboardType.Ascii
        )
        Spacer(Modifier.height(8.dp))
        EtiquetaCampo("Nombre completo")
        CampoFormulario(vm.nombre, vm::escribirNombre, "Ej: Camila Muñoz", Icons.Outlined.Badge, vm.nombreError, vm.nombreValido)
        Spacer(Modifier.height(8.dp))
        EtiquetaCampo("Cargo")
        CampoFormulario(vm.cargo, vm::escribirCargo, "Ej: Operaria de aserradero", Icons.Outlined.Work, vm.cargoError, vm.cargoValido)
        Spacer(Modifier.height(8.dp))
        EtiquetaCampo("Rol en la app")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rol.entries.forEach { opcion ->
                FilterChip(
                    selected = vm.rol == opcion,
                    onClick = { vm.elegirRol(opcion) },
                    label = { Text(opcion.etiqueta, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeSuave, selectedLabelColor = VerdeCenamad
                    )
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = vm::guardar,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeCenamad)
        ) {
            Icon(Icons.Outlined.PersonAdd, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Autorizar RUT", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }

        Spacer(Modifier.height(28.dp))
        Sobretitulo("LISTA")
        Text("${vm.autorizados.size} personas habilitadas", fontSize = 20.sp, color = TextoPrincipal)
        Spacer(Modifier.height(6.dp))
        if (vm.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = VerdeCenamad)
        vm.autorizados.forEach { autorizado ->
            // Jefatura no puede quitarse a sí misma de la lista
            val onQuitar = if (autorizado.run != usuario.run) ({ vm.pedirQuitar(autorizado) }) else null
            FilaAutorizado(autorizado, onQuitar)
            Divisor()
        }
    }

    vm.porQuitar?.let { autorizado ->
        AlertDialog(
            onDismissRequest = vm::cancelarQuitar,
            title = { Text("¿Quitar a ${autorizado.nombre}?") },
            text = { Text("Su RUT saldrá de la lista y se eliminará su cuenta. Sus registros de asistencia se conservan.") },
            confirmButton = { TextButton(onClick = vm::confirmarQuitar) { Text("Quitar", color = ErrorRojo) } },
            dismissButton = { TextButton(onClick = vm::cancelarQuitar) { Text("Cancelar", color = VerdeCenamad) } }
        )
    }
}

@Composable
private fun FilaAutorizado(autorizado: RutAutorizado, onQuitar: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).background(VerdeSuave, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.PersonOutline, null, tint = VerdeCenamad, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(autorizado.nombre, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
            Text("${autorizado.run} · ${autorizado.cargo}", fontSize = 11.sp, color = TextoSecundario)
        }
        Box(Modifier.background(MaderaSuave, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp)) {
            Text(autorizado.rol.etiqueta, fontSize = 10.sp, color = MaderaCenamad)
        }
        if (onQuitar != null) {
            IconButton(onClick = onQuitar) {
                Icon(Icons.Outlined.DeleteOutline, "Quitar de la lista", tint = TextoSecundario, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.width(48.dp))
        }
    }
}
