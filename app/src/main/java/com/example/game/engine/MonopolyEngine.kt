package com.example.game.engine

import com.example.game.data.BoardCatalog
import com.example.game.data.CardEffect
import com.example.game.data.ChanceCard
import com.example.game.model.AuctionState
import com.example.game.model.CardEvent
import com.example.game.model.ChatMessage
import com.example.game.model.ColorGroup
import com.example.game.model.DeckType
import com.example.game.model.FeedEntry
import com.example.game.model.FeedKind
import com.example.game.model.GameMode
import com.example.game.model.GameState
import com.example.game.model.HouseRules
import com.example.game.model.PendingDebt
import com.example.game.model.PlayerSetupConfig
import com.example.game.model.PlayerState
import com.example.game.model.PropertyState
import com.example.game.model.TileType
import com.example.game.model.TradeOffer
import com.example.game.model.TradeStatus
import com.example.game.model.TurnPhase
import java.util.UUID
import kotlin.math.min
import kotlin.random.Random

object MonopolyEngine {

    fun createNewGame(
        setups: List<PlayerSetupConfig>,
        rules: HouseRules,
        mode: GameMode
    ): GameState {
        require(setups.size >= 2) { "At least 2 players are required" }
        val players = setups.map { cfg ->
            PlayerState(
                id = cfg.id,
                name = cfg.name.ifBlank { "Tycoon" },
                colorId = cfg.colorId,
                avatarFace = cfg.avatarFace,
                isBot = cfg.isBot,
                cash = rules.startingCash,
                position = BoardCatalog.TILE_START
            )
        }
        val initialProps = BoardCatalog.tiles
            .filter { it.isOwnable }
            .associate { it.index to PropertyState(tileIndex = it.index) }

        val first = players.first()
        return GameState(
            matchId = UUID.randomUUID().toString().take(8).uppercase(),
            mode = mode,
            players = players,
            currentPlayerIndex = 0,
            properties = initialProps,
            turnPhase = TurnPhase.AWAITING_ROLL,
            rules = rules,
            feed = listOf(
                FeedEntry(
                    id = 1L,
                    playerId = first.id,
                    message = "Match started! ${first.name} rolls first.",
                    kind = FeedKind.INFO
                )
            ),
            turnNumber = 1,
            awaitingPassConfirm = false,
            nextEventId = 2L
        )
    }

    fun confirmPassDevice(state: GameState): GameState =
        state.copy(awaitingPassConfirm = false)

    fun dismissCardEvent(state: GameState): GameState =
        state.copy(lastCardEvent = null)

    fun addChatMessage(state: GameState, senderId: String, text: String): GameState {
        val clean = text.trim()
        if (clean.isEmpty()) return state
        val player = state.playerById(senderId) ?: return state
        val msg = ChatMessage(
            id = state.nextEventId,
            senderId = player.id,
            senderName = player.name,
            senderColorId = player.colorId,
            text = clean.take(180)
        )
        return state.copy(
            chat = (state.chat + msg).takeLast(60),
            nextEventId = state.nextEventId + 1
        )
    }

    fun rollDice(
        state: GameState,
        fixedD1: Int? = null,
        fixedD2: Int? = null,
        cardPicker: ((DeckType) -> ChanceCard)? = null
    ): GameState {
        if (state.turnPhase != TurnPhase.AWAITING_ROLL || state.winnerId != null) return state
        val player = state.currentPlayer ?: return state
        if (player.isBankrupt) return endTurn(state)

        val d1 = fixedD1 ?: Random.nextInt(1, 7)
        val d2 = fixedD2 ?: Random.nextInt(1, 7)
        val total = d1 + d2
        val isDouble = d1 == d2

        var s = state.copy(
            dice1 = d1,
            dice2 = d2,
            diceRollCounter = state.diceRollCounter + 1,
            lastCardEvent = null
        )

        // Prison flow
        if (player.isInJail) {
            return if (isDouble) {
                s = updatePlayer(s, player.id) {
                    it.copy(isInJail = false, jailTurns = 0, consecutiveDoubles = 0)
                }
                s = appendFeed(s, player.id, "${player.name} rolled doubles ($d1+$d2) and escaped Prison!", FeedKind.JAIL)
                movePlayerBy(s, player.id, total, allowDoubleBonus = false, cardPicker = cardPicker)
            } else {
                val nextTurns = player.jailTurns + 1
                if (nextTurns >= 3) {
                    s = updatePlayer(s, player.id) { it.copy(isInJail = false, jailTurns = 0) }
                    s = appendFeed(s, player.id, "${player.name} paid $${BoardCatalog.JAIL_BAIL} bail after 3 turns in Prison.", FeedKind.JAIL)
                    s = chargePlayer(s, player.id, null, BoardCatalog.JAIL_BAIL, "Prison Bail")
                    if (s.pendingDebt != null) {
                        s
                    } else {
                        movePlayerBy(s, player.id, total, allowDoubleBonus = false, cardPicker = cardPicker)
                    }
                } else {
                    s = updatePlayer(s, player.id) { it.copy(jailTurns = nextTurns) }
                    s = appendFeed(s, player.id, "${player.name} rolled $d1+$d2 and stays in Prison ($nextTurns/3).", FeedKind.JAIL)
                    s.copy(turnPhase = TurnPhase.TURN_COMPLETE, canRollAgain = false)
                }
            }
        }

        // Triple doubles rule -> Prison!
        val nextDoubles = if (isDouble) player.consecutiveDoubles + 1 else 0
        if (nextDoubles >= 3) {
            s = sendToPrison(s, player.id, "${player.name} rolled 3 doubles in a row and was sent to Prison!")
            return s.copy(turnPhase = TurnPhase.TURN_COMPLETE, canRollAgain = false)
        }

        s = updatePlayer(s, player.id) { it.copy(consecutiveDoubles = nextDoubles) }
        s = appendFeed(
            s,
            player.id,
            "${player.name} rolled $d1 + $d2 = $total" + if (isDouble) " (Doubles!)" else "",
            FeedKind.INFO
        )

        return movePlayerBy(s, player.id, total, allowDoubleBonus = isDouble, cardPicker = cardPicker)
    }

