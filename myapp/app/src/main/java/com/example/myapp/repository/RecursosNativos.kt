package com.example.myapp.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.myapp.model.Ubicacion
import java.io.File
import java.io.FileOutputStream

/** Acceso a los recursos del teléfono: GPS y almacenamiento de archivos (la cámara se abre desde la UI). */
object RecursosNativos {

    val PERMISOS_REGISTRO = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    private const val CALIDAD_JPEG = 85

    private fun tienePermiso(context: Context, permiso: String) =
        ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED

    /** Última ubicación conocida por el GPS o la red; null si no hay permiso o no hay datos. */
    @SuppressLint("MissingPermission")
    fun ubicacionActual(context: Context): Ubicacion? {
        val puedeUsarGps = tienePermiso(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
            tienePermiso(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (!puedeUsarGps) return null

        val gestorUbicacion = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val masReciente = gestorUbicacion.getProviders(true)
            .mapNotNull { proveedor ->
                try {
                    gestorUbicacion.getLastKnownLocation(proveedor)
                } catch (error: SecurityException) {
                    null
                }
            }
            .maxByOrNull { it.time }
        return masReciente?.let { Ubicacion(it.latitude, it.longitude) }
    }

    /** Guarda la foto de verificación como JPEG en la memoria interna de la app (carpeta "fotos"). */
    fun guardarFoto(context: Context, foto: Bitmap, nombreArchivo: String) {
        val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "$nombreArchivo.jpg")
        FileOutputStream(archivo).use { salida -> foto.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida) }
    }
}
