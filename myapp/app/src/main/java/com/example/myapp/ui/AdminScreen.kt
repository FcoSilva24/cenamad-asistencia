package com.example.myapp.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.model.Asistencia
import com.example.myapp.model.Fechas
import com.example.myapp.model.Indicadores
import com.example.myapp.model.Rol
import com.example.myapp.model.Usuario
import com.example.myapp.ui.theme.BordeCampo
import com.example.myapp.ui.theme.ErrorRojo
import com.example.myapp.ui.theme.FondoCampo
import com.example.myapp.ui.theme.MaderaCenamad
import com.example.myapp.ui.theme.TextoPrincipal
import com.example.myapp.ui.theme.TextoSecundario
import com.example.myapp.ui.theme.VerdeCenamad
import com.example.myapp.ui.theme.VerdeSuave
import com.example.myapp.viewmodel.AdminViewModel
import com.example.myapp.viewmodel.AutorizadosViewModel
import com.example.myapp.viewmodel.TrabajadorViewModel

private val ALTO_GRAFICO = 110.dp

private enum class PestanaAdmin(val etiqueta: String, val icono: ImageVector) {
    PANEL("Panel", Icons.Outlined.Insights),
    JORNADA("Mi jornada", Icons.Outlined.Badge),
    HISTORIAL("Historial", Icons.Outlined.History),
    REGISTRAR("Registrar", Icons.Outlined.EditCalendar),
    RUTS("RUTs", Icons.Outlined.ManageAccounts)
}

@Composable
fun AdminScreen(
    usuario: Usuario,
    onCerrarSesion: () -> Unit,
    vm: AdminViewModel = viewModel(),
    jornadaVm: TrabajadorViewModel = viewModel(),
    autorizadosVm: AutorizadosViewModel = viewModel()
) {
    LaunchedEffect(Unit) { vm.cargar() }
    LaunchedEffect(usuario.run) { jornadaVm.cargar(usuario) }
    var pestanaActual by rememberSaveable { mutableIntStateOf(0) }

    // La pestaña de RUTs autorizados solo aparece para Jefatura
    val pestanas = PestanaAdmin.entries.filter { it != PestanaAdmin.RUTS || usuario.rol == Rol.JEFATURA }

    MarcoPrincipal(
        iniciales = usuario.iniciales,
        rol = usuario.rol.etiqueta,
        pestanas = pestanas.map { ItemNavegacion(it.etiqueta, it.icono) },
        pestanaActual = pestanaActual,
        onCambiarPestana = { pestanaActual = it },
        onCerrarSesion = onCerrarSesion,
        mensaje = vm.mensaje ?: jornadaVm.mensaje ?: autorizadosVm.mensaje,
        onMensajeVisto = {
            vm.mensajeVisto()
            jornadaVm.mensajeVisto()
            autorizadosVm.mensajeVisto()
        }
    ) { indice ->
        when (pestanas[indice]) {
            PestanaAdmin.PANEL -> PanelControl(usuario, vm)
            PestanaAdmin.JORNADA -> JornadaPersonal(
                usuario, jornadaVm, onVerHistorial = { pestanaActual = pestanas.indexOf(PestanaAdmin.HISTORIAL) }
            )
            PestanaAdmin.HISTORIAL -> HistorialScreen(
                titulo = "Historial del equipo", subtitulo = "TODOS LOS REGISTROS",
                registros = vm.historial, mostrarNombre = true, conBuscador = true,
                sinConexion = vm.sinConexion, onEliminar = vm::pedirEliminar
            )
            PestanaAdmin.REGISTRAR -> RegistroManual(vm)
            PestanaAdmin.RUTS -> AutorizadosScreen(usuario, autorizadosVm)
        }
    }

    vm.registroPorEliminar?.let { registro ->
        DialogoEliminar(registro, onConfirmar = vm::confirmarEliminar, onCancelar = vm::cancelarEliminar)
    }
}

@Composable
private fun DialogoEliminar(registro: Asistencia, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("¿Eliminar registro?") },
        text = { Text("Se borrará la asistencia de ${registro.nombre} del ${Fechas.fechaLarga(registro.fecha)}.") },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text("Eliminar", color = ErrorRojo) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar", color = VerdeCenamad) }
        }
    )
}

