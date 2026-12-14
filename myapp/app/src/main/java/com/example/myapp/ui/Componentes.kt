package com.example.myapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.model.Asistencia
import com.example.myapp.model.Fechas
import com.example.myapp.ui.theme.BordeCampo
import com.example.myapp.ui.theme.ErrorRojo
import com.example.myapp.ui.theme.FondoCampo
import com.example.myapp.ui.theme.FondoPantalla
import com.example.myapp.ui.theme.MaderaCenamad
import com.example.myapp.ui.theme.MaderaSuave
import com.example.myapp.ui.theme.OkVerde
import com.example.myapp.ui.theme.TextoPrincipal
import com.example.myapp.ui.theme.TextoSecundario
import com.example.myapp.ui.theme.VerdeCenamad

// Componentes reutilizados por las pantallas de administrador y trabajador

data class ItemNavegacion(val etiqueta: String, val icono: ImageVector)

/** Estructura común: barra superior, contenido de la pestaña, barra inferior y avisos (snackbar). */
@Composable
fun MarcoPrincipal(
    iniciales: String,
    rol: String,
    pestanas: List<ItemNavegacion>,
    pestanaActual: Int,
    onCambiarPestana: (Int) -> Unit,
    onCerrarSesion: () -> Unit,
    mensaje: String?,
    onMensajeVisto: () -> Unit,
    contenido: @Composable (Int) -> Unit
) {
    val avisos = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            avisos.showSnackbar(mensaje)
            onMensajeVisto()
        }
    }

    Scaffold(
        containerColor = FondoPantalla,
        topBar = { BarraSuperior(iniciales, rol, onCerrarSesion) },
        bottomBar = { BarraNavegacion(pestanas, pestanaActual, onCambiarPestana) },
        snackbarHost = { SnackbarHost(avisos) }
    ) { espacioInterno ->
        Box(Modifier.padding(espacioInterno).fillMaxSize()) {
            Crossfade(targetState = pestanaActual, label = "pestañas") { pestana -> contenido(pestana) }
        }
    }
}

@Composable
fun BarraSuperior(iniciales: String, rol: String, onCerrarSesion: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(VerdeCenamad)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Forest, null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("CENAMAD", color = Color.White, fontSize = 15.sp, letterSpacing = 2.sp)
            Text(rol.uppercase(), color = Color.White.copy(alpha = .7f), fontSize = 9.sp, letterSpacing = 1.sp)
        }

        Box(Modifier.size(32.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            Text(iniciales, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VerdeCenamad)
        }
        IconButton(onClick = onCerrarSesion) {
            Icon(Icons.AutoMirrored.Outlined.Logout, "Cerrar sesión", tint = Color.White)
        }
    }
}

@Composable
fun BarraNavegacion(pestanas: List<ItemNavegacion>, seleccionada: Int, onSeleccionar: (Int) -> Unit) {
    NavigationBar(containerColor = FondoCampo) {
        pestanas.forEachIndexed { indice, pestana ->
            NavigationBarItem(
                selected = indice == seleccionada,
                onClick = { onSeleccionar(indice) },
                icon = { Icon(pestana.icono, pestana.etiqueta) },
                label = { Text(pestana.etiqueta, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    indicatorColor = VerdeCenamad,
                    selectedTextColor = VerdeCenamad,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario
                )
            )
        }
    }
}

/** Logo y nombre oficial del centro; se muestra en el login y en el registro. */
@Composable
fun EncabezadoCenamad() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(38.dp).background(VerdeCenamad, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Forest, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("CENAMAD", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp, color = VerdeCenamad)
            Text(
                "CENTRO NACIONAL DE EXCELENCIA PARA LA INDUSTRIA DE LA MADERA",
                fontSize = 7.sp, letterSpacing = .5.sp, color = MaderaCenamad
            )
        }
    }
}

/** Franja que avisa que los datos vienen de la copia local (Room) porque no hay internet. */
@Composable
fun AvisoSinConexion() {
    Row(
        Modifier.fillMaxWidth().background(MaderaSuave, RoundedCornerShape(10.dp))
            .border(1.dp, MaderaCenamad.copy(alpha = .3f), RoundedCornerShape(10.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.CloudOff, null, tint = MaderaCenamad, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Sin conexión: mostrando los datos guardados en el teléfono", fontSize = 11.sp, color = MaderaCenamad)
    }
}

@Composable
fun MensajeError(texto: String) {
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.ErrorOutline, null, tint = ErrorRojo, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, color = ErrorRojo, fontSize = 12.sp)
    }
}

