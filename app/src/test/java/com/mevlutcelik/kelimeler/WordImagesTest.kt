package com.mevlutcelik.kelimeler

import com.mevlutcelik.kelimeler.presentation.common.WordImages
import org.junit.Assert.assertEquals
import org.junit.Test

class WordImagesTest {
    @Test
    fun `dizin kelime kimligini gorsele baglar`() {
        // GUID'ler Anki'den gelir, içlerinde noktalama olabilir.
        val index = WordImages.parseIndex("PeV)vI4gu~\t6.webp\nl:%EZwH~w4\t7.webp\n\n")
        assertEquals(mapOf("PeV)vI4gu~" to "6.webp", "l:%EZwH~w4" to "7.webp"), index)
    }
}
