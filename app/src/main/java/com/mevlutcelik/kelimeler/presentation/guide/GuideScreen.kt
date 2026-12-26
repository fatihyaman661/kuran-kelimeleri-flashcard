package com.mevlutcelik.kelimeler.presentation.guide

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mevlutcelik.fsrs.Rating
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.presentation.common.ScreenHeader
import com.mevlutcelik.kelimeler.presentation.theme.Background
import com.mevlutcelik.kelimeler.presentation.theme.KelimelerColors
import com.mevlutcelik.kelimeler.presentation.theme.OnMint
import com.mevlutcelik.kelimeler.presentation.theme.OnSurface
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint

/** Rehberin adımları: kısa karşılama, örnek kelime üzerinde gösterim ve kapanış. */
internal enum class GuideStep(@StringRes val title: Int = 0, @StringRes val body: Int = 0) {
    Welcome,
    Front(R.string.guide_front_title, R.string.guide_front_body),
    Word(R.string.guide_word_title, R.string.guide_word_body),
    Meaning(R.string.guide_meaning_title, R.string.guide_meaning_body),
    Verses(R.string.guide_verses_title, R.string.guide_verses_body),
    Rate(R.string.guide_rate_title, R.string.guide_rate_body),
    TopBar(R.string.guide_top_title, R.string.guide_top_body),
    Daily,
}

/**
 * "Nasıl kullanılır": kısa bir bilgiden sonra uygulamayı doğrudan örnek bir kelime kartı üzerinde, her adımda
 * tek cümleyle gösterir. İlk açılışta kendiliğinden açılır, menüden de her zaman ulaşılır.
 */
@Composable
fun GuideScreen(onClose: () -> Unit, onPlacement: () -> Unit = {}) {
    var step by rememberSaveable { mutableStateOf(GuideStep.Welcome) }
    var picked by rememberSaveable { mutableStateOf<Rating?>(null) }
    val move: (Int) -> Unit = { by -> GuideStep.entries.getOrNull(step.ordinal + by)?.let { step = it } }
    BackHandler(enabled = step != GuideStep.Welcome) { move(-1) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .navigationBarsPadding(),
    ) {
        ScreenHeader(
            title = stringResource(R.string.guide_title),
            trailing = {
                TextButton(onClick = onClose) { Text(stringResource(R.string.guide_close), color = PrimaryMint) }
            },
        )
        LinearProgressIndicator(
            progress = { (step.ordinal + 1f) / GuideStep.entries.size },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(4.dp),
            color = PrimaryMint,
            trackColor = KelimelerColors.ProgressTrack,
            drawStopIndicator = {},
            gapSize = 0.dp,
        )
        // Örnek kartın adımları tek ekrandır: kart yerinde kalır, yalnızca vurgu ve açıklama değişir.
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
            contentKey = { if (it == GuideStep.Welcome || it == GuideStep.Daily) it else GuideStep.Front },
            label = "guide",
        ) { shown ->
            when (shown) {
                GuideStep.Welcome -> WelcomePage()
                GuideStep.Daily -> DailyPage(onPlacement)
                else -> GuideTour(shown, picked, onPick = { picked = it }, onReveal = { move(1) })
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { move(-1) }, enabled = step != GuideStep.Welcome) {
                Text(stringResource(R.string.guide_prev))
            }
            Button(
                onClick = { if (step == GuideStep.Daily) onClose() else move(1) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryMint, contentColor = OnMint),
            ) {
                val label = when (step) {
                    GuideStep.Welcome -> R.string.guide_try
                    GuideStep.Front -> R.string.study_show_answer
                    GuideStep.Daily -> R.string.guide_finish
                    else -> R.string.guide_next
                }
                Text(stringResource(label))
            }
        }
    }
}

/** Bir rehber sayfasının iskeleti: kaydırılabilir, geniş ekranda ortalanmış sütun. */
@Composable
internal fun GuidePageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
internal fun GuideHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, color = OnSurface)
}

@Composable
internal fun GuideBody(text: String, modifier: Modifier = Modifier, color: androidx.compose.ui.graphics.Color = OnSurface) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = color, modifier = modifier)
}
