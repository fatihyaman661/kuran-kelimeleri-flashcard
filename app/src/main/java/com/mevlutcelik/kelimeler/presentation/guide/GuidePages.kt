package com.mevlutcelik.kelimeler.presentation.guide

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.settings.StudySettings
import com.mevlutcelik.kelimeler.data.sync.SYNC_CONFIGURED
import com.mevlutcelik.kelimeler.presentation.common.ContentCard
import com.mevlutcelik.kelimeler.presentation.common.HeroBackground
import com.mevlutcelik.kelimeler.presentation.common.IconBadge
import com.mevlutcelik.kelimeler.presentation.common.SectionLabel
import com.mevlutcelik.kelimeler.presentation.theme.ArabicStyles
import com.mevlutcelik.kelimeler.presentation.theme.KelimelerColors
import com.mevlutcelik.kelimeler.presentation.theme.OnSurface
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

// Karşılama ------------------------------------------------------------------------------------

@Composable
internal fun WelcomePage() {
    GuidePageColumn {
        HeroBackground(RoundedCornerShape(24.dp), Modifier.fillMaxWidth(), skylineBias = 1f) {
            Column(Modifier.padding(20.dp)) {
                Text(stringResource(R.string.home_hero_verse), style = ArabicStyles.Signature, color = OnSurface)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.guide_welcome_title), style = MaterialTheme.typography.titleLarge, color = OnSurface)
            }
        }
        GuideBody(stringResource(R.string.guide_welcome_body, groupedNumber(GuideTotalWords)))
        ContentCard {
            SectionLabel(stringResource(R.string.guide_coverage_label))
            Spacer(Modifier.height(10.dp))
            GuideCoverage.forEachIndexed { index, (count, percent) ->
                CoverageRow(count, percent, delayMillis = 250L * index)
            }
        }
    }
}

@Composable
private fun CoverageRow(count: Int, percent: Int, delayMillis: Long) {
    val fill = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis)
        fill.animateTo(percent / 100f, tween(900, easing = FastOutSlowInEasing))
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.guide_coverage_first, groupedNumber(count)), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text("%${(fill.value * 100).roundToInt()}", style = MaterialTheme.typography.titleMedium, color = PrimaryMint, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).background(KelimelerColors.ProgressTrack, RoundedCornerShape(5.dp))) {
            Box(Modifier.fillMaxWidth(fill.value).fillMaxHeight().background(PrimaryMint, RoundedCornerShape(5.dp)))
        }
    }
}

// Kapanış: günlük düzen ------------------------------------------------------------------------

@Composable
internal fun DailyPage(onPlacement: () -> Unit) {
    GuidePageColumn {
        GuideHeading(stringResource(R.string.guide_daily_title))
        DailyRow(Icons.Filled.Today, stringResource(R.string.guide_daily_start))
        DailyRow(Icons.Filled.AddCircleOutline, stringResource(R.string.guide_daily_new, StudySettings.DEFAULT_NEW_PER_DAY))
        DailyRow(Icons.Filled.CloudOff, stringResource(R.string.guide_daily_offline))
        if (SYNC_CONFIGURED) DailyRow(Icons.Filled.Sync, stringResource(R.string.guide_daily_sync))
        // Daha önce Arapça çalışmış olanlar baştaki bildikleri kelimelerle uğraşmasın.
        ContentCard {
            Text(stringResource(R.string.guide_placement_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.guide_placement_body), style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPlacement,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryMint.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.guide_placement_button), color = PrimaryMint) }
        }
    }
}

@Composable
private fun DailyRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(top = 6.dp))
    }
}
