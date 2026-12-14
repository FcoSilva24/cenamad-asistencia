package com.example.myapp.model

/** Cálculos del panel de indicadores. Son funciones puras: reciben la lista y no dependen de Android. */
object Indicadores {
    const val HORA_INGRESO = "08:00"
    const val TOLERANCIA_MINUTOS = 15
    private val ETIQUETAS_DIAS = listOf("Lun", "Mar", "Mié", "Jue", "Vie")

    data class DiaSemana(val etiqueta: String, val fecha: String, val presentes: Int)

    /** Registros entre el lunes indicado y el domingo de esa semana. */
    fun deLaSemana(registros: List<Asistencia>, lunes: String): List<Asistencia> {
        val domingo = Fechas.sumarDias(lunes, 6)
        return registros.filter { it.fecha in lunes..domingo }
    }

    /** Cuántas personas distintas marcaron entrada cada día hábil (lunes a viernes). */
    fun asistenciaPorDia(registros: List<Asistencia>, lunes: String): List<DiaSemana> =
        ETIQUETAS_DIAS.mapIndexed { indice, etiqueta ->
            val fecha = Fechas.sumarDias(lunes, indice)
            val presentes = registros.filter { it.fecha == fecha }.map { it.run }.distinct().size
            DiaSemana(etiqueta, fecha, presentes)
        }

    /** Suma de las jornadas cerradas (salida - entrada), en minutos. */
    fun minutosTrabajados(registros: List<Asistencia>): Int =
        registros.sumOf { registro ->
            val entrada = Fechas.minutosDesdeMedianoche(registro.entrada)
            val salida = Fechas.minutosDesdeMedianoche(registro.salida)
            if (entrada != null && salida != null && salida > entrada) salida - entrada else 0
        }

    /** Atraso = entrada después de la hora de ingreso más la tolerancia (08:15). */
    fun esAtraso(registro: Asistencia): Boolean {
        val limite = Fechas.minutosDesdeMedianoche(HORA_INGRESO)!! + TOLERANCIA_MINUTOS
        val entrada = Fechas.minutosDesdeMedianoche(registro.entrada) ?: return false
        return entrada > limite
    }

    fun atrasos(registros: List<Asistencia>): Int = registros.count { esAtraso(it) }

    /** Hora promedio de entrada en formato HH:mm, o null si no hay registros. */
    fun promedioEntrada(registros: List<Asistencia>): String? {
        val minutos = registros.mapNotNull { Fechas.minutosDesdeMedianoche(it.entrada) }
        if (minutos.isEmpty()) return null
        val promedio = minutos.sum() / minutos.size
        return "%02d:%02d".format(promedio / 60, promedio % 60)
    }
}
