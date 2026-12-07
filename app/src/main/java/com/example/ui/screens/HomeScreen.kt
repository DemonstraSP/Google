package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedTwinDice
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.PlayerAvatarToken
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.CashMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightTileBorder
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    hasSavedMatch: Boolean,
    onOpenPassPlay: () -> Unit,
    onOpenLocalWifi: () -> Unit,
    onResumeMatch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF281F52), MidnightCanvas),
                    radius = 1100f
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))

            // Showcase hero visual (dice + cute avatar squad + flags)
            Surface(
                color = MidnightSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedTwinDice(
                        dice1 = 5,
                        dice2 = 6,
                        rollCounter = 0,
                        isRolling = false,
                        dieSize = 56.dp
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                                append("RICH")
                            }
                            withStyle(SpanStyle(color = ElectricVioletBright, fontWeight = FontWeight.ExtraBold)) {
                                append("ROLL")
                            }
                        },
                        fontFamily = OutfitFontFamily,
                        fontSize = 40.sp,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "World City Property Trading",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    // Expressive player squad preview
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatarToken(colorId = 0, size = 32.dp, isLeader = true)
                        PlayerAvatarToken(colorId = 1, size = 32.dp)
                        PlayerAvatarToken(colorId = 2, size = 32.dp)
                        PlayerAvatarToken(colorId = 3, size = 32.dp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BR", "IL", "IT", "DE", "CN", "FR", "GB", "US").forEach { code ->
                            CountryFlagBadge(code, size = 18.dp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Resume Saved Offline Match Card
            if (hasSavedMatch) {
                Surface(
                    color = CashMint.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, CashMint.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onResumeMatch)
                        .testTag("resume_match_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CashMint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF0A2416), modifier = Modifier.size(28.dp))
                            }
                            Column {
                                Text("Resume Saved Match", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("Pick up right where your table left off", style = MaterialTheme.typography.bodySmall, color = CashMint)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = CashMint)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Mode 1: Offline Pass & Play
            ModeHeroCard(
                title = "Offline Pass & Play",
                subtitle = "2–6 players on one device, optional AI bots, custom house rules, and auto-save.",
                badgeText = "OFFLINE",
                accent = ElectricViolet,
                icon = Icons.Rounded.Groups,
                tag = "mode_pass_play_card",
                onClick = onOpenPassPlay
            )

            Spacer(Modifier.height(14.dp))

            // Mode 2: Local Wi-Fi Multiplayer
            ModeHeroCard(
                title = "Local Wi-Fi Multiplayer",
                subtitle = "Host or join live matches across phones on the same Wi-Fi network or hotspot.",
                badgeText = "LOCAL LAN",
                accent = ActionCobalt,
                icon = Icons.Rounded.Wifi,
                tag = "mode_local_wifi_card",
                onClick = onOpenLocalWifi
            )

            Spacer(Modifier.height(20.dp))

            // Quick Feature Highlights Strip
            Surface(
                color = MidnightSurfaceElevated.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MidnightTileBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FeatureChipItem("40 World Tiles", Icons.Rounded.Public)
                    FeatureChipItem("Live Auctions", Icons.Rounded.PlayArrow)
                    FeatureChipItem("Player Trades", Icons.Rounded.Groups)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Tap any board tile during a match to inspect deeds, build hotels, or mortgage.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun ModeHeroCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent)
        }
    }
}

@Composable
private fun FeatureChipItem(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = GoldCrown, modifier = Modifier.size(14.dp))
        Text(text, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
    }
}
