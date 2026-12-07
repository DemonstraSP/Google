package com.example

import com.example.game.data.BoardCatalog
import com.example.game.engine.MonopolyEngine
import com.example.game.model.GameMode
import com.example.game.model.HouseRules
import com.example.game.model.PlayerSetupConfig
import com.example.game.model.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonopolyEngineTest {

    private fun twoPlayerSetup() = listOf(
        PlayerSetupConfig("p1", "James", 0),
        PlayerSetupConfig("p2", "Emily", 1)
    )

    @Test
    fun `board catalog has 40 distinct sequential tiles`() {
        assertEquals(40, BoardCatalog.tiles.size)
        BoardCatalog.tiles.forEachIndexed { idx, tile ->
            assertEquals(idx, tile.index)
        }
    }

    @Test
    fun `rolling dice and buying Salvador deducts cash and assigns owner`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(startingCash = 1500), GameMode.PASS_AND_PLAY)
        // Roll 1+0 isn't real dice, use 1+2=3 (Rio, $60)
        state = MonopolyEngine.rollDice(state, fixedD1 = 1, fixedD2 = 2)
        assertEquals(3, state.currentPlayer?.position)
        assertEquals(TurnPhase.AWAITING_BUY_DECISION, state.turnPhase)

        state = MonopolyEngine.buyCurrentProperty(state)
        assertEquals(1440, state.playerById("p1")?.cash)
        assertEquals("p1", state.properties[3]?.ownerId)
        assertEquals(TurnPhase.TURN_COMPLETE, state.turnPhase)
    }

    @Test
    fun `owning full color set doubles base rent and unlocks even building`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(doubleRentOnFullSet = true, evenBuildRule = true), GameMode.PASS_AND_PLAY)
        // Give p1 both Brazil cities (1 = Salvador, 3 = Rio)
        state = state.copy(
            properties = state.properties +
                (1 to state.properties[1]!!.copy(ownerId = "p1")) +
                (3 to state.properties[3]!!.copy(ownerId = "p1"))
        )
        assertEquals(4, MonopolyEngine.computeRent(state, 1, 7)) // 2 * 2
        assertTrue(MonopolyEngine.canBuildHouse(state, "p1", 1))

        state = MonopolyEngine.buildHouse(state, "p1", 1)
        assertEquals(1, state.properties[1]?.houses)
        // Even-build rule: cannot build #2 on tile 1 while tile 3 has 0
        assertFalse(MonopolyEngine.canBuildHouse(state, "p1", 1))
        assertTrue(MonopolyEngine.canBuildHouse(state, "p1", 3))
    }

    @Test
    fun `declining property triggers auction and awards property to highest bidder`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(auctionUnbought = true), GameMode.PASS_AND_PLAY)
        state = MonopolyEngine.rollDice(state, fixedD1 = 1, fixedD2 = 2) // lands on Rio (3)
        state = MonopolyEngine.declineCurrentProperty(state)
        assertEquals(TurnPhase.AUCTION, state.turnPhase)
        assertNotNull(state.activeAuction)

        val firstBidder = state.activeAuction!!.currentBidderId!!
        state = MonopolyEngine.placeAuctionBid(state, firstBidder, 40)
        val secondBidder = state.activeAuction!!.currentBidderId!!
        state = MonopolyEngine.passAuction(state, secondBidder)

        assertNull(state.activeAuction)
        assertEquals(firstBidder, state.properties[3]?.ownerId)
        assertEquals(1460, state.playerById(firstBidder)?.cash)
    }

    @Test
    fun `accepting player trade swaps properties and cash atomically`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(), GameMode.PASS_AND_PLAY)
        state = state.copy(
            properties = state.properties +
                (1 to state.properties[1]!!.copy(ownerId = "p1")) +
                (6 to state.properties[6]!!.copy(ownerId = "p2"))
        )
        state = MonopolyEngine.proposeTrade(
            state = state,
            fromPlayerId = "p1",
            toPlayerId = "p2",
            offeredTiles = listOf(1),
            requestedTiles = listOf(6),
            offeredCash = 50,
            requestedCash = 0
        )
        val tradeId = state.trades.first().id
        state = MonopolyEngine.acceptTrade(state, tradeId)

        assertEquals("p2", state.properties[1]?.ownerId)
        assertEquals("p1", state.properties[6]?.ownerId)
        assertEquals(1450, state.playerById("p1")?.cash)
        assertEquals(1550, state.playerById("p2")?.cash)
    }

    @Test
    fun `three consecutive doubles sends player straight to prison`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(auctionUnbought = false), GameMode.PASS_AND_PLAY)
        // Double 1 -> tile 6 (Tel Aviv), pass buy
        state = MonopolyEngine.rollDice(state, fixedD1 = 3, fixedD2 = 3)
        state = MonopolyEngine.declineCurrentProperty(state)
        assertEquals(TurnPhase.AWAITING_ROLL, state.turnPhase)

        // Double 2 -> tile 12 (Electric Co), pass buy
        state = MonopolyEngine.rollDice(state, fixedD1 = 3, fixedD2 = 3)
        state = MonopolyEngine.declineCurrentProperty(state)
        assertEquals(TurnPhase.AWAITING_ROLL, state.turnPhase)

        // Double 3 -> Straight to Prison!
        state = MonopolyEngine.rollDice(state, fixedD1 = 2, fixedD2 = 2)
        assertTrue(state.playerById("p1")!!.isInJail)
        assertEquals(BoardCatalog.TILE_PRISON, state.playerById("p1")!!.position)
        assertEquals(TurnPhase.TURN_COMPLETE, state.turnPhase)
    }

    @Test
    fun `declaring bankruptcy in 2-player match crowns survivor winner`() {
        var state = MonopolyEngine.createNewGame(twoPlayerSetup(), HouseRules(), GameMode.PASS_AND_PLAY)
        state = MonopolyEngine.declareBankruptcy(state, "p1")
        assertEquals(TurnPhase.GAME_OVER, state.turnPhase)
        assertEquals("p2", state.winnerId)
    }
}
