package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddHome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.data.BoardCatalog
import com.example.game.engine.MonopolyEngine
import com.example.game.model.AuctionState
import com.example.game.model.CardEvent
import com.example.game.model.DeckType
import com.example.game.model.GameState
import com.example.game.model.TileType
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.CashMint
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightTileBorder
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SurprisePink
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.groupColor
import com.example.ui.theme.playerColor

@Composable
fun PropertyDeedDialog(
    tileIndex: Int,
    gameState: GameState,
    activeControlPlayerId: String?,
    onDismiss: () -> Unit,
    onBuildHouse: (Int) -> Unit,
    onSellHouse: (Int) -> Unit,
    onMortgage: (Int) -> Unit,
    onUnmortgage: (Int) -> Unit
) {
    val tile = BoardCatalog.tile(tileIndex)
    val prop = gameState.properties[tileIndex]
    val owner = gameState.playerById(prop?.ownerId)
    val isOwnedByMe = activeControlPlayerId != null && prop?.ownerId == activeControlPlayerId
    val accent = groupColor(tile.group)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                            CountryFlagBadge(tile.countryCode, size = 28.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tile.shortName.take(2), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                        Column {
                            Text(tile.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(tile.group.displayName, style = MaterialTheme.typography.bodySmall, color = accent)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (tile.isOwnable) {
                    // Owner status pill
                    Surface(
                        color = MidnightSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (owner != null) "Owned by ${owner.name}" else "Available to buy",
                                color = if (owner != null) playerColor(owner.colorId) else CashMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "$${tile.price}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Rent schedule
                    when (tile.type) {
                        TileType.CITY -> {
                            DeedRow("Base Rent", "$${tile.rentBase}", highlighted = prop?.houses == 0)
                            if (gameState.rules.doubleRentOnFullSet) {
                                DeedRow("Full Set Rent", "$${tile.rentBase * 2}")
                            }
                            DeedRow("1 House", "$${tile.rent1House}", highlighted = prop?.houses == 1)
                            DeedRow("2 Houses", "$${tile.rent2Houses}", highlighted = prop?.houses == 2)
                            DeedRow("3 Houses", "$${tile.rent3Houses}", highlighted = prop?.houses == 3)
                            DeedRow("4 Houses", "$${tile.rent4Houses}", highlighted = prop?.houses == 4)
                            DeedRow("Hotel", "$${tile.rentHotel}", highlighted = (prop?.houses ?: 0) >= 5)
                            HorizontalDivider(color = MidnightTileBorder, modifier = Modifier.padding(vertical = 8.dp))
                            DeedRow("Build House Cost", "$${tile.houseCost}")
                            DeedRow("Mortgage Value", "$${tile.mortgageValue}")
                        }
                        TileType.AIRPORT -> {
                            DeedRow("1 Airport Owned", "$25")
                            DeedRow("2 Airports Owned", "$50")
                            DeedRow("3 Airports Owned", "$100")
                            DeedRow("4 Airports Owned", "$200")
                            HorizontalDivider(color = MidnightTileBorder, modifier = Modifier.padding(vertical = 8.dp))
                            DeedRow("Mortgage Value", "$${tile.mortgageValue}")
                        }
                        TileType.UTILITY -> {
                            DeedRow("1 Utility Owned", "4× Dice Roll")
                            DeedRow("2 Utilities Owned", "10× Dice Roll")
                            HorizontalDivider(color = MidnightTileBorder, modifier = Modifier.padding(vertical = 8.dp))
                            DeedRow("Mortgage Value", "$${tile.mortgageValue}")
                        }
                        else -> Unit
                    }

                    // Owner Management Controls
                    if (isOwnedByMe && activeControlPlayerId != null) {
                        Spacer(Modifier.height(14.dp))
                        val canBuild = MonopolyEngine.canBuildHouse(gameState, activeControlPlayerId, tileIndex)
                        val canSell = MonopolyEngine.canSellHouse(gameState, activeControlPlayerId, tileIndex)
                        val canMortgage = MonopolyEngine.canMortgage(gameState, activeControlPlayerId, tileIndex)
                        val canUnmortgage = MonopolyEngine.canUnmortgage(gameState, activeControlPlayerId, tileIndex)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (tile.type == TileType.CITY) {
                                Button(
                                    onClick = { onBuildHouse(tileIndex) },
                                    enabled = canBuild,
                                    colors = ButtonDefaults.buttonColors(containerColor = CashMint, contentColor = Color(0xFF092213)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f).testTag("deed_build_button")
                                ) {
                                    Icon(Icons.Rounded.AddHome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if ((prop?.houses ?: 0) == 4) "Hotel" else "Build", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onSellHouse(tileIndex) },
                                    enabled = canSell,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f).testTag("deed_sell_button")
                                ) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sell", fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        if (prop?.isMortgaged == true) {
                            Button(
                                onClick = { onUnmortgage(tileIndex) },
                                enabled = canUnmortgage,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("deed_unmortgage_button")
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Redeem for $${tile.unmortgageCost}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onMortgage(tileIndex) },
                                enabled = canMortgage,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("deed_mortgage_button")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = TreasureAmber)
                                Spacer(Modifier.width(6.dp))
                                Text("Mortgage (+$${tile.mortgageValue})", fontSize = 13.sp, color = TreasureAmber)
                            }
                        }
                    }
                } else {
                    Text(
                        text = when (tile.type) {
                            TileType.START -> "Pass or land on START to collect $${BoardCatalog.GO_SALARY}."
                            TileType.PRISON -> "Just visiting is free. If detained, roll doubles, pay $50 bail, or use a Pardon Card."
                            TileType.VACATION -> if (gameState.rules.vacationCashPot) "Current Vacation Cash Pot: $${gameState.vacationPot}. Land here to claim it!" else "Take a breather — no rent or taxes here."
                            TileType.GO_TO_PRISON -> "Sent immediately to Prison without collecting $200."
                            TileType.TAX -> if (tile.isPercentTax) "Pay 10% of your cash (up to $200) to the city treasury." else "Pay $${tile.taxAmount} luxury assessment."
                            TileType.SURPRISE -> "Draw a Surprise card for unexpected flights, bonuses, or twists!"
                            TileType.TREASURE -> "Open a Treasure chest for windfalls, rebates, or assessments."
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DeedRow(label: String, value: String, highlighted: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (highlighted) ElectricViolet.copy(alpha = 0.2f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = if (highlighted) TextPrimary else TextSecondary)
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (highlighted) GoldCrown else TextPrimary
        )
    }
}

@Composable
fun TradeCreatorDialog(
    gameState: GameState,
    fromPlayerId: String,
    onDismiss: () -> Unit,
    onSubmitTrade: (toPlayerId: String, offeredTiles: List<Int>, requestedTiles: List<Int>, offeredCash: Int, requestedCash: Int) -> Unit
) {
    val fromPlayer = gameState.playerById(fromPlayerId) ?: return
    val partners = gameState.players.filter { !it.isBankrupt && it.id != fromPlayerId }
    if (partners.isEmpty()) return

    var selectedPartnerId by remember { mutableStateOf(partners.first().id) }
    val partner = partners.firstOrNull { it.id == selectedPartnerId } ?: partners.first()

    val offeredTiles = remember { mutableStateListOf<Int>() }
    val requestedTiles = remember(selectedPartnerId) { mutableStateListOf<Int>() }
    var offeredCash by remember { mutableIntStateOf(0) }
    var requestedCash by remember(selectedPartnerId) { mutableIntStateOf(0) }

    val myTradableProps = gameState.properties.values.filter {
        it.ownerId == fromPlayerId && !MonopolyEngine.groupHasHouses(gameState, BoardCatalog.tile(it.tileIndex).group)
    }
    val partnerTradableProps = gameState.properties.values.filter {
        it.ownerId == partner.id && !MonopolyEngine.groupHasHouses(gameState, BoardCatalog.tile(it.tileIndex).group)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ElectricViolet)
                        Text("Propose Trade", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                // Partner picker
                Text("Trade with", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(partners) { p ->
                        FilterChip(
                            selected = p.id == partner.id,
                            onClick = { selectedPartnerId = p.id },
                            label = { Text("${p.name} ($${p.cash})", fontSize = 12.sp) },
                            leadingIcon = { PlayerAvatarToken(p.colorId, size = 18.dp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet.copy(alpha = 0.3f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // You Offer
                    item {
                        TradeSideSection(
                            title = "You Give (${fromPlayer.name})",
                            maxCash = fromPlayer.cash,
                            cash = offeredCash,
                            onCashChange = { offeredCash = it },
                            tradableTileIndices = myTradableProps.map { it.tileIndex },
                            selectedTiles = offeredTiles,
                            accent = CashMint
                        )
                    }
                    // You Request
                    item {
                        TradeSideSection(
                            title = "You Receive (${partner.name})",
                            maxCash = partner.cash,
                            cash = requestedCash,
                            onCashChange = { requestedCash = it },
                            tradableTileIndices = partnerTradableProps.map { it.tileIndex },
                            selectedTiles = requestedTiles,
                            accent = GoldCrown
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                val isValid = offeredTiles.isNotEmpty() || requestedTiles.isNotEmpty() || offeredCash > 0 || requestedCash > 0
                Button(
                    onClick = {
                        onSubmitTrade(partner.id, offeredTiles.toList(), requestedTiles.toList(), offeredCash, requestedCash)
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("submit_trade_button")
                ) {
                    Text("Send Trade Offer", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TradeSideSection(
    title: String,
    maxCash: Int,
    cash: Int,
    onCashChange: (Int) -> Unit,
    tradableTileIndices: List<Int>,
    selectedTiles: MutableList<Int>,
    accent: Color
) {
    Surface(
        color = MidnightSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                Text(
                    "$$cash",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    fontSize = 13.sp
                )
            }
            if (maxCash > 0) {
                Slider(
                    value = cash.toFloat(),
                    onValueChange = { onCashChange((it.toInt() / 10) * 10) },
                    valueRange = 0f..maxCash.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )
            }
            if (tradableTileIndices.isEmpty()) {
                Text("No unimproved properties to trade", fontSize = 11.sp, color = TextMuted)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tradableTileIndices) { idx ->
                        val tile = BoardCatalog.tile(idx)
                        val selected = idx in selectedTiles
                        Surface(
                            color = if (selected) accent.copy(alpha = 0.25f) else MidnightSurface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) accent else MidnightTileBorder),
                            modifier = Modifier.clickable {
                                if (selected) selectedTiles.remove(idx) else selectedTiles.add(idx)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                                    CountryFlagBadge(tile.countryCode, size = 14.dp)
                                }
                                Text(tile.shortName, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuctionModal(
    auction: AuctionState,
    gameState: GameState,
    localPlayerId: String?,
    onBid: (String, Int) -> Unit,
    onPass: (String) -> Unit
) {
    val tile = BoardCatalog.tile(auction.tileIndex)
    val bidder = gameState.playerById(auction.currentBidderId)
    val leader = gameState.playerById(auction.highestBidderId)
    val canAct = bidder != null && !bidder.isBot && (localPlayerId == null || bidder.id == localPlayerId)
    val minBid = if (auction.currentBid == 0) 10 else auction.currentBid + 10

    Dialog(onDismissRequest = {}) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, GoldCrown.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = GoldCrown, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(6.dp))
                Text("LIVE AUCTION", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = GoldCrown, fontSize = 13.sp)
                Text(tile.name, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("List Price: $${tile.price}", fontSize = 12.sp, color = TextSecondary)

                Spacer(Modifier.height(14.dp))
                Surface(
                    color = MidnightSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Current Top Bid", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            text = if (auction.currentBid > 0) "$${auction.currentBid}" else "No bids yet",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            color = CashMint
                        )
                        if (leader != null) {
                            Text("Held by ${leader.name}", fontSize = 12.sp, color = playerColor(leader.colorId), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                if (bidder != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlayerAvatarToken(bidder.colorId, size = 24.dp, isActive = true)
                        Text("${bidder.name}'s Bid (Cash: $${bidder.cash})", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))
                if (canAct && bidder != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(minBid, minBid + 40, minBid + 90).forEach { bidVal ->
                            Button(
                                onClick = { onBid(bidder.id, bidVal) },
                                enabled = bidder.cash >= bidVal,
                                colors = ButtonDefaults.buttonColors(containerColor = ActionCobalt),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("$$bidVal", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onPass(bidder.id) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auction_pass_button")
                    ) {
                        Text("Drop Out", color = DangerCoral, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text("Waiting for ${bidder?.name ?: "bidder"}...", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ChanceCardModal(
    event: CardEvent,
    playerName: String,
    onDismiss: () -> Unit
) {
    val isSurprise = event.deckType == DeckType.SURPRISE
    val accent = if (isSurprise) SurprisePink else TreasureAmber

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSurprise) Icons.Rounded.QuestionMark else Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isSurprise) "SURPRISE CARD" else "TREASURE CHEST",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = 12.sp,
                    color = accent
                )
                Spacer(Modifier.height(6.dp))
                Text(event.title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(event.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("Drawn by $playerName", fontSize = 11.sp, color = TextMuted)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF120F1F)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("dismiss_card_button")
                ) {
                    Text("Got It", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun PassDeviceCurtainDialog(
    playerName: String,
    colorId: Int,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            color = MidnightCanvas,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, playerColor(colorId)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerAvatarToken(colorId = colorId, size = 64.dp, isActive = true)
                Spacer(Modifier.height(14.dp))
                Text("Pass the Device", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text("$playerName's Turn", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pass_device_ready_button")
                ) {
                    Text("I'm Ready", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun VictoryDialog(
    gameState: GameState,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    val winner = gameState.playerById(gameState.winnerId)
    val ranked = gameState.players.sortedByDescending { MonopolyEngine.calculateNetWorth(gameState, it.id) }

    Dialog(onDismissRequest = {}) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, GoldCrown),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldCrown, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text("WORLD TYCOON!", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = GoldCrown, fontSize = 14.sp)
                Text(winner?.name ?: "Champion", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
                Spacer(Modifier.height(14.dp))

                ranked.forEachIndexed { idx, p ->
                    val worth = MonopolyEngine.calculateNetWorth(gameState, p.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("#${idx + 1}", fontFamily = JetBrainsMonoFontFamily, color = if (idx == 0) GoldCrown else TextMuted, fontWeight = FontWeight.Bold)
                            PlayerAvatarToken(p.colorId, size = 22.dp, isBankrupt = p.isBankrupt)
                            Text(p.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = if (p.isBankrupt) "Bankrupt" else "$$worth",
                            fontFamily = JetBrainsMonoFontFamily,
                            color = if (p.isBankrupt) DangerCoral else CashMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onMainMenu,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Home")
                    }
                    Button(
                        onClick = onPlayAgain,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
