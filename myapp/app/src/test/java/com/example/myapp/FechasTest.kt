package com.example.myapp

import com.example.myapp.model.Fechas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FechasTest {

    @Test
    fun convierteHoraEnMinutos() {
        assertEquals(510, Fechas.minutosDesdeMedianoche("08:30"))
    }

    @Test
    fun horaMalEscritaDevuelveNull() {
        assertNull(Fechas.minutosDesdeMedianoche("ocho"))
    }

    @Test
    fun formateaDuracionEnHorasYMinutos() {
        assertEquals("2h 05m", Fechas.formatearDuracion(125))
    }

    @Test
    fun lunesEsElPrimerDiaDeLaSemana() {
        assertEquals(1, Fechas.diaDeLaSemana("2026-11-16"))
    }

    @Test
    fun domingoEsElUltimoDiaDeLaSemana() {
        assertEquals(7, Fechas.diaDeLaSemana("2026-11-22"))
    }

    @Test
    fun inicioDeSemanaDevuelveElLunes() {
        assertEquals("2026-11-16", Fechas.inicioDeSemana("2026-11-19"))
    }
}
