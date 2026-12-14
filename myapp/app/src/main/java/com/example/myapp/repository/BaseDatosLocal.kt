package com.example.myapp.repository

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapp.model.AsistenciaLocal

/** Base de datos SQLite del teléfono (archivo "cenamad.db"). */
@Database(entities = [AsistenciaLocal::class], version = 1, exportSchema = false)
abstract class BaseDatosLocal : RoomDatabase() {

    abstract fun asistenciaDao(): AsistenciaDao

    companion object {
        @Volatile
        private var instancia: BaseDatosLocal? = null

        // Una sola instancia para toda la app (patrón singleton)
        fun obtener(context: Context): BaseDatosLocal =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(context.applicationContext, BaseDatosLocal::class.java, "cenamad.db")
                    .build()
                    .also { instancia = it }
            }
    }
}