    fun payJailBail(state: GameState, playerId: String): GameState {
        if (state.turnPhase != TurnPhase.AWAITING_ROLL) return state
        val player = state.currentPlayer ?: return state
        if (player.id != playerId || !player.isInJail) return state
        if (player.cash < BoardCatalog.JAIL_BAIL) return state

        var s = updatePlayer(state, player.id) {
            it.copy(cash = it.cash - BoardCatalog.JAIL_BAIL, isInJail = false, jailTurns = 0)
        }
        if (s.rules.vacationCashPot) {
            s = s.copy(vacationPot = s.vacationPot + BoardCatalog.JAIL_BAIL)
        }
        return appendFeed(s, player.id, "${player.name} paid $${BoardCatalog.JAIL_BAIL} bail and is free to roll.", FeedKind.JAIL)
    }

    fun usePardonCard(state: GameState, playerId: String): GameState {
        if (state.turnPhase != TurnPhase.AWAITING_ROLL) return state
        val player = state.currentPlayer ?: return state
        if (player.id != playerId || !player.isInJail || player.pardonCards <= 0) return state

        val s = updatePlayer(state, player.id) {
            it.copy(pardonCards = it.pardonCards - 1, isInJail = false, jailTurns = 0)
        }
        return appendFeed(s, player.id, "${player.name} used a Pardon Card and left Prison!", FeedKind.JAIL)
    }

    fun buyCurrentProperty(state: GameState): GameState {
        if (state.turnPhase != TurnPhase.AWAITING_BUY_DECISION) return state
        val player = state.currentPlayer ?: return state
        val tile = BoardCatalog.tile(player.position)
        val prop = state.properties[tile.index] ?: return state
        if (prop.ownerId != null || player.cash < tile.price) return state

        var s = updatePlayer(state, player.id) { it.copy(cash = it.cash - tile.price) }
        s = updateProperty(s, tile.index) { it.copy(ownerId = player.id) }
        s = appendFeed(s, player.id, "${player.name} bought ${tile.name} for $${tile.price}.", FeedKind.PROPERTY)
        return finalizePostActionPhase(s)
    }

    fun declineCurrentProperty(state: GameState): GameState {
        if (state.turnPhase != TurnPhase.AWAITING_BUY_DECISION) return state
        val player = state.currentPlayer ?: return state
        val tile = BoardCatalog.tile(player.position)

        if (!state.rules.auctionUnbought) {
            val s = appendFeed(state, player.id, "${player.name} passed on ${tile.name}.", FeedKind.INFO)
            return finalizePostActionPhase(s)
        }

        val activeBidders = state.players.filter { !it.isBankrupt }.map { it.id }
        if (activeBidders.size < 2) {
            return finalizePostActionPhase(state)
        }
        val startIdx = activeBidders.indexOf(player.id).coerceAtLeast(0)
        val auction = AuctionState(
            tileIndex = tile.index,
            currentBid = 0,
            highestBidderId = null,
            activeBidderIds = activeBidders,
            currentBidderIndex = startIdx
        )
        return appendFeed(
            state.copy(turnPhase = TurnPhase.AUCTION, activeAuction = auction),
            player.id,
            "${tile.name} went to auction!",
            FeedKind.PROPERTY
        )
    }

    fun placeAuctionBid(state: GameState, playerId: String, amount: Int): GameState {
        if (state.turnPhase != TurnPhase.AUCTION) return state
        val auction = state.activeAuction ?: return state
        if (auction.currentBidderId != playerId) return state
        val bidder = state.playerById(playerId) ?: return state
        val minBid = if (auction.currentBid == 0) 10 else auction.currentBid + 10
        if (amount < minBid || amount > bidder.cash) return state

        val nextIdx = (auction.currentBidderIndex + 1) % auction.activeBidderIds.size
        val updated = auction.copy(
            currentBid = amount,
            highestBidderId = playerId,
            currentBidderIndex = nextIdx
        )
        val s = appendFeed(
            state.copy(activeAuction = updated),
            playerId,
            "${bidder.name} bid $$amount for ${BoardCatalog.tile(auction.tileIndex).name}.",
            FeedKind.PROPERTY
        )
        return checkAuctionCompletion(s)
    }

