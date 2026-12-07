package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.BoardCatalog
import com.example.game.model.BoardTile
import com.example.game.model.FeedEntry
import com.example.game.model.GameState
import com.example.game.model.PropertyState
import com.example.game.model.TileType
import com.example.game.model.TurnPhase
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.AirportSlate
import com.example.ui.theme.CashMint
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightBoardCenter
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightTile
import com.example.ui.theme.MidnightTileBorder
import com.example.ui.theme.NeonGoLime
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SurprisePink
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.UtilityTeal
import com.example.ui.theme.groupColor
import com.example.ui.theme.playerColor
import kotlin.math.roundToInt

private enum class TileEdge { TOP, RIGHT, BOTTOM, LEFT, CORNER }

/**
 * Full 40-tile interactive RichRoll board with outer owner/price bars, circular country flags,
 * animated hopping player tokens, center 3D dice cockpit, contextual action button, and fading feed.
 */
@Composable
fun MonopolyBoard(
    gameState: GameState,
    isLocalPlayersTurn: Boolean,
    isDiceRolling: Boolean,
    onTileClick: (Int) -> Unit,
    onRollDice: () -> Unit,
    onBuyProperty: () -> Unit,
    onDeclineProperty: () -> Unit,
    onEndTurn: () -> Unit,
    onPayBail: () -> Unit,
    onUsePardon: () -> Unit,
    onPayDebt: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightBoardCenter)
            .border(1.5.dp, MidnightTileBorder, RoundedCornerShape(16.dp))
    ) {
        val boardWidth = maxWidth
        val boardPx = constraints.maxWidth.toFloat()
        val cornerRatio = 1.48f
        val totalUnits = cornerRatio * 2f + 9f
        val unitDp = boardWidth / totalUnits
        val cornerDp = unitDp * cornerRatio

        // Helper to compute exact tile rect (left, top, width, height) in units
        fun tileRectUnits(index: Int): FloatArray = when (index) {
            0 -> floatArrayOf(0f, 0f, cornerRatio, cornerRatio)
            in 1..9 -> floatArrayOf(cornerRatio + (index - 1), 0f, 1f, cornerRatio)
            10 -> floatArrayOf(cornerRatio + 9f, 0f, cornerRatio, cornerRatio)
            in 11..19 -> floatArrayOf(cornerRatio + 9f, cornerRatio + (index - 11), cornerRatio, 1f)
            20 -> floatArrayOf(cornerRatio + 9f, cornerRatio + 9f, cornerRatio, cornerRatio)
            in 21..29 -> floatArrayOf(cornerRatio + (29 - index), cornerRatio + 9f, 1f, cornerRatio)
            30 -> floatArrayOf(0f, cornerRatio + 9f, cornerRatio, cornerRatio)
            else -> floatArrayOf(0f, cornerRatio + (39 - index), cornerRatio, 1f)
        }

        // 1. Render all 40 perimeter tiles
        BoardCatalog.tiles.forEach { tile ->
            val rect = tileRectUnits(tile.index)
            val edge = when (tile.index) {
                0, 10, 20, 30 -> TileEdge.CORNER
                in 1..9 -> TileEdge.TOP
                in 11..19 -> TileEdge.RIGHT
                in 21..29 -> TileEdge.BOTTOM
                else -> TileEdge.LEFT
            }
            val prop = gameState.properties[tile.index]
            val owner = gameState.playerById(prop?.ownerId)
            val isHighlighted = gameState.currentPlayer?.position == tile.index

            Box(
                modifier = Modifier
                    .offset(x = unitDp * rect[0], y = unitDp * rect[1])
                    .size(width = unitDp * rect[2], height = unitDp * rect[3])
                    .padding(1.dp)
            ) {
                BoardTileCell(
                    tile = tile,
                    edge = edge,
                    property = prop,
                    ownerColor = owner?.let { playerColor(it.colorId) },
                    vacationPot = if (tile.index == BoardCatalog.TILE_VACATION) gameState.vacationPot else 0,
                    isHighlighted = isHighlighted,
                    compact = boardWidth < 380.dp,
                    onClick = { onTileClick(tile.index) }
                )
            }
        }

        // 2. Render Center Cockpit (Dice, Contextual Action Button, Live Fading Activity Feed)
        val innerSize = boardWidth - cornerDp * 2f
        Box(
            modifier = Modifier
                .offset(x = cornerDp, y = cornerDp)
                .size(innerSize)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            BoardCenterCockpit(
                gameState = gameState,
                isLocalPlayersTurn = isLocalPlayersTurn,
                isDiceRolling = isDiceRolling,
                compact = innerSize < 250.dp,
                onRollDice = onRollDice,
                onBuyProperty = onBuyProperty,
                onDeclineProperty = onDeclineProperty,
                onEndTurn = onEndTurn,
                onPayBail = onPayBail,
                onUsePardon = onUsePardon,
                onPayDebt = onPayDebt
            )
        }

        // 3. Render Animated Player Tokens smoothly gliding between tiles
        val activePlayers = gameState.players.filter { !it.isBankrupt }
        val leaderId = activePlayers.maxByOrNull { it.cash }?.id
        val groupedByTile = activePlayers.groupBy { it.position }
        val tokenSize = (unitDp * 0.66f).coerceIn(18.dp, 30.dp)

        activePlayers.forEach { player ->
            val rect = tileRectUnits(player.position)
            val peers = groupedByTile[player.position].orEmpty()
            val slotIdx = peers.indexOfFirst { it.id == player.id }.coerceAtLeast(0)

            // Offset cleanly when multiple tokens share a tile
            val spreadX = when (peers.size) {
                1 -> 0f
                2 -> if (slotIdx == 0) -0.22f else 0.22f
                else -> ((slotIdx % 3) - 1) * 0.24f
            }
            val spreadY = when {
                peers.size <= 2 -> 0f
                slotIdx < 3 -> -0.20f
                else -> 0.20f
            }

            val targetCenterX = (rect[0] + rect[2] * 0.5f + spreadX * rect[2] * 0.6f) / totalUnits
            val targetCenterY = (rect[1] + rect[3] * 0.5f + spreadY * rect[3] * 0.6f) / totalUnits

            val animX by animateFloatAsState(
                targetValue = targetCenterX,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "token_x_${player.id}"
            )
            val animY by animateFloatAsState(
                targetValue = targetCenterY,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "token_y_${player.id}"
            )

            val isCurrent = gameState.currentPlayer?.id == player.id
            Box(
                modifier = Modifier
                    .offset {
                        val halfPx = tokenSize.toPx() / 2f
                        IntOffset(
                            x = (animX * boardPx - halfPx).roundToInt(),
                            y = (animY * boardPx - halfPx).roundToInt()
                        )
                    }
            ) {
                PlayerAvatarToken(
                    colorId = player.colorId,
                    size = tokenSize,
                    isActive = isCurrent,
                    isLeader = player.id == leaderId && activePlayers.size > 1
                )
            }
        }
    }
}

