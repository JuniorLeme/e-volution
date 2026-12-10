package br.com.juniorleme.evolutionx.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.ThemeMode
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onOpenAndroidBackup: () -> Unit,
    modifier: Modifier = Modifier,
    autoExport: Boolean = false,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        dataSection = {
            DataSecuritySection(autoExport = autoExport) {
                SettingsRow(
                    title = stringResource(R.string.settings_android_backup),
                    value = stringResource(R.string.settings_android_backup_desc),
                    onClick = onOpenAndroidBackup,
                )
                SwitchRow(
                    title = stringResource(R.string.settings_export_reminder),
                    checked = uiState.exportReminderEnabled,
                    onCheckedChange = { viewModel.onEvent(SettingsUiEvent.ExportReminderChanged(it)) },
                )
            }
        },
    )
}

@Composable
internal fun SettingsContent(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    dataSection: @Composable () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = stringResource(R.string.settings_title),
            onNavigateBack = onNavigateBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionLabel(text = stringResource(R.string.settings_section_appearance))
            SettingsRow(
                title = stringResource(R.string.settings_theme),
                value = stringResource(uiState.themeMode.labelRes()),
                onClick = { onEvent(SettingsUiEvent.ThemeRowClicked) },
            )
            SectionLabel(text = stringResource(R.string.settings_section_rest))
            SwitchRow(
                title = stringResource(R.string.settings_rest_sound),
                checked = uiState.restSoundEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.RestSoundChanged(it)) },
            )
            SwitchRow(
                title = stringResource(R.string.settings_rest_vibration),
                checked = uiState.restVibrationEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.RestVibrationChanged(it)) },
            )
            SectionLabel(text = stringResource(R.string.settings_section_weight))
            SwitchRow(
                title = stringResource(R.string.settings_weight_reminder),
                checked = uiState.weightReminderEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.WeightReminderChanged(it)) },
            )
            if (uiState.weightReminderEnabled) {
                SettingsRow(
                    title = stringResource(R.string.settings_weight_reminder_day),
                    value = stringResource(weekdayRes(uiState.weightReminderDay)),
                    onClick = { onEvent(SettingsUiEvent.ReminderDayRowClicked) },
                )
            }
            SectionLabel(text = stringResource(R.string.settings_section_data))
            dataSection()
        }
    }

    if (uiState.isReminderDayDialogVisible) {
        AlertDialog(
            onDismissRequest = { onEvent(SettingsUiEvent.ReminderDayDismissed) },
            title = { Text(stringResource(R.string.settings_weight_reminder_day)) },
            text = {
                Column {
                    (1..7).forEach { day ->
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(
                                    selected = uiState.weightReminderDay == day,
                                    role = Role.RadioButton,
                                    onClick = { onEvent(SettingsUiEvent.ReminderDaySelected(day)) },
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = uiState.weightReminderDay == day, onClick = null)
                            Text(stringResource(weekdayRes(day)), modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onEvent(SettingsUiEvent.ReminderDayDismissed) }) { Text(stringResource(R.string.action_close)) }
            },
        )
    }

    if (uiState.isThemeDialogVisible) {
        ThemeDialog(
            selected = uiState.themeMode,
            onSelect = { onEvent(SettingsUiEvent.ThemeSelected(it)) },
            onDismiss = { onEvent(SettingsUiEvent.ThemeDialogDismissed) },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
internal fun SettingsRow(
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun ThemeDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = EvolutionShapes.Card,
        title = { Text(text = stringResource(R.string.settings_theme)) },
        text = {
            Column {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = mode == selected,
                                onClick = { onSelect(mode) },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == selected, onClick = null)
                        Text(
                            text = stringResource(mode.labelRes()),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@PreviewLightDark
@Composable
private fun SettingsPreview() {
    EvolutionTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        SettingsContent(
            uiState = SettingsUiState(),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

@StringRes
private fun weekdayRes(day: Int): Int = when (day) {
    1 -> R.string.weekday_monday
    2 -> R.string.weekday_tuesday
    3 -> R.string.weekday_wednesday
    4 -> R.string.weekday_thursday
    5 -> R.string.weekday_friday
    6 -> R.string.weekday_saturday
    else -> R.string.weekday_sunday
}

@androidx.compose.ui.tooling.preview.PreviewLightDark
@Composable
private fun SettingsContentPreview() {
    br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsContent(
                uiState = SettingsUiState(weightReminderEnabled = true, exportReminderEnabled = true),
                onEvent = {},
                onNavigateBack = {},
            )
        }
    }
}
