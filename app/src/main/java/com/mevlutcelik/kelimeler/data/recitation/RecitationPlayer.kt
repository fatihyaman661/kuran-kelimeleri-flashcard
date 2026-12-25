package com.mevlutcelik.kelimeler.data.recitation

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import com.mevlutcelik.kelimeler.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Çalan (ya da inen, inemeyen) kıraat; [verse] hangi ayet olduğunu söyler. */
sealed interface Recitation {
    val verse: VerseRef

    data class Loading(override val verse: VerseRef) : Recitation

    /** [word]: o an okunan kelimenin ayetteki sırası (0'dan). */
    data class Playing(override val verse: VerseRef, val word: Int?) : Recitation

    /** [offline]: ayet telefonda yoktu, internet de yok; değilse sunucu ya da dosya sorunu. */
    data class Failed(override val verse: VerseRef, val offline: Boolean) : Recitation
}

/**
 * Örnek ayetlerin Mishary Alafasy kıraati. Kayıtlar depoda ya da APK'da yoktur (telifi okuyucusundadır):
 * yalnızca dinlenen ayet everyayah.com'dan inip önbelleğe konur, sonra internetsiz de çalar. Önbellek
 * [MAX_CACHE_BYTES] boyutunu aşınca en uzun süredir dinlenmeyenler silinir.
 */
@Singleton
class RecitationPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val http: OkHttpClient,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<Recitation?>(null)
    /** Hiçbir şey çalmıyorsa null. */
    val state: StateFlow<Recitation?> = _state.asStateFlow()

    private val dir get() = File(context.cacheDir, CACHE_DIR)
    private val audioManager by lazy { context.getSystemService(AudioManager::class.java) }
    private var timings: RecitationTimings? = null
    private var job: Job? = null

    /** Ana iş parçacığından çağrılır; çalan başka bir ayet varsa susar. */
    fun play(verse: VerseRef) {
        job?.cancel()
        _state.value = Recitation.Loading(verse)
        job = scope.launch(Dispatchers.Main) {
            try {
                playFile(verse, download(verse), loadTimings().of(verse))
                _state.value = null
            } catch (e: IOException) {
                // Durdurulan indirme de IOException verebilir; o durumda hata gösterilmez.
                ensureActive()
                _state.value = Recitation.Failed(verse, offline = isOffline(e))
            }
        }
    }

    /** [verse] çalıyor ya da iniyorsa durdurur; başka bir ayete dokunmaz. */
    fun stop(verse: VerseRef) {
        if (_state.value?.verse != verse) return
        job?.cancel()
        _state.value = null
    }

    private suspend fun loadTimings(): RecitationTimings = timings ?: withContext(Dispatchers.IO) {
        context.assets.open(TIMINGS_FILE).bufferedReader().useLines(RecitationTimings::parse)
    }.also { timings = it }

    private suspend fun download(verse: VerseRef): File = runInterruptible(Dispatchers.IO) {
        val name = "%03d%03d.mp3".format(Locale.ROOT, verse.surah, verse.ayah)
        val target = File(dir, name)
        if (target.exists()) {
            target.setLastModified(System.currentTimeMillis())
            return@runInterruptible target
        }
        dir.mkdirs()
        val part = File.createTempFile(name, ".part", dir)
        try {
            http.newCall(Request.Builder().url(BASE_URL + name).build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}: $name")
                part.outputStream().use { out -> response.body!!.byteStream().copyTo(out) }
            }
            if (!part.renameTo(target)) throw IOException("Kıraat kaydedilemedi: $name")
        } finally {
            part.delete()
        }
        trimCache(dir.listFiles().orEmpty().toList(), MAX_CACHE_BYTES)
        target
    }

    /** Kayıt bitene (ya da başka bir uygulama sesi alana) kadar bekler; iptal edilince susar. */
    private suspend fun playFile(verse: VerseRef, file: File, words: List<WordStart>) {
        val finished = CompletableDeferred<Unit>()
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener { change -> if (change < 0) finished.complete(Unit) }
            .build()
        val media = MediaPlayer()
        try {
            media.setAudioAttributes(attributes)
            media.setOnCompletionListener { finished.complete(Unit) }
            media.setOnErrorListener { _, what, extra ->
                finished.completeExceptionally(IOException("MediaPlayer $what/$extra: ${file.name}"))
                true
            }
            media.setDataSource(file.path)
            media.prepare()
            audioManager.requestAudioFocus(focus)
            media.start()
            while (!finished.isCompleted) {
                _state.value = Recitation.Playing(verse, words.wordAt(media.currentPosition))
                delay(WORD_POLL_MS)
            }
            finished.await()
        } catch (e: IOException) {
            // Bozuk dosya: silinir, bir sonraki dokunuşta yeniden indirilir.
            file.delete()
            throw e
        } finally {
            media.release()
            audioManager.abandonAudioFocusRequest(focus)
        }
    }

    private companion object {
        const val BASE_URL = "https://everyayah.com/data/Alafasy_64kbps/"
        const val CACHE_DIR = "kiraat"
        const val TIMINGS_FILE = "kiraat-zamanlari.txt"
        const val WORD_POLL_MS = 40L

        /** 64 kbps'te yaklaşık üç buçuk saatlik kıraat. */
        const val MAX_CACHE_BYTES = 100L * 1024 * 1024
    }
}

/** Sunucuya hiç ulaşılamadı mı: uçak modu, kapalı ya da çekmeyen internet. */
internal fun isOffline(error: IOException): Boolean =
    error is UnknownHostException || error is ConnectException || error is NoRouteToHostException

/** Toplam [maxBytes] altına inene kadar en eski dosyaları siler; en yenisi her zaman kalır. */
internal fun trimCache(files: List<File>, maxBytes: Long) {
    var total = files.sumOf { it.length() }
    files.sortedBy { it.lastModified() }.dropLast(1).forEach { file ->
        if (total <= maxBytes) return
        val size = file.length()
        if (file.delete()) total -= size
    }
}
