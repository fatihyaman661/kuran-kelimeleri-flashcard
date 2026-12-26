package com.mevlutcelik.kelimeler.presentation.guide

import com.mevlutcelik.kelimeler.data.deck.Example
import com.mevlutcelik.kelimeler.data.deck.WordDetails
import com.mevlutcelik.kelimeler.data.deck.WordForm
import com.mevlutcelik.kelimeler.data.local.WordEntity

/*
 * Rehberde gösterilen örnek veriler. scripts/build_deck.py'nin ürettiği destenin (data/deck.db.gz)
 * kopyasıdır; rehber deste yüklenmeden de (ilk açılışta) çalışsın diye koda gömülüdür. Destedeki
 * sayılar biraz değişirse burası güncellenmese de anlatım bozulmaz.
 */

/** Örnek kart: عَلِمَ (bilmek). */
internal val GuideWord = WordEntity(
    id = "c%J`+[Ird&",
    rank = 48,
    word = "علم",
    vocalized = "عَلِمَ",
    type = "Fiil",
    category = "Fiil – I. bab (فَعِلَ يَفْعَلُ)",
    meaning = "bilmek; öğrenmek, farkına varmak; (Allah için) ayırt edip ortaya çıkarmak",
    root = "ع ل م",
    frequency = 382,
    details = "",
    searchText = "",
)

internal val GuideDetails = WordDetails(
    forms = listOf(
        WordForm("Mâzî", "عَلِمَ"),
        WordForm("Muzâri", "يَعْلَمُ"),
        WordForm("Mastar", "عِلْم"),
    ),
    examples = listOf(
        Example(
            ar = "كَلَّا سَ\u200d\u200dيَعْلَمُ\u200d\u200dونَ",
            highlights = listOf(listOf(11, 20)),
            tr = "Hayır, ilerde bilecekler.",
            source = "Nebe' 78/4",
        ),
        Example(
            ar = "كَلَّا سَوْفَ تَعْلَمُ\u200d\u200dونَ",
            highlights = listOf(listOf(14, 23)),
            tr = "Hayır! Yakında bileceksiniz.",
            source = "Tekâsür 102/3",
        ),
        Example(
            ar = "عَلِمَتْ نَفْسٌ مَّآ أَحْضَرَتْ",
            highlights = listOf(listOf(0, 8)),
            tr = "Herkes ne getirmiş olduğunu anlar.",
            source = "Tekvîr 81/14",
        ),
    ),
)

/** Destedeki kelime sayısı. */
internal const val GuideTotalWords = 4734

/** İlk N kelimenin Kur'an metnindeki kelime geçişlerinin yüzde kaçını oluşturduğu. */
internal val GuideCoverage = listOf(10 to 34, 100 to 71, 500 to 88, 1000 to 93)