@Composable
private fun BoardTileCell(
    tile: BoardTile,
    edge: TileEdge,
    property: PropertyState?,
    ownerColor: Color?,
    vacationPot: Int,
    isHighlighted: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    val bgTint = when (tile.type) {
        TileType.TREASURE -> Color(0xFF2B223D)
        TileType.SURPRISE -> Color(0xFF2E1E3B)
        TileType.UTILITY -> Color(0xFF1A2F42)
        TileType.AIRPORT -> Color(0xFF232B42)
        TileType.START -> Color(0xFF1E2A33)
        TileType.VACATION -> Color(0xFF1D2B36)
        TileType.GO_TO_PRISON -> Color(0xFF2D1C2B)
        else -> MidnightTile
    }

    val borderColor = when {
        isHighlighted -> Color.White.copy(alpha = 0.85f)
        ownerColor != null -> ownerColor.copy(alpha = 0.7f)
        else -> MidnightTileBorder
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(4.dp))
            .background(bgTint)
            .border(if (isHighlighted) 1.5.dp else 0.75.dp, borderColor, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .testTag("board_tile_${tile.index}")
    ) {
        if (edge == TileEdge.CORNER) {
            CornerTileContent(tile = tile, vacationPot = vacationPot, compact = compact)
            return@Box
        }

        // Subtle country/group color wash inside city tiles
        if (tile.type == TileType.CITY) {
            val gColor = groupColor(tile.group)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(gColor.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
            )
        }

        // Price or Owner Outer Strip (Richup.io signature detail!)
        val showOuterStrip = tile.isOwnable
        val stripBg = when {
            ownerColor != null -> ownerColor
            tile.isOwnable -> Color(0xFF3E3860)
            else -> Color.Transparent
        }
        val stripTextColor = if (ownerColor != null) Color(0xFF120F1F) else TextPrimary

        when (edge) {
            TileEdge.TOP -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (showOuterStrip) {
                        TileOuterStripHorizontal(stripBg, stripTextColor, tile.price, property, compact)
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                    TileCenterGraphic(tile, compact)
                    if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                        CountryFlagBadge(tile.countryCode, size = if (compact) 11.dp else 14.dp, modifier = Modifier.padding(bottom = 2.dp))
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
            TileEdge.BOTTOM -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                        CountryFlagBadge(tile.countryCode, size = if (compact) 11.dp else 14.dp, modifier = Modifier.padding(top = 2.dp))
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                    TileCenterGraphic(tile, compact)
                    if (showOuterStrip) {
                        TileOuterStripHorizontal(stripBg, stripTextColor, tile.price, property, compact)
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
            TileEdge.LEFT -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (showOuterStrip) {
                        TileOuterStripVertical(stripBg, stripTextColor, tile.price, property, compact)
                    } else {
                        Spacer(Modifier.width(2.dp))
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        TileCenterGraphic(tile, compact)
                    }
                    if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                        CountryFlagBadge(tile.countryCode, size = if (compact) 11.dp else 14.dp, modifier = Modifier.padding(end = 2.dp))
                    } else {
                        Spacer(Modifier.width(2.dp))
                    }
                }
            }
            TileEdge.RIGHT -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (tile.countryCode.length == 2 && tile.type == TileType.CITY) {
                        CountryFlagBadge(tile.countryCode, size = if (compact) 11.dp else 14.dp, modifier = Modifier.padding(start = 2.dp))
                    } else {
                        Spacer(Modifier.width(2.dp))
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        TileCenterGraphic(tile, compact)
                    }
                    if (showOuterStrip) {
                        TileOuterStripVertical(stripBg, stripTextColor, tile.price, property, compact)
                    } else {
                        Spacer(Modifier.width(2.dp))
                    }
                }
            }
            TileEdge.CORNER -> Unit
        }
    }
}