    fun passAuction(state: GameState, playerId: String): GameState {
        if (state.turnPhase != TurnPhase.AUCTION) return state
        val auction = state.activeAuction ?: return state
        if (auction.currentBidderId != playerId) return state
        val bidder = state.playerById(playerId) ?: return state

        val remaining = auction.activeBidderIds.filter { it != playerId }
        val nextIdx = if (remaining.isEmpty()) 0 else auction.currentBidderIndex % remaining.size
        val updated = auction.copy(
            activeBidderIds = remaining,
            currentBidderIndex = nextIdx
        )
        val s = appendFeed(
            state.copy(activeAuction = updated),
            playerId,
            "${bidder.name} dropped out of the auction.",
            FeedKind.INFO
        )
        return checkAuctionCompletion(s)
    }

    private fun checkAuctionCompletion(state: GameState): GameState {
        val auction = state.activeAuction ?: return state
        val tile = BoardCatalog.tile(auction.tileIndex)

        // Completed if everyone passed, or 1 bidder remains and already holds the top bid
        val shouldConclude = auction.activeBidderIds.isEmpty() ||
            (auction.activeBidderIds.size == 1 && auction.highestBidderId == auction.activeBidderIds.first())

        if (!shouldConclude) return state

        val winnerId = auction.highestBidderId
        var s = state.copy(activeAuction = null)
        if (winnerId != null && auction.currentBid > 0) {
            val winner = s.playerById(winnerId)
            if (winner != null && winner.cash >= auction.currentBid) {
                s = updatePlayer(s, winnerId) { it.copy(cash = it.cash - auction.currentBid) }
                s = updateProperty(s, tile.index) { it.copy(ownerId = winnerId) }
                s = appendFeed(s, winnerId, "${winner.name} won ${tile.name} at auction for $${auction.currentBid}!", FeedKind.PROPERTY)
            }
        } else {
            s = appendFeed(s, null, "No bids placed for ${tile.name}.", FeedKind.INFO)
        }
        return finalizePostActionPhase(s)
    }

    fun canBuildHouse(state: GameState, playerId: String, tileIndex: Int): Boolean {
        val player = state.playerById(playerId) ?: return false
        val tile = BoardCatalog.tile(tileIndex)
        if (tile.type != TileType.CITY) return false
        val prop = state.properties[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.isMortgaged || prop.houses >= 5) return false
        if (player.cash < tile.houseCost) return false
        if (!ownsFullGroup(state, playerId, tile.group)) return false

        val groupProps = BoardCatalog.tilesInGroup(tile.group).mapNotNull { state.properties[it.index] }
        if (groupProps.any { it.isMortgaged }) return false

        if (state.rules.evenBuildRule) {
            val minHouses = groupProps.minOf { it.houses }
            if (prop.houses > minHouses) return false
        }
        return true
    }

    fun buildHouse(state: GameState, playerId: String, tileIndex: Int): GameState {
        if (!canBuildHouse(state, playerId, tileIndex)) return state
        val player = state.playerById(playerId) ?: return state
        val tile = BoardCatalog.tile(tileIndex)
        val prop = state.properties[tileIndex] ?: return state

        val nextHouses = prop.houses + 1
        var s = updatePlayer(state, playerId) { it.copy(cash = it.cash - tile.houseCost) }
        s = updateProperty(s, tileIndex) { it.copy(houses = nextHouses) }
        val label = if (nextHouses == 5) "a Hotel" else "House #$nextHouses"
        return appendFeed(s, playerId, "${player.name} built $label on ${tile.name} (-$${tile.houseCost}).", FeedKind.PROPERTY)
    }

    fun canSellHouse(state: GameState, playerId: String, tileIndex: Int): Boolean {
        val tile = BoardCatalog.tile(tileIndex)
        if (tile.type != TileType.CITY) return false
        val prop = state.properties[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.houses <= 0) return false
        if (state.rules.evenBuildRule) {
            val groupProps = BoardCatalog.tilesInGroup(tile.group).mapNotNull { state.properties[it.index] }
            val maxHouses = groupProps.maxOf { it.houses }
            if (prop.houses < maxHouses) return false
        }
        return true
    }

    fun sellHouse(state: GameState, playerId: String, tileIndex: Int): GameState {
        if (!canSellHouse(state, playerId, tileIndex)) return state
        val player = state.playerById(playerId) ?: return state
        val tile = BoardCatalog.tile(tileIndex)
        val refund = tile.houseCost / 2

        var s = updatePlayer(state, playerId) { it.copy(cash = it.cash + refund) }
        s = updateProperty(s, tileIndex) { it.copy(houses = it.houses - 1) }
        s = appendFeed(s, playerId, "${player.name} sold a building on ${tile.name} (+$$refund).", FeedKind.MONEY_GAIN)
        return tryAutoResolveDebt(s)
    }

    fun canMortgage(state: GameState, playerId: String, tileIndex: Int): Boolean {
        val tile = BoardCatalog.tile(tileIndex)
        val prop = state.properties[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.isMortgaged || prop.houses > 0) return false
        if (tile.type == TileType.CITY) {
            val groupProps = BoardCatalog.tilesInGroup(tile.group).mapNotNull { state.properties[it.index] }
            if (groupProps.any { it.houses > 0 }) return false
        }
        return true
    }

