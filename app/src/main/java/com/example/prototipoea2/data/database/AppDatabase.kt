package com.example.prototipoea2.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.prototipoea2.data.local.dao.TrabajoDao
import com.example.prototipoea2.data.local.dao.UsuarioDao
import com.example.prototipoea2.data.local.entity.TrabajoEntity
import com.example.prototipoea2.data.local.entity.UsuarioEntity

@Database(
    entities = [UsuarioEntity::class, TrabajoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao

    abstract fun trabajoDao(): TrabajoDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "usuarios_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}