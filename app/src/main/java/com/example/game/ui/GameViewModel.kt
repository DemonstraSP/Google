package com.example.game.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.data.GameStorage
import com.example.game.engine.BotBrain
import com.example.game.engine.MonopolyEngine
import com.example.game.model.GameMode
import com.example.game.model.GameState
import com.example.game.model.HouseRules
import com.example.game.model.PlayerSetupConfig
import com.example.game.model.TradeStatus
import com.example.game.model.TurnPhase
import com.example.game.network.ActionType
import com.example.game.network.DiscoveredRoom
import com.example.game.network.LanEvent
import com.example.game.network.LanLobbyState
import com.example.game.network.LocalMultiplayerManager
import com.example.game.network.PlayerAction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed class AppScreen {
    data object Home : AppScreen()
    data object PassPlaySetup : AppScreen()
    data object LocalWifiHub : AppScreen()
    data object LocalWifiLobby : AppScreen()
    data object GameBoard : AppScreen()
}

data class RichRollUiState(
    val screen: AppScreen = AppScreen.Home,
    val hasSavedMatch: Boolean = false,
    val setupPlayers: List<PlayerSetupConfig> = defaultSetupPlayers(),
    val setupRules: HouseRules = HouseRules(),
    val gameState: GameState? = null,
    val localPlayerId: String = "p1",
    val localDeviceName: String = "Player 1",
    val localColorId: Int = 0,
    val lanLobby: LanLobbyState? = null,
    val isLanHost: Boolean = false,
    val isLanConnected: Boolean = false,
    val discoveredRooms: List<DiscoveredRoom> = emptyList(),
    val statusBanner: String? = null,
    val selectedTileIndex: Int? = null,
    val showTradeCreator: Boolean = false,
    val soundEnabled: Boolean = true,
    val isDiceRolling: Boolean = false
) {
    /**
     * In Pass & Play, the active human player owns the controls.
     * In Local Wi-Fi, only the local device's playerId can execute turn actions.
     */
    val activeControlPlayerId: String?
        get() {
            val gs = gameState ?: return null
            return if (gs.mode == GameMode.LOCAL_WIFI) localPlayerId else gs.currentPlayer?.id
        }

    val isLocalPlayersTurn: Boolean
        get() {
            val gs = gameState ?: return false
            val current = gs.currentPlayer ?: return false
            if (current.isBot) return false
            return if (gs.mode == GameMode.LOCAL_WIFI) current.id == localPlayerId else true
        }
}

