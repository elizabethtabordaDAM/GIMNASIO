package com.example.gimnasio.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gimnasio.data.remote.AlimentoDto
import com.example.gimnasio.data.remote.NutricionRetrofitClient
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

data class NutricionUiState(
    val cargando: Boolean = false,
    val categoriaActual: String = "Fuerza (snack económico)",
    val consejo: String = "El maní aporta proteína vegetal y energía rápida a muy bajo costo.",
    val alimentos: List<AlimentoDto> = emptyList(),
    val error: String? = null
)

class NutricionViewModel : ViewModel() {

    private val _estado = MutableStateFlow(NutricionUiState())
    val estado: StateFlow<NutricionUiState> = _estado.asStateFlow()

    private var ultimaBusqueda = "mani"

    // Últimos resultados buenos por término (en memoria). Sirven de respaldo si la API falla.
    private val cache = mutableMapOf<String, List<AlimentoDto>>()

    private companion object {
        const val INTENTOS = 3
        const val ESPERA_ENTRE_INTENTOS_MS = 1500L
    }

    init {
        cargarRecomendacion(
            categoria = "Fuerza (snack económico)",
            termino = "mani",
            consejo = "El maní aporta proteína vegetal y energía rápida a muy bajo costo."
        )
        precargarCategorias()
    }

    /** Pide en silencio las otras categorías para que el botón responda al instante. */
    private fun precargarCategorias() {
        viewModelScope.launch {
            delay(4000) // deja terminar primero la consulta inicial
            for (termino in listOf("banano", "avena")) {
                if (cache.containsKey(termino)) continue
                try {
                    val lista = consultar(termino)
                    if (lista.isNotEmpty()) cache[termino] = lista
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.w("OPENFOOD", "Precarga de '$termino' falló: ${e.javaClass.simpleName}")
                }
                delay(1500) // no saturar la API
            }
        }
    }

    fun cargarRecomendacion(
        categoria: String,
        termino: String,
        consejo: String,
        forzar: Boolean = false
    ) {
        if (_estado.value.cargando) return
        ultimaBusqueda = termino
        val clave = termino.trim().lowercase()
        val guardado = cache[clave]

        viewModelScope.launch {
            // 1) Si ya tenemos resultados, se muestran al instante y se refrescan en silencio
            if (guardado != null && !forzar) {
                _estado.update {
                    it.copy(
                        cargando = false, categoriaActual = categoria, consejo = consejo,
                        alimentos = guardado, error = null
                    )
                }
                try {
                    val nuevos = consultar(termino)
                    if (nuevos.isNotEmpty()) {
                        cache[clave] = nuevos
                        if (ultimaBusqueda == termino) _estado.update { it.copy(alimentos = nuevos) }
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.w("OPENFOOD", "Refresco silencioso de '$termino' falló", e)
                }
                return@launch
            }

            // 2) Consulta normal con indicador de carga
            _estado.update {
                it.copy(
                    cargando = true, categoriaActual = categoria, consejo = consejo,
                    alimentos = emptyList(), error = null
                )
            }
            try {
                val lista = consultar(termino)
                if (lista.isNotEmpty()) cache[clave] = lista
                Log.w("OPENFOOD", "OK -> Consulta '$termino': ${lista.size} recomendaciones")
                _estado.update { it.copy(cargando = false, alimentos = lista) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("OPENFOOD", "Error consultando '$termino'", e)
                val respaldo = cache[clave]
                if (respaldo != null) {
                    _estado.update {
                        it.copy(
                            cargando = false,
                            alimentos = respaldo,
                            consejo = consejo + " (Mostrando los últimos resultados guardados)"
                        )
                    }
                } else {
                    _estado.update { it.copy(cargando = false, error = mensajeDeError(e)) }
                }
            }
        }
    }

    fun reintentar() {
        val actual = _estado.value
        cargarRecomendacion(actual.categoriaActual, ultimaBusqueda, actual.consejo, forzar = true)
    }

    // ---------- Consulta con reintentos automáticos ----------

    private suspend fun consultar(termino: String): List<AlimentoDto> {
        var ultimoError: Exception? = null
        for (intento in 1..INTENTOS) {
            try {
                val resp = NutricionRetrofitClient.api.buscarAlimentos(termino)
                return resp.products
                    .filter {
                        !it.nombre.isNullOrBlank() &&
                                (it.nutrientes?.proteinas != null || it.nutrientes?.calorias != null)
                    }
                    .distinctBy { it.nombre?.trim()?.lowercase() }
                    .sortedByDescending { it.nutrientes?.proteinas ?: 0.0 }
                    .take(5)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!esTransitorio(e)) throw e
                ultimoError = e
                Log.w("OPENFOOD", "Intento $intento/$INTENTOS para '$termino' falló: ${e.javaClass.simpleName}")
                if (intento < INTENTOS) delay(ESPERA_ENTRE_INTENTOS_MS * intento)
            }
        }
        throw ultimoError ?: IOException("Sin respuesta del servicio")
    }

    /** Errores que suelen desaparecer al intentar de nuevo. */
    private fun esTransitorio(e: Exception): Boolean = when (e) {
        is IOException -> true
        is JsonParseException -> true               // la API devolvió una página de error
        is HttpException -> e.code() == 429 || e.code() >= 500
        else -> false
    }

    private fun mensajeDeError(e: Exception): String = when (e) {
        is SocketTimeoutException ->
            "El servicio nutricional está tardando demasiado. Intenta de nuevo."
        is IOException ->
            "Sin conexión. Revisa tu internet para consultar alimentos."
        is HttpException ->
            "El servicio nutricional está ocupado (código ${e.code()}). Intenta en unos segundos."
        else ->
            "No se pudo consultar el servicio nutricional. Intenta de nuevo."
    }
}