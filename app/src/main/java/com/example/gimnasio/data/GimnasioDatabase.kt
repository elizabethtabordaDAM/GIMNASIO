package com.example.gimnasio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UsuarioEntity::class,
        FavoritoEntity::class,
        ProgresoRetoEntity::class,
        RegistroEntrenamientoEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class GimnasioDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun progresoRetoDao(): ProgresoRetoDao
    abstract fun registroDao(): RegistroEntrenamientoDao

    companion object {
        // Agrega la columna de la foto sin borrar los registros existentes
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE registros_entrenamiento ADD COLUMN fotoArchivo TEXT")
            }
        }

        @Volatile
        private var INSTANCIA: GimnasioDatabase? = null

        fun obtener(context: Context): GimnasioDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    GimnasioDatabase::class.java,
                    "gimnasio_database"
                )
                    .addMigrations(MIGRACION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}