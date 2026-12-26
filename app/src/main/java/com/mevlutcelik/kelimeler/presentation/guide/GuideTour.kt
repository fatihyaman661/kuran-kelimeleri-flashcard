package com.mevlutcelik.kelimeler.presentation.guide

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevlutcelik.fsrs.Rating
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.deck.Example
import com.mevlutcelik.kelimeler.data.recitation.Recitation
import com.mevlutcelik.kelimeler.data.recitation.VerseRef
import com.mevlutcelik.kelimeler.data.settings.WordImageSettings
import com.mevlutcelik.kelimeler.presentation.common.ExampleVerse
import com.mevlutcelik.kelimeler.presentation.common.LocalWordImageControls
import com.mevlutcelik.kelimeler.presentation.common.MihrabFrame
import com.mevlutcelik.kelimeler.presentation.common.ReciteButton
import com.mevlutcelik.kelimeler.presentation.common.SectionLabel
import com.mevlutcelik.kelimeler.presentation.common.StatusDot
import com.mevlutcelik.kelimeler.presentation.common.WordImage
import com.mevlutcelik.kelimeler.presentation.common.WordImageControls
import com.mevlutcelik.kelimeler.presentation.common.metaLine
import com.mevlutcelik.kelimeler.presentation.common.rememberRecitation
import com.mevlutcelik.kelimeler.presentation.theme.ArabicStyles
import com.mevlutcelik.kelimeler.presentation.theme.KelimelerColors
import com.mevlutcelik.kelimeler.presentation.theme.LearnCoral
import com.mevlutcelik.kelimeler.presentation.theme.LocalPalette
import com.mevlutcelik.kelimeler.presentation.theme.NewBlue
import com.mevlutcelik.kelimeler.presentation.theme.OnSurface
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint

/**
 * Çalışma ekranının örnek kelimeyle kurulmuş hâli: üst çubuk, dönen kart ve cevap butonları. [step] hangi
 * parçayı anlatıyorsa o parlak kalır, gerisi solar; açıklaması altta tek kutuda yazar.
 */
@Composable
internal fun GuideTour(step: GuideStep, picked: Rating?, onPick: (Rating) -> Unit, onReveal: () -> Unit) {
    val context = LocalContext.current
    val intervals = remember {
        val (card, now) = GuideSchedule.newCard()
        GuideSchedule.intervals(card, now)
    }
    Column(
        Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp).weight(1f)) {
            MockTopBar(step)
            FlipCard(step, onReveal, Modifier.weight(1f).padding(vertical = 6.dp))
            if (step != GuideStep.Front) {
                MockRatingBar(
                    intervals,
                    selected = picked,
                    onSelect = onPick,
                    enabled = step == GuideStep.Rate,
                    modifier = Modifier.guideHighlight(step == GuideStep.Rate, shape = RoundedCornerShape(20.dp)),
                )
            }
            Spacer(Modifier.height(8.dp))
            val wait = picked?.takeIf { step == GuideStep.Rate }?.let { intervals[it] }
            ExplainBox(
                title = stringResource(step.title),
                body = if (wait != null) stringResource(R.string.guide_rate_picked, context.longDuration(wait)) else stringResource(step.body),
            )
        }
    }
}

/** Çalışma ekranının üst çubuğu; yalnızca gösterim. */
@Composable
private fun MockTopBar(step: GuideStep) {
    Row(
        Modifier.guideHighlight(step == GuideStep.TopBar, anySelected = step != GuideStep.Front),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MockIcon(Icons.Filled.Close)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            LinearProgressIndicator(
                progress = { 0.35f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = PrimaryMint,
                trackColor = KelimelerColors.ProgressTrack,
                drawStopIndicator = {},
                gapSize = 0.dp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MockCount(7, NewBlue, current = true)
                MockCount(2, LearnCoral, current = false)
                MockCount(15, PrimaryMint, current = false)
            }
        }
        MockIcon(Icons.Outlined.PauseCircle)
        MockIcon(Icons.AutoMirrored.Filled.Undo)
    }
}

@Composable
private fun MockIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = OnSurface, modifier = Modifier.padding(8.dp))
}

@Composable
private fun MockCount(value: Int, color: Color, current: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        StatusDot(color)
        Spacer(Modifier.width(4.dp))
        Text(
            value.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = if (current) OnSurface else OnSurfaceMuted,
            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
        )
    }
}


