package com.mevlutcelik.kelimeler.presentation.common

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.settings.WordImageSettings
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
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

/** Görsel ayarı ve tek bir kelimenin görselini gizleyip geri getiren işlem; MainActivity sağlar. */
class WordImageControls(
    val settings: WordImageSettings = WordImageSettings(),
    val setHidden: (wordId: String, hidden: Boolean) -> Unit = { _, _ -> },
)

val LocalWordImageControls = staticCompositionLocalOf { WordImageControls() }

/**
 * Kelimeyi akılda tutturan görsel; görseli olmayan kelimede ya da görseller ayarlardan kapatılınca yer
 * kaplamaz. Köşesindeki küçük düğme yalnızca bu görseli gizler; yerine onu geri getiren küçük bir satır kalır.
 */
@Composable
fun WordImage(wordId: String, modifier: Modifier = Modifier) {
    val controls = LocalWordImageControls.current
    if (!controls.settings.enabled) return
    val context = LocalContext.current
    val image = remember(wordId) { WordImages.load(context, wordId) } ?: return
    // Kelimenin anlamı hemen yanında yazılı; ekran okuyucuya ayrıca söylenecek bir şey yok.
    if (wordId in controls.settings.hidden) {
        ShowImageRow(onClick = { controls.setHidden(wordId, false) }, modifier)
    } else {
        Box(modifier) {
            Image(image, contentDescription = null, modifier = Modifier.size(220.dp).clip(RoundedCornerShape(20.dp)))
            HideImageButton(onClick = { controls.setHidden(wordId, true) }, Modifier.align(Alignment.TopEnd))
        }
    }
}

/** Görünen daire küçük; dokunma alanı parmakla rahat basılsın diye çevresindeki boşluğu da kapsar. */
@Composable
private fun HideImageButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Çizimlerin zemini her temada aynı olduğu için düğmenin rengi de temaya göre değişmez.
        Box(Modifier.size(26.dp).background(Color.Black.copy(alpha = 0.45f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.VisibilityOff,
                contentDescription = stringResource(R.string.image_hide),
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun ShowImageRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = OnSurfaceMuted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.image_show), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
    }
}
