package com.example.gimnasio.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manejo de las fotos de la pizarra. Se guardan en el almacenamiento interno de la app
 * (filesDir/fotos_rutina), así persisten al reiniciar y no requieren permiso de almacenamiento.
 * En la base de datos solo se guarda el NOMBRE del archivo.
 */
object FotosRutina {

    private const val CARPETA = "fotos_rutina"

    @Throws(IOException::class)
    fun crearArchivo(context: Context): File {
        val directorio = File(context.filesDir, CARPETA)
        if (!directorio.exists() && !directorio.mkdirs()) {
            throw IOException("No se pudo crear la carpeta de fotos")
        }
        val marca = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        return File(directorio, "pizarra_$marca.jpg")
    }

    fun resolver(context: Context, nombre: String): File =
        File(File(context.filesDir, CARPETA), nombre)

    fun eliminar(context: Context, nombre: String?) {
        if (nombre.isNullOrBlank()) return
        runCatching { resolver(context, nombre).delete() }
    }

    /** Lee la foto reducida (para no gastar memoria) y corrige su rotación. Null si falla. */
    fun cargarBitmap(context: Context, nombre: String, anchoMax: Int): Bitmap? {
        val archivo = resolver(context, nombre)
        if (!archivo.exists() || archivo.length() == 0L) return null
        return try {
            val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(archivo.absolutePath, limites)

            var muestra = 1
            while (limites.outWidth / (muestra * 2) >= anchoMax) muestra *= 2

            val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
            val bitmap = BitmapFactory.decodeFile(archivo.absolutePath, opciones) ?: return null

            val grados = when (
                ExifInterface(archivo.absolutePath)
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (grados == 0f) bitmap
            else Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(grados) }, true
            )
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            null
        }
    }
}