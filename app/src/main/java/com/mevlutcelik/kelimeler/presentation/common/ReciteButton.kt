package com.mevlutcelik.kelimeler.presentation.common

import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.recitation.Recitation
import com.mevlutcelik.kelimeler.data.recitation.RecitationPlayer
import com.mevlutcelik.kelimeler.data.recitation.VerseRef
import com.mevlutcelik.kelimeler.presentation.theme.AccentGold
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@EntryPoint
@InstallIn(SingletonComponent::class)
interface RecitationEntryPoint {
    fun recitationPlayer(): RecitationPlayer
}

@Composable
private fun recitationPlayer(): RecitationPlayer {
    val context = LocalContext.current.applicationContext
    return remember { EntryPointAccessors.fromApplication(context, RecitationEntryPoint::class.java).recitationPlayer() }
}

/** [verse] ayetinin kıraat durumu; çalmıyorsa null. Ayet ekrandan çıkınca ya da uygulama arkaya geçince susar. */
@Composable
fun rememberRecitation(verse: VerseRef?): Recitation? {
    if (verse == null) return null
    val player = recitationPlayer()
    val flow = remember(verse) { player.state.map { s -> s?.takeIf { it.verse == verse } }.distinctUntilChanged() }
    val recitation by flow.collectAsState(null)
    DisposableEffect(verse) { onDispose { player.stop(verse) } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { player.stop(verse) }
    return recitation
}

/** Ayetin kıraatini çalan ve durduran düğme. */
@Composable
fun ReciteButton(verse: VerseRef, recitation: Recitation?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = recitationPlayer()
    val offlineMessage = stringResource(R.string.recite_offline)
    val failedMessage = stringResource(R.string.recite_failed)
    LaunchedEffect(recitation) {
        if (recitation is Recitation.Failed) {
            Toast.makeText(context, if (recitation.offline) offlineMessage else failedMessage, Toast.LENGTH_LONG).show()
        }
    }

    val active = recitation is Recitation.Loading || recitation is Recitation.Playing
    IconButton(onClick = { if (active) player.stop(verse) else player.play(verse) }, modifier = modifier) {
        when (recitation) {
            is Recitation.Loading -> CircularProgressIndicator(Modifier.size(20.dp), color = OnSurfaceMuted, strokeWidth = 2.dp)
            is Recitation.Playing -> Icon(Icons.Filled.Stop, stringResource(R.string.recite_stop), tint = AccentGold)
            else -> Icon(Icons.Filled.PlayArrow, stringResource(R.string.recite_play), tint = PrimaryMint)
        }
    }
}
