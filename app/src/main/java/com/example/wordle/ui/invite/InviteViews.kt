package com.example.wordle.ui.invite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.Friend
import com.example.wordle.model.Invite

// Bekleme odasında, davet edilebilecek arkadaşların listesi
@Composable
fun InviteFriendList(
    friends: List<Friend>,
    invitedIds: Set<String>,
    onInvite: (Friend) -> Unit,
    modifier: Modifier = Modifier
) {
    if (friends.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.invite_title),
            style = MaterialTheme.typography.titleMedium
        )
        Column(
            modifier = Modifier
                .heightIn(max = 200.dp)
                .verticalScroll(rememberScrollState())
        ) {
            friends.forEach { friend ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        friend.name,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onInvite(friend) }) {
                        Text(
                            stringResource(
                                if (friend.id in invitedIds) R.string.invite_again
                                else R.string.invite_send
                            )
                        )
                    }
                }
            }
        }
    }
}

// Davet gelince ekranda çıkan pencere
@Composable
fun IncomingInviteDialog(invite: Invite, onAccept: () -> Unit, onReject: () -> Unit) {
    AlertDialog(
        onDismissRequest = onReject,
        title = { Text(stringResource(R.string.invite_incoming_title)) },
        text = { Text(stringResource(R.string.invite_incoming, invite.fromName)) },
        confirmButton = {
            TextButton(onClick = onAccept) { Text(stringResource(R.string.invite_accept)) }
        },
        dismissButton = {
            TextButton(onClick = onReject) { Text(stringResource(R.string.invite_reject)) }
        }
    )
}
