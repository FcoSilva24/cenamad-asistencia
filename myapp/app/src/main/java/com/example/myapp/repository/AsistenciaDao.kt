package com.example.myapp.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapp.model.AsistenciaLocal

/** Consultas a la tabla local. Room genera la implementación a partir de estas anotaciones. */
@Dao
abstract class AsistenciaDao {

    @Query("SELECT * FROM asistencia_local ORDER BY fecha DESC, entrada DESC")
    abstract suspend fun todas(): List<AsistenciaLocal>

    @Query("SELECT * FROM asistencia_local WHERE run = :run ORDER BY fecha DESC, entrada DESC")
    abstract suspend fun delTrabajador(run: String): List<AsistenciaLocal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(registros: List<AsistenciaLocal>)

    @Query("DELETE FROM asistencia_local")
    abstract suspend fun borrarTodas()

    @Query("DELETE FROM asistencia_local WHERE run = :run")
    abstract suspend fun borrarDelTrabajador(run: String)

    // @Transaction: se borra y se guarda en un solo paso, así la tabla nunca queda a medias
    @Transaction
    open suspend fun reemplazarTodas(registros: List<AsistenciaLocal>) {
        borrarTodas()
        guardar(registros)
    }

    @Transaction
    open suspend fun reemplazarDelTrabajador(run: String, registros: List<AsistenciaLocal>) {
        borrarDelTrabajador(run)
        guardar(registros)
    }
}
