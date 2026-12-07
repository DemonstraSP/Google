package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.BoardCatalog
import com.example.game.model.GameMode
import com.example.game.model.GameState
import com.example.game.model.PlayerState
import com.example.game.model.TileType
import com.example.game.model.TradeOffer
import com.example.game.model.TradeStatus
import com.example.game.model.TurnPhase
import com.example.game.ui.RichRollUiState
import com.example.ui.components.AuctionModal
import com.example.ui.components.ChanceCardModal
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.MonopolyBoard
import com.example.ui.components.PassDeviceCurtainDialog
import com.example.ui.components.PlayerAvatarToken
import com.example.ui.components.PropertyDeedDialog
import com.example.ui.components.TradeCreatorDialog
import com.example.ui.components.VictoryDialog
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.playerColor

@Composable
fun GameBoardScreen(
    uiState: RichRollUiState,
    onExitToHome: () -> Unit,
    onPlayAgain: () -> Unit,
    onSelectTile: (Int?) -> Unit,
    onRollDice: () -> Unit,
    onBuyProperty: () -> Unit,
    onDeclineProperty: () -> Unit,
    onEndTurn: () -> Unit,
    onPayBail: () -> Unit,
    onUsePardon: () -> Unit,
    onBuildHouse: (Int) -> Unit,
    onSellHouse: (Int) -> Unit,
    onMortgage: (Int) -> Unit,
    onUnmortgage: (Int) -> Unit,
    onAuctionBid: (String, Int) -> Unit,
    onAuctionPass: (String) -> Unit,
    onOpenTradeCreator: (Boolean) -> Unit,
    onSubmitTrade: (String, List<Int>, List<Int>, Int, Int) -> Unit,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit,
    onCancelTrade: (String) -> Unit,
    onPayDebt: () -> Unit,
    onDeclareBankrupt: () -> Unit,
    onConfirmPassDevice: () -> Unit,
    onDismissCard: () -> Unit,
    onSendChat: (String) -> Unit
) {
    val gameState = uiState.gameState ?: return
    var showExitConfirm by remember { mutableStateOf(false) }
    var showBankruptConfirm by remember { mutableStateOf(false) }

    BackHandler { showExitConfirm = true }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isWideLayout = maxWidth >= 760.dp

        if (isWideLayout) {
            // Canonical Richup.io 3-column tablet / landscape tabletop layout
            ExpandedTabletopLayout(
                uiState = uiState,
                gameState = gameState,
                onRequestExit = { showExitConfirm = true },
                onRequestBankrupt = { showBankruptConfirm = true },
                onSelectTile = onSelectTile,
                onRollDice = onRollDice,
                onBuyProperty = onBuyProperty,
                onDeclineProperty = onDeclineProperty,
                onEndTurn = onEndTurn,
                onPayBail = onPayBail,
                onUsePardon = onUsePardon,
                onOpenTradeCreator = { onOpenTradeCreator(true) },
                onAcceptTrade = onAcceptTrade,
                onDeclineTrade = onDeclineTrade,
                onCancelTrade = onCancelTrade,
                onPayDebt = onPayDebt,
                onSendChat = onSendChat
            )
        } else {
            // Compact portrait phone layout: Top HUD + Full-Width Square Board + Bottom Interactive Deck
            CompactPhoneGameLayout(
                uiState = uiState,
                gameState = gameState,
                onRequestExit = { showExitConfirm = true },
                onRequestBankrupt = { showBankruptConfirm = true },
                onSelectTile = onSelectTile,
                onRollDice = onRollDice,
                onBuyProperty = onBuyProperty,
                onDeclineProperty = onDeclineProperty,
                onEndTurn = onEndTurn,
                onPayBail = onPayBail,
                onUsePardon = onUsePardon,
                onOpenTradeCreator = { onOpenTradeCreator(true) },
                onAcceptTrade = onAcceptTrade,
                onDeclineTrade = onDeclineTrade,
                onCancelTrade = onCancelTrade,
                onPayDebt = onPayDebt,
                onSendChat = onSendChat
            )
        }
    }

    // Interactive Modals
    uiState.selectedTileIndex?.let { idx ->
        PropertyDeedDialog(
            tileIndex = idx,
            gameState = gameState,
            activeControlPlayerId = uiState.activeControlPlayerId,
            onDismiss = { onSelectTile(null) },
            onBuildHouse = onBuildHouse,
            onSellHouse = onSellHouse,
            onMortgage = onMortgage,
            onUnmortgage = onUnmortgage
        )
    }

    if (uiState.showTradeCreator) {
        val actor = uiState.activeControlPlayerId
        if (actor != null) {
            TradeCreatorDialog(
                gameState = gameState,
                fromPlayerId = actor,
                onDismiss = { onOpenTradeCreator(false) },
                onSubmitTrade = onSubmitTrade
            )
        }
    }

    if (gameState.turnPhase == TurnPhase.AUCTION && gameState.activeAuction != null) {
        AuctionModal(
            auction = gameState.activeAuction,
            gameState = gameState,
            localPlayerId = if (gameState.mode == GameMode.LOCAL_WIFI) uiState.localPlayerId else null,
            onBid = onAuctionBid,
            onPass = onAuctionPass
        )
    }

    gameState.lastCardEvent?.let { cardEvent ->
        val drawerName = gameState.playerById(cardEvent.playerId)?.name ?: "Player"
        ChanceCardModal(
            event = cardEvent,
            playerName = drawerName,
            onDismiss = onDismissCard
        )
    }

    if (gameState.awaitingPassConfirm && gameState.currentPlayer != null) {
        val p = gameState.currentPlayer!!
        PassDeviceCurtainDialog(
            playerName = p.name,
            colorId = p.colorId,
            onConfirm = onConfirmPassDevice
        )
    }

    if (gameState.turnPhase == TurnPhase.GAME_OVER && gameState.winnerId != null) {
        VictoryDialog(
            gameState = gameState,
            onPlayAgain = onPlayAgain,
            onMainMenu = onExitToHome
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MidnightSurface,
            title = { Text("Leave Table?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (gameState.mode == GameMode.PASS_AND_PLAY) {
                        "Your offline match is automatically saved so you can resume anytime."
                    } else {
                        "Leaving will disconnect you from the local Wi-Fi table."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitToHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral)
                ) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Stay") }
            }
        )
    }

    if (showBankruptConfirm) {
        val actor = gameState.playerById(uiState.activeControlPlayerId)
        AlertDialog(
            onDismissRequest = { showBankruptConfirm = false },
            containerColor = MidnightSurface,
            title = { Text("Declare Bankruptcy?", color = DangerCoral, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "${actor?.name ?: "You"} will forfeit all remaining properties and cash and exit this match.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBankruptConfirm = false
                        onDeclareBankrupt()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral)
                ) { Text("Confirm Bankrupt") }
            },
            dismissButton = {
                TextButton(onClick = { showBankruptConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CompactPhoneGameLayout(
    uiState: RichRollUiState,
    gameState: GameState,
    onRequestExit: () -> Unit,
    onRequestBankrupt: () -> Unit,
    onSelectTile: (Int?) -> Unit,
    onRollDice: () -> Unit,
    onBuyProperty: () -> Unit,
    onDeclineProperty: () -> Unit,
    onEndTurn: () -> Unit,
    onPayBail: () -> Unit,
    onUsePardon: () -> Unit,
    onOpenTradeCreator: () -> Unit,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit,
    onCancelTrade: (String) -> Unit,
    onPayDebt: () -> Unit,
    onSendChat: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val pendingTradesCount = gameState.trades.count { it.status == TradeStatus.PENDING }
    val leaderId = gameState.players.filter { !it.isBankrupt }.maxByOrNull { it.cash }?.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top HUD Header: Back, Mode pill, Turn badge, Bankrupt button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier.size(40.dp).testTag("game_exit_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave", tint = TextPrimary)
                }
                Text(
                    text = "RICHROLL",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                if (gameState.mode == GameMode.LOCAL_WIFI) {
                    Surface(
                        color = ActionCobalt.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = CashMint, modifier = Modifier.size(12.dp))
                            Text("LAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CashMint)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Turn ${gameState.turnNumber}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Surface(
                    color = DangerCoral.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, DangerCoral.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable(onClick = onRequestBankrupt)
                        .testTag("bankrupt_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = "Bankrupt", tint = DangerCoral, modifier = Modifier.size(13.dp))
                        Text("Bankrupt", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DangerCoral)
                    }
                }
            }
        }

        // Compact Scrollable Player Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(gameState.players, key = { it.id }) { player ->
                val isCurrent = gameState.currentPlayer?.id == player.id
                PlayerCompactChip(
                    player = player,
                    isCurrent = isCurrent,
                    isLeader = player.id == leaderId && !player.isBankrupt
                )
            }
        }

        // Full-width Square Interactive Monopoly Board
        MonopolyBoard(
            gameState = gameState,
            isLocalPlayersTurn = uiState.isLocalPlayersTurn,
            isDiceRolling = uiState.isDiceRolling,
            onTileClick = { onSelectTile(it) },
            onRollDice = onRollDice,
            onBuyProperty = onBuyProperty,
            onDeclineProperty = onDeclineProperty,
            onEndTurn = onEndTurn,
            onPayBail = onPayBail,
            onUsePardon = onUsePardon,
            onPayDebt = onPayDebt,
            modifier = Modifier.fillMaxWidth()
        )

        // Bottom Interactive Deck (Properties / Trades / Log & Chat)
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MidnightTileBorder),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MidnightSurfaceElevated,
                    contentColor = TextPrimary,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = ElectricViolet
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Properties", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_properties")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = if (pendingTradesCount > 0) "Trades ($pendingTradesCount)" else "Trades",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("tab_trades")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Log & Chat", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_feed")
                    )
                }

                Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    when (selectedTab) {
                        0 -> PropertiesPortfolioPanel(
                            gameState = gameState,
                            ownerPlayerId = uiState.activeControlPlayerId,
                            onSelectTile = { onSelectTile(it) }
                        )
                        1 -> TradesPanel(
                            gameState = gameState,
                            activePlayerId = uiState.activeControlPlayerId,
                            onOpenTradeCreator = onOpenTradeCreator,
                            onAcceptTrade = onAcceptTrade,
                            onDeclineTrade = onDeclineTrade,
                            onCancelTrade = onCancelTrade
                        )
                        else -> LogAndChatPanel(
                            gameState = gameState,
                            onSendChat = onSendChat
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedTabletopLayout(
    uiState: RichRollUiState,
    gameState: GameState,
    onRequestExit: () -> Unit,
    onRequestBankrupt: () -> Unit,
    onSelectTile: (Int?) -> Unit,
    onRollDice: () -> Unit,
    onBuyProperty: () -> Unit,
    onDeclineProperty: () -> Unit,
    onEndTurn: () -> Unit,
    onPayBail: () -> Unit,
    onUsePardon: () -> Unit,
    onOpenTradeCreator: () -> Unit,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit,
    onCancelTrade: (String) -> Unit,
    onPayDebt: () -> Unit,
    onSendChat: (String) -> Unit
) {
    val leaderId = gameState.players.filter { !it.isBankrupt }.maxByOrNull { it.cash }?.id

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT COLUMN: Branding, Room Info, Log & Chat
        Column(
            modifier = Modifier
                .weight(0.26f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onRequestExit) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave", tint = TextPrimary)
                }
                Text("RICHROLL", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TextPrimary)
            }
            if (uiState.lanLobby != null && gameState.mode == GameMode.LOCAL_WIFI) {
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MidnightTileBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Local Wi-Fi Room", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            "${uiState.lanLobby.hostIp}:${uiState.lanLobby.port}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CashMint,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MidnightTileBorder),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    LogAndChatPanel(gameState = gameState, onSendChat = onSendChat)
                }
            }
        }

        // CENTER: Full-Height Square Board
        Box(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            MonopolyBoard(
                gameState = gameState,
                isLocalPlayersTurn = uiState.isLocalPlayersTurn,
                isDiceRolling = uiState.isDiceRolling,
                onTileClick = { onSelectTile(it) },
                onRollDice = onRollDice,
                onBuyProperty = onBuyProperty,
                onDeclineProperty = onDeclineProperty,
                onEndTurn = onEndTurn,
                onPayBail = onPayBail,
                onUsePardon = onUsePardon,
                onPayDebt = onPayDebt,
                modifier = Modifier.fillMaxHeight()
            )
        }

        // RIGHT COLUMN: Players Leaderboard, Bankrupt, Trades, Properties
        Column(
            modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Leaderboard card
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MidnightTileBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    gameState.players.forEach { p ->
                        val isCurrent = gameState.currentPlayer?.id == p.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) playerColor(p.colorId).copy(alpha = 0.16f) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PlayerAvatarToken(p.colorId, size = 24.dp, isActive = isCurrent, isLeader = p.id == leaderId, isBankrupt = p.isBankrupt)
                                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (p.isBankrupt) TextMuted else TextPrimary, maxLines = 1)
                            }
                            Text(
                                text = if (p.isBankrupt) "OUT" else "$${p.cash}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (p.isBankrupt) DangerCoral else CashMint
                            )
                        }
                    }
                }
            }

            // Action row (Bankrupt)
            Button(
                onClick = onRequestBankrupt,
                colors = ButtonDefaults.buttonColors(containerColor = DangerCoral),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(38.dp)
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Declare Bankrupt", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Trades card
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MidnightTileBorder),
                modifier = Modifier.weight(0.45f).fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    TradesPanel(
                        gameState = gameState,
                        activePlayerId = uiState.activeControlPlayerId,
                        onOpenTradeCreator = onOpenTradeCreator,
                        onAcceptTrade = onAcceptTrade,
                        onDeclineTrade = onDeclineTrade,
                        onCancelTrade = onCancelTrade
                    )
                }
            }

            // Properties card
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MidnightTileBorder),
                modifier = Modifier.weight(0.55f).fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    PropertiesPortfolioPanel(
                        gameState = gameState,
                        ownerPlayerId = uiState.activeControlPlayerId,
                        onSelectTile = { onSelectTile(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerCompactChip(
    player: PlayerState,
    isCurrent: Boolean,
    isLeader: Boolean
) {
    val accent = playerColor(player.colorId)
    Surface(
        color = if (isCurrent) accent.copy(alpha = 0.18f) else MidnightSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) accent else MidnightTileBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            PlayerAvatarToken(
                colorId = player.colorId,
                size = 24.dp,
                isActive = isCurrent,
                isLeader = isLeader,
                isBankrupt = player.isBankrupt
            )
            Column {
                Text(
                    text = player.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (player.isBankrupt) TextMuted else TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = if (player.isBankrupt) "Bankrupt" else "$${player.cash}" + if (player.isInJail) " · Jail" else "",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (player.isBankrupt) DangerCoral else CashMint
                )
            }
        }
    }
}

@Composable
private fun PropertiesPortfolioPanel(
    gameState: GameState,
    ownerPlayerId: String?,
    onSelectTile: (Int) -> Unit
) {
    val owner = gameState.playerById(ownerPlayerId)
    val myProps = gameState.properties.values
        .filter { it.ownerId == ownerPlayerId }
        .sortedBy { it.tileIndex }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${owner?.name ?: "My"} Properties (${myProps.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Text("Tap to manage", fontSize = 11.sp, color = TextMuted)
        }

        if (myProps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = TextMuted, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(4.dp))
                    Text("No properties owned yet", color = TextSecondary, fontSize = 12.sp)
                    Text("Roll the dice and acquire cities around the board!", color = TextMuted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(myProps, key = { it.tileIndex }) { prop ->
                    val tile = BoardCatalog.tile(prop.tileIndex)
                    Surface(
                        color = MidnightSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTile(tile.index) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                                    CountryFlagBadge(tile.countryCode, size = 18.dp)
                                } else {
                                    Box(
                                        modifier = Modifier.size(18.dp).clip(CircleShape).background(ElectricViolet.copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(tile.shortName.take(1), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    }
                                }
                                Text(tile.name, color = if (prop.isMortgaged) TextMuted else TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                when {
                                    prop.isMortgaged -> {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Mortgaged", tint = TreasureAmber, modifier = Modifier.size(15.dp))
                                        Text("Mortgaged", fontSize = 10.sp, color = TreasureAmber)
                                    }
                                    prop.houses >= 5 -> {
                                        Icon(Icons.Rounded.Hotel, contentDescription = "Hotel", tint = GoldCrown, modifier = Modifier.size(16.dp))
                                    }
                                    prop.houses > 0 -> {
                                        Icon(Icons.Rounded.Home, contentDescription = "Houses", tint = CashMint, modifier = Modifier.size(15.dp))
                                        Text("×${prop.houses}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CashMint)
                                    }
                                    else -> {
                                        Text("$${tile.price}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TradesPanel(
    gameState: GameState,
    activePlayerId: String?,
    onOpenTradeCreator: () -> Unit,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit,
    onCancelTrade: (String) -> Unit
) {
    val activeTrades = gameState.trades.filter { it.status == TradeStatus.PENDING }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Trades (${activeTrades.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
            Button(
                onClick = onOpenTradeCreator,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp).testTag("create_trade_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(3.dp))
                Text("Create", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeTrades.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = TextMuted, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(4.dp))
                    Text("No active trade offers", color = TextSecondary, fontSize = 12.sp)
                    Text("Negotiate cities and cash to complete sets!", color = TextMuted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeTrades, key = { it.id }) { trade ->
                    TradeOfferCard(
                        trade = trade,
                        gameState = gameState,
                        canRespond = gameState.mode == GameMode.PASS_AND_PLAY || activePlayerId == trade.toPlayerId,
                        canCancel = gameState.mode == GameMode.PASS_AND_PLAY || activePlayerId == trade.fromPlayerId,
                        onAccept = { onAcceptTrade(trade.id) },
                        onDecline = { onDeclineTrade(trade.id) },
                        onCancel = { onCancelTrade(trade.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TradeOfferCard(
    trade: TradeOffer,
    gameState: GameState,
    canRespond: Boolean,
    canCancel: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onCancel: () -> Unit
) {
    val from = gameState.playerById(trade.fromPlayerId)
    val to = gameState.playerById(trade.toPlayerId)
    val offeredNames = trade.offeredTiles.map { BoardCatalog.tile(it).shortName }
    val requestedNames = trade.requestedTiles.map { BoardCatalog.tile(it).shortName }

    Surface(
        color = MidnightSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (from != null) PlayerAvatarToken(from.colorId, size = 18.dp)
                Text(from?.name ?: "?", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                if (to != null) PlayerAvatarToken(to.colorId, size = 18.dp)
                Text(to?.name ?: "?", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
            }
            Text(
                text = "Offers: " + buildString {
                    if (trade.offeredCash > 0) append("$${trade.offeredCash}")
                    if (offeredNames.isNotEmpty()) {
                        if (isNotEmpty()) append(" + ")
                        append(offeredNames.joinToString(", "))
                    }
                    if (isEmpty()) append("Nothing")
                },
                fontSize = 11.sp,
                color = CashMint
            )
            Text(
                text = "Wants: " + buildString {
                    if (trade.requestedCash > 0) append("$${trade.requestedCash}")
                    if (requestedNames.isNotEmpty()) {
                        if (isNotEmpty()) append(" + ")
                        append(requestedNames.joinToString(", "))
                    }
                    if (isEmpty()) append("Nothing")
                },
                fontSize = 11.sp,
                color = GoldCrown
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (canRespond) {
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(containerColor = CashMint, contentColor = Color(0xFF0A2416)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Accept", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDecline,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = DangerCoral, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Decline", fontSize = 11.sp, color = DangerCoral)
                    }
                } else if (canCancel) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Cancel Offer", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun LogAndChatPanel(
    gameState: GameState,
    onSendChat: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var showChat by remember { mutableStateOf(gameState.mode == GameMode.LOCAL_WIFI) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = if (!showChat) ElectricViolet else MidnightSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { showChat = false }
                ) {
                    Text("Game Log", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                Surface(
                    color = if (showChat) ElectricViolet else MidnightSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { showChat = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextPrimary)
                        Text("Chat (${gameState.chat.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }
        }

        if (!showChat) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(gameState.feed.reversed(), key = { it.id }) { entry ->
                    val dot = gameState.playerById(entry.playerId)?.let { playerColor(it.colorId) } ?: ElectricViolet
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dot)
                        )
                        Text(entry.message, fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (gameState.chat.isEmpty()) {
                    item {
                        Text("Say hello or negotiate trades with the table!", fontSize = 12.sp, color = TextMuted)
                    }
                } else {
                    items(gameState.chat.reversed(), key = { it.id }) { msg ->
                        Surface(
                            color = MidnightSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(msg.senderName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = playerColor(msg.senderColorId))
                                Text(msg.text, fontSize = 12.sp, color = TextPrimary)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Say something...", fontSize = 12.sp, color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = MidnightTileBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendChat(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElectricViolet)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
