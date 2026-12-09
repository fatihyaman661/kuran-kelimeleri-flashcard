package com.mevlutcelik.kelimeler.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.mevlutcelik.kelimeler.data.settings.SettingsRepository
import com.mevlutcelik.kelimeler.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Günlük hatırlatmanın alarmı. Tek seferlik bir alarm kurulur; çalınca [ReminderReceiver] bildirimi
 * gösterir ve ertesi günün alarmını kurar. Telefon yeniden başlayınca, saat ya da saat dilimi
 * değişince ve uygulama her açıldığında alarm ayara göre yeniden kurulur.
 *
 * Kesin alarm (SCHEDULE_EXACT_ALARM) izni istenmez: hatırlatmanın birkaç dakika gecikmesi sorun değil,
 * Android de pil tasarrufu modunda bile çalmasına izin verir (setAndAllowWhileIdle).
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val alarms get() = context.getSystemService(AlarmManager::class.java)

    suspend fun sync(now: ZonedDateTime = ZonedDateTime.now()) {
        val reminder = settings.reminder.first()
        val intent = pendingIntent()
        if (reminder.enabled) {
            val at = nextTrigger(now, reminder.minuteOfDay)
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toInstant().toEpochMilli(), intent)
        } else {
            alarms.cancel(intent)
        }
    }

    fun syncInBackground() {
        scope.launch { sync() }
    }

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val ACTION_REMIND = "com.mevlutcelik.kelimeler.action.REMIND"
        private const val REQUEST_CODE = 1

        /** Bugün saati henüz gelmediyse bugün, geldiyse yarın. Yaz saati geçişinde olmayan saat ileri kayar. */
        fun nextTrigger(now: ZonedDateTime, minuteOfDay: Int): ZonedDateTime {
            val today = now.toLocalDate().atTime(minuteOfDay / 60, minuteOfDay % 60).atZone(now.zone)
            return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(minuteOfDay / 60, minuteOfDay % 60).atZone(now.zone)
        }
    }
}
