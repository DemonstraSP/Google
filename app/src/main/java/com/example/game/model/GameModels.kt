package com.example.game.model

import com.squareup.moshi.JsonClass

enum class TileType {
    START,
    CITY,
    AIRPORT,
    UTILITY,
    TREASURE,
    SURPRISE,
    TAX,
    PRISON,
    VACATION,
    GO_TO_PRISON
}

enum class ColorGroup(val displayName: String) {
    NONE("Special"),
    BRAZIL("Brazil"),
    ISRAEL("Israel"),
    ITALY("Italy"),
    GERMANY("Germany"),
    CHINA("China"),
    FRANCE("France"),
    UK("United Kingdom"),
    USA("United States"),
    AIRPORT("Airports"),
    UTILITY("Utilities")
}

data class BoardTile(
    val index: Int,
    val name: String,
    val shortName: String,
    val countryCode: String,
    val type: TileType,
    val group: ColorGroup = ColorGroup.NONE,
    val price: Int = 0,
    val houseCost: Int = 0,
    val rentBase: Int = 0,
    val rent1House: Int = 0,
    val rent2Houses: Int = 0,
    val rent3Houses: Int = 0,
    val rent4Houses: Int = 0,
    val rentHotel: Int = 0,
    val taxAmount: Int = 0,
    val isPercentTax: Boolean = false
) {
    val isOwnable: Boolean
        get() = type == TileType.CITY || type == TileType.AIRPORT || type == TileType.UTILITY

    val mortgageValue: Int
        get() = price / 2

    val unmortgageCost: Int
        get() = (mortgageValue * 1.1f).toInt()
}

enum class GameMode {
    PASS_AND_PLAY,
    LOCAL_WIFI
}

enum class TurnPhase {
    AWAITING_ROLL,
    AWAITING_BUY_DECISION,
    AUCTION,
    DEBT_RESOLUTION,
    TURN_COMPLETE,
    GAME_OVER
}

enum class DeckType {
    SURPRISE,
    TREASURE
}

enum class TradeStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    CANCELLED
}

enum class FeedKind {
    INFO,
    MONEY_GAIN,
    MONEY_LOSS,
    PROPERTY,
    CARD,
    JAIL,
    TRADE,
    ALERT
}

@JsonClass(generateAdapter = true)
data class PropertyState(
    val tileIndex: Int,
    val ownerId: String? = null,
    val houses: Int = 0, // 0..4 houses, 5 = hotel
    val isMortgaged: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PlayerState(
    val id: String,
    val name: String,
    val colorId: Int,
    val avatarFace: Int = 0,
    val isBot: Boolean = false,
    val cash: Int = 1500,
    val position: Int = 0,
    val isInJail: Boolean = false,
    val jailTurns: Int = 0,
    val pardonCards: Int = 0,
    val isBankrupt: Boolean = false,
    val consecutiveDoubles: Int = 0
)

@JsonClass(generateAdapter = true)
data class HouseRules(
    val startingCash: Int = 1500,
    val doubleRentOnFullSet: Boolean = true,
    val vacationCashPot: Boolean = true,
    val auctionUnbought: Boolean = true,
    val passDeviceCurtain: Boolean = false,
    val evenBuildRule: Boolean = true
)

@JsonClass(generateAdapter = true)
data class PendingDebt(
    val debtorId: String,
    val creditorId: String? = null,
    val amount: Int,
    val reason: String
)

@JsonClass(generateAdapter = true)
data class AuctionState(
    val tileIndex: Int,
    val currentBid: Int = 0,
    val highestBidderId: String? = null,
    val activeBidderIds: List<String> = emptyList(),
    val currentBidderIndex: Int = 0
) {
    val currentBidderId: String?
        get() = activeBidderIds.getOrNull(currentBidderIndex)
}

@JsonClass(generateAdapter = true)
data class CardEvent(
    val id: Long,
    val deckType: DeckType,
    val title: String,
    val description: String,
    val playerId: String
)

@JsonClass(generateAdapter = true)
data class TradeOffer(
    val id: String,
    val fromPlayerId: String,
    val toPlayerId: String,
    val offeredTiles: List<Int> = emptyList(),
    val requestedTiles: List<Int> = emptyList(),
    val offeredCash: Int = 0,
    val requestedCash: Int = 0,
    val status: TradeStatus = TradeStatus.PENDING
)

@JsonClass(generateAdapter = true)
data class FeedEntry(
    val id: Long,
    val playerId: String? = null,
    val message: String,
    val kind: FeedKind = FeedKind.INFO
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val id: Long,
    val senderId: String,
    val senderName: String,
    val senderColorId: Int,
    val text: String
)

@JsonClass(generateAdapter = true)
data class GameState(
    val matchId: String = "",
    val mode: GameMode = GameMode.PASS_AND_PLAY,
    val players: List<PlayerState> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val properties: Map<Int, PropertyState> = emptyMap(),
    val turnPhase: TurnPhase = TurnPhase.AWAITING_ROLL,
    val dice1: Int = 5,
    val dice2: Int = 6,
    val diceRollCounter: Int = 0,
    val canRollAgain: Boolean = false,
    val rules: HouseRules = HouseRules(),
    val vacationPot: Int = 0,
    val pendingDebt: PendingDebt? = null,
    val activeAuction: AuctionState? = null,
    val lastCardEvent: CardEvent? = null,
    val trades: List<TradeOffer> = emptyList(),
    val feed: List<FeedEntry> = emptyList(),
    val chat: List<ChatMessage> = emptyList(),
    val winnerId: String? = null,
    val turnNumber: Int = 1,
    val awaitingPassConfirm: Boolean = false,
    val nextEventId: Long = 1L
) {
    val currentPlayer: PlayerState?
        get() = players.getOrNull(currentPlayerIndex)

    fun playerById(id: String?): PlayerState? = players.firstOrNull { it.id == id }
}

@JsonClass(generateAdapter = true)
data class PlayerSetupConfig(
    val id: String,
    val name: String,
    val colorId: Int,
    val avatarFace: Int = 0,
    val isBot: Boolean = false,
    val isHost: Boolean = false
)
