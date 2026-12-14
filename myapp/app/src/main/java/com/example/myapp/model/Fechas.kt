package com.example.myapp.model

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Utilidades de fecha y hora. Las fechas viajan como "yyyy-MM-dd" y las horas como "HH:mm". */
object Fechas {
    private val IDIOMA_CHILE: Locale = Locale.forLanguageTag("es-CL")
    private const val FORMATO_FECHA = "yyyy-MM-dd"
    private const val FORMATO_HORA = "HH:mm"

    private fun formateador(patron: String, idioma: Locale = Locale.US) = SimpleDateFormat(patron, idioma)

    fun hoy(): String = formateador(FORMATO_FECHA).format(Date())

    fun horaActual(): String = formateador(FORMATO_HORA).format(Date())

    fun convertir(fecha: String): Date? = try {
        formateador(FORMATO_FECHA).apply { isLenient = false }.parse(fecha)
    } catch (error: ParseException) {
        null
    }

    private fun calendario(fecha: String): Calendar =
        Calendar.getInstance().apply { time = convertir(fecha) ?: Date() }

    fun nombreDia(fecha: String): String =
        formateador("EEEE", IDIOMA_CHILE).format(convertir(fecha) ?: Date()).replaceFirstChar { it.uppercase() }

    fun fechaLarga(fecha: String): String =
        "${nombreDia(fecha)}, ${formateador("d 'de' MMMM", IDIOMA_CHILE).format(convertir(fecha) ?: Date())}"

    fun numeroDia(fecha: String): String = formateador("dd", IDIOMA_CHILE).format(convertir(fecha) ?: Date())

    fun mesAbreviado(fecha: String): String =
        formateador("MMM", IDIOMA_CHILE).format(convertir(fecha) ?: Date()).uppercase().trim('.')

    fun semanaDelAnio(fecha: String): Int =
        calendario(fecha).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }.get(Calendar.WEEK_OF_YEAR)

    /** Día de la semana empezando en lunes: 1 = lunes ... 7 = domingo. */
    fun diaDeLaSemana(fecha: String): Int = ((calendario(fecha).get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1

    fun inicioDeSemana(fecha: String): String {
        val lunes = calendario(fecha)
        lunes.add(Calendar.DAY_OF_MONTH, -(diaDeLaSemana(fecha) - 1))
        return formateador(FORMATO_FECHA).format(lunes.time)
    }

    fun sumarDias(fecha: String, dias: Int): String {
        val resultado = calendario(fecha)
        resultado.add(Calendar.DAY_OF_MONTH, dias)
        return formateador(FORMATO_FECHA).format(resultado.time)
    }

    fun esFutura(fecha: String): Boolean = fecha > hoy()

    /** Convierte "HH:mm" en minutos desde la medianoche; null si el texto no es una hora. */
    fun minutosDesdeMedianoche(hora: String?): Int? {
        val partes = hora?.split(":") ?: return null
        if (partes.size != 2) return null
        val horas = partes[0].toIntOrNull() ?: return null
        val minutos = partes[1].toIntOrNull() ?: return null
        return horas * 60 + minutos
    }

    fun formatearDuracion(minutos: Int): String = "${minutos / 60}h ${"%02d".format(minutos % 60)}m"

    fun saludo(): String {
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hora < 12 -> "Buenos días"
            hora < 20 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
}
