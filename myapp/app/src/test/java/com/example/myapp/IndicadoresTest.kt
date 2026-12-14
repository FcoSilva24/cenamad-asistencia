package com.example.myapp

import com.example.myapp.model.Asistencia
import com.example.myapp.model.Indicadores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicadoresTest {

    private fun registro(run: String, fecha: String, entrada: String, salida: String?) =
        Asistencia(0, run, "Persona", fecha, entrada, salida, null, null, false)

    // Semana del lunes 2026-12-07 al domingo 2026-12-13
    private val lunes = "2026-12-07"
    private val semana = listOf(
        registro("1-9", "2026-12-07", "08:00", "17:00"),
        registro("2-7", "2026-12-07", "08:20", "17:00"),
        registro("1-9", "2026-12-08", "07:55", null),
        registro("1-9", "2026-11-30", "09:00", "18:00")
    )

    @Test
    fun soloSeConsideranLosRegistrosDeLaSemana() {
        assertEquals(3, Indicadores.deLaSemana(semana, lunes).size)
    }

    @Test
    fun cuentaPersonasDistintasPorDia() {
        val dias = Indicadores.asistenciaPorDia(semana, lunes)
        assertEquals(listOf(2, 1, 0, 0, 0), dias.map { it.presentes })
        assertEquals("Lun", dias.first().etiqueta)
    }

    @Test
    fun sumaSoloJornadasCerradas() {
        // 9 h + 8 h 40 min; la jornada sin salida no suma
        assertEquals(17 * 60 + 40, Indicadores.minutosTrabajados(Indicadores.deLaSemana(semana, lunes)))
    }

    @Test
    fun atrasoEsDespuesDeLaTolerancia() {
        assertTrue(Indicadores.esAtraso(registro("1-9", lunes, "08:16", null)))
        assertFalse(Indicadores.esAtraso(registro("1-9", lunes, "08:15", null)))
    }

    @Test
    fun promedioDeEntrada() {
        // (480 + 500 + 475) / 3 = 485 minutos = 08:05
        assertEquals("08:05", Indicadores.promedioEntrada(Indicadores.deLaSemana(semana, lunes)))
        assertNull(Indicadores.promedioEntrada(emptyList()))
    }
}
