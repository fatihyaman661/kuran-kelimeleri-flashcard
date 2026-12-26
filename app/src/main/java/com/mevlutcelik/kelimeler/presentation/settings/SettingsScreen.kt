package com.mevlutcelik.kelimeler.presentation.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mevlutcelik.kelimeler.data.settings.ReminderSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mevlutcelik.kelimeler.BuildConfig
import com.mevlutcelik.kelimeler.R
import com.mevlutcelik.kelimeler.data.settings.DisplaySettings
import com.mevlutcelik.kelimeler.data.settings.NewOrder
import com.mevlutcelik.kelimeler.data.settings.StudySettings
import com.mevlutcelik.kelimeler.data.settings.ThemeMode
import com.mevlutcelik.kelimeler.data.settings.WordImageSettings
import com.mevlutcelik.kelimeler.data.sync.SyncState
import com.mevlutcelik.kelimeler.presentation.common.ContentCard
import com.mevlutcelik.kelimeler.presentation.common.ScreenHeader
import com.mevlutcelik.kelimeler.presentation.common.IconBadge
import com.mevlutcelik.kelimeler.presentation.common.SectionLabel
import com.mevlutcelik.kelimeler.presentation.common.relativeTime
import com.mevlutcelik.kelimeler.presentation.theme.ArabicStyles
import com.mevlutcelik.kelimeler.presentation.theme.KelimelerColors
import com.mevlutcelik.kelimeler.presentation.theme.LearnCoral
import com.mevlutcelik.kelimeler.presentation.theme.LocalTextScales
import com.mevlutcelik.kelimeler.presentation.theme.OnMint
import com.mevlutcelik.kelimeler.presentation.theme.OnSurface
import com.mevlutcelik.kelimeler.presentation.theme.OnSurfaceMuted
import com.mevlutcelik.kelimeler.presentation.theme.PrimaryMint
import com.mevlutcelik.kelimeler.presentation.theme.TextScales
import com.mevlutcelik.kelimeler.presentation.theme.WithLatinScale
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(onOpenPlacement: () -> Unit = {}, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        ScreenHeader(stringResource(R.string.nav_settings), stringResource(R.string.settings_subtitle))
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StudySection(state.study, viewModel::setRetention, viewModel::setNewPerDay, viewModel::setNewOrder, onOpenPlacement)
            val reminder by viewModel.reminder.collectAsStateWithLifecycle()
            ReminderSection(reminder, viewModel::setReminderEnabled, viewModel::setReminderTime)
            val display by viewModel.display.collectAsStateWithLifecycle()
            val images by viewModel.wordImages.collectAsStateWithLifecycle()
            DisplaySection(display, viewModel::setTheme, viewModel::setArabicScale, viewModel::setLatinScale, viewModel::resetDisplay) {
                WordImagesSetting(images, viewModel::setWordImagesEnabled, viewModel::showAllWordImages)
            }
            DeckSection(state, viewModel)
            SyncSection(state, viewModel)
            BackupSection(viewModel)
            ResetSection(state.account != null, viewModel)
            AboutSection()
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StudySection(
    study: StudySettings,
    onRetention: (Float) -> Unit,
    onNewPerDay: (Int) -> Unit,
    onNewOrder: (NewOrder) -> Unit,
    onOpenPlacement: () -> Unit,
) {
    // Kaydırırken her adımda DataStore'a yazmamak için değer bırakılınca kaydedilir.
    var retention by remember(study.desiredRetention) { mutableFloatStateOf(study.desiredRetention) }
    ContentCard {
        SectionTitle(Icons.Filled.Psychology, stringResource(R.string.section_study))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.retention_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("%${(retention * 100).roundToInt()}", style = MaterialTheme.typography.titleMedium, color = PrimaryMint, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = retention,
            onValueChange = { retention = (it * 100).roundToInt() / 100f },
            onValueChangeFinished = { onRetention(retention) },
            valueRange = StudySettings.MIN_RETENTION..StudySettings.MAX_RETENTION,
            colors = SliderDefaults.colors(thumbColor = PrimaryMint, activeTrackColor = PrimaryMint, inactiveTrackColor = KelimelerColors.ProgressTrack),
        )
        Text(stringResource(R.string.retention_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.new_per_day_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(stringResource(R.string.new_per_day_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedIconButton(onClick = { onNewPerDay(study.newPerDay - 5) }, enabled = study.newPerDay > 0, border = BorderStroke(1.dp, KelimelerColors.CardBorder)) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease))
            }
            Text(
                study.newPerDay.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryMint,
                modifier = Modifier.width(44.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            OutlinedIconButton(onClick = { onNewPerDay(study.newPerDay + 5) }, enabled = study.newPerDay < StudySettings.MAX_NEW_PER_DAY, border = BorderStroke(1.dp, KelimelerColors.CardBorder)) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increase))
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.new_order_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text(stringResource(R.string.new_order_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Spacer(Modifier.height(6.dp))
        Column(Modifier.selectableGroup()) {
            listOf(
                Triple(NewOrder.Mixed, R.string.new_order_mixed, R.string.new_order_mixed_body),
                Triple(NewOrder.AfterReviews, R.string.new_order_after, R.string.new_order_after_body),
                Triple(NewOrder.BeforeReviews, R.string.new_order_before, R.string.new_order_before_body),
            ).forEach { (order, title, body) ->
                val selected = study.newOrder == order
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = selected, onClick = { onNewOrder(order) }, role = Role.RadioButton)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = PrimaryMint))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.placement_settings_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text(stringResource(R.string.placement_settings_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Spacer(Modifier.height(8.dp))
        SecondaryButton(stringResource(R.string.placement_settings_button), onOpenPlacement)
    }
}

@Composable
private fun ReminderSection(reminder: ReminderSettings, onEnabled: (Boolean) -> Unit, onTime: (Int) -> Unit) {
    val context = LocalContext.current
    // Bildirim izni ve sistem ayarı, kullanıcı Android ayarlarından dönünce yeniden okunur.
    var notificationsOn by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    var denied by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
        denied = !granted
        if (granted) onEnabled(true)
    }
    fun enable() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else onEnabled(true)
    }

    ContentCard {
        SectionTitle(Icons.Filled.Notifications, stringResource(R.string.section_reminder))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.reminder_toggle), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(stringResource(R.string.reminder_toggle_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = reminder.enabled,
                onCheckedChange = { if (it) enable() else onEnabled(false) },
                colors = SwitchDefaults.colors(checkedTrackColor = PrimaryMint, checkedThumbColor = OnMint),
            )
        }
        if (reminder.enabled) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.reminder_time), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text(
                    "%02d:%02d".format(reminder.hour, reminder.minute),
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryMint,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(12.dp))
                SecondaryButton(stringResource(R.string.reminder_time_change), onClick = {
                    TimePickerDialog(context, { _, hour, minute -> onTime(hour * 60 + minute) }, reminder.hour, reminder.minute, true).show()
                })
            }
        }
        val warning = when {
            reminder.enabled && !notificationsOn -> R.string.reminder_blocked
            denied && !reminder.enabled -> R.string.reminder_denied
            else -> null
        }
        if (warning != null) {
            Spacer(Modifier.height(10.dp))
            Text(stringResource(warning), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(stringResource(R.string.reminder_open_settings), onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            })
        }
    }
}

