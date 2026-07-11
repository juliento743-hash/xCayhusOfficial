package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.BiometricResult
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.DossierEntity
import com.example.data.model.GameEntity
import com.example.data.model.UserEntity
import com.example.data.repository.PlatformRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PlatformRepository(application)

    // --- Core states ---
    val activeUser: StateFlow<UserEntity?> = repository.activeUserFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val games: StateFlow<List<GameEntity>> = repository.allGamesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val devices: StateFlow<List<DeviceEntity>> = repository.allDevicesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val dossiers: StateFlow<List<DossierEntity>> = repository.allDossiersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- UI/Navigation States ---
    private val _currentScreen = MutableStateFlow("landing") // "landing", "register", "biometrics", "hub", "parents"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Tab inside the child Gamer Hub ("lobby", "sandbox", "chat", "radar")
    private val _activeHubTab = MutableStateFlow("lobby")
    val activeHubTab: StateFlow<String> = _activeHubTab.asStateFlow()

    // Tab inside the parents' dashboard ("dashboard", "live", "devices", "dossiers", "jtc")
    private val _activeParentsTab = MutableStateFlow("dashboard")
    val activeParentsTab: StateFlow<String> = _activeParentsTab.asStateFlow()

    // --- Sandbox 3D States ---
    private val _avatarSkinColor = MutableStateFlow("#3F51B5") // Hex string
    val avatarSkinColor: StateFlow<String> = _avatarSkinColor.asStateFlow()

    private val _avatarShirt = MutableStateFlow("Camiseta Militar JTC") // "Camiseta Militar JTC", "Traje Criptográfico", "Armadura Dorada"
    val avatarShirt: StateFlow<String> = _avatarShirt.asStateFlow()

    private val _avatarAccessory = MutableStateFlow("Casco de Combate") // "Ninguno", "Casco de Combate", "Auriculares Gamer", "Visor Holográfico"
    val avatarAccessory: StateFlow<String> = _avatarAccessory.asStateFlow()

    private val _sandboxBlocks = MutableStateFlow(listOf(
        SandboxBlock(0f, 0f, 0f, "#E91E63", "Bloque Base"),
        SandboxBlock(1f, 0f, 1f, "#00E676", "Bloque Base"),
        SandboxBlock(-1f, 0f, 1f, "#29B6F6", "Energía")
    ))
    val sandboxBlocks: StateFlow<List<SandboxBlock>> = _sandboxBlocks.asStateFlow()

    // Live viewport positions for gameplay streaming (Simulates the Child screen live view for parents)
    private val _childPlayerX = MutableStateFlow(0f)
    val childPlayerX: StateFlow<Float> = _childPlayerX.asStateFlow()

    private val _childPlayerY = MutableStateFlow(0f)
    val childPlayerY: StateFlow<Float> = _childPlayerY.asStateFlow()

    private val _currentGamePlaying = MutableStateFlow<GameEntity?>(null)
    val currentGamePlaying: StateFlow<GameEntity?> = _currentGamePlaying.asStateFlow()

    // --- Progress & Scanning States ---
    private val _isScanningNetwork = MutableStateFlow(false)
    val isScanningNetwork: StateFlow<Boolean> = _isScanningNetwork.asStateFlow()

    private val _biometricStep = MutableStateFlow("idle") // "idle", "request_permissions", "ready", "recording", "processing", "success", "fail"
    val biometricStep: StateFlow<String> = _biometricStep.asStateFlow()

    private val _biometricResultText = MutableStateFlow("")
    val biometricResultText: StateFlow<String> = _biometricResultText.asStateFlow()

    private val _biometricInstructions = MutableStateFlow("Prepárese para liveness...")
    val biometricInstructions: StateFlow<String> = _biometricInstructions.asStateFlow()

    // --- Alerts & Notifications ---
    private val _alertNotification = MutableStateFlow<String?>(null)
    val alertNotification: StateFlow<String?> = _alertNotification.asStateFlow()

    // --- Cryptography Rotation Global Expulsion Count Down ---
    private val _jtcCountdownSeconds = MutableStateFlow(5400) // 1h 30m starting points
    val jtcCountdownSeconds: StateFlow<Int> = _jtcCountdownSeconds.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializePrepopulatedGames()
            // Periodic local loops
            startSimulationTicks()
        }
    }

    private fun startSimulationTicks() {
        // Periodic simulation of game play movement for parent's real-time visor
        viewModelScope.launch {
            while (true) {
                delay(800)
                if (currentGamePlaying.value != null) {
                    _childPlayerX.value = _childPlayerX.value + Random.nextFloat() * 2f - 1f
                    _childPlayerY.value = _childPlayerY.value + Random.nextFloat() * 2f - 1f
                    if (_childPlayerX.value < -10f) _childPlayerX.value = -10f
                    if (_childPlayerX.value > 10f) _childPlayerX.value = 10f
                    if (_childPlayerY.value < -10f) _childPlayerY.value = -10f
                    if (_childPlayerY.value > 10f) _childPlayerY.value = 10f
                }
            }
        }

        // Crypto timer tick
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_jtcCountdownSeconds.value > 0) {
                    _jtcCountdownSeconds.value -= 1
                } else {
                    // Trigger global expulsion maintenance
                    _jtcCountdownSeconds.value = 5400
                    triggerGlobalMaintenanceExpulsion()
                }
            }
        }
    }

    private fun triggerGlobalMaintenanceExpulsion() {
        viewModelScope.launch {
            _alertNotification.value = "CRITICAL JTC SECURITY: Ciclo de 4 meses de certificados de Estación expirado. Reiniciando certificados..."
            delay(5000)
            logout()
            _currentScreen.value = "landing"
            _alertNotification.value = null
        }
    }

    // --- Screen / Navigation Management ---
    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun setHubTab(tab: String) {
        _activeHubTab.value = tab
    }

    fun setParentsTab(tab: String) {
        _activeParentsTab.value = tab
    }

    // --- Registration & Auth ---
    fun registerUser(username: String, email: String, parentEmail: String, age: Int, pass: String) {
        viewModelScope.launch {
            repository.registerOrUpdateUser(username, email, parentEmail, age, pass)
            _currentScreen.value = "biometrics"
        }
    }

    fun loginUser(email: String, pass: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.loginUser(email, pass)
            onResult(success)
            if (success) {
                val active = repository.getActiveUser()
                if (active != null) {
                    if (active.isVerified) {
                        _currentScreen.value = "hub"
                    } else {
                        _currentScreen.value = "biometrics"
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentGamePlaying.value = null
            _currentScreen.value = "landing"
        }
    }

    // --- Biometric Liveness Verification Flow ---
    fun startBiometrics() {
        _biometricStep.value = "ready"
        _biometricInstructions.value = "Mantenga la cabeza firme en el círculo"
    }

    fun startLivenessVideoRecording() {
        viewModelScope.launch {
            _biometricStep.value = "recording"

            // Phase 1: Look right
            _biometricInstructions.value = "Gire la cabeza a la DERECHA ▶"
            delay(3000)

            // Phase 2: Look left
            _biometricInstructions.value = "Gire la cabeza a la IZQUIERDA ◀"
            delay(3000)

            // Phase 3: Look up
            _biometricInstructions.value = "Mire hacia ARRIBA ▲"
            delay(3000)

            // Phase 4: Read legal text
            _biometricInstructions.value = "Lea en voz alta: 'Esta cuenta va dirigida para mi persona y no puede ser delegada a otra persona sin consentimiento de un adulto.'"
            delay(6000)

            // Phase 5: Processing AI
            _biometricInstructions.value = "Sincronizando con xCayhus JTC Core y analizando spoofing/deepfakes..."
            _biometricStep.value = "processing"
            delay(4000)

            // Evaluate biometrics with AI
            val result = repository.performBiometricVerification()
            if (!result.isSpoofDetected && result.legalTextMatchPercent >= 80) {
                _biometricStep.value = "success"
                _biometricResultText.value = result.statusMessage
                delay(3000)
                _currentScreen.value = "hub"
            } else {
                _biometricStep.value = "fail"
                _biometricResultText.value = result.statusMessage
            }
        }
    }

    // --- 3D Avatar & Game Play Simulations ---
    fun updateAvatarColor(hex: String) {
        _avatarSkinColor.value = hex
    }

    fun updateAvatarShirt(shirt: String) {
        _avatarShirt.value = shirt
    }

    fun updateAvatarAccessory(accessory: String) {
        _avatarAccessory.value = accessory
    }

    fun addSandboxBlock(x: Float, y: Float, z: Float, hex: String, blockType: String) {
        val newList = _sandboxBlocks.value.toMutableList()
        newList.add(SandboxBlock(x, y, z, hex, blockType))
        _sandboxBlocks.value = newList
    }

    fun clearSandboxWorld() {
        _sandboxBlocks.value = emptyList()
    }

    fun launchGame(game: GameEntity) {
        val user = activeUser.value ?: return

        // 1. Check if user belongs to the required age class
        if (user.ageTier == "Kids" && game.isViolent) {
            _alertNotification.value = "SEGURIDAD xCAYHUS: Chat bloqueado y juegos violentos restringidos para categoría Kids (0-8 años)."
            viewModelScope.launch {
                delay(3500)
                _alertNotification.value = null
            }
            return
        }

        // 2. Check if SELECT requires approval dossier
        if (user.ageTier == "Select" && game.isViolent && !game.isApprovedByParent) {
            // Initiate parental approval request dossier
            viewModelScope.launch {
                _alertNotification.value = "ANCLAJE PARENTAL: Generando Dossier de Impacto de Combate para el Tutor..."
                val dossier = repository.requestGameAccess(game, user.username)
                delay(2500)
                _alertNotification.value = "DOSSIER ENVIADO: El tutor (${user.parentEmail}) debe autorizar este juego desde xCayhus Parents."
                delay(3500)
                _alertNotification.value = null
            }
            return
        }

        // 3. Otherwise, play!
        _currentGamePlaying.value = game
    }

    fun stopPlaying() {
        _currentGamePlaying.value = null
    }

    // --- Family Radar Network Scanner ---
    fun scanWifiRadar() {
        viewModelScope.launch {
            _isScanningNetwork.value = true
            delay(3500) // Realistic scanning delays
            repository.scanLocalWifiNetwork()
            _isScanningNetwork.value = false

            // Automatically alert if an unknown threat is detected (e.g. Unknown device connected)
            _alertNotification.value = "RADAR ALERTA: Detectado Dispositivo Desconocido en el Router Local. Se recomienda restricción."
            delay(4000)
            _alertNotification.value = null
        }
    }

    fun blockNetworkDevice(id: Int, isBlocked: Boolean) {
        viewModelScope.launch {
            repository.blockDevice(id, isBlocked)
        }
    }

    // --- Chat Room Mod Actions ---
    fun sendChatMessage(text: String) {
        val user = activeUser.value ?: return

        // Check if child is suspended/locked
        if (user.accountSuspendedUntil > System.currentTimeMillis()) {
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val dateStr = formatter.format(Date(user.accountSuspendedUntil))
            _alertNotification.value = "SANCIONADO: Tu cuenta está suspendida por moderación semántica hasta las $dateStr."
            viewModelScope.launch {
                delay(3000)
                _alertNotification.value = null
            }
            return
        }

        if (user.isChatMuted) {
            _alertNotification.value = "SILENCIADO: El chat o el micrófono han sido desactivados temporalmente por el control parental."
            viewModelScope.launch {
                delay(3000)
                _alertNotification.value = null
            }
            return
        }

        viewModelScope.launch {
            repository.postChatMessage(user.username, text)
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatMessages()
        }
    }

    // --- Parental Controls (xCayhus Parents Panel) ---
    fun parentApproveDossier(id: Int, gameId: Int, approve: Boolean) {
        viewModelScope.launch {
            repository.processDossierApproval(id, gameId, approve)
        }
    }

    fun parentBanUser(suspendMs: Long) {
        viewModelScope.launch {
            val user = activeUser.value ?: return@launch
            val updated = user.copy(
                accountSuspendedUntil = if (suspendMs == -1L) Long.MAX_VALUE else (System.currentTimeMillis() + suspendMs)
            )
            repository.updateActiveUser(updated)
        }
    }

    fun parentPardonUser() {
        viewModelScope.launch {
            val user = activeUser.value ?: return@launch
            val updated = user.copy(
                accountSuspendedUntil = 0L,
                isChatMuted = false,
                isMicMuted = false
            )
            repository.updateActiveUser(updated)
        }
    }

    fun parentSetChatMuted(mute: Boolean) {
        viewModelScope.launch {
            val user = activeUser.value ?: return@launch
            val updated = user.copy(isChatMuted = mute)
            repository.updateActiveUser(updated)
        }
    }

    fun parentSetMicMuted(mute: Boolean) {
        viewModelScope.launch {
            val user = activeUser.value ?: return@launch
            val updated = user.copy(isMicMuted = mute)
            repository.updateActiveUser(updated)
        }
    }

    fun getJtcKeys(): Map<String, String> {
        return repository.getCurrentJtcKeyInfo()
    }

    fun clearAlert() {
        _alertNotification.value = null
    }
}

data class SandboxBlock(
    val x: Float,
    val y: Float,
    val z: Float,
    val colorHex: String,
    val label: String
)
