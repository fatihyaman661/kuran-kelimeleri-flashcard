package com.mevlutcelik.kelimeler.presentation.common

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.IOException

/**
 * Kelime görselleri uygulamayla gelir: gorseller/kelimeler/ derlemede assets'e kopyalanır, dizin dosyası
 * kelime kimliğini (GUID) görsele bağlar. Sıra numarası deste güncellenince değişebildiği için kullanılmaz.
 */
internal object WordImages {
    const val DIR = "kelime-gorselleri"
    private const val INDEX = "$DIR/dizin.tsv"

    @Volatile
    private var files: Map<String, String>? = null

    fun parseIndex(text: String): Map<String, String> =
        text.lineSequence().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) null else line.substring(0, tab) to line.substring(tab + 1).trim()
        }.toMap()

    /** Görseli olmayan kelimede null; görsel 384 piksel olduğu için açılması çizimi bekletmez. */
    fun load(context: Context, wordId: String): ImageBitmap? = try {
        val index = files ?: context.assets.open(INDEX).bufferedReader().use { parseIndex(it.readText()) }.also { files = it }
        index[wordId]?.let { file ->
            context.assets.open("$DIR/$file").use(BitmapFactory::decodeStream)?.asImageBitmap()
        }
    } catch (_: IOException) {
        null
    }
}

/** Kelimeyi akılda tutturan görsel; görseli olmayan kelimede yer kaplamaz. */
@Composable
fun WordImage(wordId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val image = remember(wordId) { WordImages.load(context, wordId) } ?: return
    // Kelimenin anlamı hemen yanında yazılı; ekran okuyucuya ayrıca söylenecek bir şey yok.
    Image(image, contentDescription = null, modifier = modifier.size(220.dp).clip(RoundedCornerShape(20.dp)))
}
