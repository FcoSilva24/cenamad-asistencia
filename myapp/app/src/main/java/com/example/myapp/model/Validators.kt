package com.example.myapp.model

/** Validaciones de los formularios. Cada función devuelve el mensaje de error, o null si el dato es válido. */
object Validators {

    fun validarRun(run: String): String? {
        if (run.isEmpty()) return "Ingresa tu RUN"
        if (!Regex("[0-9]{7,8}-[0-9K]").matches(run)) {
            return "Formato: 12345678-5 (con guion, sin puntos)"
        }
        val cuerpo = run.substringBefore("-")
        val digitoVerificador = run.substringAfter("-")
        if (calcularDv(cuerpo) != digitoVerificador) return "Dígito verificador incorrecto"
        return null
    }

    /** Calcula el dígito verificador del RUN con el algoritmo módulo 11. */
    fun calcularDv(cuerpo: String): String {
        var suma = 0
        var factor = 2
        for (digito in cuerpo.reversed()) {
            suma += (digito - '0') * factor
            factor = if (factor == 7) 2 else factor + 1
        }
        return when (val resto = 11 - suma % 11) {
            11 -> "0"
            10 -> "K"
            else -> resto.toString()
        }
    }

    fun validarPassword(password: String): String? {
        if (password.isBlank()) return "Ingresa tu contraseña"
        if (password.length < 6) return "Mínimo 6 caracteres"
        return null
    }

    fun validarConfirmacion(password: String, confirmacion: String): String? {
        if (confirmacion.isBlank()) return "Repite tu contraseña"
        if (confirmacion != password) return "Las contraseñas no coinciden"
        return null
    }

    fun validarNombre(nombre: String): String? {
        if (nombre.isBlank()) return "Ingresa el nombre completo"
        if (nombre.trim().length < 3) return "Nombre demasiado corto"
        return null
    }

    fun validarCargo(cargo: String): String? {
        if (cargo.isBlank()) return "Ingresa el cargo"
        return null
    }

    fun validarFecha(fecha: String): String? {
        if (fecha.isBlank()) return "Ingresa la fecha"
        if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(fecha)) return "Formato AAAA-MM-DD"
        if (Fechas.convertir(fecha) == null) return "Fecha inexistente"
        if (Fechas.esFutura(fecha)) return "No puede ser una fecha futura"
        return null
    }

    fun validarHora(hora: String): String? {
        if (hora.isBlank()) return "Ingresa la hora"
        if (!Regex("([01][0-9]|2[0-3]):[0-5][0-9]").matches(hora)) return "Formato HH:MM (24 horas)"
        return null
    }

    fun validarSalida(entrada: String, salida: String): String? {
        if (salida.isBlank()) return null
        validarHora(salida)?.let { return it }
        val minutosEntrada = Fechas.minutosDesdeMedianoche(entrada) ?: return null
        val minutosSalida = Fechas.minutosDesdeMedianoche(salida) ?: return null
        if (minutosSalida <= minutosEntrada) return "La salida debe ser posterior a la entrada"
        return null
    }

    fun validarTrabajador(run: String?): String? {
        if (run == null) return "Selecciona una persona"
        return null
    }
}
