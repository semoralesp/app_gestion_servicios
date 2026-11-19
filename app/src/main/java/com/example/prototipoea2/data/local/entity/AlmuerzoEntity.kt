package com.example.prototipoea2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "almuerzos")
data class AlmuerzoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int=0,
    val nombreLocal: String,
    val descripcion: String,
    val costo: Int=0,
    val emailEmpleado: String
)