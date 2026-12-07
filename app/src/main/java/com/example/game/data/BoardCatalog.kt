package com.example.game.data

import com.example.game.model.BoardTile
import com.example.game.model.ColorGroup
import com.example.game.model.DeckType
import com.example.game.model.TileType

sealed class CardEffect {
    data class GainCash(val amount: Int) : CardEffect()
    data class PayBank(val amount: Int) : CardEffect()
    data class MoveToTile(val targetIndex: Int, val collectGoIfPassed: Boolean = true) : CardEffect()
    data class MoveRelative(val delta: Int) : CardEffect()
    data object MoveNearestAirport : CardEffect()
    data object GoToPrison : CardEffect()
    data object GetPardonCard : CardEffect()
    data class CollectFromEachPlayer(val amount: Int) : CardEffect()
    data class PayEachPlayer(val amount: Int) : CardEffect()
    data class StreetRepairs(val perHouse: Int, val perHotel: Int) : CardEffect()
}

data class ChanceCard(
    val deck: DeckType,
    val title: String,
    val description: String,
    val effect: CardEffect
)

object BoardCatalog {

    const val TILE_START = 0
    const val TILE_PRISON = 10
    const val TILE_VACATION = 20
    const val TILE_GO_TO_PRISON = 30
    const val GO_SALARY = 200
    const val JAIL_BAIL = 50

