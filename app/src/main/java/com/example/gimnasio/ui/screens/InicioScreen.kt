package com.example.gimnasio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gimnasio.data.objetivos
import com.example.gimnasio.ui.components.ObjetivoCard
import com.example.gimnasio.ui.components.PerfilHeroeCard
import com.example.gimnasio.ui.components.ResultadoBusquedaItem
import com.example.gimnasio.ui.components.TituloSeccion
import com.example.gimnasio.ui.theme.GIMNASIOTheme
import com.example.gimnasio.util.buscarObjetivos

/**
 * Inicio simplificado: saludo, buscador, perfil, objetivos y accesos rápidos.
 * Lo demás (energía, actividades y retos) vive ahora en RitmoScreen.
 */
@Composable
fun GIMNASIO(
    onObjetivoClick: (Int) -> Unit = {},
    progresoRetos: List<Int> = listOf(0, 0, 0),
    favoritos: List<Int> = emptyList(),
    onFavoritoClick: (Int) -> Unit = {},
    onVerFavoritos: () -> Unit = {},
    onVerDiario: () -> Unit = {},
    onVerOcupacion: () -> Unit = {},
    onVerNutricion: () -> Unit = {},
    onVerRitmo: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Gimnasio App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Tu historia de transformación comienza aquí. Sube de nivel.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ----- Buscador -----
        var busqueda by remember { mutableStateOf("") }
        val resultados = buscarObjetivos(busqueda)

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar rutinas (ej: glúteo, espalda, yoga)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (resultados.isNotEmpty()) {
                        onObjetivoClick(resultados[0])
                    }
                }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (busqueda.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))

            if (resultados.isEmpty()) {
                Text(
                    text = "No encontramos rutinas para \"$busqueda\". Prueba con glúteo, pecho o yoga.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                for (indice in resultados) {
                    ResultadoBusquedaItem(
                        objetivo = objetivos[indice],
                        onClick = { onObjetivoClick(indice) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ----- Perfil con nivel, XP y racha -----
        PerfilHeroeCard(racha = progresoRetos.sum())

        Spacer(modifier = Modifier.height(24.dp))

        // ----- Objetivos -----
        TituloSeccion("¿Cuál es tu objetivo?", "Desliza para ver todos →")

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(objetivos) { indice, objetivo ->
                ObjetivoCard(
                    objetivo = objetivo,
                    esFavorito = favoritos.contains(indice),
                    onFavoritoClick = { onFavoritoClick(indice) },
                    onClick = { onObjetivoClick(indice) }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // ----- Accesos rápidos (antes eran botones largos y secciones sueltas) -----
        TituloSeccion("Explora", "Todo lo demás, a un toque")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccesoRapido(
                emoji = "❤️",
                titulo = "Favoritas",
                detalle = "${favoritos.size} guardadas",
                onClick = onVerFavoritos,
                modifier = Modifier.weight(1f)
            )
            AccesoRapido(
                emoji = "📝",
                titulo = "Mi diario",
                detalle = "Historial y fotos",
                onClick = onVerDiario,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccesoRapido(
                emoji = "🚦",
                titulo = "Ocupación",
                detalle = "Máquinas en vivo",
                onClick = onVerOcupacion,
                modifier = Modifier.weight(1f)
            )
            AccesoRapido(
                emoji = "🥗",
                titulo = "Recuperación",
                detalle = "Post-entreno",
                onClick = onVerNutricion,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AccesoRapido(
            emoji = "⚡",
            titulo = "A tu ritmo",
            detalle = "Energía, actividades suaves y Retos Flash",
            onClick = onVerRitmo,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AccesoRapido(
    emoji: String,
    titulo: String,
    detalle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = emoji, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GIMNASIOPreview() {
    GIMNASIOTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            GIMNASIO()
        }
    }
}