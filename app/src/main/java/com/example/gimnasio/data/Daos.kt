package com.example.gimnasio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE LOWER(correo) = LOWER(:correo) AND clave = :clave LIMIT 1")
    suspend fun autenticar(correo: String, clave: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): UsuarioEntity?

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(usuario: UsuarioEntity): Long
    @Query("SELECT * FROM usuarios WHERE LOWER(correo) = LOWER(:correo) LIMIT 1")
    suspend fun obtenerPorCorreo(correo: String): UsuarioEntity?
}

@Dao
interface FavoritoDao {
    @Query("SELECT * FROM favoritos WHERE usuarioId = :usuarioId")
    fun observarPorUsuario(usuarioId: Int): Flow<List<FavoritoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE indiceObjetivo = :indice AND usuarioId = :usuarioId")
    suspend fun eliminar(indice: Int, usuarioId: Int)
}

@Dao
interface ProgresoRetoDao {
    @Query("SELECT * FROM progreso_retos WHERE usuarioId = :usuarioId")
    fun observarPorUsuario(usuarioId: Int): Flow<List<ProgresoRetoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(progreso: ProgresoRetoEntity)
}

@Dao
interface RegistroEntrenamientoDao {
    @Query("SELECT * FROM registros_entrenamiento WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun observarPorUsuario(usuarioId: Int): Flow<List<RegistroEntrenamientoEntity>>

    @Query("SELECT * FROM registros_entrenamiento WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): RegistroEntrenamientoEntity?

    @Insert
    suspend fun insertar(registro: RegistroEntrenamientoEntity)

    @Update
    suspend fun actualizar(registro: RegistroEntrenamientoEntity)

    @Delete
    suspend fun eliminar(registro: RegistroEntrenamientoEntity)
}