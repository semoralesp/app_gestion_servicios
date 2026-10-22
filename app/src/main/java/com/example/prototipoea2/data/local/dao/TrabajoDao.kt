package com.example.prototipoea2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.prototipoea2.data.local.entity.TrabajoEntity


@Dao
interface TrabajoDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registrarTrabajo(trabajo: TrabajoEntity)

    @Query("SELECT * FROM trabajos WHERE emailEmpleado = :emailEmpleado ORDER BY id DESC")
    suspend fun obtenerTrabajosPorEmpleado(emailEmpleado: String): List<TrabajoEntity> }