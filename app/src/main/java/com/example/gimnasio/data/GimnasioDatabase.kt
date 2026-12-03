package com.example.gimnasio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UsuarioEntity::class,
        FavoritoEntity::class,
        ProgresoRetoEntity::class,
        RegistroEntrenamientoEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GimnasioDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun progresoRetoDao(): ProgresoRetoDao
    abstract fun registroDao(): RegistroEntrenamientoDao

    companion object {
        @Volatile
        private var INSTANCIA: GimnasioDatabase? = null

        fun obtener(context: Context): GimnasioDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    GimnasioDatabase::class.java,
                    "gimnasio_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}