    fun mortgageProperty(state: GameState, playerId: String, tileIndex: Int): GameState {
        if (!canMortgage(state, playerId, tileIndex)) return state
        val player = state.playerById(playerId) ?: return state
        val tile = BoardCatalog.tile(tileIndex)

        var s = updatePlayer(state, playerId) { it.copy(cash = it.cash + tile.mortgageValue) }
        s = updateProperty(s, tileIndex) { it.copy(isMortgaged = true) }
        s = appendFeed(s, playerId, "${player.name} mortgaged ${tile.name} (+$${tile.mortgageValue}).", FeedKind.MONEY_GAIN)
        return tryAutoResolveDebt(s)
    }

    fun canUnmortgage(state: GameState, playerId: String, tileIndex: Int): Boolean {
        val player = state.playerById(playerId) ?: return false
        val tile = BoardCatalog.tile(tileIndex)
        val prop = state.properties[tileIndex] ?: return false
        return prop.ownerId == playerId && prop.isMortgaged && player.cash >= tile.unmortgageCost
    }

    fun unmortgageProperty(state: GameState, playerId: String, tileIndex: Int): GameState {
        if (!canUnmortgage(state, playerId, tileIndex)) return state
        val player = state.playerById(playerId) ?: return state
        val tile = BoardCatalog.tile(tileIndex)

        var s = updatePlayer(state, playerId) { it.copy(cash = it.cash - tile.unmortgageCost) }
        s = updateProperty(s, tileIndex) { it.copy(isMortgaged = false) }
        return appendFeed(s, playerId, "${player.name} redeemed ${tile.name} (-$${tile.unmortgageCost}).", FeedKind.PROPERTY)
    }

    fun proposeTrade(
        state: GameState,
        fromPlayerId: String,
        toPlayerId: String,
        offeredTiles: List<Int>,
        requestedTiles: List<Int>,
        offeredCash: Int,
        requestedCash: Int
    ): GameState {
        if (fromPlayerId == toPlayerId) return state
        val from = state.playerById(fromPlayerId) ?: return state
        val to = state.playerById(toPlayerId) ?: return state
        if (from.isBankrupt || to.isBankrupt) return state
        if (offeredCash < 0 || requestedCash < 0 || offeredCash > from.cash) return state
        if (offeredTiles.isEmpty() && requestedTiles.isEmpty() && offeredCash == 0 && requestedCash == 0) return state

        // Ensure traded properties have no houses in their color group
        val validOffer = offeredTiles.all { idx ->
            val prop = state.properties[idx]
            prop?.ownerId == fromPlayerId && !groupHasHouses(state, BoardCatalog.tile(idx).group)
        }
        val validRequest = requestedTiles.all { idx ->
            val prop = state.properties[idx]
            prop?.ownerId == toPlayerId && !groupHasHouses(state, BoardCatalog.tile(idx).group)
        }
        if (!validOffer || !validRequest) return state

        val trade = TradeOffer(
            id = "TR-${state.nextEventId}",
            fromPlayerId = fromPlayerId,
            toPlayerId = toPlayerId,
            offeredTiles = offeredTiles.distinct(),
            requestedTiles = requestedTiles.distinct(),
            offeredCash = offeredCash,
            requestedCash = requestedCash,
            status = TradeStatus.PENDING
        )
        return appendFeed(
            state.copy(trades = state.trades + trade),
            fromPlayerId,
            "${from.name} proposed a trade with ${to.name}.",
            FeedKind.TRADE
        )
    }

    fun acceptTrade(state: GameState, tradeId: String): GameState {
        val trade = state.trades.firstOrNull { it.id == tradeId && it.status == TradeStatus.PENDING } ?: return state
        val from = state.playerById(trade.fromPlayerId) ?: return state
        val to = state.playerById(trade.toPlayerId) ?: return state
        if (from.isBankrupt || to.isBankrupt) return declineTrade(state, tradeId)
        if (from.cash < trade.offeredCash || to.cash < trade.requestedCash) return state

        val stillValid = trade.offeredTiles.all { state.properties[it]?.ownerId == from.id } &&
            trade.requestedTiles.all { state.properties[it]?.ownerId == to.id }
        if (!stillValid) return cancelTrade(state, tradeId)

        var s = updatePlayer(state, from.id) { it.copy(cash = it.cash - trade.offeredCash + trade.requestedCash) }
        s = updatePlayer(s, to.id) { it.copy(cash = it.cash - trade.requestedCash + trade.offeredCash) }
        trade.offeredTiles.forEach { idx -> s = updateProperty(s, idx) { it.copy(ownerId = to.id) } }
        trade.requestedTiles.forEach { idx -> s = updateProperty(s, idx) { it.copy(ownerId = from.id) } }

        val updatedTrades = s.trades.map {
            if (it.id == tradeId) it.copy(status = TradeStatus.ACCEPTED) else it
        }
        s = appendFeed(
            s.copy(trades = updatedTrades),
            to.id,
            "${to.name} accepted ${from.name}'s trade!",
            FeedKind.TRADE
        )
        return tryAutoResolveDebt(s)
    }

    fun declineTrade(state: GameState, tradeId: String): GameState {
        val trade = state.trades.firstOrNull { it.id == tradeId && it.status == TradeStatus.PENDING } ?: return state
        val to = state.playerById(trade.toPlayerId)
        val from = state.playerById(trade.fromPlayerId)
        val updatedTrades = state.trades.map {
            if (it.id == tradeId) it.copy(status = TradeStatus.DECLINED) else it
        }
        return appendFeed(
            state.copy(trades = updatedTrades),
            trade.toPlayerId,
            "${to?.name ?: "Player"} declined ${from?.name ?: "Player"}'s trade.",
            FeedKind.TRADE
        )
    }