fun defaultSetupPlayers(): List<PlayerSetupConfig> = listOf(
    PlayerSetupConfig(id = "p1", name = "James", colorId = 0, avatarFace = 0, isBot = false, isHost = true),
    PlayerSetupConfig(id = "p2", name = "Emily", colorId = 1, avatarFace = 1, isBot = false),
    PlayerSetupConfig(id = "p3", name = "Jon", colorId = 2, avatarFace = 2, isBot = true)
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = GameStorage(application)
    private val lanManager = LocalMultiplayerManager(application)

    private val _uiState = MutableStateFlow(
        RichRollUiState(
            hasSavedMatch = storage.hasSavedGame(),
            localPlayerId = "dev-${UUID.randomUUID().toString().take(6)}"
        )
    )
    val uiState: StateFlow<RichRollUiState> = _uiState.asStateFlow()

    private var botJob: Job? = null

    init {
        viewModelScope.launch {
            lanManager.discoveredRooms.collect { rooms ->
                _uiState.update { it.copy(discoveredRooms = rooms) }
            }
        }
        viewModelScope.launch {
            lanManager.isConnected.collect { connected ->
                _uiState.update { it.copy(isLanConnected = connected) }
            }
        }
        viewModelScope.launch {
            lanManager.events.collect { event ->
                handleLanEvent(event)
            }
        }
    }

    // Navigation
    fun openPassPlaySetup() {
        _uiState.update { it.copy(screen = AppScreen.PassPlaySetup, statusBanner = null) }
    }

    fun openLocalWifiHub() {
        lanManager.startDiscovery()
        _uiState.update { it.copy(screen = AppScreen.LocalWifiHub, statusBanner = null) }
    }

    fun navigateHome() {
        botJob?.cancel()
        lanManager.stopAll()
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                hasSavedMatch = storage.hasSavedGame(),
                lanLobby = null,
                isLanHost = false,
                selectedTileIndex = null,
                showTradeCreator = false,
                statusBanner = null
            )
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun toggleSound() {
        _uiState.update { it.copy(soundEnabled = !it.soundEnabled) }
    }

    // Pass & Play setup actions
    fun updateSetupPlayerName(id: String, name: String) {
        _uiState.update { state ->
            state.copy(setupPlayers = state.setupPlayers.map { if (it.id == id) it.copy(name = name.take(16)) else it })
        }
    }

    fun cycleSetupPlayerColor(id: String) {
        _uiState.update { state ->
            val used = state.setupPlayers.filter { it.id != id }.map { it.colorId }.toSet()
            state.copy(
                setupPlayers = state.setupPlayers.map { player ->
                    if (player.id == id) {
                        var next = (player.colorId + 1) % 6
                        var guard = 0
                        while (next in used && guard < 6) {
                            next = (next + 1) % 6
                            guard++
                        }
                        player.copy(colorId = next)
                    } else player
                }
            )
        }
    }

    fun toggleSetupPlayerBot(id: String) {
        _uiState.update { state ->
            val current = state.setupPlayers
            val humanCount = current.count { !it.isBot }
            state.copy(
                setupPlayers = current.map { player ->
                    if (player.id == id) {
                        if (!player.isBot && humanCount <= 1) player // Keep at least 1 human
                        else player.copy(isBot = !player.isBot)
                    } else player
                }
            )
        }
    }

    fun addSetupPlayer() {
        _uiState.update { state ->
            if (state.setupPlayers.size >= 6) return@update state
            val usedColors = state.setupPlayers.map { it.colorId }.toSet()
            val nextColor = (0..5).firstOrNull { it !in usedColors } ?: (state.setupPlayers.size % 6)
            val idx = state.setupPlayers.size + 1
            val defaultNames = listOf("James", "Emily", "Jon", "Maya", "Leo", "Zoe")
            val newPlayer = PlayerSetupConfig(
                id = "p$idx-${UUID.randomUUID().toString().take(3)}",
                name = defaultNames.getOrElse(idx - 1) { "Player $idx" },
                colorId = nextColor,
                avatarFace = idx % 4,
                isBot = false
            )
            state.copy(setupPlayers = state.setupPlayers + newPlayer)
        }
    }

    fun removeSetupPlayer(id: String) {
        _uiState.update { state ->
            if (state.setupPlayers.size <= 2) return@update state
            val remaining = state.setupPlayers.filterNot { it.id == id }
            val fixed = if (remaining.none { !it.isBot }) {
                remaining.mapIndexed { i, p -> if (i == 0) p.copy(isBot = false) else p }
            } else remaining
            state.copy(setupPlayers = fixed)
        }
    }

    fun updateSetupRules(transform: (HouseRules) -> HouseRules) {
        _uiState.update { it.copy(setupRules = transform(it.setupRules)) }
        // Sync if currently hosting a LAN lobby
        val lobby = _uiState.value.lanLobby
        if (_uiState.value.isLanHost && lobby != null && !lobby.started) {
            lanManager.updateHostLobby(lobby.copy(rules = _uiState.value.setupRules))
        }
    }

    fun startPassPlayGame() {
        val state = _uiState.value
        val fresh = MonopolyEngine.createNewGame(
            setups = state.setupPlayers,
            rules = state.setupRules,
            mode = GameMode.PASS_AND_PLAY
        )
        storage.saveGame(fresh)
        _uiState.update {
            it.copy(
                screen = AppScreen.GameBoard,
                gameState = fresh,
                hasSavedMatch = true,
                selectedTileIndex = null,
                showTradeCreator = false
            )
        }
        scheduleBotStepIfNeeded()
    }

    fun resumeSavedGame() {
        val saved = storage.loadSavedGame()
        if (saved == null) {
            _uiState.update { it.copy(hasSavedMatch = false, statusBanner = "No saved game found.") }
            return
        }
        _uiState.update {
            it.copy(
                screen = AppScreen.GameBoard,
                gameState = saved,
                selectedTileIndex = null,
                showTradeCreator = false
            )
        }
        scheduleBotStepIfNeeded()
    }

    // Local Wi-Fi Multiplayer
    fun updateLocalDeviceIdentity(name: String, colorId: Int) {
        _uiState.update { it.copy(localDeviceName = name.take(16), localColorId = colorId % 6) }
    }

    fun refreshLanRooms() {
        lanManager.startDiscovery()
    }

    fun hostLanRoom(roomName: String) {
        val st = _uiState.value
        val hostPlayer = PlayerSetupConfig(
            id = st.localPlayerId,
            name = st.localDeviceName.ifBlank { "Host" },
            colorId = st.localColorId,
            avatarFace = st.localColorId % 4,
            isBot = false,
            isHost = true
        )
        val lobby = lanManager.startHosting(roomName, hostPlayer, st.setupRules)
        if (lobby != null) {
            _uiState.update {
                it.copy(
                    screen = AppScreen.LocalWifiLobby,
                    lanLobby = lobby,
                    isLanHost = true,
                    statusBanner = null
                )
            }
        }
    }

    fun joinLanRoom(hostIp: String, port: Int) {
        val st = _uiState.value
        val me = PlayerSetupConfig(
            id = st.localPlayerId,
            name = st.localDeviceName.ifBlank { "Guest" },
            colorId = st.localColorId,
            avatarFace = st.localColorId % 4,
            isBot = false,
            isHost = false
        )
        _uiState.update { it.copy(statusBanner = "Connecting to $hostIp:$port...", isLanHost = false) }
        lanManager.joinRoom(hostIp, port, me)
    }

    fun addBotToLanLobby() {
        val lobby = _uiState.value.lanLobby ?: return
        if (!_uiState.value.isLanHost || lobby.players.size >= 6) return
        val usedColors = lobby.players.map { it.colorId }.toSet()
        val nextColor = (0..5).firstOrNull { it !in usedColors } ?: (lobby.players.size % 6)
        val botNum = lobby.players.count { it.isBot } + 1
        val bot = PlayerSetupConfig(
            id = "bot-${UUID.randomUUID().toString().take(4)}",
            name = "Bot $botNum",
            colorId = nextColor,
            avatarFace = botNum % 4,
            isBot = true,
            isHost = false
        )
        lanManager.updateHostLobby(lobby.copy(players = lobby.players + bot))
    }

    fun removeBotFromLanLobby(botId: String) {
        val lobby = _uiState.value.lanLobby ?: return
        if (!_uiState.value.isLanHost) return
        lanManager.updateHostLobby(lobby.copy(players = lobby.players.filterNot { it.id == botId && it.isBot }))
    }

    fun startLanGame() {
        val lobby = _uiState.value.lanLobby ?: return
        if (!_uiState.value.isLanHost || lobby.players.size < 2) return
        val fresh = MonopolyEngine.createNewGame(
            setups = lobby.players,
            rules = lobby.rules,
            mode = GameMode.LOCAL_WIFI
        )
        lanManager.broadcastGameState(fresh)
        _uiState.update {
            it.copy(
                screen = AppScreen.GameBoard,
                gameState = fresh,
                selectedTileIndex = null,
                showTradeCreator = false
            )
        }
        scheduleBotStepIfNeeded()
    }

    // Board Inspection & Modals
    fun selectTile(tileIndex: Int?) {
        _uiState.update { it.copy(selectedTileIndex = tileIndex) }
    }

    fun setShowTradeCreator(show: Boolean) {
        _uiState.update { it.copy(showTradeCreator = show) }
    }

    fun confirmPassDevice() {
        val gs = _uiState.value.gameState ?: return
        applyLocalMutation { MonopolyEngine.confirmPassDevice(it) }
    }

    fun dismissCardEvent() {
        val gs = _uiState.value.gameState ?: return
        _uiState.update { it.copy(gameState = MonopolyEngine.dismissCardEvent(gs)) }
    }

    // Gameplay Actions (unified for Pass & Play and Local Wi-Fi)
    fun rollDice() {
        val gs = _uiState.value.gameState ?: return
        val actorId = _uiState.value.activeControlPlayerId ?: return
        if (gs.turnPhase != TurnPhase.AWAITING_ROLL || gs.currentPlayer?.id != actorId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDiceRolling = true) }
            delay(360)
            _uiState.update { it.copy(isDiceRolling = false) }
            dispatchAction(PlayerAction(ActionType.ROLL_DICE, actorId))
        }
    }

    fun buyProperty() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.BUY_PROPERTY, actorId))
    }

    fun declineProperty() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.DECLINE_PROPERTY, actorId))
    }

    fun endTurn() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.END_TURN, actorId))
    }

    fun payJailBail() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.PAY_BAIL, actorId))
    }

    fun usePardonCard() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.USE_PARDON, actorId))
    }

    fun buildHouse(tileIndex: Int) {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.BUILD_HOUSE, actorId, tileIndex = tileIndex))
    }

    fun sellHouse(tileIndex: Int) {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.SELL_HOUSE, actorId, tileIndex = tileIndex))
    }

    fun mortgageProperty(tileIndex: Int) {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.MORTGAGE, actorId, tileIndex = tileIndex))
    }

    fun unmortgageProperty(tileIndex: Int) {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.UNMORTGAGE, actorId, tileIndex = tileIndex))
    }

    fun placeAuctionBid(bidderId: String, amount: Int) {
        dispatchAction(PlayerAction(ActionType.AUCTION_BID, bidderId, amount = amount))
    }

    fun passAuction(bidderId: String) {
        dispatchAction(PlayerAction(ActionType.AUCTION_PASS, bidderId))
    }

    fun proposeTrade(
        toPlayerId: String,
        offeredTiles: List<Int>,
        requestedTiles: List<Int>,
        offeredCash: Int,
        requestedCash: Int
    ) {
        val fromId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(
            PlayerAction(
                type = ActionType.PROPOSE_TRADE,
                playerId = fromId,
                targetPlayerId = toPlayerId,
                offeredTiles = offeredTiles,
                requestedTiles = requestedTiles,
                offeredCash = offeredCash,
                requestedCash = requestedCash
            )
        )
        _uiState.update { it.copy(showTradeCreator = false) }
    }

    fun acceptTrade(tradeId: String) {
        val gs = _uiState.value.gameState ?: return
        val trade = gs.trades.firstOrNull { it.id == tradeId } ?: return
        dispatchAction(PlayerAction(ActionType.ACCEPT_TRADE, trade.toPlayerId, tradeId = tradeId))
    }

    fun declineTrade(tradeId: String) {
        val gs = _uiState.value.gameState ?: return
        val trade = gs.trades.firstOrNull { it.id == tradeId } ?: return
        dispatchAction(PlayerAction(ActionType.DECLINE_TRADE, trade.toPlayerId, tradeId = tradeId))
    }

    fun cancelTrade(tradeId: String) {
        val gs = _uiState.value.gameState ?: return
        val trade = gs.trades.firstOrNull { it.id == tradeId } ?: return
        dispatchAction(PlayerAction(ActionType.CANCEL_TRADE, trade.fromPlayerId, tradeId = tradeId))
    }

    fun payPendingDebt() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.PAY_DEBT, actorId))
    }

    fun declareBankruptcy() {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        dispatchAction(PlayerAction(ActionType.BANKRUPT, actorId))
    }

    fun sendChat(text: String) {
        val actorId = _uiState.value.activeControlPlayerId ?: return
        if (text.isBlank()) return
        dispatchAction(PlayerAction(ActionType.CHAT, actorId, text = text))
    }

    private fun dispatchAction(action: PlayerAction) {
        val gs = _uiState.value.gameState ?: return
        if (gs.mode == GameMode.LOCAL_WIFI && !_uiState.value.isLanHost) {
            lanManager.sendActionToHost(action)
            return
        }
        applyActionAuthoritatively(action)
    }

    private fun applyActionAuthoritatively(action: PlayerAction) {
        applyLocalMutation { gs ->
            when (action.type) {
                ActionType.ROLL_DICE -> {
                    if (gs.currentPlayer?.id == action.playerId) MonopolyEngine.rollDice(gs) else gs
                }
                ActionType.BUY_PROPERTY -> {
                    if (gs.currentPlayer?.id == action.playerId) MonopolyEngine.buyCurrentProperty(gs) else gs
                }
                ActionType.DECLINE_PROPERTY -> {
                    if (gs.currentPlayer?.id == action.playerId) MonopolyEngine.declineCurrentProperty(gs) else gs
                }
                ActionType.END_TURN -> {
                    if (gs.currentPlayer?.id == action.playerId) MonopolyEngine.endTurn(gs) else gs
                }
                ActionType.PAY_BAIL -> MonopolyEngine.payJailBail(gs, action.playerId)
                ActionType.USE_PARDON -> MonopolyEngine.usePardonCard(gs, action.playerId)
                ActionType.BUILD_HOUSE -> action.tileIndex?.let { MonopolyEngine.buildHouse(gs, action.playerId, it) } ?: gs
                ActionType.SELL_HOUSE -> action.tileIndex?.let { MonopolyEngine.sellHouse(gs, action.playerId, it) } ?: gs
                ActionType.MORTGAGE -> action.tileIndex?.let { MonopolyEngine.mortgageProperty(gs, action.playerId, it) } ?: gs
                ActionType.UNMORTGAGE -> action.tileIndex?.let { MonopolyEngine.unmortgageProperty(gs, action.playerId, it) } ?: gs
                ActionType.AUCTION_BID -> action.amount?.let { MonopolyEngine.placeAuctionBid(gs, action.playerId, it) } ?: gs
                ActionType.AUCTION_PASS -> MonopolyEngine.passAuction(gs, action.playerId)
                ActionType.PROPOSE_TRADE -> {
                    val to = action.targetPlayerId ?: return@applyLocalMutation gs
                    MonopolyEngine.proposeTrade(
                        gs,
                        action.playerId,
                        to,
                        action.offeredTiles,
                        action.requestedTiles,
                        action.offeredCash,
                        action.requestedCash
                    )
                }
                ActionType.ACCEPT_TRADE -> action.tradeId?.let { MonopolyEngine.acceptTrade(gs, it) } ?: gs
                ActionType.DECLINE_TRADE -> action.tradeId?.let { MonopolyEngine.declineTrade(gs, it) } ?: gs
                ActionType.CANCEL_TRADE -> action.tradeId?.let { MonopolyEngine.cancelTrade(gs, it) } ?: gs
                ActionType.PAY_DEBT -> MonopolyEngine.payPendingDebt(gs)
                ActionType.BANKRUPT -> MonopolyEngine.declareBankruptcy(gs, action.playerId)
                ActionType.CHAT -> action.text?.let { MonopolyEngine.addChatMessage(gs, action.playerId, it) } ?: gs
            }
        }
    }

    private fun applyLocalMutation(reducer: (GameState) -> GameState) {
        val current = _uiState.value.gameState ?: return
        val next = reducer(current)
        if (next == current) return

        _uiState.update { it.copy(gameState = next) }
        if (next.mode == GameMode.PASS_AND_PLAY) {
            if (next.winnerId != null) storage.clearSavedGame() else storage.saveGame(next)
            _uiState.update { it.copy(hasSavedMatch = storage.hasSavedGame()) }
        } else if (next.mode == GameMode.LOCAL_WIFI && _uiState.value.isLanHost) {
            lanManager.broadcastGameState(next)
        }
        scheduleBotStepIfNeeded()
    }

    private fun scheduleBotStepIfNeeded() {
        val gs = _uiState.value.gameState ?: return
        if (gs.winnerId != null) return
        if (gs.mode == GameMode.LOCAL_WIFI && !_uiState.value.isLanHost) return

        val needsBotAction = gs.currentPlayer?.isBot == true ||
            (gs.turnPhase == TurnPhase.AUCTION && gs.playerById(gs.activeAuction?.currentBidderId)?.isBot == true) ||
            gs.trades.any { it.status == TradeStatus.PENDING && gs.playerById(it.toPlayerId)?.isBot == true }

        if (!needsBotAction) return

        botJob?.cancel()
        botJob = viewModelScope.launch {
            delay(750)
            val latest = _uiState.value.gameState ?: return@launch
            val stepped = BotBrain.stepBot(latest)
            if (stepped != null && stepped != latest) {
                applyLocalMutation { stepped }
            }
        }
    }

    private fun handleLanEvent(event: LanEvent) {
        when (event) {
            is LanEvent.LobbyUpdated -> {
                _uiState.update {
                    it.copy(
                        lanLobby = event.lobby,
                        screen = if (event.lobby.started) it.screen else AppScreen.LocalWifiLobby,
                        statusBanner = null
                    )
                }
            }
            is LanEvent.GameStateReceived -> {
                _uiState.update {
                    it.copy(
                        gameState = event.state,
                        screen = AppScreen.GameBoard,
                        statusBanner = null
                    )
                }
            }
            is LanEvent.ActionReceived -> {
                if (_uiState.value.isLanHost) {
                    applyActionAuthoritatively(event.action)
                }
            }
            is LanEvent.ErrorOccurred -> {
                _uiState.update { it.copy(statusBanner = event.message) }
            }
            LanEvent.Disconnected -> {
                if (_uiState.value.screen == AppScreen.LocalWifiLobby ||
                    (_uiState.value.screen == AppScreen.GameBoard && _uiState.value.gameState?.mode == GameMode.LOCAL_WIFI)
                ) {
                    _uiState.update { it.copy(statusBanner = "Disconnected from LAN host.") }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        botJob?.cancel()
        lanManager.stopAll()
    }
}
