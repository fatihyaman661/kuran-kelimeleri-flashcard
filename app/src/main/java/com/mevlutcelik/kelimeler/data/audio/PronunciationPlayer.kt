package com.mevlutcelik.kelimeler.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.mevlutcelik.kelimeler.BuildConfig
import com.mevlutcelik.kelimeler.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Telaffuz düğmesinin durumu; [file] hangi kelimenin sesi olduğunu söyler. */
sealed interface Playback {
    data object Idle : Playback
    data class Loading(val file: String) : Playback
    data class Playing(val file: String) : Playback
    data class Failed(val file: String) : Playback
}

/**
 * Kelimelerin telaffuz sesleri (scripts/build_audio.py). Dosyalar destenin yanında, data/audio/ altında
 * durur; ilk dinlemede indirilip önbelleğe konur, sonra internetsiz de çalar. Dosya adı içeriğin
 * özeti olduğundan önbellekteki bir dosya hiçbir zaman eskimez.
 */
@Singleton
class PronunciationPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val http: OkHttpClient,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<Playback>(Playback.Idle)
    val state: StateFlow<Playback> = _state.asStateFlow()

    private val dir get() = File(context.cacheDir, CACHE_DIR)
    private var player: MediaPlayer? = null
    private var job: Job? = null

    fun play(file: String) {
        job?.cancel()
        job = scope.launch {
            // MediaPlayer'a hep ana iş parçacığından dokunulur.
            withContext(Dispatchers.Main) { stopPlayer() }
            _state.value = Playback.Loading(file)
            val local = try {
                download(file)
            } catch (e: IOException) {
                _state.value = Playback.Failed(file)
                return@launch
            }
            withContext(Dispatchers.Main) { start(file, local) }
        }
    }

    private suspend fun download(file: String): File = withContext(Dispatchers.IO) {
        val target = File(dir, file)
        if (target.exists()) return@withContext target
        dir.mkdirs()
        val part = File(dir, "$file.part")
        val request = Request.Builder().url(BuildConfig.DECK_BASE_URL + AUDIO_PATH + file).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}: $file")
            part.outputStream().use { out -> response.body!!.byteStream().copyTo(out) }
        }
        if (!part.renameTo(target)) throw IOException("Ses dosyası kaydedilemedi: $file")
        target
    }

    private fun start(file: String, local: File) {
        val media = MediaPlayer()
        player = media
        try {
            media.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            media.setDataSource(local.path)
            media.setOnCompletionListener { stopPlayer() }
            media.setOnErrorListener { _, _, _ ->
                // Bozuk ya da yarım dosya: silinir, bir sonraki dokunuşta yeniden indirilir.
                local.delete()
                stopPlayer()
                _state.value = Playback.Failed(file)
                true
            }
            media.prepare()
            media.start()
            _state.value = Playback.Playing(file)
        } catch (e: IOException) {
            local.delete()
            stopPlayer()
            _state.value = Playback.Failed(file)
        } catch (e: IllegalStateException) {
            stopPlayer()
            _state.value = Playback.Failed(file)
        }
    }

    private fun stopPlayer() {
        player?.release()
        player = null
        if (_state.value is Playback.Playing) _state.value = Playback.Idle
    }

    private companion object {
        const val CACHE_DIR = "audio"

        /** DECK_BASE_URL data/ klasörünü gösterir. */
        const val AUDIO_PATH = "audio/"
    }
}
