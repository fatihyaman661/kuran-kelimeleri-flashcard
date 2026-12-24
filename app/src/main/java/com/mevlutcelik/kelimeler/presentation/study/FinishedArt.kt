package com.mevlutcelik.kelimeler.presentation.study

import androidx.annotation.DrawableRes
import com.mevlutcelik.kelimeler.R

/** Gün sonu ekranındaki görsel: aynı sahnenin koyu ve açık tema için ayrı çizilmiş halleri. */
internal data class FinishedArt(@param:DrawableRes val dark: Int, @param:DrawableRes val light: Int)

/** Her gün sıradaki görsel gösterilir. Yenisini eklemek için listeye bir satır eklemek yeter. */
internal val FinishedArts = listOf(
    FinishedArt(R.drawable.finished_lake_dark, R.drawable.finished_lake_light),
    FinishedArt(R.drawable.finished_window_dark, R.drawable.finished_window_light),
    FinishedArt(R.drawable.finished_lamps_dark, R.drawable.finished_lamps_light),
)

/** [day] uygulamanın gün sayısıdır (gece yarısı değil, çalışma gününün başlangıcında değişir). */
internal fun <T> artOfDay(arts: List<T>, day: Long): T = arts[Math.floorMod(day, arts.size.toLong()).toInt()]
