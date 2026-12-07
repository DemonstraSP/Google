package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.model.GameMode
import com.example.game.ui.AppScreen
import com.example.game.ui.GameViewModel
import com.example.ui.screens.GameBoardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalWifiHubScreen
import com.example.ui.screens.LocalWifiLobbyScreen
import com.example.ui.screens.PassPlaySetupScreen
import com.example.ui.theme.RichRollTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            RichRollTheme {
                RichRollApp()
            }
        }
    }
}

@Composable
fun RichRollApp(viewModel: GameViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.screen) {
        AppScreen.Home -> {
            HomeScreen(
                hasSavedMatch = uiState.hasSavedMatch,
                onOpenPassPlay = viewModel::openPassPlaySetup,
                onOpenLocalWifi = viewModel::openLocalWifiHub,
                onResumeMatch = viewModel::resumeSavedGame
            )
        }
        AppScreen.PassPlaySetup -> {
            PassPlaySetupScreen(
                players = uiState.setupPlayers,
                rules = uiState.setupRules,
                onBack = viewModel::navigateHome,
                onUpdateName = viewModel::updateSetupPlayerName,
                onCycleColor = viewModel::cycleSetupPlayerColor,
                onToggleBot = viewModel::toggleSetupPlayerBot,
                onAddPlayer = viewModel::addSetupPlayer,
                onRemovePlayer = viewModel::removeSetupPlayer,
                onUpdateRules = viewModel::updateSetupRules,
                onStartGame = viewModel::startPassPlayGame
            )
        }
        AppScreen.LocalWifiHub -> {
            LocalWifiHubScreen(
                localName = uiState.localDeviceName,
                localColorId = uiState.localColorId,
                discoveredRooms = uiState.discoveredRooms,
                statusBanner = uiState.statusBanner,
                onBack = viewModel::navigateHome,
                onUpdateIdentity = viewModel::updateLocalDeviceIdentity,
                onHostRoom = viewModel::hostLanRoom,
                onJoinRoom = viewModel::joinLanRoom,
                onRefreshRooms = viewModel::refreshLanRooms
            )
        }
        AppScreen.LocalWifiLobby -> {
            val lobby = uiState.lanLobby
            if (lobby != null) {
                LocalWifiLobbyScreen(
                    lobby = lobby,
                    isHost = uiState.isLanHost,
                    statusBanner = uiState.statusBanner,
                    onLeave = viewModel::navigateHome,
                    onAddBot = viewModel::addBotToLanLobby,
                    onRemoveBot = viewModel::removeBotFromLanLobby,
                    onUpdateRules = viewModel::updateSetupRules,
                    onStartGame = viewModel::startLanGame
                )
            } else {
                HomeScreen(
                    hasSavedMatch = uiState.hasSavedMatch,
                    onOpenPassPlay = viewModel::openPassPlaySetup,
                    onOpenLocalWifi = viewModel::openLocalWifiHub,
                    onResumeMatch = viewModel::resumeSavedGame
                )
            }
        }
        AppScreen.GameBoard -> {
            GameBoardScreen(
                uiState = uiState,
                onExitToHome = viewModel::navigateHome,
                onPlayAgain = {
                    if (uiState.gameState?.mode == GameMode.LOCAL_WIFI) {
                        viewModel.startLanGame()
                    } else {
                        viewModel.startPassPlayGame()
                    }
                },
                onSelectTile = viewModel::selectTile,
                onRollDice = viewModel::rollDice,
                onBuyProperty = viewModel::buyProperty,
                onDeclineProperty = viewModel::declineProperty,
                onEndTurn = viewModel::endTurn,
                onPayBail = viewModel::payJailBail,
                onUsePardon = viewModel::usePardonCard,
                onBuildHouse = viewModel::buildHouse,
                onSellHouse = viewModel::sellHouse,
                onMortgage = viewModel::mortgageProperty,
                onUnmortgage = viewModel::unmortgageProperty,
                onAuctionBid = viewModel::placeAuctionBid,
                onAuctionPass = viewModel::passAuction,
                onOpenTradeCreator = viewModel::setShowTradeCreator,
                onSubmitTrade = viewModel::proposeTrade,
                onAcceptTrade = viewModel::acceptTrade,
                onDeclineTrade = viewModel::declineTrade,
                onCancelTrade = viewModel::cancelTrade,
                onPayDebt = viewModel::payPendingDebt,
                onDeclareBankrupt = viewModel::declareBankruptcy,
                onConfirmPassDevice = viewModel::confirmPassDevice,
                onDismissCard = viewModel::dismissCardEvent,
                onSendChat = viewModel::sendChat
            )
        }
    }
}
