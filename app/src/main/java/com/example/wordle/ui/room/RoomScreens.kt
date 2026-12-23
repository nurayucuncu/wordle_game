package com.example.wordle.ui.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import com.example.wordle.ui.game.LanguageSelector
import com.example.wordle.ui.game.LengthSelector

@Composable
fun MenuScreen(
    username: String,
    error: Int?,
    onSingleClick: () -> Unit,
    onCreateClick: () -> Unit,
    onJoinClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CenteredColumn(modifier) {
        Text("NUNIDLE", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.menu_hello, username))
        ErrorText(error)
        MenuButton(stringResource(R.string.menu_single), onSingleClick)
        MenuButton(stringResource(R.string.menu_create), onCreateClick)
        MenuButton(stringResource(R.string.menu_join), onJoinClick)
        TextButton(onClick = onStatsClick) { Text(stringResource(R.string.stats_title)) }
        TextButton(onClick = onSettingsClick) { Text(stringResource(R.string.settings_title)) }
    }
}

@Composable
fun CreateRoomScreen(
    uiState: RoomUiState,
    onLanguageChange: (GameLanguage) -> Unit,
    onLengthDecrease: () -> Unit,
    onLengthIncrease: () -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    CenteredColumn(modifier) {
        Text(stringResource(R.string.menu_create), style = MaterialTheme.typography.headlineMedium)
        LanguageSelector(selected = uiState.language, onSelect = onLanguageChange)
        LengthSelector(
            length = uiState.wordLength,
            canDecrease = uiState.canDecreaseLength,
            canIncrease = uiState.canIncreaseLength,
            onDecrease = onLengthDecrease,
            onIncrease = onLengthIncrease
        )
        ErrorText(uiState.error)
        MenuButton(stringResource(R.string.menu_create), onCreate, enabled = !uiState.isLoading)
        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}

@Composable
fun JoinRoomScreen(
    uiState: RoomUiState,
    onCodeChange: (String) -> Unit,
    onJoin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    CenteredColumn(modifier) {
        Text(stringResource(R.string.menu_join), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = uiState.codeInput,
            onValueChange = onCodeChange,
            label = { Text(stringResource(R.string.room_code)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        ErrorText(uiState.error)
        MenuButton(stringResource(R.string.menu_join), onJoin, enabled = uiState.canJoin)
        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}

@Composable
fun LobbyScreen(
    uiState: RoomUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val room = uiState.room ?: return
    CenteredColumn(modifier) {
        Text(stringResource(R.string.room_share))
        Text(room.code, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.word_length, room.wordLength))
        room.players.forEach { player -> Text(player.name, fontWeight = FontWeight.Bold) }
        Text(
            stringResource(if (uiState.isRoomFull) R.string.room_ready else R.string.room_waiting)
        )
        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}

@Composable
private fun CenteredColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun MenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth()) { Text(text) }
}

@Composable
private fun ErrorText(error: Int?) {
    error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
}
