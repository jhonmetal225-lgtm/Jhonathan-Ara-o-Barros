package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.VigiliaRoutes
import com.example.data.DailyPrayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class PrayerReminderSlot(
    val hour: Int,
    val minute: Int,
    val notificationId: Int,
    val action: String,
    val title: String,
    val openRoute: String
) {
    MORNING_DAILY_PRAYER(
        hour = 6,
        minute = 30,
        notificationId = 10630,
        action = "com.example.notifications.ACTION_MORNING_DAILY_PRAYER",
        title = "Oração Diária • 06:30",
        openRoute = VigiliaRoutes.DETAIL_DAILY_PRAYER
    ),
    AFTERNOON_PRAYER(
        hour = 15,
        minute = 0,
        notificationId = 11500,
        action = "com.example.notifications.ACTION_AFTERNOON_PRAYER",
        title = "Oração da Tarde • 15:00",
        openRoute = VigiliaRoutes.TAB_ORACOES
    ),
    NIGHT_PRAYER(
        hour = 21,
        minute = 0,
        notificationId = 12100,
        action = "com.example.notifications.ACTION_NIGHT_PRAYER",
        title = "Oração da Noite • 21:00",
        openRoute = VigiliaRoutes.TAB_ORACOES
    );

    companion object {
        fun fromIntent(intent: Intent?): PrayerReminderSlot {
            val extraName = intent?.getStringExtra(DailyPracticeReminderScheduler.EXTRA_REMINDER_SLOT)
            if (!extraName.isNullOrBlank()) {
                entries.firstOrNull { it.name == extraName }?.let { return it }
            }
            val action = intent?.action
            if (!action.isNullOrBlank()) {
                entries.firstOrNull { it.action == action }?.let { return it }
            }
            return MORNING_DAILY_PRAYER
        }
    }
}

object DailyPracticeReminderScheduler {

    private const val LEGACY_CHANNEL_PRACTICE = "vigilia_daily_practice_reminder"
    private const val LEGACY_CHANNEL_0630 = "vigilia_daily_prayer_0630"
    private const val LEGACY_NOTIFICATION_ID_PRACTICE = 1300
    private const val LEGACY_NOTIFICATION_ID_0630 = 630

    const val CHANNEL_ID = "caminho_da_graca_oracoes_diarias_v3"
    const val NOTIFICATION_ID = 10630
    const val EXTRA_OPEN_ROUTE = "open_route"
    const val EXTRA_REMINDER_SLOT = "reminder_slot"

    private const val LEGACY_PREFS_V2 = "vigilia_reminder_prefs_v2"
    private const val PREFS_NAME = "caminho_da_graca_reminder_prefs_v3"
    private const val KEY_CLEANUP_V3_DONE = "cleanup_v3_done"

    /**
     * Limpa todas as notificações existentes na bandeja do celular, cancela alarmes antigos
     * e remove canais de notificação antigos antes de configurar a rotina diária.
     */
    fun clearAllExistingNotifications(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java)