    /**
     * Complete 40-tile world-cities board modeled after the Richup.io layout
     * (clockwise starting at Top-Left corner: START = 0).
     */
    val tiles: List<BoardTile> = listOf(
        // Top Row: Left -> Right (0..10)
        BoardTile(0, "START", "GO", "", TileType.START),
        BoardTile(1, "Salvador", "Salvador", "BR", TileType.CITY, ColorGroup.BRAZIL, 60, 50, 2, 10, 30, 90, 160, 250),
        BoardTile(2, "Treasure", "Treasure", "", TileType.TREASURE),
        BoardTile(3, "Rio", "Rio", "BR", TileType.CITY, ColorGroup.BRAZIL, 60, 50, 4, 20, 60, 180, 320, 450),
        BoardTile(4, "Income Tax", "Tax 10%", "", TileType.TAX, taxAmount = 200, isPercentTax = true),
        BoardTile(5, "TLV Airport", "TLV Air", "AIR", TileType.AIRPORT, ColorGroup.AIRPORT, 200),
        BoardTile(6, "Tel Aviv", "Tel Aviv", "IL", TileType.CITY, ColorGroup.ISRAEL, 100, 50, 6, 30, 90, 270, 400, 550),
        BoardTile(7, "Surprise", "Surprise", "", TileType.SURPRISE),
        BoardTile(8, "Haifa", "Haifa", "IL", TileType.CITY, ColorGroup.ISRAEL, 100, 50, 6, 30, 90, 270, 400, 550),
        BoardTile(9, "Jerusalem", "Jerusalem", "IL", TileType.CITY, ColorGroup.ISRAEL, 120, 50, 8, 40, 100, 300, 450, 600),
        BoardTile(10, "Prison", "Prison", "", TileType.PRISON),

        // Right Column: Top -> Bottom (11..20)
        BoardTile(11, "Venice", "Venice", "IT", TileType.CITY, ColorGroup.ITALY, 140, 100, 10, 50, 150, 450, 625, 750),
        BoardTile(12, "Electric Co", "Electric", "EL", TileType.UTILITY, ColorGroup.UTILITY, 150),
        BoardTile(13, "Milan", "Milan", "IT", TileType.CITY, ColorGroup.ITALY, 140, 100, 10, 50, 150, 450, 625, 750),
        BoardTile(14, "Rome", "Rome", "IT", TileType.CITY, ColorGroup.ITALY, 160, 100, 12, 60, 180, 500, 700, 900),
        BoardTile(15, "MUC Airport", "MUC Air", "AIR", TileType.AIRPORT, ColorGroup.AIRPORT, 200),
        BoardTile(16, "Frankfurt", "Frankfurt", "DE", TileType.CITY, ColorGroup.GERMANY, 180, 100, 14, 70, 200, 550, 750, 950),
        BoardTile(17, "Treasure", "Treasure", "", TileType.TREASURE),
        BoardTile(18, "Munich", "Munich", "DE", TileType.CITY, ColorGroup.GERMANY, 180, 100, 14, 70, 200, 550, 750, 950),
        BoardTile(19, "Berlin", "Berlin", "DE", TileType.CITY, ColorGroup.GERMANY, 200, 100, 16, 80, 220, 600, 800, 1000),
        BoardTile(20, "Vacation", "Vacation", "", TileType.VACATION),

        // Bottom Row: Right -> Left (21..30)
        BoardTile(21, "Shenzhen", "Shenzhen", "CN", TileType.CITY, ColorGroup.CHINA, 220, 150, 18, 90, 250, 700, 875, 1050),
        BoardTile(22, "Surprise", "Surprise", "", TileType.SURPRISE),
        BoardTile(23, "Beijing", "Beijing", "CN", TileType.CITY, ColorGroup.CHINA, 220, 150, 18, 90, 250, 700, 875, 1050),
        BoardTile(24, "Shanghai", "Shanghai", "CN", TileType.CITY, ColorGroup.CHINA, 240, 150, 20, 100, 300, 750, 925, 1100),
        BoardTile(25, "CDG Airport", "CDG Air", "AIR", TileType.AIRPORT, ColorGroup.AIRPORT, 200),
        BoardTile(26, "Lyon", "Lyon", "FR", TileType.CITY, ColorGroup.FRANCE, 260, 150, 22, 110, 330, 800, 975, 1150),
        BoardTile(27, "Toulouse", "Toulouse", "FR", TileType.CITY, ColorGroup.FRANCE, 260, 150, 22, 110, 330, 800, 975, 1150),
        BoardTile(28, "Water Co", "Water", "WA", TileType.UTILITY, ColorGroup.UTILITY, 150),
        BoardTile(29, "Paris", "Paris", "FR", TileType.CITY, ColorGroup.FRANCE, 280, 150, 24, 120, 360, 850, 1025, 1200),
        BoardTile(30, "Go to Prison", "Prison!", "", TileType.GO_TO_PRISON),

        // Left Column: Bottom -> Top (31..39)
        BoardTile(31, "Liverpool", "Liverpool", "GB", TileType.CITY, ColorGroup.UK, 300, 200, 26, 130, 390, 900, 1100, 1275),
        BoardTile(32, "Manchester", "Manch.", "GB", TileType.CITY, ColorGroup.UK, 300, 200, 26, 130, 390, 900, 1100, 1275),
        BoardTile(33, "Treasure", "Treasure", "", TileType.TREASURE),
        BoardTile(34, "London", "London", "GB", TileType.CITY, ColorGroup.UK, 320, 200, 28, 150, 450, 1000, 1200, 1400),
        BoardTile(35, "JFK Airport", "JFK Air", "AIR", TileType.AIRPORT, ColorGroup.AIRPORT, 200),
        BoardTile(36, "Surprise", "Surprise", "", TileType.SURPRISE),
        BoardTile(37, "San Francisco", "San Fran", "US", TileType.CITY, ColorGroup.USA, 350, 200, 35, 175, 500, 1100, 1300, 1500),
        BoardTile(38, "Luxury Tax", "Lux $75", "", TileType.TAX, taxAmount = 75, isPercentTax = false),
        BoardTile(39, "New York", "New York", "US", TileType.CITY, ColorGroup.USA, 400, 200, 50, 200, 600, 1400, 1700, 2000)
    )

    fun tile(index: Int): BoardTile = tiles[index.floorMod(40)]

    fun tilesInGroup(group: ColorGroup): List<BoardTile> = tiles.filter { it.group == group }

