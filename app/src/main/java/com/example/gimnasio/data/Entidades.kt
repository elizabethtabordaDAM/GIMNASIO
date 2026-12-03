package com.example.gimnasio.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val clave: String
)

@Entity(tableName = "favoritos", primaryKeys = ["indiceObjetivo", "usuarioId"])
data class FavoritoEntity(
    val indiceObjetivo: Int,
    val usuarioId: Int
)

@Entity(tableName = "progreso_retos", primaryKeys = ["indiceReto", "usuarioId"])
data class ProgresoRetoEntity(
    val indiceReto: Int,
    val usuarioId: Int,
    val diasCompletados: Int
)

@Entity(tableName = "registros_entrenamiento")
data class RegistroEntrenamientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int = 0,
    val indiceObjetivo: Int,
    val fecha: String,
    val duracionMinutos: Int,
    val nota: String,
    val completado: Boolean,
    val fotoArchivo: String? = null
)