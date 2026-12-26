package com.mevlutcelik.kelimeler.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.mevlutcelik.kelimeler.di.ApplicationScope
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
    fun scheduler(): ReminderScheduler
    fun notifier(): ReminderNotifier

    @ApplicationScope
    fun scope(): CoroutineScope
}

/**
 * Hatırlatma alarmı çalınca bildirimi gösterir ve ertesi günü kurar. Telefon yeniden başlayınca,
 * saat/saat dilimi değişince ve uygulama güncellenince yalnızca alarmı yeniden kurar.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val deps = EntryPointAccessors.fromApplication(context.applicationContext, ReminderEntryPoint::class.java)
        val pending = goAsync()
        deps.scope().launch {
            try {
                if (intent.action == ReminderScheduler.ACTION_REMIND) deps.notifier().notifyIfWork()
            } catch (e: Exception) {
                Log.e(TAG, "Hatırlatma gösterilemedi", e)
            } finally {
                try {
                    deps.scheduler().sync()
                } finally {
                    pending.finish()
                }
            }
        }
    }

    private companion object {
        const val TAG = "ReminderReceiver"
    }
}
