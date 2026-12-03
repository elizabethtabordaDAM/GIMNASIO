package com.example.gimnasio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gimnasio.data.remote.AlimentoDto
import com.example.gimnasio.ui.components.TituloSeccion
import com.example.gimnasio.viewmodel.NutricionUiState

@Composable
fun NutricionScreen(
    estado: NutricionUiState,
    onSeleccionarObjetivo: (categoria: String, termino: String, consejo: String) -> Unit,
    onReintentar: () -> Unit,
    onVolver: () -> Unit
) {
    var consultaLibre by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TituloSeccion(
                "Recuperación Post-Entreno 🥗",
                "Snacks accesibles recomendados según tu rutina"
            )
        }

        // Botones rápidos por objetivo de entrenamiento
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("¿Qué entrenaste hoy?", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSeleccionarObjetivo(
                                "Fuerza (snack económico)",
                                "mani",
                                "El maní aporta proteína vegetal y energía rápida a muy bajo costo."
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("💪 Fuerza") }

                    OutlinedButton(
                        onClick = {
                            onSeleccionarObjetivo(
                                "Cardio (snack económico)",
                                "banano",
                                "Banano: recarga potasio y energía al instante por menos de $1.000."
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("🏃 Cardio") }

                    OutlinedButton(
                        onClick = {
                            onSeleccionarObjetivo(
                                "Tonificar (snack económico)",
                                "avena",
                                "Avena: económica, da saciedad y aporta proteína y fibra sin exceso de grasa."
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("🔥 Tonificar") }
                }
            }
        }

        // Buscador de alimento específico
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = consultaLibre,
                    onValueChange = { consultaLibre = it },
                    label = { Text("Buscar otro snack (ej. queso, huevo)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (consultaLibre.isNotBlank()) {
                            onSeleccionarObjetivo(
                                "Búsqueda: ${consultaLibre.trim()}",
                                consultaLibre.trim(),
                                "Revisa el aporte por cada 100 g antes de consumirlo."
                            )
                        }
                    },
                    enabled = !estado.cargando && consultaLibre.isNotBlank()
                ) { Text("Buscar") }
            }
        }

        // Tarjeta de consejo nutricional
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        estado.categoriaActual,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(estado.consejo, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (estado.cargando) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        estado.error?.let { msg ->
            item {
                Column {
                    Text(msg, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = onReintentar) { Text("Reintentar") }
                }
            }
        }

        if (!estado.cargando && estado.error == null && estado.alimentos.isEmpty()) {
            item {
                Text(
                    "No se encontraron alimentos con datos nutricionales para esa búsqueda.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!estado.cargando && estado.error == null && estado.alimentos.isNotEmpty()) {
            item {
                Text(
                    "Top ${estado.alimentos.size} opciones recomendadas (ordenadas por proteína):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(estado.alimentos.size) { index ->
            AlimentoCard(
                alimento = estado.alimentos[index],
                esTop = index == 0
            )
        }

        item {
            Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}

@Composable
private fun AlimentoCard(alimento: AlimentoDto, esTop: Boolean = false) {
    val prot = alimento.nutrientes?.proteinas?.let { String.format("%.1f g", it) } ?: "N/D"
    val kcal = alimento.nutrientes?.calorias?.let { String.format("%.0f kcal", it) } ?: "N/D"
    val carb = alimento.nutrientes?.carbohidratos?.let { String.format("%.1f g", it) } ?: "N/D"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = if (esTop) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (esTop) {
                Text(
                    "⭐ Opción #1 recomendada",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                alimento.nombre ?: "Alimento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (!alimento.marca.isNullOrBlank()) {
                Text(
                    "Marca: ${alimento.marca}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "Por 100 g → Proteína: $prot · Calorías: $kcal · Carbohidratos: $carb",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}