@Composable
private fun PanelControl(usuario: Usuario, vm: AdminViewModel) {
    val fraccionPresentes = if (vm.totalEquipo == 0) 0f else vm.presentes.toFloat() / vm.totalEquipo
    val progresoAnimado by animateFloatAsState(fraccionPresentes, tween(700), label = "progreso")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        if (vm.cargando) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = VerdeCenamad)
            Spacer(Modifier.height(8.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Sobretitulo("PANEL DE CONTROL")
                Spacer(Modifier.height(6.dp))
                Text("${Fechas.saludo()}, ${usuario.primerNombre}", fontSize = 26.sp, color = TextoPrincipal)
                Text("Este es el estado del equipo hoy", fontSize = 12.sp, color = TextoSecundario)
            }
            IconButton(onClick = vm::cargar, enabled = !vm.cargando) {
                Icon(Icons.Outlined.Refresh, "Actualizar", tint = VerdeCenamad)
            }
        }
        Spacer(Modifier.height(18.dp))
        if (vm.sinConexion) {
            AvisoSinConexion()
            Spacer(Modifier.height(12.dp))
        }

        Column(Modifier.fillMaxWidth().background(VerdeCenamad, RoundedCornerShape(20.dp)).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Groups, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("PERSONAS PRESENTES", fontSize = 10.sp, letterSpacing = 1.sp, color = Color.White.copy(alpha = .8f))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${vm.presentes}", fontSize = 40.sp, fontWeight = FontWeight.Medium, color = Color.White)
                Text(
                    " / ${vm.totalEquipo}", fontSize = 18.sp, color = Color.White.copy(alpha = .7f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progresoAnimado }, modifier = Modifier.fillMaxWidth().height(6.dp),
                color = Color.White, trackColor = Color.White.copy(alpha = .25f)
            )
            Spacer(Modifier.height(6.dp))
            Text("${(fraccionPresentes * 100).toInt()}% del equipo", fontSize = 11.sp, color = Color.White.copy(alpha = .8f))
        }

        Spacer(Modifier.height(24.dp))
        Sobretitulo("INDICADORES DE LA SEMANA")
        Text("Asistencia del equipo", fontSize = 20.sp, color = TextoPrincipal)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaIndicador(Fechas.formatearDuracion(vm.minutosSemana), "Horas trabajadas", Icons.Outlined.AccessTime, Modifier.weight(1f))
            TarjetaIndicador("${vm.atrasosSemana}", "Atrasos (después de las 08:15)", Icons.Outlined.Alarm, Modifier.weight(1f))
            TarjetaIndicador(vm.promedioEntradaSemana ?: "--:--", "Entrada promedio", Icons.AutoMirrored.Outlined.Login, Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        GraficoSemana(vm.asistenciaPorDia, vm.totalEquipo)

        Spacer(Modifier.height(24.dp))
        Sobretitulo("MOVIMIENTOS")
        Text("Últimos registros", fontSize = 20.sp, color = TextoPrincipal)
        Spacer(Modifier.height(6.dp))
        vm.historial.take(5).forEach { registro ->
            FilaAsistencia(registro, mostrarNombre = true)
            Divisor()
        }
    }
}

@Composable
private fun TarjetaIndicador(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier) {
    Column(modifier.background(FondoCampo, RoundedCornerShape(14.dp)).border(1.dp, BordeCampo, RoundedCornerShape(14.dp)).padding(12.dp)) {
        Icon(icono, null, tint = MaderaCenamad, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(8.dp))
        Text(valor, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
        Text(etiqueta, fontSize = 10.sp, color = TextoSecundario, lineHeight = 12.sp)
    }
}

/** Gráfico de barras: personas presentes cada día hábil; la barra de hoy va en color madera. */
@Composable
private fun GraficoSemana(dias: List<Indicadores.DiaSemana>, totalEquipo: Int) {
    val maximo = maxOf(totalEquipo, dias.maxOfOrNull { it.presentes } ?: 0, 1)
    Column(Modifier.fillMaxWidth().background(FondoCampo, RoundedCornerShape(14.dp)).border(1.dp, BordeCampo, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text("Personas presentes por día", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().height(ALTO_GRAFICO + 36.dp), verticalAlignment = Alignment.Bottom) {
            dias.forEach { dia ->
                val esHoy = dia.fecha == Fechas.hoy()
                val altura by animateDpAsState(ALTO_GRAFICO * (dia.presentes.toFloat() / maximo), tween(600), label = "barra")
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${dia.presentes}", fontSize = 11.sp, color = TextoSecundario)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.width(26.dp).height(altura)
                            .background(if (esHoy) MaderaCenamad else VerdeCenamad, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(dia.etiqueta, fontSize = 11.sp, fontWeight = if (esHoy) FontWeight.SemiBold else FontWeight.Normal, color = TextoPrincipal)
                }
            }
        }
    }
}

@Composable
private fun RegistroManual(vm: AdminViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Sobretitulo("ADMINISTRACIÓN")
        Text("Registrar asistencia", fontSize = 24.sp, color = TextoPrincipal)
        Text("Crea o corrige la asistencia de una persona del equipo", fontSize = 12.sp, color = TextoSecundario)
        Spacer(Modifier.height(20.dp))

        EtiquetaCampo("Persona")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            vm.equipo.forEach { persona ->
                FilterChip(
                    selected = vm.runSeleccionado == persona.run,
                    onClick = { vm.seleccionarTrabajador(persona.run) },
                    label = { Text(persona.nombre, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeSuave, selectedLabelColor = VerdeCenamad
                    )
                )
            }
        }
        vm.trabajadorError?.let { Text(it, fontSize = 11.sp, color = ErrorRojo, modifier = Modifier.padding(top = 4.dp)) }

        Spacer(Modifier.height(16.dp))
        EtiquetaCampo("Fecha")
        CampoFormulario(
            vm.fecha, vm::escribirFecha, "AAAA-MM-DD", Icons.Outlined.CalendarMonth,
            vm.fechaError, vm.fechaValida, ayuda = "Ejemplo: 2026-10-28", teclado = KeyboardType.Number
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                EtiquetaCampo("Entrada")
                CampoFormulario(
                    vm.entrada, vm::escribirEntrada, "08:30", Icons.Outlined.AccessTime,
                    vm.entradaError, vm.entradaValida, teclado = KeyboardType.Number
                )
            }
            Column(Modifier.weight(1f)) {
                EtiquetaCampo("Salida (opcional)")
                CampoFormulario(
                    vm.salida, vm::escribirSalida, "17:30", Icons.Outlined.AccessTime,
                    vm.salidaError, vm.salidaValida, teclado = KeyboardType.Number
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
            Icon(Icons.Outlined.Save, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Guardar asistencia", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
