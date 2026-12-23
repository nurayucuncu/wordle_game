package com.example.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordle.ui.auth.AuthScreen
import com.example.wordle.ui.auth.AuthViewModel
import com.example.wordle.ui.duel.DuelScreen
import com.example.wordle.ui.duel.DuelViewModel
import com.example.wordle.ui.game.GameScreen
import com.example.wordle.ui.game.GameViewModel
import com.example.wordle.ui.game.HelpDialog
import com.example.wordle.ui.game.LocalColorBlindMode
import com.example.wordle.ui.game.SettingsDialog
import com.example.wordle.ui.room.AppScreen
import com.example.wordle.ui.room.CreateRoomScreen
import com.example.wordle.ui.room.JoinRoomScreen
import com.example.wordle.ui.room.LobbyScreen
import com.example.wordle.ui.room.MenuScreen
import com.example.wordle.ui.room.RoomViewModel
import com.example.wordle.ui.stats.StatsScreen
import com.example.wordle.ui.stats.StatsViewModel
import com.example.wordle.ui.theme.WordleTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels { AuthViewModel.Factory }
    private val roomViewModel: RoomViewModel by viewModels { RoomViewModel.Factory }
    private val duelViewModel: DuelViewModel by viewModels { DuelViewModel.Factory }
    private val statsViewModel: StatsViewModel by viewModels { StatsViewModel.Factory }
    private val viewModel: GameViewModel by viewModels { GameViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val roomState by roomViewModel.uiState.collectAsStateWithLifecycle()
            val duelState by duelViewModel.uiState.collectAsStateWithLifecycle()
            val stats by statsViewModel.uiState.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isDarkTheme = settings.darkTheme ?: isSystemInDarkTheme()
            val username = authState.signedInAs

            LaunchedEffect(roomState.room?.code) {
                duelViewModel.onRoomChange(roomState.room?.code)
            }

            BackHandler(enabled = username != null && roomState.screen != AppScreen.MENU) {
                roomViewModel.onBack()
            }

            WordleTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalColorBlindMode provides settings.colorBlind) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val screenModifier = Modifier.padding(innerPadding)

                        if (username == null) {
                            AuthScreen(
                                uiState = authState,
                                onUsernameChange = authViewModel::onUsernameChange,
                                onEmailChange = authViewModel::onEmailChange,
                                onPasswordChange = authViewModel::onPasswordChange,
                                onSubmit = authViewModel::onSubmit,
                                onModeToggle = authViewModel::onModeToggle,
                                onPasswordVisibilityToggle = authViewModel::onPasswordVisibilityToggle,
                                modifier = screenModifier
                            )
                        } else {
                            when (roomState.screen) {
                                AppScreen.MENU -> MenuScreen(
                                    username = username,
                                    error = roomState.error,
                                    onSingleClick = roomViewModel::onSingleClick,
                                    onCreateClick = roomViewModel::onCreateClick,
                                    onJoinClick = roomViewModel::onJoinClick,
                                    onStatsClick = {
                                        statsViewModel.load()
                                        roomViewModel.onStatsClick()
                                    },
                                    onSettingsClick = viewModel::onSettingsClick,
                                    modifier = screenModifier
                                )

                                AppScreen.SINGLE -> GameScreen(
                                    uiState = uiState,
                                    onLetter = viewModel::onLetter,
                                    onDelete = viewModel::onDelete,
                                    onEnter = viewModel::onEnter,
                                    onNewGame = viewModel::newGame,
                                    onLanguageChange = viewModel::onLanguageChange,
                                    onLengthDecrease = viewModel::onLengthDecrease,
                                    onLengthIncrease = viewModel::onLengthIncrease,
                                    onBack = roomViewModel::onBack,
                                    onHelpClick = viewModel::onHelpClick,
                                    onSettingsClick = viewModel::onSettingsClick,
                                    modifier = screenModifier
                                )

                                AppScreen.CREATE -> CreateRoomScreen(
                                    uiState = roomState,
                                    onLanguageChange = roomViewModel::onLanguageChange,
                                    onLengthDecrease = roomViewModel::onLengthDecrease,
                                    onLengthIncrease = roomViewModel::onLengthIncrease,
                                    onCreate = roomViewModel::onCreateRoom,
                                    onBack = roomViewModel::onBack,
                                    modifier = screenModifier
                                )

                                AppScreen.JOIN -> JoinRoomScreen(
                                    uiState = roomState,
                                    onCodeChange = roomViewModel::onCodeChange,
                                    onJoin = roomViewModel::onJoinRoom,
                                    onBack = roomViewModel::onBack,
                                    modifier = screenModifier
                                )

                                AppScreen.LOBBY -> LobbyScreen(
                                    uiState = roomState,
                                    onBack = roomViewModel::onBack,
                                    modifier = screenModifier
                                )

                                AppScreen.DUEL -> DuelScreen(
                                    uiState = duelState,
                                    onLetter = duelViewModel::onLetter,
                                    onDelete = duelViewModel::onDelete,
                                    onEnter = duelViewModel::onEnter,
                                    onRematch = duelViewModel::onRematch,
                                    onBack = roomViewModel::onBack,
                                    modifier = screenModifier
                                )

                                AppScreen.STATS -> StatsScreen(
                                    stats = stats,
                                    onBack = roomViewModel::onBack,
                                    modifier = screenModifier
                                )
                            }
                        }
                    }

                    if (username != null && uiState.showHelp) {
                        HelpDialog(
                            language = uiState.language,
                            onDismiss = viewModel::onDialogDismiss
                        )
                    }

                    if (username != null && uiState.showSettings) {
                        SettingsDialog(
                            settings = settings,
                            isDarkTheme = isDarkTheme,
                            onHardModeChange = viewModel::onHardModeChange,
                            onDarkThemeChange = viewModel::onDarkThemeChange,
                            onColorBlindChange = viewModel::onColorBlindChange,
                            username = username,
                            onSignOut = {
                                viewModel.onDialogDismiss()
                                roomViewModel.onBack()
                                authViewModel.onSignOut()
                            },
                            onDismiss = viewModel::onDialogDismiss
                        )
                    }
                }
            }
        }
    }
}
