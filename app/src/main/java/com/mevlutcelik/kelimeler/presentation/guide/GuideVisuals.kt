package com.mevlutcelik.kelimeler.presentation.guide

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mevlutcelik.fsrs.Card
import com.mevlutcelik.fsrs.FsrsParameters
import com.mevlutcelik.fsrs.Rating
import com.mevlutcelik.fsrs.Scheduler
import com.mevlutcelik.fsrs.ZonedDayClock
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.presentation.common.StatusDot
import com.mevlutcelik.kelimeler.presentation.common.shortDuration
import com.mevlutcelik.kelimeler.presentation.theme.HardAmber
import com.mevlutcelik.kelimeler.presentation.theme.LearnCoral
import com.mevlutcelik.kelimeler.presentation.theme.NewBlue
import com.mevlutcelik.kelimeler.presentation.theme.OnSurface
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------------------------
// Örnek zamanlama: rehberdeki süreler uydurma değil, uygulamanın kendi FSRS hesabından gelir.
// ---------------------------------------------------------------------------------------------

internal object GuideSchedule {
    private val zone = ZoneId.systemDefault()
    private val clock = ZonedDayClock(zone)

    /** Sabit bir başlangıç anı; böylece rehberdeki sayılar her açılışta aynı çıkar. */
    private val start = LocalDate.of(2026, 1, 5).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

    /** Rehberde fuzz kapalı: örnekte süreler rastgele oynamasın. */
    private val scheduler = Scheduler(FsrsParameters(enableFuzz = false), clock)

    /** Hiç görülmemiş kelime ve onu gördüğün an. */
    fun newCard(): Pair<Card, Long> = Card() to start

    /** Dört butonun her biri için "kaç milisaniye sonra tekrar gelir". */
    fun intervals(card: Card, now: Long): Map<Rating, Long> =
        scheduler.preview(card, now).mapValues { (_, next) -> next.due - now }
}

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

/** Düz yazı içindeki süre: "10 dakika", "9 gün", "2 ay". */
internal fun Context.longDuration(millis: Long): String {
    val ms = millis.coerceAtLeast(MINUTE)
    return when {
        ms < HOUR -> getString(R.string.guide_long_minutes, (ms / MINUTE).toInt())
        ms < DAY -> getString(R.string.guide_long_hours, (ms.toDouble() / HOUR).roundToInt())
        ms < 30 * DAY -> getString(R.string.guide_long_days, (ms.toDouble() / DAY).roundToInt())
        ms < 365 * DAY -> getString(R.string.guide_long_months, (ms.toDouble() / (30 * DAY)).roundToInt())
        else -> getString(R.string.guide_long_years, String.format(Locale.forLanguageTag("tr"), "%.1f", ms.toDouble() / (365 * DAY)))
    }
}

internal fun groupedNumber(value: Int): String = String.format(Locale.forLanguageTag("tr"), "%,d", value)

// ---------------------------------------------------------------------------------------------
// Ortak görsel parçalar
// ---------------------------------------------------------------------------------------------

internal data class RatingStyle(val rating: Rating, val label: Int, val color: Color)

@Composable
internal fun ratingStyles(): List<RatingStyle> = listOf(
    RatingStyle(Rating.Again, R.string.rating_again, LearnCoral),
    RatingStyle(Rating.Hard, R.string.rating_hard, HardAmber),
    RatingStyle(Rating.Good, R.string.rating_good, PrimaryMint),
    RatingStyle(Rating.Easy, R.string.rating_easy, NewBlue),
)

/** Çalışma ekranındaki dört cevap butonunun birebir görünümü; [selected] olan vurgulanır. */
@Composable
internal fun MockRatingBar(
    intervals: Map<Rating, Long>,
    selected: Rating?,
    onSelect: (Rating) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ratingStyles().forEach { style ->
            val active = selected == style.rating
            Surface(
                onClick = { onSelect(style.rating) },
                enabled = enabled,
                modifier = Modifier.weight(1f).height(64.dp),
                shape = RoundedCornerShape(18.dp),
                color = style.color.copy(alpha = if (active) 0.30f else 0.14f),
                contentColor = OnSurface,
                border = BorderStroke(if (active) 2.dp else 1.dp, style.color.copy(alpha = if (active) 0.9f else 0.4f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(stringResource(style.label), style = MaterialTheme.typography.labelLarge, color = style.color)
                    Text(
                        intervals[style.rating]?.let { context.shortDuration(it) }.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted,
                    )
                }
            }
        }
    }
}

/** Kartın türünü gösteren yuvarlak etiket (kartın önündekiyle aynı). */
@Composable
internal fun KindChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = color.copy(alpha = 0.14f), contentColor = OnSurface) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusDot(color)
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Bir parçayı açıklamalı göstermek için: seçiliyse nane renkli çerçeve, başka bir parça seçiliyse
 * soluk. Hiçbiri seçili değilse ([anySelected] false) olduğu gibi kalır.
 */
@Composable
internal fun Modifier.guideHighlight(selected: Boolean, anySelected: Boolean = true, shape: RoundedCornerShape = RoundedCornerShape(12.dp)): Modifier {
    val fade by animateFloatAsState(if (!anySelected || selected) 1f else 0.3f, tween(250), label = "fade")
    val border = if (selected) PrimaryMint else Color.Transparent
    return this
        .alpha(fade)
        .border(2.dp, border, shape)
        .padding(4.dp)
}

/** Açıklama kutusu: renkli başlık ve metin. */
@Composable
internal fun ExplainBox(title: String, body: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PrimaryMint.copy(alpha = 0.08f),
        contentColor = OnSurface,
        border = BorderStroke(1.dp, PrimaryMint.copy(alpha = 0.35f)),
    ) {
        // Adımlar arasında kartın boyu oynamasın diye kutu en az iki satırlık yer tutar.
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PrimaryMint)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, minLines = 2)
        }
    }
}
