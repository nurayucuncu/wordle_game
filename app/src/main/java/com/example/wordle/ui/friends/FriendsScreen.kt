package com.example.wordle.ui.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.Friend

@Composable
fun FriendsScreen(
    uiState: FriendsUiState,
    onCodeChange: (String) -> Unit,
    onAdd: () -> Unit,
    onShareCode: (String) -> Unit,
    onFriendClick: (Friend) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.friends_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        uiState.myCode?.let { code ->
            Text(stringResource(R.string.friends_my_code))
            Text(
                code,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = { onShareCode(code) }) {
                Text(stringResource(R.string.friends_share))
            }
        }

        OutlinedTextField(
            value = uiState.codeInput,
            onValueChange = onCodeChange,
            label = { Text(stringResource(R.string.friends_code)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        uiState.message?.let { message ->
            Text(
                stringResource(message),
                color = if (uiState.isError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        }
        Button(onClick = onAdd, enabled = uiState.canAdd, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.friends_add))
        }

        Text(
            stringResource(R.string.friends_list),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp)
        )
        if (uiState.friends.isEmpty()) {
            Text(stringResource(R.string.friends_empty), textAlign = TextAlign.Center)
        }
        uiState.friends.forEach { friend ->
            OutlinedButton(
                onClick = { onFriendClick(friend) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(friend.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.friends_compare))
            }
        }

        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}