@Composable
fun EtiquetaCampo(texto: String) {
    Text(texto, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
    Spacer(Modifier.height(8.dp))
}

@Composable
fun Sobretitulo(texto: String) {
    Text(texto, fontSize = 10.sp, letterSpacing = 1.5.sp, color = TextoSecundario)
}

@Composable
fun Divisor() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(BordeCampo))
}

@Composable
fun ChipEstado(texto: String, color: Color) {
    Box(Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(texto, fontSize = 9.sp, letterSpacing = 1.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

/** Campo de texto con ícono, mensaje de ayuda o error, y borde verde cuando el dato es válido. */
@Composable
fun CampoFormulario(
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    icono: ImageVector,
    error: String?,
    valido: Boolean,
    ayuda: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    transformacion: VisualTransformation = VisualTransformation.None,
    iconoDerecho: @Composable (() -> Unit)? = null
) {
    val colorBorde by animateColorAsState(if (valido) OkVerde else BordeCampo, label = "borde")

    val iconoFinal: (@Composable () -> Unit)? = iconoDerecho ?: if (valido) {
        ({ Icon(Icons.Outlined.CheckCircle, "Válido", tint = OkVerde, modifier = Modifier.size(18.dp)) })
    } else null

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        placeholder = { Text(placeholder, color = TextoSecundario, fontSize = 14.sp) },
        leadingIcon = {
            Icon(icono, null, tint = if (error != null) ErrorRojo else TextoSecundario, modifier = Modifier.size(18.dp))
        },
        trailingIcon = iconoFinal,
        supportingText = {
            AnimatedVisibility(visible = error != null || ayuda != null, enter = fadeIn(), exit = fadeOut()) {
                Text(error ?: ayuda ?: "", fontSize = 11.sp, color = if (error != null) ErrorRojo else TextoSecundario)
            }
        },
        visualTransformation = transformacion,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VerdeCenamad,
            unfocusedBorderColor = colorBorde,
            errorBorderColor = ErrorRojo,
            focusedContainerColor = FondoCampo,
            unfocusedContainerColor = FondoCampo,
            errorContainerColor = FondoCampo
        )
    )
}

/**
 * Fila del historial: día, nombre o día de la semana, estado y horas de entrada y salida.
 * Si se entrega onEliminar (solo el administrador) se muestra un botón para borrar el registro.
 */
@Composable
fun FilaAsistencia(registro: Asistencia, mostrarNombre: Boolean, onEliminar: (() -> Unit)? = null) {
    val estado = when {
        registro.salida == null -> "En curso"
        registro.manual -> "Registro manual"
        else -> "Completado"
    }
    val titulo = when {
        mostrarNombre -> registro.nombre
        registro.fecha == Fechas.hoy() -> "Hoy"
        else -> Fechas.nombreDia(registro.fecha)
    }

    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Fechas.numeroDia(registro.fecha), fontSize = 18.sp, color = TextoPrincipal)
            Text(Fechas.mesAbreviado(registro.fecha), fontSize = 9.sp, color = TextoSecundario)
        }
        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val detalle = if (mostrarNombre) "${Fechas.nombreDia(registro.fecha)} · $estado" else estado
                Text(detalle, fontSize = 11.sp, color = if (registro.salida == null) OkVerde else TextoSecundario)
                if (registro.latitud != null) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Outlined.Place, "Con ubicación", tint = TextoSecundario, modifier = Modifier.size(12.dp))
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("Entrada  ${registro.entrada}", fontSize = 12.sp, color = TextoPrincipal)
            Text("Salida  ${registro.salida ?: "--:--"}", fontSize = 12.sp, color = TextoPrincipal)
        }
        if (onEliminar != null) {
            IconButton(onClick = onEliminar) {
                Icon(Icons.Outlined.DeleteOutline, "Eliminar registro", tint = TextoSecundario, modifier = Modifier.size(18.dp))
            }
        }
    }
}