    fun cancelTrade(state: GameState, tradeId: String): GameState {
        val trade = state.trades.firstOrNull { it.id == tradeId && it.status == TradeStatus.PENDING } ?: return state
        val updatedTrades = state.trades.map {
            if (it.id == tradeId) it.copy(status = TradeStatus.CANCELLED) else it
        }
        return state.copy(trades = updatedTrades)
    }

    fun payPendingDebt(state: GameState): GameState {
        val debt = state.pendingDebt ?: return state
        val debtor = state.playerById(debt.debtorId) ?: return state
        if (debtor.cash < debt.amount) return state

        var s = updatePlayer(state, debtor.id) { it.copy(cash = it.cash - debt.amount) }
        if (debt.creditorId != null) {
            val creditor = s.playerById(debt.creditorId)
            s = updatePlayer(s, debt.creditorId) { it.copy(cash = it.cash + debt.amount) }
            s = appendFeed(s, debtor.id, "${debtor.name} paid $${debt.amount} to ${creditor?.name ?: "creditor"}.", FeedKind.MONEY_LOSS)
        } else {
            if (s.rules.vacationCashPot) {
                s = s.copy(vacationPot = s.vacationPot + debt.amount)
            }
            s = appendFeed(s, debtor.id, "${debtor.name} settled $${debt.amount} (${debt.reason}).", FeedKind.MONEY_LOSS)
        }
        s = s.copy(pendingDebt = null)
        return finalizePostActionPhase(s)
    }

    fun declareBankruptcy(state: GameState, playerId: String): GameState {
        val player = state.playerById(playerId) ?: return state
        if (player.isBankrupt) return state

        val creditorId = if (state.pendingDebt?.debtorId == playerId) state.pendingDebt.creditorId else null
        var s = state

        // Transfer remaining cash & properties to creditor (or return to bank)
        if (creditorId != null) {
            val creditor = s.playerById(creditorId)
            if (creditor != null && !creditor.isBankrupt) {
                s = updatePlayer(s, creditorId) {
                    it.copy(cash = it.cash + player.cash.coerceAtLeast(0), pardonCards = it.pardonCards + player.pardonCards)
                }
                s.properties.values.filter { it.ownerId == playerId }.forEach { prop ->
                    s = updateProperty(s, prop.tileIndex) { it.copy(ownerId = creditorId) }
                }
            }
        } else {
            s.properties.values.filter { it.ownerId == playerId }.forEach { prop ->
                s = updateProperty(s, prop.tileIndex) { it.copy(ownerId = null, houses = 0, isMortgaged = false) }
            }
        }

        s = updatePlayer(s, playerId) { it.copy(cash = 0, isBankrupt = true, pardonCards = 0, isInJail = false) }
        val cleanedTrades = s.trades.map { trade ->
            if (trade.status == TradeStatus.PENDING && (trade.fromPlayerId == playerId || trade.toPlayerId == playerId)) {
                trade.copy(status = TradeStatus.CANCELLED)
            } else {
                trade
            }
        }
        s = s.copy(
            trades = cleanedTrades,
            pendingDebt = if (s.pendingDebt?.debtorId == playerId) null else s.pendingDebt
        )
        s = appendFeed(s, playerId, "${player.name} declared bankruptcy!", FeedKind.ALERT)

        val survivors = s.players.filter { !it.isBankrupt }
        if (survivors.size <= 1) {
            val winner = survivors.firstOrNull()
            return appendFeed(
                s.copy(turnPhase = TurnPhase.GAME_OVER, winnerId = winner?.id, canRollAgain = false),
                winner?.id,
                "${winner?.name ?: "Winner"} dominates the board and wins the match!",
                FeedKind.MONEY_GAIN
            )
        }

        return if (s.currentPlayer?.id == playerId) {
            advanceToNextPlayer(s.copy(canRollAgain = false))
        } else {
            s
        }
    }

    fun endTurn(state: GameState): GameState {
        if (state.winnerId != null) return state
        if (state.turnPhase == TurnPhase.DEBT_RESOLUTION || state.turnPhase == TurnPhase.AUCTION) return state
        if (state.turnPhase == TurnPhase.AWAITING_BUY_DECISION) {
            return endTurn(declineCurrentProperty(state))
        }
        if (state.canRollAgain) {
            return state.copy(turnPhase = TurnPhase.AWAITING_ROLL, canRollAgain = false)
        }
        return advanceToNextPlayer(state)
    }

    fun computeRent(state: GameState, tileIndex: Int, diceTotal: Int): Int {
        val tile = BoardCatalog.tile(tileIndex)
        val prop = state.properties[tileIndex] ?: return 0
        val ownerId = prop.ownerId ?: return 0
        if (prop.isMortgaged) return 0

        return when (tile.type) {
            TileType.CITY -> {
                when (prop.houses) {
                    0 -> {
                        val hasSet = ownsFullGroup(state, ownerId, tile.group)
                        if (hasSet && state.rules.doubleRentOnFullSet) tile.rentBase * 2 else tile.rentBase
                    }
                    1 -> tile.rent1House
                    2 -> tile.rent2Houses
                    3 -> tile.rent3Houses
                    4 -> tile.rent4Houses
                    else -> tile.rentHotel
                }
            }
            TileType.AIRPORT -> {
                val ownedCount = BoardCatalog.tilesInGroup(ColorGroup.AIRPORT)
                    .count { state.properties[it.index]?.ownerId == ownerId && state.properties[it.index]?.isMortgaged == false }
                when (ownedCount) {
                    1 -> 25
                    2 -> 50
                    3 -> 100
                    4 -> 200
                    else -> 25
                }
            }
            TileType.UTILITY -> {
                val ownedCount = BoardCatalog.tilesInGroup(ColorGroup.UTILITY)
                    .count { state.properties[it.index]?.ownerId == ownerId && state.properties[it.index]?.isMortgaged == false }
                val multiplier = if (ownedCount >= 2) 10 else 4
                diceTotal * multiplier
            }
            else -> 0
        }
    }

