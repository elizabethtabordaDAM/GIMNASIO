package com.example.gimnasio.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Sonido y vibración al terminar el descanso entre series. */
object AlertaDescanso {

    private const val DURACION_SONIDO_MS = 2500L

    fun emitir(context: Context) {
        vibrar(context)
        sonar(context)
    }

    private fun sonar(context: Context) {
        val manejador = Handler(Looper.getMainLooper())
        try {
            // Sonido del sistema (alarma, o notificación si no hay alarma configurada)
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
            if (ringtone != null) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                ringtone.play()
                manejador.postDelayed({ ringtone.stop() }, DURACION_SONIDO_MS)
                return
            }
        } catch (_: Exception) {
            // Si falla, probamos con el generador de tonos.
        }

        try {
            val tono = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            tono.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
            manejador.postDelayed({ tono.release() }, 1800)
        } catch (_: RuntimeException) {
            // Si tampoco se puede, la vibración igual avisa.
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrar(context: Context) {
        val vibrador: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (!vibrador.hasVibrator()) return

        val patron = longArrayOf(0, 400, 150, 400, 150, 400)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrador.vibrate(VibrationEffect.createWaveform(patron, -1))
        } else {
            vibrador.vibrate(patron, -1)
        }
    }
}