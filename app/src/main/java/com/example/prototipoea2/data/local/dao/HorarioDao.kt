package com.example.prototipoea2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.prototipoea2.data.local.entity.HorarioEntity


@Dao
interface HorarioDao {
    @Insert
    suspend fun insertarHorario(horario: HorarioEntity)

    @Query("SELECT * FROM horarios WHERE emailEmpleado = :emailEmpleado ORDER BY id DESC")
    suspend fun obtenerHorariosDeEmpleados(
        emailEmpleado: String
    ): List<HorarioEntity>
}