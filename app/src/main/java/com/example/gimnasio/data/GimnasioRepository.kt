package com.example.gimnasio.data

import kotlinx.coroutines.flow.Flow

class GimnasioRepository(
    private val favoritoDao: FavoritoDao,
    private val progresoRetoDao: ProgresoRetoDao,
    private val registroDao: RegistroEntrenamientoDao
) {
    fun observarFavoritos(usuarioId: Int): Flow<List<FavoritoEntity>> =
        favoritoDao.observarPorUsuario(usuarioId)

    fun observarProgresoRetos(usuarioId: Int): Flow<List<ProgresoRetoEntity>> =
        progresoRetoDao.observarPorUsuario(usuarioId)

    fun observarRegistros(usuarioId: Int): Flow<List<RegistroEntrenamientoEntity>> =
        registroDao.observarPorUsuario(usuarioId)

    suspend fun agregarFavorito(indice: Int, usuarioId: Int) {
        favoritoDao.insertar(FavoritoEntity(indiceObjetivo = indice, usuarioId = usuarioId))
    }

    suspend fun quitarFavorito(indice: Int, usuarioId: Int) {
        favoritoDao.eliminar(indice, usuarioId)
    }

    suspend fun guardarProgresoReto(indice: Int, dias: Int, usuarioId: Int) {
        progresoRetoDao.guardar(
            ProgresoRetoEntity(indiceReto = indice, usuarioId = usuarioId, diasCompletados = dias)
        )
    }

    suspend fun obtenerRegistro(id: Int): RegistroEntrenamientoEntity? =
        registroDao.obtenerPorId(id)

    suspend fun insertarRegistro(registro: RegistroEntrenamientoEntity) {
        registroDao.insertar(registro)
    }

    suspend fun actualizarRegistro(registro: RegistroEntrenamientoEntity) {
        registroDao.actualizar(registro)
    }

    suspend fun eliminarRegistro(registro: RegistroEntrenamientoEntity) {
        registroDao.eliminar(registro)
    }
}