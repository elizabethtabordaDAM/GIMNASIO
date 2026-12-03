package com.example.gimnasio.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gimnasio.data.remote.AlimentoDto
import com.example.gimnasio.data.remote.NutricionRetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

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

    init {
        cargarRecomendacion(
            categoria = "Fuerza (snack económico)",
            termino = "mani",
            consejo = "El maní aporta proteína vegetal y energía rápida a muy bajo costo."
        )
    }

    fun cargarRecomendacion(categoria: String, termino: String, consejo: String) {
        if (_estado.value.cargando) return
        ultimaBusqueda = termino
        viewModelScope.launch {
            _estado.update {
                it.copy(
                    cargando = true,
                    categoriaActual = categoria,
                    consejo = consejo,
                    alimentos = emptyList(),
                    error = null
                )
            }
            try {
                val resp = NutricionRetrofitClient.api.buscarAlimentos(termino)
                val top5 = resp.products
                    .filter {
                        !it.nombre.isNullOrBlank() &&
                                (it.nutrientes?.proteinas != null || it.nutrientes?.calorias != null)
                    }
                    .distinctBy { it.nombre?.trim()?.lowercase() }
                    .sortedByDescending { it.nutrientes?.proteinas ?: 0.0 }
                    .take(5)

                Log.w("OPENFOOD", "OK -> Consulta '$termino': ${top5.size} recomendaciones seleccionadas")
                _estado.update { it.copy(cargando = false, alimentos = top5) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("OPENFOOD", "Error consultando '$termino'", e)
                val msg = if (e is IOException) {
                    "Sin conexión. Revisa tu internet para consultar alimentos."
                } else {
                    "No se pudo consultar el servicio nutricional."
                }
                _estado.update { it.copy(cargando = false, error = msg) }
            }
        }
    }

    fun reintentar() {
        val actual = _estado.value
        cargarRecomendacion(actual.categoriaActual, ultimaBusqueda, actual.consejo)
    }
}