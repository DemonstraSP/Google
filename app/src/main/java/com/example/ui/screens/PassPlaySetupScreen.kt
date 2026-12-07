package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.HouseRules
import com.example.game.model.PlayerSetupConfig
import com.example.ui.components.PlayerAvatarToken
import com.example.ui.theme.CashMint
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightTileBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassPlaySetupScreen(
    players: List<PlayerSetupConfig>,
    rules: HouseRules,
    onBack: () -> Unit,
    onUpdateName: (String, String) -> Unit,
    onCycleColor: (String) -> Unit,
    onToggleBot: (String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (String) -> Unit,
    onUpdateRules: ((HouseRules) -> HouseRules) -> Unit,
    onStartGame: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MidnightCanvas,
        topBar = {
            TopAppBar(
                title = { Text("Pass & Play Setup", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("setup_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightSurface,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            Surface(
                color = MidnightSurface,
                border = BorderStroke(1.dp, MidnightTileBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onStartGame,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .height(52.dp)
                            .testTag("start_pass_play_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Match (${players.size} Players)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Players (${players.size}/6)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("Tap a character to switch color", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        if (players.size < 6) {
                            OutlinedButton(
                                onClick = onAddPlayer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("add_player_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }
                }

                items(players, key = { it.id }) { player ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MidnightTileBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { onCycleColor(player.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                PlayerAvatarToken(colorId = player.colorId, size = 38.dp)
                            }
                            OutlinedTextField(
                                value = player.name,
                                onValueChange = { onUpdateName(player.id, it) },
                                singleLine = true,
                                label = { Text(if (player.isBot) "AI Bot" else "Human", fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricViolet,
                                    unfocusedBorderColor = MidnightTileBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onToggleBot(player.id) },
                                modifier = Modifier.testTag("toggle_bot_${player.id}")
                            ) {
                                Icon(
                                    imageVector = if (player.isBot) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                                    contentDescription = if (player.isBot) "Bot" else "Human",
                                    tint = if (player.isBot) CashMint else TextSecondary
                                )
                            }
                            if (players.size > 2) {
                                IconButton(
                                    onClick = { onRemovePlayer(player.id) },
                                    modifier = Modifier.testTag("remove_player_${player.id}")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = DangerCoral)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    HouseRulesCard(
                        rules = rules,
                        showPassCurtainToggle = true,
                        onUpdateRules = onUpdateRules
                    )
                }
            }
        }
    }
}

@Composable
fun HouseRulesCard(
    rules: HouseRules,
    showPassCurtainToggle: Boolean,
    enabled: Boolean = true,
    onUpdateRules: ((HouseRules) -> HouseRules) -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MidnightTileBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("House Rules", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

            Text("Starting Cash", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1000, 1500, 2000).forEach { cash ->
                    FilterChip(
                        selected = rules.startingCash == cash,
                        enabled = enabled,
                        onClick = { onUpdateRules { it.copy(startingCash = cash) } },
                        label = {
                            Text("$$cash", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet,
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
            }

            RuleToggleRow(
                title = "Double Rent on Full Set",
                subtitle = "2× base rent when owning all cities of a country",
                checked = rules.doubleRentOnFullSet,
                enabled = enabled,
                onCheckedChange = { v -> onUpdateRules { it.copy(doubleRentOnFullSet = v) } }
            )
            RuleToggleRow(
                title = "Vacation Cash Pot",
                subtitle = "Taxes and fines pool onto the Vacation corner",
                checked = rules.vacationCashPot,
                enabled = enabled,
                onCheckedChange = { v -> onUpdateRules { it.copy(vacationCashPot = v) } }
            )
            RuleToggleRow(
                title = "Auction Unbought Cities",
                subtitle = "Passing on a property opens a live table auction",
                checked = rules.auctionUnbought,
                enabled = enabled,
                onCheckedChange = { v -> onUpdateRules { it.copy(auctionUnbought = v) } }
            )
            RuleToggleRow(
                title = "Even-Build Rule",
                subtitle = "Build and sell houses evenly across each color set",
                checked = rules.evenBuildRule,
                enabled = enabled,
                onCheckedChange = { v -> onUpdateRules { it.copy(evenBuildRule = v) } }
            )
            if (showPassCurtainToggle) {
                RuleToggleRow(
                    title = "Pass-the-Device Curtain",
                    subtitle = "Pause between human turns when handing over the phone",
                    checked = rules.passDeviceCurtain,
                    enabled = enabled,
                    onCheckedChange = { v -> onUpdateRules { it.copy(passDeviceCurtain = v) } }
                )
            }
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MidnightSurfaceElevated.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = TextMuted)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = TextPrimary, checkedTrackColor = ElectricViolet)
        )
    }
}
