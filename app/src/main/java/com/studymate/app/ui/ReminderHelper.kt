package com.studymate.app.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log

object ReminderHelper {

    fun setReminder(
        context: Context,
        taskId: Int,
        judul: String,
        deskripsi: String,
        reminderMillis: Long
    ) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val actionName =
            "${context.packageName}.ACTION_REMINDER_$taskId"

        // Hapus alarm lama
        val oldIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = actionName
        }

        val oldPendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            oldIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(oldPendingIntent)
        oldPendingIntent.cancel()

        Log.d("REMINDER_DEBUG", "Mencoba set reminder: $judul")

        if (reminderMillis <= System.currentTimeMillis()) {
            Log.e("REMINDER_DEBUG", "Waktu reminder sudah lewat")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.e("REMINDER_DEBUG", "Exact Alarm belum diizinkan")

                val intent =
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)

                return
            }
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = actionName
            putExtra("judul", judul)
            putExtra("deskripsi", deskripsi)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminderMillis,
                pendingIntent
            )

            Log.d(
                "REMINDER_DEBUG",
                "BERHASIL UPDATE alarm ID=$taskId waktu=$reminderMillis"
            )

        } catch (e: Exception) {

            Log.e(
                "REMINDER_DEBUG",
                "ERROR SET ALARM: ${e.message}"
            )
        }
    }

    fun cancelReminder(context: Context, taskId: Int) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val actionName =
            "${context.packageName}.ACTION_REMINDER_$taskId"

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = actionName
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()

        Log.d("REMINDER_DEBUG", "Alarm dibatalkan ID=$taskId")
    }
}