package com.mevlutcelik.kelimeler.presentation.common

import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.audio.Playback
import com.mevlutcelik.kelimeler.data.audio.PronunciationPlayer
import com.mevlutcelik.kelimeler.presentation.theme.AccentGold
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PronunciationEntryPoint {
    fun player(): PronunciationPlayer
}

/** Kelimenin telaffuzunu çalan düğme; sesi olmayan kelimelerde (ekler, tek harfli edatlar) hiç görünmez. */
@Composable
fun PronounceButton(file: String?, modifier: Modifier = Modifier) {
    if (file == null) return
    val context = LocalContext.current
    val player = remember { EntryPointAccessors.fromApplication(context.applicationContext, PronunciationEntryPoint::class.java).player() }
    val state by player.state.collectAsState()
    val failedMessage = stringResource(R.string.pronounce_failed)

    LaunchedEffect(state) {
        if (state == Playback.Failed(file)) Toast.makeText(context, failedMessage, Toast.LENGTH_SHORT).show()
    }

    IconButton(onClick = { player.play(file) }, modifier = modifier) {
        if (state == Playback.Loading(file)) {
            CircularProgressIndicator(Modifier.size(20.dp), color = OnSurfaceMuted, strokeWidth = 2.dp)
        } else {
            Icon(
                Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.pronounce_word),
                tint = if (state == Playback.Playing(file)) AccentGold else PrimaryMint,
            )
        }
    }
}