@Composable
private fun TileOuterStripHorizontal(
    bg: Color,
    fg: Color,
    price: Int,
    property: PropertyState?,
    compact: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 11.dp else 14.dp)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        TileStripLabel(fg, price, property, compact)
    }
}

@Composable
private fun TileOuterStripVertical(
    bg: Color,
    fg: Color,
    price: Int,
    property: PropertyState?,
    compact: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(if (compact) 12.dp else 16.dp)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        TileStripLabel(fg, price, property, compact, vertical = true)
    }
}

@Composable
private fun TileStripLabel(
    fg: Color,
    price: Int,
    property: PropertyState?,
    compact: Boolean,
    vertical: Boolean = false
) {
    val owned = property?.ownerId != null
    when {
        owned && property?.isMortgaged == true -> {
            Icon(Icons.Rounded.Lock, contentDescription = "Mortgaged", tint = fg, modifier = Modifier.size(9.dp))
        }
        owned && (property?.houses ?: 0) >= 5 -> {
            Icon(Icons.Rounded.Hotel, contentDescription = "Hotel", tint = fg, modifier = Modifier.size(10.dp))
        }
        owned && (property?.houses ?: 0) > 0 -> {
            val count = property?.houses ?: 0
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Rounded.Home, contentDescription = "Houses", tint = fg, modifier = Modifier.size(8.dp))
                if (!vertical) {
                    Text(
                        text = "$count",
                        color = fg,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.sp
                    )
                }
            }
        }
        owned -> {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.65f))
            )
        }
        else -> {
            Text(
                text = if (vertical) "$price" else "$$price",
                color = fg,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 6.5.sp else 8.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TileCenterGraphic(tile: BoardTile, compact: Boolean) {
    val fontSize = if (compact) 6.5.sp else 8.sp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 1.dp)
    ) {
        when (tile.type) {
            TileType.TREASURE -> {
                Icon(Icons.Rounded.Inventory2, contentDescription = "Treasure", tint = TreasureAmber, modifier = Modifier.size(if (compact) 14.dp else 18.dp))
            }
            TileType.SURPRISE -> {
                Icon(Icons.Rounded.QuestionMark, contentDescription = "Surprise", tint = SurprisePink, modifier = Modifier.size(if (compact) 15.dp else 19.dp))
            }
            TileType.AIRPORT -> {
                Icon(Icons.Rounded.AirplanemodeActive, contentDescription = tile.name, tint = Color(0xFFCBD5E1), modifier = Modifier.size(if (compact) 12.dp else 15.dp))
                Text(tile.shortName, color = TextPrimary, fontSize = fontSize, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Clip)
            }
            TileType.UTILITY -> {
                val icon = if (tile.countryCode == "EL") Icons.Rounded.Bolt else Icons.Rounded.WaterDrop
                val tint = if (tile.countryCode == "EL") GoldCrown else UtilityTeal
                Icon(icon, contentDescription = tile.name, tint = tint, modifier = Modifier.size(if (compact) 13.dp else 16.dp))
                Text(tile.shortName, color = TextPrimary, fontSize = fontSize, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Clip)
            }
            TileType.TAX -> {
                Icon(Icons.Rounded.Payments, contentDescription = tile.name, tint = TextSecondary, modifier = Modifier.size(if (compact) 11.dp else 14.dp))
                Text(tile.shortName, color = TextSecondary, fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            else -> {
                Text(
                    text = tile.shortName,
                    color = TextPrimary,
                    fontSize = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CornerTileContent(tile: BoardTile, vacationPot: Int, compact: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (tile.type) {
            TileType.START -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "GO",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 15.sp else 19.sp,
                        color = NeonGoLime
                    )
                    Text(
                        text = "+$200",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 7.sp else 8.5.sp,
                        color = CashMint
                    )
                }
            }
            TileType.PRISON -> {
                // Draw subtle jail bars in lower right of corner
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val barStart = size.width * 0.25f
                    val barTop = size.height * 0.28f
                    for (i in 0..4) {
                        val x = barStart + i * (size.width * 0.14f)
                        drawLine(
                            color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                            start = Offset(x, barTop),
                            end = Offset(x, size.height * 0.92f),
                            strokeWidth = 2.5f
                        )
                    }
                }
                Text(
                    text = "PRISON",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 7.sp else 9.sp,
                    color = TextSecondary,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp)
                )
            }
            TileType.VACATION -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.BeachAccess, contentDescription = "Vacation", tint = CashMint, modifier = Modifier.size(if (compact) 18.dp else 22.dp))
                    if (vacationPot > 0) {
                        Text(
                            text = "$$vacationPot",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 7.5.sp else 9.sp,
                            color = GoldCrown
                        )
                    } else {
                        Text(
                            text = "REST",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 7.sp else 8.5.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
            TileType.GO_TO_PRISON -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Warning, contentDescription = "Go to Prison", tint = DangerCoral, modifier = Modifier.size(if (compact) 17.dp else 21.dp))
                    Text(
                        text = "JAIL!",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 7.sp else 8.5.sp,
                        color = DangerCoral
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun BoardCenterCockpit(
    gameState: GameState,
    isLocalPlayersTurn: Boolean,
    isDiceRolling: Boolean,
    compact: Boolean,
    onRollDice: () -> Unit,
    onBuyProperty: () -> Unit,
    onDeclineProperty: () -> Unit,
    onEndTurn: () -> Unit,
    onPayBail: () -> Unit,
    onUsePardon: () -> Unit,
    onPayDebt: () -> Unit
) {
    val current = gameState.currentPlayer
    val currentTile = current?.let { BoardCatalog.tile(it.position) }
    val recentFeed = gameState.feed.takeLast(if (compact) 3 else 5).reversed()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Active turn indicator pill
        if (current != null) {
            Surface(
                color = MidnightSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(999.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, playerColor(current.colorId).copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(playerColor(current.colorId))
                    )
                    Text(
                        text = if (current.isBot) "${current.name} (Bot)..." else "${current.name}'s Turn",
                        color = TextPrimary,
                        fontSize = if (compact) 10.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Animated 3D Twin Dice
        AnimatedTwinDice(
            dice1 = gameState.dice1,
            dice2 = gameState.dice2,
            rollCounter = gameState.diceRollCounter,
            isRolling = isDiceRolling,
            dieSize = if (compact) 38.dp else 48.dp
        )

        // Contextual Action Controls
        if (current != null && isLocalPlayersTurn) {
            when (gameState.turnPhase) {
                TurnPhase.AWAITING_ROLL -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = onRollDice,
                            enabled = !isDiceRolling,
                            colors = ButtonDefaults.buttonColors(containerColor = ActionCobalt),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(if (compact) 34.dp else 40.dp)
                                .testTag("roll_dice_button")
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    current.isInJail -> "Roll Doubles"
                                    current.consecutiveDoubles > 0 -> "Roll Again"
                                    else -> "Roll Dice"
                                },
                                fontSize = if (compact) 11.sp else 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (current.isInJail) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (current.cash >= BoardCatalog.JAIL_BAIL) {
                                    OutlinedButton(
                                        onClick = onPayBail,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp).testTag("pay_bail_button")
                                    ) {
                                        Text("Pay $50", fontSize = 10.sp, color = GoldCrown)
                                    }
                                }
                                if (current.pardonCards > 0) {
                                    OutlinedButton(
                                        onClick = onUsePardon,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp).testTag("use_pardon_button")
                                    ) {
                                        Text("Pardon", fontSize = 10.sp, color = CashMint)
                                    }
                                }
                            }
                        }
                    }
                }
                TurnPhase.AWAITING_BUY_DECISION -> {
                    if (currentTile != null) {
                        val canAfford = current.cash >= currentTile.price
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onBuyProperty,
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(containerColor = CashMint, contentColor = Color(0xFF0A2416)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(if (compact) 34.dp else 38.dp).testTag("buy_property_button")
                            ) {
                                Text(
                                    text = "Buy $${currentTile.price}",
                                    fontSize = if (compact) 10.5.sp else 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            OutlinedButton(
                                onClick = onDeclineProperty,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(if (compact) 34.dp else 38.dp).testTag("decline_property_button")
                            ) {
                                Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(13.dp), tint = TextSecondary)
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (gameState.rules.auctionUnbought) "Auction" else "Pass",
                                    fontSize = if (compact) 10.sp else 11.5.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
                TurnPhase.TURN_COMPLETE -> {
                    Button(
                        onClick = onEndTurn,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(if (compact) 34.dp else 40.dp)
                            .testTag("end_turn_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("End Turn", fontSize = if (compact) 11.sp else 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TurnPhase.DEBT_RESOLUTION -> {
                    val debt = gameState.pendingDebt
                    if (debt != null) {
                        Button(
                            onClick = onPayDebt,
                            enabled = current.cash >= debt.amount,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerCoral),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(if (compact) 34.dp else 38.dp).testTag("pay_debt_button")
                        ) {
                            Text(
                                text = if (current.cash >= debt.amount) "Pay $${debt.amount}" else "Owe $${debt.amount} (Raise Cash)",
                                fontSize = if (compact) 10.sp else 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                TurnPhase.AUCTION -> {
                    Text(
                        text = "Auction in progress...",
                        color = GoldCrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                TurnPhase.GAME_OVER -> {
                    Text(
                        text = "Match Complete!",
                        color = GoldCrown,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            Text(
                text = when {
                    current?.isBot == true -> "${current.name} is thinking..."
                    current != null -> "Waiting for ${current.name}..."
                    else -> ""
                },
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Translucent Fading Activity Feed inside center board (Richup.io signature!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            recentFeed.forEachIndexed { idx, entry ->
                val alpha = (1f - idx * 0.22f).coerceAtLeast(0.25f)
                CenterFeedLine(entry = entry, gameState = gameState, alpha = alpha, compact = compact)
            }
        }
    }
}

@Composable
private fun CenterFeedLine(
    entry: FeedEntry,
    gameState: GameState,
    alpha: Float,
    compact: Boolean
) {
    val dotColor = gameState.playerById(entry.playerId)?.let { playerColor(it.colorId) } ?: ElectricViolet
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = alpha))
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = entry.message,
            color = TextPrimary.copy(alpha = alpha),
            fontSize = if (compact) 8.5.sp else 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
