package com.example.gimnasio.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gimnasio.util.FotosRutina

/**
 * Pantalla para fotografiar la pizarra de la clase.
 * - Pide el permiso de cámara y maneja el caso en que se deniegue.
 * - Al capturar, entrega el NOMBRE del archivo guardado en la app.
 */
@Composable
fun CapturaFotoPizarra(
    onFotoGuardada: (String) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current

    fun tienePermiso() = ContextCompat.checkSelfPermission(
        context, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    var permiso by remember { mutableStateOf(tienePermiso()) }
    var denegado by remember { mutableStateOf(false) }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permiso = concedido
        denegado = !concedido
    }

    val hayCamara = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    LaunchedEffect(Unit) {
        if (hayCamara && !permiso) lanzador.launch(Manifest.permission.CAMERA)
    }

    when {
        !hayCamara -> MensajeCamara(
            titulo = "Sin cámara",
            detalle = "Este dispositivo no tiene cámara disponible.",
            onCancelar = onCancelar
        )

        permiso -> VistaCamara(onFotoGuardada = onFotoGuardada, onCancelar = onCancelar)

        denegado -> MensajeCamara(
            titulo = "Permiso de cámara denegado",
            detalle = "Necesitamos la cámara para fotografiar la pizarra. " +
                    "Puedes permitirla desde los ajustes de la app.",
            onCancelar = onCancelar,
            onReintentar = {
                if (tienePermiso()) {
                    permiso = true
                } else {
                    lanzador.launch(Manifest.permission.CAMERA)
                }
            },
            onAjustes = { abrirAjustes(context) }
        )

        else -> Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator()
            Text("Solicitando permiso de cámara...")
        }
    }
}

@Composable
private fun MensajeCamara(
    titulo: String,
    detalle: String,
    onCancelar: () -> Unit,
    onReintentar: (() -> Unit)? = null,
    onAjustes: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        Text(
            detalle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onReintentar != null) {
            Button(onClick = onReintentar, modifier = Modifier.fillMaxWidth()) {
                Text("Reintentar")
            }
        }
        if (onAjustes != null) {
            OutlinedButton(onClick = onAjustes, modifier = Modifier.fillMaxWidth()) {
                Text("Abrir ajustes de la app")
            }
        }
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}

private fun abrirAjustes(context: Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    } catch (_: Exception) {
        // Si el dispositivo no puede abrir los ajustes, no hacemos nada.
    }
}

@Composable
private fun VistaCamara(
    onFotoGuardada: (String) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FIT_CENTER }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }

    var listo by remember { mutableStateOf(false) }
    var iniciando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("Iniciando cámara...") }

    // Ciclo de vida: se enlaza la cámara y se libera al salir (igual que en SensorLab)
    DisposableEffect(context, lifecycleOwner, previewView, imageCapture) {
        var liberado = false
        var proveedor: ProcessCameraProvider? = null
        val futuro = ProcessCameraProvider.getInstance(context)

        futuro.addListener({
            if (!liberado) {
                try {
                    val provider = futuro.get()
                    proveedor = provider

                    val selector = when {
                        provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                            CameraSelector.DEFAULT_BACK_CAMERA
                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }

                    if (selector == null) {
                        mensaje = "No hay cámara disponible"
                        listo = false
                    } else {
                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(previewView.surfaceProvider)
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                        mensaje = "Encuadra la pizarra y toca \"Tomar foto\""
                        listo = true
                    }
                } catch (e: Exception) {
                    mensaje = "Error al iniciar la cámara: ${e.message ?: "desconocido"}"
                    listo = false
                }
                iniciando = false
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            liberado = true
            proveedor?.unbindAll()
        }
    }

    val horizontal = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Acción del botón "Tomar foto" (igual que antes, solo que ahora se reutiliza en ambas orientaciones)
    val tomarFoto: () -> Unit = tomar@{
        val archivo = try {
            FotosRutina.crearArchivo(context)
        } catch (e: Exception) {
            mensaje = "No se pudo preparar el archivo: ${e.message ?: "error"}"
            return@tomar
        }
        guardando = true
        mensaje = "Guardando foto..."

        imageCapture.takePicture(
            ImageCapture.OutputFileOptions.Builder(archivo).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    guardando = false
                    onFotoGuardada(archivo.name)
                }

                override fun onError(exception: ImageCaptureException) {
                    guardando = false
                    archivo.delete()
                    mensaje = "Error al capturar: ${exception.message ?: "desconocido"}"
                }
            }
        )
    }

    if (horizontal) {
        // Horizontal: vista previa a la izquierda y controles a la derecha, para que
        // el botón "Tomar foto" siempre quede visible
        Row(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
            )
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Foto de la pizarra", style = MaterialTheme.typography.titleLarge)
                if (iniciando) CircularProgressIndicator()
                Text(mensaje, style = MaterialTheme.typography.bodyMedium)
                BotonesCamara(
                    listo = listo,
                    guardando = guardando,
                    onTomarFoto = tomarFoto,
                    onCancelar = onCancelar
                )
            }
        }
    } else {
        // Vertical: igual que antes
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Foto de la pizarra", style = MaterialTheme.typography.titleLarge)

            if (iniciando) CircularProgressIndicator()

            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            Text(mensaje, style = MaterialTheme.typography.bodyMedium)

            BotonesCamara(
                listo = listo,
                guardando = guardando,
                onTomarFoto = tomarFoto,
                onCancelar = onCancelar
            )
        }
    }
}

@Composable
private fun BotonesCamara(
    listo: Boolean,
    guardando: Boolean,
    onTomarFoto: () -> Unit,
    onCancelar: () -> Unit
) {
    Button(
        onClick = onTomarFoto,
        enabled = listo && !guardando,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(if (guardando) "Guardando..." else "📷 Tomar foto")
    }

    OutlinedButton(
        onClick = onCancelar,
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Cancelar")
    }
}