@Composable
private fun DisplaySection(
    display: DisplaySettings,
    onTheme: (ThemeMode) -> Unit,
    onArabic: (Float) -> Unit,
    onLatin: (Float) -> Unit,
    onReset: () -> Unit,
    wordImages: @Composable () -> Unit,
) {
    // Kaydırırken önizleme anlık değerle çizilir; ayar bırakınca kaydedilir ve bütün uygulamaya yansır.
    var arabic by remember(display.arabicScale) { mutableFloatStateOf(display.arabicScale) }
    var latin by remember(display.latinScale) { mutableFloatStateOf(display.latinScale) }
    ContentCard {
        SectionTitle(Icons.Filled.Palette, stringResource(R.string.section_display))
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.display_theme), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        ThemePicker(display.theme, onTheme)
        Spacer(Modifier.height(18.dp))
        wordImages()
        Spacer(Modifier.height(18.dp))
        ScaleSlider(
            title = stringResource(R.string.display_arabic),
            body = stringResource(R.string.display_arabic_body),
            value = arabic,
            range = DisplaySettings.MIN_ARABIC..DisplaySettings.MAX_ARABIC,
            onChange = { arabic = it },
            onDone = { onArabic(arabic) },
        )
        Spacer(Modifier.height(14.dp))
        ScaleSlider(
            title = stringResource(R.string.display_latin),
            body = stringResource(R.string.display_latin_body),
            value = latin,
            range = DisplaySettings.MIN_LATIN..DisplaySettings.MAX_LATIN,
            onChange = { latin = it },
            onDone = { onLatin(latin) },
        )
        Spacer(Modifier.height(14.dp))
        SectionLabel(stringResource(R.string.display_preview))
        Spacer(Modifier.height(8.dp))
        CompositionLocalProvider(LocalTextScales provides TextScales(arabic, latin)) {
            WithLatinScale(latin) {
                Surface(shape = RoundedCornerShape(16.dp), color = KelimelerColors.Tile, contentColor = OnSurface) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(stringResource(R.string.display_preview_ar), style = ArabicStyles.Verse, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.display_preview_tr), style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
                    }
                }
            }
        }
        if (display.scaled) {
            TextButton(onClick = onReset, contentPadding = PaddingValues(horizontal = 0.dp)) {
                Text(stringResource(R.string.display_reset), color = PrimaryMint)
            }
        }
    }
}