/** Dokununca dönen örnek kart; arka yüzü anlatılan bölüme kendiliğinden kayar. */
@Composable
private fun FlipCard(step: GuideStep, onReveal: () -> Unit, modifier: Modifier = Modifier) {
    val revealed = step != GuideStep.Front
    val rotation by animateFloatAsState(if (revealed) 180f else 0f, tween(520, easing = FastOutSlowInEasing), label = "flip")
    Box(
        modifier.graphicsLayer {
            rotationY = rotation
            cameraDistance = 14f * density
        },
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = if (rotation <= 90f) 0f else 180f },
            shape = RoundedCornerShape(28.dp),
            color = KelimelerColors.CardBg,
            contentColor = OnSurface,
            border = BorderStroke(1.dp, Brush.verticalGradient(listOf(PrimaryMint.copy(alpha = 0.35f), KelimelerColors.CardBorder))),
            shadowElevation = 6.dp,
        ) {
            if (rotation <= 90f) CardFront(onReveal) else CardBack(step)
        }
    }
}

@Composable
private fun CardFront(onReveal: () -> Unit) {
    Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null, onClick = onReveal)) {
        MihrabFrame(Modifier.align(Alignment.Center).fillMaxWidth(0.82f).fillMaxHeight(0.74f))
        KindChip(stringResource(R.string.kind_new), NewBlue, Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(GuideWord.word, style = ArabicStyles.CardWord)
            Text(GuideWord.type, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.TouchApp, contentDescription = null, tint = KelimelerColors.NavInactive, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.study_tap_to_reveal), style = MaterialTheme.typography.bodySmall, color = KelimelerColors.NavInactive)
        }
    }
}

@Composable
private fun CardBack(step: GuideStep) {
    val scroll = rememberScrollState()
    val positions = remember { mutableStateMapOf<GuideStep, Int>() }
    val target = positions[step]
    LaunchedEffect(step, target) {
        target?.let { scroll.animateScrollTo((it - 24).coerceAtLeast(0)) }
    }

    @Composable
    fun Modifier.section(section: GuideStep): Modifier = this
        .onGloballyPositioned { positions[section] = it.positionInParent().y.toInt() }
        .guideHighlight(step == section)
        .fillMaxWidth()

    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.section(GuideStep.Word), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(GuideWord.vocalized, style = ArabicStyles.Headword, color = PrimaryMint)
            Text(GuideWord.category, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            GuideDetails.forms.forEach { form ->
                Row(Modifier.widthIn(max = 340.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(form.label, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted, modifier = Modifier.weight(1f))
                    Text(form.ar, style = ArabicStyles.Form)
                }
            }
        }
        Column(Modifier.section(GuideStep.Meaning), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                GuideWord.meaning,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(metaLine(GuideWord), style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = OnSurfaceMuted, textAlign = TextAlign.Center)
            GuideImage(Modifier.padding(top = 12.dp))
        }
        Column(Modifier.section(GuideStep.Verses)) {
            SectionLabel(stringResource(R.string.section_examples))
            GuideDetails.examples.forEach { GuideExample(it) }
        }
    }
}

/** Örnek kelimenin görseli; gizleme düğmesi rehberde denenebilir ama asıl ayarı değiştirmez. */
@Composable
private fun GuideImage(modifier: Modifier = Modifier) {
    var hidden by rememberSaveable { mutableStateOf(false) }
    val controls = WordImageControls(WordImageSettings(hidden = if (hidden) setOf(GuideWord.id) else emptySet())) { _, hide -> hidden = hide }
    CompositionLocalProvider(LocalWordImageControls provides controls) { WordImage(GuideWord.id, modifier) }
}

/** Kartın arkasındaki örnek ayet; dinleme düğmesi burada da gerçekten çalar. */
@Composable
private fun GuideExample(example: Example) {
    val verse = remember(example) { VerseRef.ofSource(example.source) }
    val recitation = rememberRecitation(verse)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        ExampleVerse(example, Modifier.fillMaxWidth(), recitedWord = (recitation as? Recitation.Playing)?.word)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${example.tr}  (${example.source.orEmpty()})",
                style = MaterialTheme.typography.bodyMedium,
                color = LocalPalette.current.translation,
                modifier = Modifier.weight(1f),
            )
            verse?.let { ReciteButton(it, recitation) }
        }
    }
}
