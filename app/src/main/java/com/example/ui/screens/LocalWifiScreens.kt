package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.HouseRules
import com.example.game.network.DiscoveredRoom
import com.example.game.network.LanLobbyState
import com.example.game.network.LocalMultiplayerManager
import com.example.ui.components.PlayerAvatarToken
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalWifiHubScreen(
    localName: String,
    localColorId: Int,
    discoveredRooms: List<DiscoveredRoom>,
    statusBanner: String?,
    onBack: () -> Unit,
    onUpdateIdentity: (String, Int) -> Unit,
    onHostRoom: (String) -> Unit,
    onJoinRoom: (String, Int) -> Unit,
    onRefreshRooms: () -> Unit
) {
    BackHandler(onBack = onBack)

    var roomName by remember { mutableStateOf("${localName.ifBlank { "My" }}'s Table") }
    var manualIp by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf(LocalMultiplayerManager.DEFAULT_PORT.toString()) }

    Scaffold(
        containerColor = MidnightCanvas,
        topBar = {
            TopAppBar(
                title = { Text("Local Wi-Fi Multiplayer", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wifi_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefreshRooms, modifier = Modifier.testTag("wifi_refresh_button")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Scan LAN", tint = CashMint)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightSurface,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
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
                    .widthIn(max = 580.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!statusBanner.isNullOrBlank()) {
                    item {
                        Surface(
                            color = DangerCoral.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DangerCoral.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusBanner,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Local Profile Card
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MidnightTileBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Your Table Profile", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Tap avatar to cycle color", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable { onUpdateIdentity(localName, (localColorId + 1) % 6) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    PlayerAvatarToken(colorId = localColorId, size = 44.dp, isActive = true)
                                }
                                OutlinedTextField(
                                    value = localName,
                                    onValueChange = { onUpdateIdentity(it, localColorId) },
                                    singleLine = true,
                                    label = { Text("Display Name") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricViolet,
                                        unfocusedBorderColor = MidnightTileBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.weight(1f).testTag("wifi_name_input")
                                )
                            }
                        }
                    }
                }

                // Host Room Card
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, ElectricViolet.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Router, contentDescription = null, tint = ElectricViolet)
                                Text("Host a Local Room", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            }
                            Text(
                                "Other phones on the same Wi-Fi or personal hotspot can discover and join your room.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedTextField(
                                value = roomName,
                                onValueChange = { roomName = it.take(24) },
                                singleLine = true,
                                label = { Text("Room Name") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricViolet,
                                    unfocusedBorderColor = MidnightTileBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onHostRoom(roomName) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("host_lan_button")
                            ) {
                                Icon(Icons.Rounded.Wifi, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Create & Host Room", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Nearby Discovered Rooms
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nearby LAN Tables", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("${discoveredRooms.size} found", fontSize = 12.sp, color = CashMint)
                    }
                }

                if (discoveredRooms.isEmpty()) {
                    item {
                        Surface(
                            color = MidnightSurfaceElevated.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MidnightTileBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Lan, contentDescription = null, tint = TextMuted, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("Scanning local Wi-Fi for open RichRoll rooms...", color = TextSecondary, fontSize = 13.sp)
                                Text("Or enter the host's IP address directly below.", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                } else {
                    items(discoveredRooms) { room ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ActionCobalt.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJoinRoom(room.hostIp, room.port) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(room.serviceName, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${room.hostIp}:${room.port}", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = TextSecondary)
                                }
                                Button(
                                    onClick = { onJoinRoom(room.hostIp, room.port) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ActionCobalt),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Join", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Direct IP Connect fallback (ideal for hotspots!)
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MidnightTileBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Join by Host IP Address", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = manualIp,
                                    onValueChange = { manualIp = it },
                                    singleLine = true,
                                    label = { Text("Host IP (e.g. 192.168.1.12)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ActionCobalt,
                                        unfocusedBorderColor = MidnightTileBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.weight(1.8f).testTag("manual_ip_input")
                                )
                                OutlinedTextField(
                                    value = manualPort,
                                    onValueChange = { manualPort = it.filter(Char::isDigit).take(5) },
                                    singleLine = true,
                                    label = { Text("Port") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ActionCobalt,
                                        unfocusedBorderColor = MidnightTileBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            Button(
                                onClick = {
                                    val p = manualPort.toIntOrNull() ?: LocalMultiplayerManager.DEFAULT_PORT
                                    if (manualIp.isNotBlank()) onJoinRoom(manualIp, p)
                                },
                                enabled = manualIp.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = ActionCobalt),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("join_manual_ip_button")
                            ) {
                                Text("Connect to Table", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalWifiLobbyScreen(
    lobby: LanLobbyState,
    isHost: Boolean,
    statusBanner: String?,
    onLeave: () -> Unit,
    onAddBot: () -> Unit,
    onRemoveBot: (String) -> Unit,
    onUpdateRules: ((HouseRules) -> HouseRules) -> Unit,
    onStartGame: () -> Unit
) {
    BackHandler(onBack = onLeave)
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MidnightCanvas,
        topBar = {
            TopAppBar(
                title = { Text(lobby.roomName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onLeave) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave")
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
            if (isHost) {
                Surface(color = MidnightSurface, border = BorderStroke(1.dp, MidnightTileBorder)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = onStartGame,
                            enabled = lobby.players.size >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .height(52.dp)
                                .testTag("start_lan_game_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (lobby.players.size < 2) "Need 2+ Players (Add Bot or Wait)" else "Launch Match (${lobby.players.size} Players)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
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
                    .widthIn(max = 580.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!statusBanner.isNullOrBlank()) {
                    item {
                        Surface(
                            color = DangerCoral.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(statusBanner, color = TextPrimary, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                        }
                    }
                }

                // Richup-style "Share this table" card
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, ActionCobalt.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Share This Local Table", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Friends on the same Wi-Fi see this room automatically, or can enter:", fontSize = 12.sp, color = TextSecondary)
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = MidnightCanvas,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MidnightTileBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${lobby.hostIp}:${lobby.port}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = CashMint
                                    )
                                    IconButton(onClick = {
                                        clipboard.setText(AnnotatedString("${lobby.hostIp}:${lobby.port}"))
                                        copied = true
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy IP", tint = if (copied) CashMint else TextPrimary)
                                    }
                                }
                            }
                            if (copied) {
                                Spacer(Modifier.height(4.dp))
                                Text("Copied table address!", fontSize = 11.sp, color = CashMint)
                            }
                        }
                    }
                }

                // Connected Players
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Seated Players (${lobby.players.size}/6)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        if (isHost && lobby.players.size < 6) {
                            OutlinedButton(onClick = onAddBot, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Bot", fontSize = 12.sp)
                            }
                        }
                    }
                }

                items(lobby.players, key = { it.id }) { player ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MidnightTileBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PlayerAvatarToken(colorId = player.colorId, size = 34.dp, isLeader = player.isHost)
                                Column {
                                    Text(player.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        text = when {
                                            player.isHost -> "Room Host"
                                            player.isBot -> "AI Bot"
                                            else -> "LAN Player Connected"
                                        },
                                        fontSize = 11.sp,
                                        color = if (player.isHost) GoldCrown else CashMint
                                    )
                                }
                            }
                            if (isHost && player.isBot) {
                                IconButton(onClick = { onRemoveBot(player.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove Bot", tint = DangerCoral)
                                }
                            }
                        }
                    }
                }

                if (!isHost) {
                    item {
                        Surface(
                            color = MidnightSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Connected! Waiting for the host to start the match...",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    HouseRulesCard(
                        rules = lobby.rules,
                        showPassCurtainToggle = false,
                        enabled = isHost,
                        onUpdateRules = onUpdateRules
                    )
                }
            }
        }
    }
}
