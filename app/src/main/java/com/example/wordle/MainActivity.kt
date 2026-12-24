package com.example.wordle

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordle.data.AppLanguageStore
import com.example.wordle.ui.auth.AuthScreen
import com.example.wordle.ui.auth.AuthViewModel
import com.example.wordle.ui.duel.DuelScreen
import com.example.wordle.ui.duel.DuelViewModel
import com.example.wordle.ui.duel.LeaveMatchDialog
import com.example.wordle.ui.duel.MatchNoticeDialog
import com.example.wordle.ui.friends.CompareScreen
import com.example.wordle.ui.friends.FriendsScreen
import com.example.wordle.ui.friends.FriendsViewModel
import com.example.wordle.ui.game.AppBackground
import com.example.wordle.ui.game.GameScreen
import com.example.wordle.ui.game.GameViewModel
import com.example.wordle.ui.game.HelpDialog
import com.example.wordle.ui.game.LocalColorBlindMode
import com.example.wordle.ui.game.SettingsDialog
import com.example.wordle.ui.invite.IncomingInviteDialog
import com.example.wordle.ui.invite.InviteViewModel
import com.example.wordle.ui.journey.JourneyScreen
import com.example.wordle.ui.journey.JourneyViewModel
import com.example.wordle.ui.room.AppScreen
import com.example.wordle.ui.room.CreateRoomScreen
import com.example.wordle.ui.room.JoinRoomScreen
import com.example.wordle.ui.room.LobbyScreen
import com.example.wordle.ui.room.MenuScreen
import com.example.wordle.ui.room.RoomViewModel
import com.example.wordle.ui.room.screenTransition
import com.example.wordle.ui.stats.StatsScreen
import com.example.wordle.ui.stats.StatsViewModel
import com.example.wordle.ui.theme.WordleTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels { AuthViewModel.Factory }
    private val roomViewModel: RoomViewModel by viewModels { RoomViewModel.Factory }
    private val duelViewModel: DuelViewModel by viewModels { DuelViewModel.Factory }
    private val statsViewModel: StatsViewModel by viewModels { StatsViewModel.Factory }
    private val friendsViewModel: FriendsViewModel by viewModels { FriendsViewModel.Factory }
    private val journeyViewModel: JourneyViewModel by viewModels { JourneyViewModel.Factory }
    private val inviteViewModel: InviteViewModel by viewModels { InviteViewModel.Factory }
    private val viewModel: GameViewModel by viewModels { GameViewModel.Factory }

    // Yazılar, ayarlarda seçilen uygulama dilinden yüklenir
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageStore.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val roomState by roomViewModel.uiState.collectAsStateWithLifecycle()
            val duelState by duelViewModel.uiState.collectAsStateWithLifecycle()
            val matchNotice by duelViewModel.notice.collectAsStateWithLifecycle()
            val inviteState by inviteViewModel.uiState.collectAsStateWithLifecycle()
            val stats by statsViewModel.uiState.collectAsStateWithLifecycle()
            val friendsState by friendsViewModel.uiState.collectAsStateWithLifecycle()
            val journeyState by journeyViewModel.uiState.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isDarkTheme = settings.darkTheme ?: isSystemInDarkTheme()
            val username = authState.signedInAs
            // Giriş yapılmadıysa null, yani giriş ekranı
            val currentScreen = if (username == null) null else roomState.screen
            // Dökülen harfler yalnızca ana menüde görünür
            val showLetters = currentScreen == AppScreen.MENU

            LaunchedEffect(roomState.room?.code) {
                duelViewModel.onRoomChange(roomState.room?.code)
            }

            LaunchedEffect(username) {
                inviteViewModel.onUserChange(isSignedIn = username != null)
                if (username != null) duelViewModel.onSignedIn()
            }

            // Bekleme odasından çıkınca gönderilen davetler geri çekilir
            LaunchedEffect(roomState.screen) {
                if (roomState.screen != AppScreen.LOBBY) inviteViewModel.onLobbyClosed()
            }

            BackHandler(enabled = username != null && roomState.screen != AppScreen.MENU) {
                val isHandled = when (roomState.screen) {
                    AppScreen.JOURNEY -> journeyViewModel.onBack()
                    AppScreen.DUEL -> duelViewModel.onBackClick()
                    else -> false
                }
                if (!isHandled) roomViewModel.onBack()
            }

            // Yolculukta önce haritaya, haritadan menüye dönülür
            val onJourneyBack = { if (!journeyViewModel.onBack()) roomViewModel.onBack() }

            val onDuelBack = { if (!duelViewModel.onBackClick()) roomViewModel.onBack() }

            WordleTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalColorBlindMode provides settings.colorBlind) {
                    AppBackground(showLetters = showLetters) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ) { innerPadding ->
                            val screenModifier = Modifier.padding(innerPadding)

                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = { screenTransition(initialState, targetState) },
                                label = "screen"
                            ) { screen ->
                                if (screen == null) {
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
                                    when (screen) {
                                        AppScreen.MENU -> MenuScreen(
                                            username = username.orEmpty(),
                                            error = roomState.error,
                                            onSingleClick = roomViewModel::onSingleClick,
                                            onJourneyClick = {
                                                journeyViewModel.load(settings.hardMode)
                                                roomViewModel.onJourneyClick()
                                            },
                                            onCreateClick = roomViewModel::onCreateClick,
                                            onJoinClick = roomViewModel::onJoinClick,
                                            onStatsClick = {
                                                statsViewModel.load()
                                                roomViewModel.onStatsClick()
                                            },
                                            onFriendsClick = {
                                                friendsViewModel.load()
                                                roomViewModel.onFriendsClick()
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

                                        AppScreen.JOURNEY -> JourneyScreen(
                                            uiState = journeyState,
                                            onLanguageChange = journeyViewModel::onLanguageChange,
                                            onPlay = journeyViewModel::onPlay,
                                            onRestartClick = journeyViewModel::onRestartClick,
                                            onRestartConfirm = journeyViewModel::onRestartConfirm,
                                            onRestartDismiss = journeyViewModel::onRestartDismiss,
                                            onLetter = journeyViewModel::onLetter,
                                            onDelete = journeyViewModel::onDelete,
                                            onEnter = journeyViewModel::onEnter,
                                            onBack = onJourneyBack,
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
                                            inviteState = inviteState,
                                            onInvite = inviteViewModel::onInvite,
                                            onShareCode = { code ->
                                                shareText(getString(R.string.room_share_text, code))
                                            },
                                            onBack = roomViewModel::onBack,
                                            modifier = screenModifier
                                        )

                                        AppScreen.DUEL -> DuelScreen(
                                            uiState = duelState,
                                            onLetter = duelViewModel::onLetter,
                                            onDelete = duelViewModel::onDelete,
                                            onEnter = duelViewModel::onEnter,
                                            onNextRound = duelViewModel::onNextRound,
                                            onBack = onDuelBack,
                                            modifier = screenModifier
                                        )

                                        AppScreen.FRIENDS -> FriendsScreen(
                                            uiState = friendsState,
                                            onCodeChange = friendsViewModel::onCodeChange,
                                            onAdd = friendsViewModel::onAddFriend,
                                            onShareCode = { code ->
                                                shareText(getString(R.string.friends_share_text, code))
                                            },
                                            onFriendClick = { friend ->
                                                friendsViewModel.onFriendClick(friend)
                                                roomViewModel.onCompareClick()
                                            },
                                            onBack = roomViewModel::onBack,
                                            modifier = screenModifier
                                        )

                                        AppScreen.COMPARE -> CompareScreen(
                                            uiState = friendsState,
                                            onRemoveClick = friendsViewModel::onRemoveClick,
                                            onRemoveConfirm = {
                                                friendsViewModel.onRemoveConfirm()
                                                roomViewModel.onBack()
                                            },
                                            onRemoveDismiss = friendsViewModel::onRemoveDismiss,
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
                        }
                    }

                    if (duelState.showLeaveDialog && duelState.isMatchActive) {
                        LeaveMatchDialog(
                            uiState = duelState,
                            onConfirm = {
                                duelViewModel.onLeaveConfirm()
                                roomViewModel.onBack()
                            },
                            onDismiss = duelViewModel::onLeaveDismiss
                        )
                    }

                    matchNotice?.let { notice ->
                        MatchNoticeDialog(
                            notice = notice,
                            onDismiss = duelViewModel::onNoticeDismiss
                        )
                    }

                    // Zaten bir odadaysam davet penceresi çıkmaz
                    val invite = inviteState.incoming
                    if (invite != null && roomState.room == null && !roomState.isLoading) {
                        IncomingInviteDialog(
                            invite = invite,
                            onAccept = {
                                inviteViewModel.onIncomingDismiss()
                                roomViewModel.onJoinInvite(invite.code)
                            },
                            onReject = inviteViewModel::onIncomingDismiss
                        )
                    }

                    if (username != null && uiState.showHelp) {
                        HelpDialog(
                            language = AppLanguageStore.current(this@MainActivity),
                            onDismiss = viewModel::onDialogDismiss
                        )
                    }

                    if (username != null && uiState.showSettings) {
                        SettingsDialog(
                            settings = settings,
                            isDarkTheme = isDarkTheme,
                            appLanguage = AppLanguageStore.current(this@MainActivity),
                            onHardModeChange = viewModel::onHardModeChange,
                            onDarkThemeChange = viewModel::onDarkThemeChange,
                            onColorBlindChange = viewModel::onColorBlindChange,
                            onAppLanguageChange = { language ->
                                AppLanguageStore.save(this@MainActivity, language)
                                recreate()
                            },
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

    // WhatsApp gibi uygulamaların listelendiği paylaşma penceresini açar
    private fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(intent, null))
    }
}
