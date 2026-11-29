package com.example.agendaya.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.agendaya.R

object NotificationHelper {
    const val CHANNEL_ID = "agendaya_recordatorios"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Citas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones previas a las citas reservadas en AgendaYa"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun programarRecordatorio(
        context: Context,
        citaId: String,
        tituloServicio: String,
        horaLegible: String,
        fechaHoraCitaMillis: Long
    ) {
        crearCanal(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, RecordatorioReceiver::class.java).apply {
            putExtra("titulo", tituloServicio)
            putExtra("hora", horaLegible)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            citaId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val treintaMinAntes = fechaHoraCitaMillis - (30 * 60 * 1000L)
        val tiempoDisparo = if (treintaMinAntes > System.currentTimeMillis()) {
            treintaMinAntes
        } else {
            System.currentTimeMillis() + 10_000L
        }

        alarmManager.set(AlarmManager.RTC_WAKEUP, tiempoDisparo, pendingIntent)
    }

    fun mostrarNotificacionEstatus(context: Context, citaId: String, nuevoEstatus: String) {
        crearCanal(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val texto = when (nuevoEstatus.lowercase()) {
            "confirmada" -> "¡Tu cita ha sido CONFIRMADA por el local!"
            "cancelada" -> "Tu cita ha sido CANCELADA."
            "completada" -> "Tu cita ha sido marcada como COMPLETADA."
            else -> "El estado de tu cita cambió a: ${nuevoEstatus.uppercase()}"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Actualización de Cita - AgendaYa")
            .setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(citaId.hashCode(), notification)
    }
}