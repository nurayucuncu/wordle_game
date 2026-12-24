package com.example.wordle.ui.game

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameSettings

@Composable
fun SettingsDialog(
    settings: GameSettings,
    isDarkTheme: Boolean,
    appLanguage: GameLanguage,
    onHardModeChange: (Boolean) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onColorBlindChange: (Boolean) -> Unit,
    onAppLanguageChange: (GameLanguage) -> Unit,
    username: String,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
        title = { Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        stringResource(R.string.settings_app_language),
                        fontWeight = FontWeight.Bold
                    )
                    LanguageSelector(selected = appLanguage, onSelect = onAppLanguageChange)
                }
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_hard_mode),
                    description = stringResource(R.string.settings_hard_mode_desc),
                    checked = settings.hardMode,
                    onCheckedChange = onHardModeChange
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_dark_theme),
                    description = null,
                    checked = isDarkTheme,
                    onCheckedChange = onDarkThemeChange
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_color_blind),
                    description = stringResource(R.string.settings_color_blind_desc),
                    checked = settings.colorBlind,
                    onCheckedChange = onColorBlindChange
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(username, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onSignOut) { Text(stringResource(R.string.auth_sign_out)) }
                }
            }
        }
    )
}

@Composable
private fun SettingRow(
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold)
            description?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
