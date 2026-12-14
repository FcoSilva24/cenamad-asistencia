package com.example.myapp

import com.example.myapp.model.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun runConDigitoVerificadorCorrectoEsValido() {
        assertNull(Validators.validarRun("18452763-4"))
    }

    @Test
    fun runConDigitoVerificadorIncorrectoEsRechazado() {
        assertEquals("Dígito verificador incorrecto", Validators.validarRun("18452763-5"))
    }

    @Test
    fun runConPuntosEsRechazado() {
        assertNotNull(Validators.validarRun("18.452.763-4"))
    }

    @Test
    fun runVacioPideIngresarlo() {
        assertEquals("Ingresa tu RUN", Validators.validarRun(""))
    }

    @Test
    fun digitoVerificadorPuedeSerK() {
        assertEquals("K", Validators.calcularDv("10000013"))
    }

    @Test
    fun passwordCortaEsRechazada() {
        assertEquals("Mínimo 6 caracteres", Validators.validarPassword("abc"))
    }

    @Test
    fun horaFueraDeRangoEsRechazada() {
        assertNotNull(Validators.validarHora("25:00"))
    }

    @Test
    fun salidaAnteriorALaEntradaEsRechazada() {
        assertEquals("La salida debe ser posterior a la entrada", Validators.validarSalida("09:00", "08:00"))
    }

    @Test
    fun salidaVaciaEsOpcional() {
        assertNull(Validators.validarSalida("09:00", ""))
    }

    @Test
    fun fechaInexistenteEsRechazada() {
        assertEquals("Fecha inexistente", Validators.validarFecha("2026-02-31"))
    }

    @Test
    fun fechaFuturaEsRechazada() {
        assertEquals("No puede ser una fecha futura", Validators.validarFecha("2999-01-01"))
    }

    @Test
    fun confirmacionDistintaEsRechazada() {
        assertEquals("Las contraseñas no coinciden", Validators.validarConfirmacion("maderas123", "maderas124"))
    }

    @Test
    fun confirmacionIgualEsValida() {
        assertNull(Validators.validarConfirmacion("maderas123", "maderas123"))
    }

    @Test
    fun nombreMuyCortoEsRechazado() {
        assertNotNull(Validators.validarNombre("Al"))
    }
}
