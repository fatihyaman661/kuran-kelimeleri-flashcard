package com.mevlutcelik.kelimeler.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.mevlutcelik.fsrs.FsrsParameters
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Yeni kelimelerin vakti gelmiş tekrarlara göre sırası (Anki'deki "Yeni/tekrar sırası"). */
enum class NewOrder(val key: String) {
    Mixed("mixed"),
    AfterReviews("after"),
    BeforeReviews("before");

    companion object {
        fun of(key: String?) = entries.firstOrNull { it.key == key } ?: Mixed
    }
}

/**
 * [bonusNew]: yalnızca [bonusNewDay] gününe (DayClock günü) eklenen yeni kelime; ertesi gün sınır
 * yine [newPerDay] olur (Anki'deki "bugünkü yeni kart sınırını artır").
 */
data class StudySettings(
    val desiredRetention: Float = DEFAULT_RETENTION,
    val newPerDay: Int = DEFAULT_NEW_PER_DAY,
    val bonusNewDay: Long = -1,
    val bonusNew: Int = 0,
    val newOrder: NewOrder = NewOrder.Mixed,
) {
    fun fsrs() = FsrsParameters(desiredRetention = desiredRetention.toDouble())

    fun bonusFor(day: Long) = if (day == bonusNewDay) bonusNew else 0

    fun newLimit(day: Long) = newPerDay + bonusFor(day)

    companion object {
        const val DEFAULT_RETENTION = 0.90f
        const val DEFAULT_NEW_PER_DAY = 10
        const val MIN_RETENTION = 0.80f
        const val MAX_RETENTION = 0.97f
        const val MAX_NEW_PER_DAY = 100
        const val MAX_BONUS_NEW = 500
    }
}

/** Açık/koyu tema; [System] cihazın ayarına uyar. Uygulama koyu temayla doğduğu için varsayılan koyu. */
enum class ThemeMode(val key: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    companion object {
        fun of(key: String?) = entries.firstOrNull { it.key == key } ?: Dark
    }
}

/** Tema ve yazı boyutu çarpanları: Arapça (kelime, ayet, el-Müfredât) ve Latin harfli bütün diğer yazılar. */
data class DisplaySettings(
    val arabicScale: Float = 1f,
    val latinScale: Float = 1f,
    val theme: ThemeMode = ThemeMode.Dark,
) {
    /** "Varsayılana dön" yalnızca yazı boyutlarını sıfırlar; tema ayrı bir seçim. */
    val scaled get() = arabicScale != 1f || latinScale != 1f

    companion object {
        const val MIN_ARABIC = 0.8f
        const val MAX_ARABIC = 1.6f
        const val MIN_LATIN = 0.85f
        const val MAX_LATIN = 1.3f
    }
}

/** Kelime görselleri: [enabled] hepsini birden açıp kapatır; [hidden] tek tek gizlenen kelimelerin kimlikleri (GUID). */
data class WordImageSettings(val enabled: Boolean = true, val hidden: Set<String> = emptySet())

/** Günlük hatırlatma; [minuteOfDay] yerel saatle gece yarısından bu yana dakika. */
data class ReminderSettings(val enabled: Boolean, val minuteOfDay: Int) {
    val hour get() = minuteOfDay / 60
    val minute get() = minuteOfDay % 60

    companion object {
        const val DEFAULT_MINUTE_OF_DAY = 20 * 60
    }
}

data class DeckInfo(val version: String?, val checkedAt: Long)

data class SyncAccount(val token: String, val email: String, val cursor: Long, val lastSyncAt: Long)

@Singleton
class SettingsRepository @Inject constructor(
    private val store: DataStore<Preferences>,
) {
    val study: Flow<StudySettings> = store.data.map {
        StudySettings(
            desiredRetention = it[RETENTION] ?: StudySettings.DEFAULT_RETENTION,
            newPerDay = it[NEW_PER_DAY] ?: StudySettings.DEFAULT_NEW_PER_DAY,
            bonusNewDay = it[BONUS_NEW_DAY] ?: -1,
            bonusNew = it[BONUS_NEW] ?: 0,
            newOrder = NewOrder.of(it[NEW_ORDER]),
        )
    }

    val display: Flow<DisplaySettings> = store.data.map {
        DisplaySettings(arabicScale = it[ARABIC_SCALE] ?: 1f, latinScale = it[LATIN_SCALE] ?: 1f, theme = ThemeMode.of(it[THEME]))
    }

    val wordImages: Flow<WordImageSettings> = store.data.map {
        WordImageSettings(enabled = it[WORD_IMAGES] ?: true, hidden = it[HIDDEN_IMAGES].orEmpty())
    }

    val deck: Flow<DeckInfo> = store.data.map { DeckInfo(it[DECK_VERSION], it[DECK_CHECKED_AT] ?: 0L) }

    val syncAccount: Flow<SyncAccount?> = store.data.map { prefs ->
        prefs[SYNC_TOKEN]?.let { SyncAccount(it, prefs[SYNC_EMAIL].orEmpty(), prefs[SYNC_CURSOR] ?: 0L, prefs[SYNC_AT] ?: 0L) }
    }

    val reminder: Flow<ReminderSettings> = store.data.map {
        ReminderSettings(it[REMINDER_ENABLED] ?: false, it[REMINDER_MINUTE] ?: ReminderSettings.DEFAULT_MINUTE_OF_DAY)
    }

    suspend fun setReminderEnabled(value: Boolean) {
        store.edit { it[REMINDER_ENABLED] = value }
    }

    suspend fun setReminderTime(minuteOfDay: Int) {
        store.edit { it[REMINDER_MINUTE] = minuteOfDay.coerceIn(0, 24 * 60 - 1) }
    }

    /** "Nasıl kullanılır" rehberi bir kez gösterildi mi; ilk açılışta uygulama oraya yönlendirir. */
    val guideSeen: Flow<Boolean> = store.data.map { it[GUIDE_SEEN] ?: false }

    suspend fun setGuideSeen() {
        store.edit { it[GUIDE_SEEN] = true }
    }

    suspend fun currentStudy() = study.first()

    suspend fun setRetention(value: Float) {
        store.edit { it[RETENTION] = value.coerceIn(StudySettings.MIN_RETENTION, StudySettings.MAX_RETENTION) }
    }

    suspend fun setNewPerDay(value: Int) {
        store.edit { it[NEW_PER_DAY] = value.coerceIn(0, StudySettings.MAX_NEW_PER_DAY) }
    }

    suspend fun setNewOrder(value: NewOrder) {
        store.edit { it[NEW_ORDER] = value.key }
    }

    /** [day] için yeni kelime sınırına [amount] ekler; başka bir günden kalan ek sıfırlanır. */
    suspend fun addBonusNew(day: Long, amount: Int) {
        store.edit {
            val current = if (it[BONUS_NEW_DAY] == day) it[BONUS_NEW] ?: 0 else 0
            it[BONUS_NEW_DAY] = day
            it[BONUS_NEW] = (current + amount).coerceIn(0, StudySettings.MAX_BONUS_NEW)
        }
    }

    suspend fun setArabicScale(value: Float) {
        store.edit { it[ARABIC_SCALE] = value.coerceIn(DisplaySettings.MIN_ARABIC, DisplaySettings.MAX_ARABIC) }
    }

    suspend fun setLatinScale(value: Float) {
        store.edit { it[LATIN_SCALE] = value.coerceIn(DisplaySettings.MIN_LATIN, DisplaySettings.MAX_LATIN) }
    }

    suspend fun setTheme(value: ThemeMode) {
        store.edit { it[THEME] = value.key }
    }

    suspend fun resetDisplay() {
        store.edit {
            it.remove(ARABIC_SCALE)
            it.remove(LATIN_SCALE)
        }
    }

    suspend fun setWordImagesEnabled(value: Boolean) {
        store.edit { it[WORD_IMAGES] = value }
    }

    suspend fun setWordImageHidden(wordId: String, hidden: Boolean) {
        store.edit {
            val current = it[HIDDEN_IMAGES].orEmpty()
            it[HIDDEN_IMAGES] = if (hidden) current + wordId else current - wordId
        }
    }

    /** Tek tek gizlenen bütün görselleri geri getirir. */
    suspend fun showAllWordImages() {
        store.edit { it.remove(HIDDEN_IMAGES) }
    }

    suspend fun setDeckVersion(version: String, checkedAt: Long) {
        store.edit {
            it[DECK_VERSION] = version
            it[DECK_CHECKED_AT] = checkedAt
        }
    }

    suspend fun setDeckCheckedAt(checkedAt: Long) {
        store.edit { it[DECK_CHECKED_AT] = checkedAt }
    }

    suspend fun setSyncAccount(token: String, email: String) {
        store.edit {
            it[SYNC_TOKEN] = token
            it[SYNC_EMAIL] = email
            it[SYNC_CURSOR] = 0L
        }
    }

    suspend fun setSyncProgress(cursor: Long, at: Long) {
        store.edit {
            it[SYNC_CURSOR] = cursor
            it[SYNC_AT] = at
        }
    }

    suspend fun clearSyncAccount() {
        store.edit {
            it.remove(SYNC_TOKEN)
            it.remove(SYNC_EMAIL)
            it.remove(SYNC_CURSOR)
            it.remove(SYNC_AT)
        }
    }

    private companion object {
        val RETENTION = floatPreferencesKey("desired_retention")
        val NEW_PER_DAY = intPreferencesKey("new_per_day")
        val BONUS_NEW_DAY = longPreferencesKey("bonus_new_day")
        val BONUS_NEW = intPreferencesKey("bonus_new")
        val NEW_ORDER = stringPreferencesKey("new_order")
        val ARABIC_SCALE = floatPreferencesKey("arabic_scale")
        val LATIN_SCALE = floatPreferencesKey("latin_scale")
        val THEME = stringPreferencesKey("theme")
        val WORD_IMAGES = booleanPreferencesKey("word_images")
        val HIDDEN_IMAGES = stringSetPreferencesKey("hidden_word_images")
        val DECK_VERSION = stringPreferencesKey("deck_version")
        val DECK_CHECKED_AT = longPreferencesKey("deck_checked_at")
        val SYNC_TOKEN = stringPreferencesKey("sync_token")
        val SYNC_EMAIL = stringPreferencesKey("sync_email")
        val SYNC_CURSOR = longPreferencesKey("sync_cursor")
        val SYNC_AT = longPreferencesKey("sync_at")
        val GUIDE_SEEN = booleanPreferencesKey("guide_seen")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }
}