    fun ownsFullGroup(state: GameState, playerId: String, group: ColorGroup): Boolean {
        if (group == ColorGroup.NONE || group == ColorGroup.AIRPORT || group == ColorGroup.UTILITY) return false
        val groupTiles = BoardCatalog.tilesInGroup(group)
        return groupTiles.isNotEmpty() && groupTiles.all { state.properties[it.index]?.ownerId == playerId }
    }

    fun groupHasHouses(state: GameState, group: ColorGroup): Boolean {
        if (group == ColorGroup.NONE || group == ColorGroup.AIRPORT || group == ColorGroup.UTILITY) return false
        return BoardCatalog.tilesInGroup(group).any { (state.properties[it.index]?.houses ?: 0) > 0 }
    }

    fun calculateNetWorth(state: GameState, playerId: String): Int {
        val player = state.playerById(playerId) ?: return 0
        if (player.isBankrupt) return 0
        val propValue = state.properties.values
            .filter { it.ownerId == playerId }
            .sumOf { prop ->
                val tile = BoardCatalog.tile(prop.tileIndex)
                val base = if (prop.isMortgaged) tile.mortgageValue else tile.price
                base + prop.houses * tile.houseCost
            }
        return player.cash + propValue
    }

    private fun movePlayerBy(
        state: GameState,
        playerId: String,
        steps: Int,
        allowDoubleBonus: Boolean,
        cardPicker: ((DeckType) -> ChanceCard)?
    ): GameState {
        val player = state.playerById(playerId) ?: return state
        val rawPos = player.position + steps
        val passedGo = steps > 0 && rawPos >= 40
        val newPos = ((rawPos % 40) + 40) % 40

        var s = updatePlayer(state, playerId) { it.copy(position = newPos) }
        if (passedGo) {
            s = updatePlayer(s, playerId) { it.copy(cash = it.cash + BoardCatalog.GO_SALARY) }
            s = appendFeed(s, playerId, "${player.name} passed START and collected $${BoardCatalog.GO_SALARY}!", FeedKind.MONEY_GAIN)
        }
        s = s.copy(canRollAgain = allowDoubleBonus)
        return resolveTileLanding(s, playerId, newPos, cardPicker)
    }

    private fun movePlayerTo(
        state: GameState,
        playerId: String,
        targetIndex: Int,
        collectGoIfPassed: Boolean,
        cardPicker: ((DeckType) -> ChanceCard)?
    ): GameState {
        val player = state.playerById(playerId) ?: return state
        val passedGo = collectGoIfPassed && targetIndex <= player.position && targetIndex != player.position
        var s = updatePlayer(state, playerId) { it.copy(position = targetIndex) }
        if (passedGo || (collectGoIfPassed && targetIndex == BoardCatalog.TILE_START)) {
            s = updatePlayer(s, playerId) { it.copy(cash = it.cash + BoardCatalog.GO_SALARY) }
            s = appendFeed(s, playerId, "${player.name} collected $${BoardCatalog.GO_SALARY} at START!", FeedKind.MONEY_GAIN)
        }
        return resolveTileLanding(s, playerId, targetIndex, cardPicker)
    }

