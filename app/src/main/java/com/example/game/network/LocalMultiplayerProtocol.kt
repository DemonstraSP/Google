package com.example.game.network

import com.example.game.model.GameState
import com.example.game.model.HouseRules
import com.example.game.model.PlayerSetupConfig
import com.squareup.moshi.JsonClass

enum class LanMessageType {
    JOIN_REQUEST,
    LOBBY_SYNC,
    GAME_STATE,
    ACTION,
    ERROR
}

enum class ActionType {
    ROLL_DICE,
    BUY_PROPERTY,
    DECLINE_PROPERTY,
    END_TURN,
    PAY_BAIL,
    USE_PARDON,
    BUILD_HOUSE,
    SELL_HOUSE,
    MORTGAGE,
    UNMORTGAGE,
    AUCTION_BID,
    AUCTION_PASS,
    PROPOSE_TRADE,
    ACCEPT_TRADE,
    DECLINE_TRADE,
    CANCEL_TRADE,
    PAY_DEBT,
    BANKRUPT,
    CHAT
}

@JsonClass(generateAdapter = true)
data class PlayerAction(
    val type: ActionType,
    val playerId: String,
    val tileIndex: Int? = null,
    val amount: Int? = null,
    val targetPlayerId: String? = null,
    val offeredTiles: List<Int> = emptyList(),
    val requestedTiles: List<Int> = emptyList(),
    val offeredCash: Int = 0,
    val requestedCash: Int = 0,
    val tradeId: String? = null,
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class LanLobbyState(
    val roomName: String,
    val hostIp: String,
    val port: Int,
    val players: List<PlayerSetupConfig>,
    val rules: HouseRules,
    val started: Boolean = false
)

@JsonClass(generateAdapter = true)
data class LanEnvelope(
    val type: LanMessageType,
    val joinPlayer: PlayerSetupConfig? = null,
    val lobby: LanLobbyState? = null,
    val gameState: GameState? = null,
    val action: PlayerAction? = null,
    val error: String? = null
)

data class DiscoveredRoom(
    val serviceName: String,
    val hostIp: String,
    val port: Int
)
