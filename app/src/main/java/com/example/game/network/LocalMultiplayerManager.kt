package com.example.game.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.example.game.model.GameState
import com.example.game.model.HouseRules
import com.example.game.model.PlayerSetupConfig
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

sealed class LanEvent {
    data class ActionReceived(val action: PlayerAction) : LanEvent()
    data class GameStateReceived(val state: GameState) : LanEvent()
    data class LobbyUpdated(val lobby: LanLobbyState) : LanEvent()
    data class ErrorOccurred(val message: String) : LanEvent()
    data object Disconnected : LanEvent()
}

class LocalMultiplayerManager(context: Context) {

    companion object {
        const val SERVICE_TYPE = "_richroll._tcp."
        const val DEFAULT_PORT = 45892
    }

    private val appContext = context.applicationContext
    private val nsdManager: NsdManager? = appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager: WifiManager? = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val moshi = Moshi.Builder().build()
    private val envelopeAdapter = moshi.adapter(LanEnvelope::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _discoveredRooms = MutableStateFlow<List<DiscoveredRoom>>(emptyList())
    val discoveredRooms: StateFlow<List<DiscoveredRoom>> = _discoveredRooms.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isHost = MutableStateFlow(false)
    val isHost: StateFlow<Boolean> = _isHost.asStateFlow()

    private val _events = MutableSharedFlow<LanEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<LanEvent> = _events.asSharedFlow()

    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private val clientWriters = CopyOnWriteArrayList<ClientConnection>()
    private var clientSocket: Socket? = null
    private var clientWriter: BufferedWriter? = null
    private var clientReadJob: Job? = null

    private var currentLobby: LanLobbyState? = null
    private var currentGameState: GameState? = null

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private data class ClientConnection(
        val socket: Socket,
        val writer: BufferedWriter,
        var playerId: String? = null
    )

    fun getLocalIpv4Address(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            interfaces
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.inetAddresses.toList() }
                .filterIsInstance<Inet4Address>()
                .firstOrNull { !it.isLoopbackAddress && it.hostAddress != null }
                ?.hostAddress
        }.getOrNull() ?: "127.0.0.1"
    }

    fun startHosting(
        roomName: String,
        hostPlayer: PlayerSetupConfig,
        rules: HouseRules
    ): LanLobbyState? {
        stopAll()
        return runCatching {
            val server = try {
                ServerSocket(DEFAULT_PORT)
            } catch (_: Exception) {
                ServerSocket(0)
            }
            serverSocket = server
            val port = server.localPort
            val ip = getLocalIpv4Address()
            val lobby = LanLobbyState(
                roomName = roomName.ifBlank { "${hostPlayer.name}'s Table" },
                hostIp = ip,
                port = port,
                players = listOf(hostPlayer.copy(isHost = true)),
                rules = rules,
                started = false
            )
            currentLobby = lobby
            _isHost.value = true
            _isConnected.value = true
            registerNsdService(lobby.roomName, port)

            serverJob = scope.launch {
                while (isActive && !server.isClosed) {
                    val socket = runCatching { server.accept() }.getOrNull() ?: break
                    launch { handleIncomingClient(socket) }
                }
            }
            lobby
        }.onFailure { err ->
            _events.tryEmit(LanEvent.ErrorOccurred("Could not host room: ${err.message ?: "port unavailable"}"))
        }.getOrNull()
    }

    fun updateHostLobby(lobby: LanLobbyState) {
        if (!_isHost.value) return
        currentLobby = lobby
        broadcastEnvelope(LanEnvelope(type = LanMessageType.LOBBY_SYNC, lobby = lobby))
        _events.tryEmit(LanEvent.LobbyUpdated(lobby))
    }

    fun broadcastGameState(state: GameState) {
        if (!_isHost.value) return
        currentGameState = state
        currentLobby = currentLobby?.copy(started = true)
        broadcastEnvelope(LanEnvelope(type = LanMessageType.GAME_STATE, gameState = state))
    }

    fun joinRoom(
        hostIp: String,
        port: Int,
        localPlayer: PlayerSetupConfig
    ) {
        stopAll()
        scope.launch {
            runCatching {
                val socket = Socket()
                socket.connect(InetSocketAddress(hostIp.trim(), port), 5000)
                clientSocket = socket
                val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                clientWriter = writer
                _isHost.value = false
                _isConnected.value = true

                sendLine(writer, LanEnvelope(type = LanMessageType.JOIN_REQUEST, joinPlayer = localPlayer))

                clientReadJob = launch {
                    while (isActive && !socket.isClosed) {
                        val line = runCatching { reader.readLine() }.getOrNull() ?: break
                        val env = runCatching { envelopeAdapter.fromJson(line) }.getOrNull() ?: continue
                        when (env.type) {
                            LanMessageType.LOBBY_SYNC -> env.lobby?.let {
                                currentLobby = it
                                _events.emit(LanEvent.LobbyUpdated(it))
                            }
                            LanMessageType.GAME_STATE -> env.gameState?.let {
                                currentGameState = it
                                _events.emit(LanEvent.GameStateReceived(it))
                            }
                            LanMessageType.ERROR -> env.error?.let {
                                _events.emit(LanEvent.ErrorOccurred(it))
                            }
                            else -> Unit
                        }
                    }
                    _isConnected.value = false
                    _events.emit(LanEvent.Disconnected)
                }
            }.onFailure { err ->
                _isConnected.value = false
                _events.emit(LanEvent.ErrorOccurred("Connection failed: ${err.message ?: "host unreachable"}"))
            }
        }
    }

    fun sendActionToHost(action: PlayerAction) {
        val writer = clientWriter ?: return
        scope.launch {
            sendLine(writer, LanEnvelope(type = LanMessageType.ACTION, action = action))
        }
    }

    fun startDiscovery() {
        stopDiscovery()
        _discoveredRooms.value = emptyList()
        val mgr = nsdManager ?: return
        runCatching {
            multicastLock = wifiManager?.createMulticastLock("richroll_nsd_lock")?.apply {
                setReferenceCounted(true)
                acquire()
            }
        }
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit
            override fun onDiscoveryStopped(serviceType: String) = Unit
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                runCatching { mgr.stopServiceDiscovery(this) }
            }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                runCatching { mgr.stopServiceDiscovery(this) }
            }
            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                _discoveredRooms.value = _discoveredRooms.value.filterNot { it.serviceName == serviceInfo.serviceName }
            }
            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                if (!serviceInfo.serviceType.contains("_richroll")) return
                @Suppress("DEPRECATION")
                mgr.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                    override fun onServiceResolved(info: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val hostAddr = info.host?.hostAddress ?: return
                        val room = DiscoveredRoom(
                            serviceName = info.serviceName,
                            hostIp = hostAddr,
                            port = info.port
                        )
                        val existing = _discoveredRooms.value.filterNot { it.hostIp == room.hostIp && it.port == room.port }
                        _discoveredRooms.value = existing + room
                    }
                })
            }
        }
        discoveryListener = listener
        runCatching {
            mgr.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    fun stopDiscovery() {
        val mgr = nsdManager
        val listener = discoveryListener
        discoveryListener = null
        if (mgr != null && listener != null) {
            runCatching { mgr.stopServiceDiscovery(listener) }
        }
        runCatching {
            if (multicastLock?.isHeld == true) multicastLock?.release()
        }
        multicastLock = null
    }

    fun stopAll() {
        stopDiscovery()
        unregisterNsdService()
        serverJob?.cancel()
        serverJob = null
        clientReadJob?.cancel()
        clientReadJob = null

        clientWriters.forEach { runCatching { it.socket.close() } }
        clientWriters.clear()

        runCatching { serverSocket?.close() }
        serverSocket = null
        runCatching { clientSocket?.close() }
        clientSocket = null
        clientWriter = null

        currentLobby = null
        currentGameState = null
        _isConnected.value = false
        _isHost.value = false
    }

    private suspend fun handleIncomingClient(socket: Socket) {
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))
        val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
        val conn = ClientConnection(socket, writer)
        clientWriters.add(conn)

        try {
            while (!socket.isClosed) {
                val line = reader.readLine() ?: break
                val env = runCatching { envelopeAdapter.fromJson(line) }.getOrNull() ?: continue
                when (env.type) {
                    LanMessageType.JOIN_REQUEST -> {
                        val incoming = env.joinPlayer ?: continue
                        val lobby = currentLobby ?: continue
                        if (lobby.started) {
                            sendLine(writer, LanEnvelope(type = LanMessageType.ERROR, error = "Game already started."))
                            continue
                        }
                        if (lobby.players.size >= 6 && lobby.players.none { it.id == incoming.id }) {
                            sendLine(writer, LanEnvelope(type = LanMessageType.ERROR, error = "Room is full (max 6 players)."))
                            continue
                        }
                        conn.playerId = incoming.id
                        val usedColors = lobby.players.filter { it.id != incoming.id }.map { it.colorId }.toSet()
                        val safeColor = if (incoming.colorId in usedColors) {
                            (0..5).firstOrNull { it !in usedColors } ?: incoming.colorId
                        } else {
                            incoming.colorId
                        }
                        val sanitized = incoming.copy(colorId = safeColor, isHost = false, isBot = false)
                        val updatedPlayers = lobby.players.filterNot { it.id == sanitized.id } + sanitized
                        val updatedLobby = lobby.copy(players = updatedPlayers)
                        currentLobby = updatedLobby
                        broadcastEnvelope(LanEnvelope(type = LanMessageType.LOBBY_SYNC, lobby = updatedLobby))
                        _events.emit(LanEvent.LobbyUpdated(updatedLobby))
                    }
                    LanMessageType.ACTION -> {
                        env.action?.let { _events.emit(LanEvent.ActionReceived(it)) }
                    }
                    else -> Unit
                }
            }
        } catch (_: Exception) {
            // Client disconnected cleanly
        } finally {
            clientWriters.remove(conn)
            runCatching { socket.close() }
            val departedId = conn.playerId
            val lobby = currentLobby
            if (departedId != null && lobby != null && !lobby.started) {
                val updated = lobby.copy(players = lobby.players.filterNot { it.id == departedId })
                currentLobby = updated
                broadcastEnvelope(LanEnvelope(type = LanMessageType.LOBBY_SYNC, lobby = updated))
                _events.emit(LanEvent.LobbyUpdated(updated))
            }
        }
    }

    private fun broadcastEnvelope(envelope: LanEnvelope) {
        val json = envelopeAdapter.toJson(envelope)
        scope.launch {
            clientWriters.forEach { conn ->
                runCatching {
                    synchronized(conn.writer) {
                        conn.writer.write(json)
                        conn.writer.newLine()
                        conn.writer.flush()
                    }
                }
            }
        }
    }

    private suspend fun sendLine(writer: BufferedWriter, envelope: LanEnvelope) = withContext(Dispatchers.IO) {
        val json = envelopeAdapter.toJson(envelope)
        runCatching {
            synchronized(writer) {
                writer.write(json)
                writer.newLine()
                writer.flush()
            }
        }
    }

    private fun registerNsdService(roomName: String, port: Int) {
        val mgr = nsdManager ?: return
        val info = NsdServiceInfo().apply {
            serviceName = roomName.take(24)
            serviceType = SERVICE_TYPE
            this.port = port
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) = Unit
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
        }
        registrationListener = listener
        runCatching {
            mgr.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsdService() {
        val mgr = nsdManager
        val listener = registrationListener
        registrationListener = null
        if (mgr != null && listener != null) {
            runCatching { mgr.unregisterService(listener) }
        }
    }
}
