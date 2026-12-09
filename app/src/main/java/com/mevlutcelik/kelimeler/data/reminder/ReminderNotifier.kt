package com.mevlutcelik.kelimeler.data.reminder

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.study.StudyRepository
import com.mevlutcelik.kelimeler.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Hatırlatma bildirimi: yalnızca o gün çalışılacak kart varsa gösterilir. */
@Singleton
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val study: StudyRepository,
) {
    private val manager get() = NotificationManagerCompat.from(context)

    /** Bildirimlere izin var mı (Android 13+ çalışma zamanı izni ve sistem ayarı birlikte). */
    fun allowed(): Boolean = manager.areNotificationsEnabled()

    @SuppressLint("MissingPermission") // allowed() izni de kapsar
    suspend fun notifyIfWork() {
        if (!allowed()) return
        val overview = study.overview()
        if (!overview.hasWork) return
        ensureChannel()
        val reviews = overview.reviewDue + overview.learningDue
        val fresh = overview.newAvailable
        val text = when {
            reviews > 0 && fresh > 0 -> context.getString(R.string.reminder_text_both, reviews, fresh)
            reviews > 0 -> context.getString(R.string.reminder_text_reviews, reviews)
            else -> context.getString(R.string.reminder_text_new, fresh)
        }
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    /** Uygulama açılınca bekleyen hatırlatma kaldırılır; artık işe yaramaz. */
    fun dismiss() = manager.cancel(NOTIFICATION_ID)

    private fun ensureChannel() {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = context.getString(R.string.reminder_channel_body) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val NOTIFICATION_ID = 1
    }
}
