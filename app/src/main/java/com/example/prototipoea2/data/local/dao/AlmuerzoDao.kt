package com.example.prototipoea2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.prototipoea2.data.local.entity.AlmuerzoEntity




@Dao
interface AlmuerzoDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registrarAlmuerzo(almuerzo: AlmuerzoEntity)

    @Query("SELECT * FROM almuerzos WHERE emailEmpleado = :emailEmpleado ORDER BY id DESC")
    suspend fun obtenerAlmuerzoEmpleado(
        emailEmpleado: String
    ): List<AlmuerzoEntity>
}