    private fun resolveTileLanding(
        state: GameState,
        playerId: String,
        tileIndex: Int,
        cardPicker: ((DeckType) -> ChanceCard)?
    ): GameState {
        val player = state.playerById(playerId) ?: return state
        val tile = BoardCatalog.tile(tileIndex)
        var s = state

        return when (tile.type) {
            TileType.START -> finalizePostActionPhase(s)
            TileType.PRISON -> {
                s = appendFeed(s, playerId, "${player.name} is just visiting Prison.", FeedKind.INFO)
                finalizePostActionPhase(s)
            }
            TileType.VACATION -> {
                if (s.rules.vacationCashPot && s.vacationPot > 0) {
                    val prize = s.vacationPot
                    s = updatePlayer(s, playerId) { it.copy(cash = it.cash + prize) }
                    s = s.copy(vacationPot = 0)
                    s = appendFeed(s, playerId, "${player.name} landed on Vacation and won the $$prize pot!", FeedKind.MONEY_GAIN)
                } else {
                    s = appendFeed(s, playerId, "${player.name} is relaxing on Vacation.", FeedKind.INFO)
                }
                finalizePostActionPhase(s)
            }
            TileType.GO_TO_PRISON -> {
                s = sendToPrison(s, playerId, "${player.name} was sent straight to Prison!")
                s.copy(turnPhase = TurnPhase.TURN_COMPLETE, canRollAgain = false)
            }
            TileType.TAX -> {
                val taxDue = if (tile.isPercentTax) {
                    min(tile.taxAmount, (player.cash * 0.10f).toInt().coerceAtLeast(20))
                } else {
                    tile.taxAmount
                }
                s = chargePlayer(s, playerId, null, taxDue, tile.name)
                if (s.pendingDebt != null) s else finalizePostActionPhase(s)
            }
            TileType.SURPRISE -> drawAndApplyCard(s, playerId, DeckType.SURPRISE, cardPicker)
            TileType.TREASURE -> drawAndApplyCard(s, playerId, DeckType.TREASURE, cardPicker)
            TileType.CITY, TileType.AIRPORT, TileType.UTILITY -> {
                val prop = s.properties[tileIndex] ?: return finalizePostActionPhase(s)
                when {
                    prop.ownerId == null -> {
                        s.copy(turnPhase = TurnPhase.AWAITING_BUY_DECISION)
                    }
                    prop.ownerId == playerId -> {
                        s = appendFeed(s, playerId, "${player.name} landed on their own ${tile.name}.", FeedKind.INFO)
                        finalizePostActionPhase(s)
                    }
                    prop.isMortgaged -> {
                        s = appendFeed(s, playerId, "${tile.name} is mortgaged — no rent owed.", FeedKind.INFO)
                        finalizePostActionPhase(s)
                    }
                    else -> {
                        val rent = computeRent(s, tileIndex, s.dice1 + s.dice2)
                        s = chargePlayer(s, playerId, prop.ownerId, rent, "Rent for ${tile.name}")
                        if (s.pendingDebt != null) s else finalizePostActionPhase(s)
                    }
                }
            }
        }
    }

    private fun drawAndApplyCard(
        state: GameState,
        playerId: String,
        deck: DeckType,
        cardPicker: ((DeckType) -> ChanceCard)?
    ): GameState {
        val player = state.playerById(playerId) ?: return state
        val card = cardPicker?.invoke(deck) ?: run {
            val list = if (deck == DeckType.SURPRISE) BoardCatalog.surpriseCards else BoardCatalog.treasureCards
            list[Random.nextInt(list.size)]
        }
        val event = CardEvent(
            id = state.nextEventId,
            deckType = deck,
            title = card.title,
            description = card.description,
            playerId = playerId
        )
        var s = state.copy(lastCardEvent = event, nextEventId = state.nextEventId + 1)
        val deckLabel = if (deck == DeckType.SURPRISE) "Surprise" else "Treasure"
        s = appendFeed(s, playerId, "${player.name} drew $deckLabel: ${card.title}.", FeedKind.CARD)

        return when (val effect = card.effect) {
            is CardEffect.GainCash -> {
                s = updatePlayer(s, playerId) { it.copy(cash = it.cash + effect.amount) }
                finalizePostActionPhase(s)
            }
            is CardEffect.PayBank -> {
                s = chargePlayer(s, playerId, null, effect.amount, card.title)
                if (s.pendingDebt != null) s else finalizePostActionPhase(s)
            }
            is CardEffect.MoveToTile -> {
                movePlayerTo(s, playerId, effect.targetIndex, effect.collectGoIfPassed, cardPicker)
            }
            is CardEffect.MoveRelative -> {
                movePlayerBy(s, playerId, effect.delta, allowDoubleBonus = s.canRollAgain, cardPicker = cardPicker)
            }
            CardEffect.MoveNearestAirport -> {
                val airports = listOf(5, 15, 25, 35)
                val target = airports.firstOrNull { it > player.position } ?: airports.first()
                movePlayerTo(s, playerId, target, collectGoIfPassed = true, cardPicker = cardPicker)
            }
            CardEffect.GoToPrison -> {
                s = sendToPrison(s, playerId, "${player.name} went straight to Prison!")
                s.copy(turnPhase = TurnPhase.TURN_COMPLETE, canRollAgain = false)
            }
            CardEffect.GetPardonCard -> {
                s = updatePlayer(s, playerId) { it.copy(pardonCards = it.pardonCards + 1) }
                finalizePostActionPhase(s)
            }
            is CardEffect.CollectFromEachPlayer -> {
                val others = s.players.filter { !it.isBankrupt && it.id != playerId }
                var collected = 0
                others.forEach { other ->
                    val paid = min(other.cash, effect.amount)
                    s = updatePlayer(s, other.id) { it.copy(cash = it.cash - paid) }
                    collected += paid
                }
                s = updatePlayer(s, playerId) { it.copy(cash = it.cash + collected) }
                s = appendFeed(s, playerId, "${player.name} collected $$collected from other players!", FeedKind.MONEY_GAIN)
                finalizePostActionPhase(s)
            }
            is CardEffect.PayEachPlayer -> {
                val others = s.players.filter { !it.isBankrupt && it.id != playerId }
                val totalDue = others.size * effect.amount
                if (player.cash >= totalDue) {
                    s = updatePlayer(s, playerId) { it.copy(cash = it.cash - totalDue) }
                    others.forEach { other ->
                        s = updatePlayer(s, other.id) { it.copy(cash = it.cash + effect.amount) }
                    }
                    finalizePostActionPhase(s)
                } else {
                    s = chargePlayer(s, playerId, null, totalDue, card.title)
                    if (s.pendingDebt != null) s else finalizePostActionPhase(s)
                }
            }
            is CardEffect.StreetRepairs -> {
                val owned = s.properties.values.filter { it.ownerId == playerId }
                val houseCount = owned.sumOf { if (it.houses in 1..4) it.houses else 0 }
                val hotelCount = owned.count { it.houses >= 5 }
                val cost = houseCount * effect.perHouse + hotelCount * effect.perHotel
                if (cost > 0) {
                    s = chargePlayer(s, playerId, null, cost, "Street Repairs")
                    if (s.pendingDebt != null) s else finalizePostActionPhase(s)
                } else {
                    finalizePostActionPhase(s)
                }
            }
        }
    }