        // Cancela alarmes antigos (sem action específica)
        listOf(LEGACY_NOTIFICATION_ID_PRACTICE, LEGACY_NOTIFICATION_ID_0630).forEach { legacyReqCode ->
            val legacyIntent = Intent(appContext, DailyPracticeReminderReceiver::class.java)
            val legacyPending = PendingIntent.getBroadcast(
                appContext,
                legacyReqCode,
                legacyIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (legacyPending != null && alarmManager != null) {
                alarmManager.cancel(legacyPending)
                legacyPending.cancel()
            }
        }

        // Cancela alarmes dos 3 slots atuais antes de reagendar
        PrayerReminderSlot.entries.forEach { slot ->
            val pending = PendingIntent.getBroadcast(
                appContext,
                slot.notificationId,
                buildSlotIntent(appContext, slot),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null && alarmManager != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }

        // Limpa todas as notificações visíveis do aplicativo no celular
        NotificationManagerCompat.from(appContext).cancelAll()

        // Remove canais antigos
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(NotificationManager::class.java)
            if (manager != null) {
                listOf(LEGACY_CHANNEL_PRACTICE, LEGACY_CHANNEL_0630).forEach { oldChannelId ->
                    if (manager.getNotificationChannel(oldChannelId) != null) {
                        manager.deleteNotificationChannel(oldChannelId)
                    }
                }
                manager.notificationChannels
                    .map { it.id }
                    .filter { it != CHANNEL_ID }
                    .forEach { extraChannelId ->
                        manager.deleteNotificationChannel(extraChannelId)
                    }
            }
        }

        // Limpa preferências antigas de disparo
        appContext.getSharedPreferences(LEGACY_PREFS_V2, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun clearLegacyNotifications(context: Context) {
        clearAllExistingNotifications(context)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Orações Diárias (Manhã, Tarde e Noite)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Lembretes diários às 06:30 (Oração Diária), à tarde (15:00) e à noite (21:00)."
                    enableVibration(true)
                    enableLights(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun computeNextTriggerMillis(
        slot: PrayerReminderSlot,
        now: Calendar = Calendar.getInstance()
    ): Long {
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, slot.hour)
            set(Calendar.MINUTE, slot.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    fun computeNext0630TriggerMillis(now: Calendar = Calendar.getInstance()): Long {
        return computeNextTriggerMillis(PrayerReminderSlot.MORNING_DAILY_PRAYER, now)
    }

    /**
     * Garante a limpeza inicial de todas as notificações existentes e agenda os 3 lembretes diários:
     * 06:30 (Oração Diária), 15:00 (Oração da Tarde) e 21:00 (Oração da Noite).
     */
    fun scheduleAllDailyReminders(context: Context, forceClearTray: Boolean = false) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val needsFullCleanup = forceClearTray || !prefs.getBoolean(KEY_CLEANUP_V3_DONE, false)
        if (needsFullCleanup) {
            clearAllExistingNotifications(appContext)
            prefs.edit().putBoolean(KEY_CLEANUP_V3_DONE, true).apply()
        } else {
            cleanupLegacyChannelsOnly(appContext)
        }

        ensureChannel(appContext)
        PrayerReminderSlot.entries.forEach { slot ->
            scheduleSlot(appContext, slot)
        }
    }

    fun scheduleDaily0630Reminder(context: Context) {
        scheduleAllDailyReminders(context)
    }

    internal fun scheduleSlot(
        context: Context,
        slot: PrayerReminderSlot,
        now: Calendar = Calendar.getInstance()
    ) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            slot.notificationId,
            buildSlotIntent(appContext, slot),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAtMillis = computeNextTriggerMillis(slot, now)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    internal fun buildNotificationBody(slot: PrayerReminderSlot, now: Calendar): String {
        return when (slot) {
            PrayerReminderSlot.MORNING_DAILY_PRAYER -> {
                val todayPrayer = DailyPrayerRepository.getPrayerForDate(now)
                "Bom dia! Sua Oração Diária de hoje já está pronta: ${todayPrayer.title}."
            }
            PrayerReminderSlot.AFTERNOON_PRAYER -> {
                "Boa tarde! Faça uma pausa agora para rezar e renovar suas forças na presença de Deus."
            }
            PrayerReminderSlot.NIGHT_PRAYER -> {
                "Boa noite! Antes de dormir, faça uma oração de agradecimento e entregue sua noite a Deus."
            }
        }
    }

    internal fun isWithinDeliveryWindow(slot: PrayerReminderSlot, now: Calendar): Boolean {
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val slotMinutes = slot.hour * 60 + slot.minute
        return nowMinutes >= slotMinutes - 15
    }

    internal fun wasAlreadyNotifiedToday(
        context: Context,
        slot: PrayerReminderSlot,
        todayIso: String
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("last_notified_${slot.name}", null) == todayIso
    }

    internal fun markNotifiedToday(
        context: Context,
        slot: PrayerReminderSlot,
        todayIso: String
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("last_notified_${slot.name}", todayIso)
            .apply()
    }

    private fun buildSlotIntent(context: Context, slot: PrayerReminderSlot): Intent {
        return Intent(context, DailyPracticeReminderReceiver::class.java).apply {
            action = slot.action
            putExtra(EXTRA_REMINDER_SLOT, slot.name)
        }
    }

    private fun cleanupLegacyChannelsOnly(appContext: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(NotificationManager::class.java) ?: return
            listOf(LEGACY_CHANNEL_PRACTICE, LEGACY_CHANNEL_0630).forEach { oldId ->
                if (manager.getNotificationChannel(oldId) != null) {
                    manager.deleteNotificationChannel(oldId)
                }
            }
        }
    }
}

class DailyPracticeReminderReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val slot = PrayerReminderSlot.fromIntent(intent)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Reagenda o próximo disparo deste horário para amanhã
                val tomorrowRef = Calendar.getInstance().apply { add(Calendar.MINUTE, 1) }
                DailyPracticeReminderScheduler.scheduleSlot(appContext, slot, tomorrowRef)

                val now = Calendar.getInstance()
                if (!DailyPracticeReminderScheduler.isWithinDeliveryWindow(slot, now)) {
                    return@launch
                }

                val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val todayIso = isoFormat.format(now.time)
                if (DailyPracticeReminderScheduler.wasAlreadyNotifiedToday(appContext, slot, todayIso)) {
                    return@launch
                }

                if (DailyPracticeReminderScheduler.hasNotificationPermission(appContext)) {
                    DailyPracticeReminderScheduler.ensureChannel(appContext)
                    val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(DailyPracticeReminderScheduler.EXTRA_OPEN_ROUTE, slot.openRoute)
                    }
                    val contentPendingIntent = PendingIntent.getActivity(
                        appContext,
                        slot.notificationId,
                        openAppIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val bodyText = DailyPracticeReminderScheduler.buildNotificationBody(slot, now)
                    val notification = NotificationCompat.Builder(
                        appContext,
                        DailyPracticeReminderScheduler.CHANNEL_ID
                    )
                        .setSmallIcon(R.drawable.ic_stat_prayer_cross)
                        .setContentTitle(slot.title)
                        .setContentText(bodyText)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true)
                        .setContentIntent(contentPendingIntent)
                        .build()

                    NotificationManagerCompat.from(appContext)
                        .notify(slot.notificationId, notification)
                    DailyPracticeReminderScheduler.markNotifiedToday(appContext, slot, todayIso)
                }
            } catch (_: SecurityException) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class DailyReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            DailyPracticeReminderScheduler.scheduleAllDailyReminders(
                context = context.applicationContext,
                forceClearTray = action == Intent.ACTION_MY_PACKAGE_REPLACED
            )
        }
    }
}