/** Bütün kelime görsellerini açıp kapatır; tek tek gizlenenler varsa hepsini geri getirmeyi de sunar. */
@Composable
private fun WordImagesSetting(images: WordImageSettings, onEnabled: (Boolean) -> Unit, onShowAll: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = images.enabled, onValueChange = onEnabled, role = Role.Switch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.images_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(stringResource(R.string.images_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = images.enabled,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryMint, checkedThumbColor = OnMint),
        )
    }
    if (images.enabled && images.hidden.isNotEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.images_hidden_count, images.hidden.size),
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onShowAll) { Text(stringResource(R.string.images_show_all), color = PrimaryMint) }
        }
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val options = listOf(
        ThemeMode.System to R.string.theme_system,
        ThemeMode.Light to R.string.theme_light,
        ThemeMode.Dark to R.string.theme_dark,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = PrimaryMint.copy(alpha = 0.14f),
                    activeContentColor = PrimaryMint,
                    activeBorderColor = PrimaryMint.copy(alpha = 0.6f),
                    inactiveContainerColor = Color.Transparent,
                    inactiveContentColor = OnSurfaceMuted,
                    inactiveBorderColor = KelimelerColors.CardBorder,
                ),
            ) {
                Text(stringResource(label))
            }
        }
    }
}

@Composable
private fun ScaleSlider(
    title: String,
    body: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onDone: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(body, style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
        Text("%${(value * 100).roundToInt()}", style = MaterialTheme.typography.titleMedium, color = PrimaryMint, fontWeight = FontWeight.SemiBold)
    }
    Slider(
        value = value,
        // %5'lik adımlar; adım noktaları çizilmesin diye `steps` yerine yuvarlanır.
        onValueChange = { onChange((it * 20).roundToInt() / 20f) },
        onValueChangeFinished = onDone,
        valueRange = range,
        colors = SliderDefaults.colors(thumbColor = PrimaryMint, activeTrackColor = PrimaryMint, inactiveTrackColor = KelimelerColors.ProgressTrack),
    )
}

@Composable
private fun DeckSection(state: SettingsUiState, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val checking by viewModel.checking.collectAsStateWithLifecycle()
    val notice by viewModel.deckNotice.collectAsStateWithLifecycle()
    ContentCard {
        SectionTitle(Icons.Filled.CloudDownload, stringResource(R.string.section_deck))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.deck_version, state.deck.version.orEmpty(), state.wordCount), style = MaterialTheme.typography.bodyLarge)
        if (state.deck.checkedAt > 0) {
            Text(stringResource(R.string.deck_checked, context.relativeTime(state.deck.checkedAt)), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = stringResource(if (checking) R.string.deck_checking else R.string.deck_check),
            onClick = viewModel::checkDeck,
            enabled = !checking,
            busy = checking,
        )
        NoticeText(notice)
    }
}

