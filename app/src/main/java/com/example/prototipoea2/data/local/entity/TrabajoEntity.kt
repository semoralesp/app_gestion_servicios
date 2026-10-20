package com.example.prototipoea2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "trabajos")
data class TrabajoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int=0,
    val nombreTrabajo: String,
    val descripcion: String,
    val emailEmpleado: String,
    val fotoTrabajo: String? = null

)