    val surpriseCards: List<ChanceCard> = listOf(
        ChanceCard(DeckType.SURPRISE, "Flight to START", "Advance straight to START and collect $200.", CardEffect.MoveToTile(0, true)),
        ChanceCard(DeckType.SURPRISE, "Weekend in Venice", "Advance to Venice. Collect $200 if you pass START.", CardEffect.MoveToTile(11, true)),
        ChanceCard(DeckType.SURPRISE, "Empire State Visit", "Take a private jet directly to New York.", CardEffect.MoveToTile(39, true)),
        ChanceCard(DeckType.SURPRISE, "Shanghai Express", "Advance to Shanghai. Collect $200 if you pass START.", CardEffect.MoveToTile(24, true)),
        ChanceCard(DeckType.SURPRISE, "Next Departure", "Advance to the nearest Airport.", CardEffect.MoveNearestAirport),
        ChanceCard(DeckType.SURPRISE, "Traffic Detour", "Go back 3 spaces.", CardEffect.MoveRelative(-3)),
        ChanceCard(DeckType.SURPRISE, "Tech IPO Dividend", "Your startup pays out a dividend of $150!", CardEffect.GainCash(150)),
        ChanceCard(DeckType.SURPRISE, "Bank Interest Bonus", "Bank pays you a quarterly bonus of $50.", CardEffect.GainCash(50)),
        ChanceCard(DeckType.SURPRISE, "Speeding Ticket", "Pay a traffic fine of $25.", CardEffect.PayBank(25)),
        ChanceCard(DeckType.SURPRISE, "Board Chairman", "You were elected chairman. Pay each player $50.", CardEffect.PayEachPlayer(50)),
        ChanceCard(DeckType.SURPRISE, "City Renovations", "Make general repairs: $25 per house, $100 per hotel.", CardEffect.StreetRepairs(25, 100)),
        ChanceCard(DeckType.SURPRISE, "VIP Pardon", "Keep this Pardon Card to leave Prison for free!", CardEffect.GetPardonCard),
        ChanceCard(DeckType.SURPRISE, "Customs Detention", "Go directly to Prison. Do not pass START.", CardEffect.GoToPrison),
        ChanceCard(DeckType.SURPRISE, "Parisian Soirée", "Advance to Paris. Collect $200 if you pass START.", CardEffect.MoveToTile(29, true))
    )

    val treasureCards: List<ChanceCard> = listOf(
        ChanceCard(DeckType.TREASURE, "Golden Chest", "Bank error in your favor! Collect $200.", CardEffect.GainCash(200)),
        ChanceCard(DeckType.TREASURE, "Property Tax Refund", "Receive a city tax rebate of $100.", CardEffect.GainCash(100)),
        ChanceCard(DeckType.TREASURE, "Stock Sale Windfall", "From sale of shares you collect $75.", CardEffect.GainCash(75)),
        ChanceCard(DeckType.TREASURE, "Architecture Award", "You won Best Skyline Design! Collect $50.", CardEffect.GainCash(50)),
        ChanceCard(DeckType.TREASURE, "Birthday Gala", "It's your birthday! Collect $25 from every player.", CardEffect.CollectFromEachPlayer(25)),
        ChanceCard(DeckType.TREASURE, "Hospital Bill", "Pay medical clinic fees of $100.", CardEffect.PayBank(100)),
        ChanceCard(DeckType.TREASURE, "Consulting Fee", "Pay legal advisory fee of $50.", CardEffect.PayBank(50)),
        ChanceCard(DeckType.TREASURE, "Street Assessment", "Pay $40 per house and $115 per hotel.", CardEffect.StreetRepairs(40, 115)),
        ChanceCard(DeckType.TREASURE, "Advance to START", "Rush to START and collect $200.", CardEffect.MoveToTile(0, true)),
        ChanceCard(DeckType.TREASURE, "Royal Pardon", "Keep this Pardon Card to leave Prison for free!", CardEffect.GetPardonCard),
        ChanceCard(DeckType.TREASURE, "Audit Trouble", "Go directly to Prison. Do not collect $200.", CardEffect.GoToPrison),
        ChanceCard(DeckType.TREASURE, "Tourism Boom", "Vacationers flood your hotels! Collect $120.", CardEffect.GainCash(120)),
        ChanceCard(DeckType.TREASURE, "Insurance Maturity", "Your investment fund matures. Collect $100.", CardEffect.GainCash(100)),
        ChanceCard(DeckType.TREASURE, "Charity Gala", "Donate $50 to the global city fund.", CardEffect.PayBank(50))
    )

    private fun Int.floorMod(m: Int): Int = ((this % m) + m) % m
}