@Composable
private fun SyncSection(state: SettingsUiState, viewModel: SettingsViewModel) {
    // Sunucusu tanımlı olmayan derlemede (Play sürümü dahil) senkron bölümü hiç gösterilmez.
    if (!state.syncConfigured) return
    val context = LocalContext.current
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()
    val syncNotice by viewModel.syncNotice.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.sync_delete_title)) },
            text = { Text(stringResource(R.string.sync_delete_body)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.deleteRemoteData() }) {
                    Text(stringResource(R.string.delete), color = LearnCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel), color = OnSurfaceMuted) }
            },
            containerColor = KelimelerColors.CardBg,
        )
    }
    ContentCard {
        SectionTitle(Icons.Filled.Sync, stringResource(R.string.section_sync))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.sync_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Spacer(Modifier.height(12.dp))
        val account = state.account
        when {
            account == null -> {
                PrimaryButton(stringResource(R.string.sync_sign_in), onClick = { viewModel.signIn(context) })
                if (syncError) NoticeText(Notice(R.string.sync_failed))
                SettingsViewModel.syncMessage(state.syncState)?.let { NoticeText(it) }
            }
            else -> {
                Text(account.email, style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (account.lastSyncAt > 0) stringResource(R.string.sync_last, context.relativeTime(account.lastSyncAt)) else stringResource(R.string.sync_never),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
                )
                if (state.unsynced > 0) {
                    Text(stringResource(R.string.sync_pending, state.unsynced), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val running = state.syncState == SyncState.Running
                    SecondaryButton(stringResource(R.string.sync_now), onClick = viewModel::syncNow, enabled = !running, busy = running)
                    TextButton(onClick = viewModel::signOut) { Text(stringResource(R.string.sync_sign_out), color = OnSurfaceMuted) }
                }
                SettingsViewModel.syncMessage(state.syncState)?.takeIf { state.syncState != SyncState.Running }?.let { NoticeText(it) }
                TextButton(onClick = { confirmDelete = true }, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(R.string.sync_delete), color = LearnCoral)
                }
            }
        }
        NoticeText(syncNotice)
    }
}

@Composable
private fun BackupSection(viewModel: SettingsViewModel) {
    val notice by viewModel.backupNotice.collectAsStateWithLifecycle()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(viewModel::export)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::import)
    }
    val fileName = stringResource(R.string.backup_file_name, LocalDate.now().toString())
    ContentCard {
        SectionTitle(Icons.Filled.SaveAlt, stringResource(R.string.section_backup))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.backup_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(stringResource(R.string.backup_export), onClick = { exportLauncher.launch(fileName) })
            SecondaryButton(stringResource(R.string.backup_import), onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) })
        }
        NoticeText(notice)
    }
}

@Composable
private fun ResetSection(signedIn: Boolean, viewModel: SettingsViewModel) {
    val notice by viewModel.resetNotice.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.reset_confirm_title)) },
            text = {
                Text(
                    stringResource(R.string.reset_confirm_body) +
                        if (signedIn) "\n\n" + stringResource(R.string.reset_confirm_signed_in) else "",
                )
            },
            confirmButton = {
                TextButton(onClick = { confirm = false; viewModel.resetProgress() }) {
                    Text(stringResource(R.string.reset_confirm), color = LearnCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel), color = OnSurfaceMuted) }
            },
            containerColor = KelimelerColors.CardBg,
        )
    }
    ContentCard {
        SectionTitle(Icons.Filled.Replay, stringResource(R.string.reset_title))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.reset_body), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { confirm = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, LearnCoral.copy(alpha = 0.6f)),
        ) {
            Text(stringResource(R.string.reset_button), color = LearnCoral)
        }
        NoticeText(notice)
    }
}

@Composable
private fun AboutSection() {
    val uriHandler = LocalUriHandler.current
    val sourceUrl = stringResource(R.string.source_code_url)
    val privacyUrl = stringResource(R.string.privacy_url)
    ContentCard {
        SectionTitle(Icons.Filled.Info, stringResource(R.string.section_about))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.about_developers), style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.about_sources), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        listOf(
            R.string.source_tanzil, R.string.source_corpus, R.string.source_meal, R.string.source_mufredat,
            R.string.source_recitation,
            R.string.source_font, R.string.source_fsrs, R.string.source_ai,
        ).forEach {
            Text(stringResource(it), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.about_license), style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        Row {
            TextButton(onClick = { uriHandler.openUri(sourceUrl) }) {
                Text(stringResource(R.string.about_source_code), color = PrimaryMint)
            }
            // Google Play'e verilen adresle aynı; senkron sunucusu olmayan derlemelerde de görünür.
            TextButton(onClick = { uriHandler.openUri(privacyUrl) }) {
                Text(stringResource(R.string.about_privacy), color = PrimaryMint)
            }
        }
    }
}

@Composable
private fun SectionTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryMint, contentColor = OnMint),
    ) { Text(text) }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, busy: Boolean = false) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (enabled) PrimaryMint.copy(alpha = 0.6f) else KelimelerColors.CardBorder),
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = PrimaryMint)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = if (enabled) PrimaryMint else OnSurfaceMuted)
    }
}

@Composable
private fun NoticeText(notice: Notice?) {
    if (notice == null) return
    Text(
        stringResource(notice.text, *notice.args.toTypedArray()),
        style = MaterialTheme.typography.bodySmall,
        color = OnSurfaceMuted,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
}
