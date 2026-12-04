package com.example.gimnasio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gimnasio.viewmodel.SugerenciaUiState

@Composable
fun AlternativaScreen(
    estado: SugerenciaUiState,
    onReintentar: () -> Unit,
    onVerOcupacion: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Equipo no disponible 🔴",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${estado.maquina} · ${estado.musculo}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        when {
            estado.cargando -> {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                Text("Buscando una alternativa libre…")
            }

            estado.error != null -> {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }

            estado.alternativa == null -> {
                Text(
                    "Reportamos el equipo como no disponible, pero no hay alternativas libres " +
                            "para ${estado.musculo} por ahora.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> {
                val alt = estado.alternativa
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("✅ Te sugerimos", style = MaterialTheme.typography.labelMedium)
                        Text(
                            alt.ejercicio,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Equipo libre: ${alt.equipo}")
                        Text("Series: ${alt.series}")
                        Text(alt.descripcion, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Button(onClick = onVerOcupacion, modifier = Modifier.fillMaxWidth()) {
            Text("🚦 Ver ocupación en vivo")
        }
        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver a la rutina")
        }
    }
}