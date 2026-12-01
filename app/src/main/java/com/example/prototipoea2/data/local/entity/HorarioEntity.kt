package com.example.prototipoea2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "horarios")
data class HorarioEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int= 0,
    val emailEmpleado: String,
    val fechaHoraEntrada: String,
    val fechaHoraSalida: String
)