package com.example.game.engine

import com.example.game.data.BoardCatalog
import com.example.game.model.GameState
import com.example.game.model.TileType
import com.example.game.model.TradeStatus
import com.example.game.model.TurnPhase

/**
 * Lightweight, smart AI opponent for solo/mixed Pass & Play or LAN matches with bots.
 */
object BotBrain {

    fun stepBot(state: GameState): GameState? {
        if (state.winnerId != null) return null

        // 1. Respond to any pending trade targeted at a bot
        val incomingTrade = state.trades.firstOrNull { trade ->
            trade.status == TradeStatus.PENDING && state.playerById(trade.toPlayerId)?.isBot == true
        }
        if (incomingTrade != null) {
            val bot = state.playerById(incomingTrade.toPlayerId)!!
            val offeredValue = incomingTrade.offeredCash + incomingTrade.offeredTiles.sumOf { BoardCatalog.tile(it).price }
            val requestedValue = incomingTrade.requestedCash + incomingTrade.requestedTiles.sumOf { BoardCatalog.tile(it).price }
            val canAfford = bot.cash >= incomingTrade.requestedCash
            return if (canAfford && offeredValue >= (requestedValue * 0.9f).toInt()) {
                MonopolyEngine.acceptTrade(state, incomingTrade.id)
            } else {
                MonopolyEngine.declineTrade(state, incomingTrade.id)
            }
        }

        // 2. Auction turn if a bot is the current bidder
        if (state.turnPhase == TurnPhase.AUCTION) {
            val auction = state.activeAuction ?: return null
            val bidder = state.playerById(auction.currentBidderId) ?: return null
            if (!bidder.isBot) return null
            val tile = BoardCatalog.tile(auction.tileIndex)
            val nextBid = if (auction.currentBid == 0) 10 else auction.currentBid + 10
            val maxWilling = (tile.price * 0.85f).toInt().coerceAtMost(bidder.cash - 120)
            return if (nextBid <= maxWilling) {
                MonopolyEngine.placeAuctionBid(state, bidder.id, nextBid)
            } else {
                MonopolyEngine.passAuction(state, bidder.id)
            }
        }

        val current = state.currentPlayer ?: return null
        if (!current.isBot) return null

        return when (state.turnPhase) {
            TurnPhase.AWAITING_ROLL -> {
                if (current.isInJail) {
                    if (current.pardonCards > 0) {
                        MonopolyEngine.usePardonCard(state, current.id)
                    } else if (current.cash >= 250) {
                        MonopolyEngine.payJailBail(state, current.id)
                    } else {
                        MonopolyEngine.rollDice(state)
                    }
                } else {
                    MonopolyEngine.rollDice(state)
                }
            }
            TurnPhase.AWAITING_BUY_DECISION -> {
                val tile = BoardCatalog.tile(current.position)
                val keepReserve = 140
                if (current.cash - tile.price >= keepReserve || (current.cash >= tile.price && tile.price <= 140)) {
                    MonopolyEngine.buyCurrentProperty(state)
                } else {
                    MonopolyEngine.declineCurrentProperty(state)
                }
            }
            TurnPhase.DEBT_RESOLUTION -> {
                val debt = state.pendingDebt ?: return MonopolyEngine.endTurn(state)
                if (current.cash >= debt.amount) {
                    MonopolyEngine.payPendingDebt(state)
                } else {
                    // Try selling a house first
                    val sellable = state.properties.values
                        .firstOrNull { MonopolyEngine.canSellHouse(state, current.id, it.tileIndex) }
                    if (sellable != null) {
                        MonopolyEngine.sellHouse(state, current.id, sellable.tileIndex)
                    } else {
                        // Try mortgaging an unimproved property
                        val mortgageable = state.properties.values
                            .firstOrNull { MonopolyEngine.canMortgage(state, current.id, it.tileIndex) }
                        if (mortgageable != null) {
                            MonopolyEngine.mortgageProperty(state, current.id, mortgageable.tileIndex)
                        } else {
                            MonopolyEngine.declareBankruptcy(state, current.id)
                        }
                    }
                }
            }
            TurnPhase.TURN_COMPLETE -> {
                // Build a house if bot has a comfortable buffer
                val buildable = state.properties.values
                    .filter { MonopolyEngine.canBuildHouse(state, current.id, it.tileIndex) }
                    .maxByOrNull { BoardCatalog.tile(it.tileIndex).rent1House }
                if (buildable != null && current.cash - BoardCatalog.tile(buildable.tileIndex).houseCost >= 300) {
                    MonopolyEngine.buildHouse(state, current.id, buildable.tileIndex)
                } else {
                    // Unmortgage if wealthy
                    val unmortgageable = state.properties.values
                        .firstOrNull {
                            MonopolyEngine.canUnmortgage(state, current.id, it.tileIndex) &&
                                current.cash - BoardCatalog.tile(it.tileIndex).unmortgageCost >= 350
                        }
                    if (unmortgageable != null) {
                        MonopolyEngine.unmortgageProperty(state, current.id, unmortgageable.tileIndex)
                    } else {
                        MonopolyEngine.endTurn(state)
                    }
                }
            }
            TurnPhase.AUCTION, TurnPhase.GAME_OVER -> null
        }
    }
}