    private fun chargePlayer(
        state: GameState,
        debtorId: String,
        creditorId: String?,
        amount: Int,
        reason: String
    ): GameState {
        if (amount <= 0) return state
        val debtor = state.playerById(debtorId) ?: return state
        val creditor = creditorId?.let { state.playerById(it) }

        return if (debtor.cash >= amount) {
            var s = updatePlayer(state, debtorId) { it.copy(cash = it.cash - amount) }
            if (creditorId != null) {
                s = updatePlayer(s, creditorId) { it.copy(cash = it.cash + amount) }
                s = appendFeed(s, debtorId, "${debtor.name} paid $$amount to ${creditor?.name ?: "Owner"} ($reason).", FeedKind.MONEY_LOSS)
            } else {
                if (s.rules.vacationCashPot) {
                    s = s.copy(vacationPot = s.vacationPot + amount)
                }
                s = appendFeed(s, debtorId, "${debtor.name} paid $$amount ($reason).", FeedKind.MONEY_LOSS)
            }
            s
        } else {
            val s = state.copy(
                turnPhase = TurnPhase.DEBT_RESOLUTION,
                pendingDebt = PendingDebt(debtorId, creditorId, amount, reason)
            )
            appendFeed(
                s,
                debtorId,
                "${debtor.name} owes $$amount ($reason) — raise funds or declare bankruptcy!",
                FeedKind.ALERT
            )
        }
    }

    private fun tryAutoResolveDebt(state: GameState): GameState {
        val debt = state.pendingDebt ?: return state
        val debtor = state.playerById(debt.debtorId) ?: return state
        return if (debtor.cash >= debt.amount) {
            payPendingDebt(state)
        } else {
            state
        }
    }

    private fun sendToPrison(state: GameState, playerId: String, message: String): GameState {
        val s = updatePlayer(state, playerId) {
            it.copy(
                position = BoardCatalog.TILE_PRISON,
                isInJail = true,
                jailTurns = 0,
                consecutiveDoubles = 0
            )
        }
        return appendFeed(s, playerId, message, FeedKind.JAIL)
    }

    private fun finalizePostActionPhase(state: GameState): GameState {
        if (state.winnerId != null) return state.copy(turnPhase = TurnPhase.GAME_OVER)
        if (state.pendingDebt != null) return state.copy(turnPhase = TurnPhase.DEBT_RESOLUTION)
        return if (state.canRollAgain && state.currentPlayer?.isInJail == false) {
            state.copy(turnPhase = TurnPhase.AWAITING_ROLL, canRollAgain = false)
        } else {
            state.copy(turnPhase = TurnPhase.TURN_COMPLETE, canRollAgain = false)
        }
    }

    private fun advanceToNextPlayer(state: GameState): GameState {
        val total = state.players.size
        if (total == 0) return state
        var nextIdx = (state.currentPlayerIndex + 1) % total
        var attempts = 0
        while (state.players[nextIdx].isBankrupt && attempts < total) {
            nextIdx = (nextIdx + 1) % total
            attempts++
        }
        val prevPlayer = state.currentPlayer
        val nextPlayer = state.players[nextIdx]
        var s = state
        if (prevPlayer != null) {
            s = updatePlayer(s, prevPlayer.id) { it.copy(consecutiveDoubles = 0) }
        }
        val showCurtain = s.mode == GameMode.PASS_AND_PLAY &&
            s.rules.passDeviceCurtain &&
            !nextPlayer.isBot &&
            prevPlayer?.id != nextPlayer.id

        return s.copy(
            currentPlayerIndex = nextIdx,
            turnPhase = TurnPhase.AWAITING_ROLL,
            canRollAgain = false,
            lastCardEvent = null,
            turnNumber = s.turnNumber + 1,
            awaitingPassConfirm = showCurtain
        )
    }

    private fun updatePlayer(
        state: GameState,
        playerId: String,
        transform: (PlayerState) -> PlayerState
    ): GameState = state.copy(
        players = state.players.map { if (it.id == playerId) transform(it) else it }
    )

    private fun updateProperty(
        state: GameState,
        tileIndex: Int,
        transform: (PropertyState) -> PropertyState
    ): GameState {
        val current = state.properties[tileIndex] ?: PropertyState(tileIndex)
        return state.copy(properties = state.properties + (tileIndex to transform(current)))
    }

    private fun appendFeed(
        state: GameState,
        playerId: String?,
        message: String,
        kind: FeedKind
    ): GameState {
        val entry = FeedEntry(
            id = state.nextEventId,
            playerId = playerId,
            message = message,
            kind = kind
        )
        return state.copy(
            feed = (state.feed + entry).takeLast(80),
            nextEventId = state.nextEventId + 1
        )
    }
}
