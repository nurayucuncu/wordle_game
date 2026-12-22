package com.example.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordle.ui.game.GameScreen
import com.example.wordle.ui.game.GameViewModel
import com.example.wordle.ui.game.HelpDialog
import com.example.wordle.ui.game.LocalColorBlindMode
import com.example.wordle.ui.game.SettingsDialog
import com.example.wordle.ui.theme.WordleTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels { GameViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isDarkTheme = settings.darkTheme ?: isSystemInDarkTheme()

            WordleTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalColorBlindMode provides settings.colorBlind) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        GameScreen(
                            uiState = uiState,
                            onLetter = viewModel::onLetter,
                            onDelete = viewModel::onDelete,
                            onEnter = viewModel::onEnter,
                            onNewGame = viewModel::newGame,
                            onLanguageChange = viewModel::onLanguageChange,
                            onLengthDecrease = viewModel::onLengthDecrease,
                            onLengthIncrease = viewModel::onLengthIncrease,
                            onHelpClick = viewModel::onHelpClick,
                            onSettingsClick = viewModel::onSettingsClick,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    if (uiState.showHelp) {
                        HelpDialog(
                            language = uiState.language,
                            onDismiss = viewModel::onDialogDismiss
                        )
                    }

                    if (uiState.showSettings) {
                        SettingsDialog(
                            settings = settings,
                            isDarkTheme = isDarkTheme,
                            onHardModeChange = viewModel::onHardModeChange,
                            onDarkThemeChange = viewModel::onDarkThemeChange,
                            onColorBlindChange = viewModel::onColorBlindChange,
                            onDismiss = viewModel::onDialogDismiss
                        )
                    }
                }
            }
        }
    }
}