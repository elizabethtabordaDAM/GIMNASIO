package com.example.gimnasio.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.gimnasio.util.FotosRutina
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Muestra la foto guardada. Si el archivo ya no existe, avisa en vez de fallar. */
@Composable
fun FotoRutina(
    nombreArchivo: String,
    modifier: Modifier = Modifier,
    anchoMax: Int = 700,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current

    // Pair(terminó de cargar, bitmap o null si falló)
    val estado = produceState(initialValue = false to null as android.graphics.Bitmap?, nombreArchivo) {
        val bitmap = withContext(Dispatchers.IO) {
            FotosRutina.cargarBitmap(context, nombreArchivo, anchoMax)
        }
        value = true to bitmap
    }.value

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val (cargado, bitmap) = estado
        when {
            !cargado -> CircularProgressIndicator()
            bitmap == null -> Text(
                "Foto no disponible",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else -> Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de la pizarra",
                contentScale = contentScale,
                modifier = if (contentScale == ContentScale.Crop) Modifier.fillMaxSize()
                else Modifier.fillMaxWidth()
            )
        }
    }
}

/** Ventana para ver la foto en grande. */
@Composable
fun FotoCompletaDialog(nombreArchivo: String, onCerrar: () -> Unit) {
    Dialog(onDismissRequest = onCerrar) {
        Card {
            Column(modifier = Modifier.padding(12.dp)) {
                FotoRutina(
                    nombreArchivo = nombreArchivo,
                    anchoMax = 1600,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onCerrar, modifier = Modifier.fillMaxWidth()) {
                    Text("Cerrar")
                }
            }
        }
    }
}