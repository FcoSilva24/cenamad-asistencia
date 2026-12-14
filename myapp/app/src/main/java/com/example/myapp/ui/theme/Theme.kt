package com.example.myapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColoresClaros = lightColorScheme(
    primary = VerdeCenamad,
    secondary = MaderaCenamad,
    background = FondoPantalla,
    surface = FondoCampo,
    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal
)

@Composable
fun CenamadTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColoresClaros, content = content)
}
