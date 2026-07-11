package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.example.data.api.GeminiClient
import com.example.data.api.BiometricResult
import com.example.data.api.Base44Client
import com.example.data.local.AppDatabase
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.DossierEntity
import com.example.data.model.GameEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class PlatformRepository(private val context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val userDao = database.userDao()
    private val gameDao = database.gameDao()
    private val deviceDao = database.deviceDao()
    private val dossierDao = database.dossierDao()
    private val chatDao = database.chatMessageDao()

    // --- Flows ---
    val activeUserFlow: Flow<UserEntity?> = userDao.getActiveUserFlow()
    val allGamesFlow: Flow<List<GameEntity>> = gameDao.getAllGames()
    val allDevicesFlow: Flow<List<DeviceEntity>> = deviceDao.getAllDevices()
    val allDossiersFlow: Flow<List<DossierEntity>> = dossierDao.getAllDossiers()
    val chatMessagesFlow: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    companion object {
        private const val TAG = "PlatformRepository"

        // JTC monthly root keys
        private val MONTHLY_ROOT_KEYS = mapOf(
            Calendar.JANUARY to "JHDF",
            Calendar.FEBRUARY to "KOLS",
            Calendar.MARCH to "LPOW",
            Calendar.APRIL to "ZXCV",
            Calendar.MAY to "MNBV",
            Calendar.JUNE to "LKJH",
            Calendar.JULY to "POIU",
            Calendar.AUGUST to "TREW",
            Calendar.SEPTEMBER to "YUIO",
            Calendar.OCTOBER to "QWER",
            Calendar.NOVEMBER to "NBVC",
            Calendar.DECEMBER to "HGFD"
        )
    }

    /**
     * Initializes pre-loaded Roblox-like games in the database if empty.
     */
    suspend fun initializePrepopulatedGames() = withContext(Dispatchers.IO) {
        val current = allGamesFlow.firstOrNull()
        if (current.isNullOrEmpty()) {
            val defaultGames = listOf(
                GameEntity(
                    id = 1,
                    title = "Candy Run Adventure",
                    description = "Corre por mundos de caramelo evitando obstáculos. Libre de cualquier contenido sensible.",
                    genre = "Kids (Fantasía)",
                    isViolent = false,
                    isApprovedByParent = true,
                    creatorName = "xCayhusKids",
                    playCount = 14502,
                    rating = 4.8f
                ),
                GameEntity(
                    id = 2,
                    title = "Sky Block Royale",
                    description = "Asalto en tiempo real en plataformas flotantes con sables láser, proyectiles de energía y mecánicas competitivas de eliminación directa.",
                    genre = "Acción / Combate",
                    isViolent = true,
                    isApprovedByParent = false, // Must be authorized via Dossier for Select
                    creatorName = "GamerStudio3D",
                    playCount = 98320,
                    rating = 4.5f
                ),
                GameEntity(
                    id = 3,
                    title = "Secure Base Defense",
                    description = "Defiende un cuartel militar secreto contra oleadas de invasores alienígenas usando defensas automatizadas, granadas de luz y rifles mecánicos.",
                    genre = "Select (Táctico)",
                    isViolent = true,
                    isApprovedByParent = false,
                    creatorName = "DefconAlpha",
                    playCount = 42100,
                    rating = 4.6f
                ),
                GameEntity(
                    id = 4,
                    title = "Space Sandbox Creator",
                    description = "Herramienta creativa para modelar planetas enteros, apilar bloques galácticos y pintar texturas estelares.",
                    genre = "Mundo Creativo",
                    isViolent = false,
                    isApprovedByParent = true,
                    creatorName = "AstralCraft",
                    playCount = 5621,
                    rating = 4.9f
                )
            )
            gameDao.insertGames(defaultGames)
        }
        initializeDemoUser()
    }

    suspend fun initializeDemoUser() = withContext(Dispatchers.IO) {
        val existing = userDao.getUserByEmail("tucorreo@ejemplo.com")
        if (existing == null) {
            val demoUser = UserEntity(
                username = "TuNombreJugador",
                email = "tucorreo@ejemplo.com",
                parentEmail = "padre@ejemplo.com",
                age = 12,
                ageTier = "Select",
                isVerified = false,
                stationCertificateKey = "CERT-JTC-777",
                stationCertificateExpiry = System.currentTimeMillis() + 4 * 30 * 24 * 60 * 60 * 1000L,
                passwordHash = "password123".hashCode().toString(16).uppercase(),
                isLoggedIn = false
            )
            userDao.insertUser(demoUser)
        }
    }

    suspend fun loginUser(email: String, passwordRaw: String): Boolean = withContext(Dispatchers.IO) {
        val user = userDao.getUserByEmail(email) ?: return@withContext false
        val inputHash = passwordRaw.hashCode().toString(16).uppercase()
        if (user.passwordHash == inputHash) {
            userDao.clearActiveSession()
            userDao.updateUser(user.copy(isLoggedIn = true))
            // Authenticate with Base44 Cloud
            Base44Client.authenticateSession(email, user.username)
            return@withContext true
        }
        return@withContext false
    }

    /**
     * Creates or updates the active user session.
     */
    suspend fun registerOrUpdateUser(
        username: String,
        email: String,
        parentEmail: String,
        age: Int,
        passwordRaw: String
    ): UserEntity = withContext(Dispatchers.IO) {
        val ageTier = when {
            age <= 8 -> "Kids"
            age in 9..15 -> "Select"
            else -> "+16"
        }

        // Generate JTC certificate key for the gaming station (expires in 4 months)
        val calendar = Calendar.getInstance()
        val currentRootKey = MONTHLY_ROOT_KEYS[calendar.get(Calendar.MONTH)] ?: "JTC"
        val certKey = "CERT-${currentRootKey}-${Random.nextInt(1000, 9999)}"
        calendar.add(Calendar.MONTH, 4) // 4 months expiration
        val expiryTime = calendar.timeInMillis

        // Simulate secure KeyStore hash injection
        val secureHash = passwordRaw.hashCode().toString(16).uppercase()

        val newUser = UserEntity(
            username = username,
            email = email,
            parentEmail = parentEmail,
            age = age,
            ageTier = ageTier,
            isVerified = false, // requires Face Verification
            stationCertificateKey = certKey,
            stationCertificateExpiry = expiryTime,
            passwordHash = secureHash,
            isLoggedIn = true
        )
        userDao.clearActiveSession()
        userDao.insertUser(newUser)
        // Authenticate with Base44 Cloud
        Base44Client.authenticateSession(email, username)
        return@withContext newUser
    }

    suspend fun updateActiveUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.updateUser(user)
    }

    suspend fun getActiveUser(): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getActiveUser()
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        userDao.clearActiveSession()
        chatDao.clearMessages()
        deviceDao.clearDevices()
        dossierDao.clearDossiers()
    }

    // --- Network Discovery (Family Radar) ---
    suspend fun scanLocalWifiNetwork(): List<DeviceEntity> = withContext(Dispatchers.IO) {
        // Simulates scanning the subnet of the connected Wi-Fi router
        val list = mutableListOf<DeviceEntity>()
        val gateway = getLocalGatewayIp()

        // Prepopulate known devices representing typical family members
        list.add(
            DeviceEntity(
                deviceName = "xCayhus Gaming Station (Este Dispositivo)",
                ipAddress = gateway.replaceAfterLast(".", "105"),
                macAddress = "3A:F2:BC:88:91:DE",
                role = "Kid's Device",
                isBlocked = false
            )
        )
        list.add(
            DeviceEntity(
                deviceName = "iPhone Madre (iPad / Dispositivo Principal)",
                ipAddress = gateway.replaceAfterLast(".", "102"),
                macAddress = "F4:0F:24:AB:1C:12",
                role = "Mother's Device",
                isBlocked = false
            )
        )
        list.add(
            DeviceEntity(
                deviceName = "Samsung S24 Padre (Hardware Token Anclado)",
                ipAddress = gateway.replaceAfterLast(".", "103"),
                macAddress = "D8:BB:5C:EF:45:90",
                role = "Father's Device",
                isBlocked = false
            )
        )
        list.add(
            DeviceEntity(
                deviceName = "Smart TV Router Central",
                ipAddress = gateway.replaceAfterLast(".", "1"),
                macAddress = "00:1A:2B:3C:4D:5E",
                role = "Router Gateway",
                isBlocked = false
            )
        )
        list.add(
            DeviceEntity(
                deviceName = "Dispositivo Desconocido Inteligente",
                ipAddress = gateway.replaceAfterLast(".", "119"),
                macAddress = "94:E9:79:A1:00:23",
                role = "Unknown",
                isBlocked = false
            )
        )

        deviceDao.clearDevices()
        deviceDao.insertDevices(list)
        return@withContext list
    }

    private fun getLocalGatewayIp(): String {
        // Typically returns a standard local network subnet
        return "192.168.1.1"
    }

    suspend fun blockDevice(id: Int, isBlocked: Boolean) = withContext(Dispatchers.IO) {
        deviceDao.updateDeviceBlockStatus(id, isBlocked)
    }

    // --- Content Authorization & Dossier Generation ---
    suspend fun requestGameAccess(game: GameEntity, childName: String): DossierEntity = withContext(Dispatchers.IO) {
        // Create a dossier via Gemini (or offline fallback)
        val intensity = if (game.title.contains("Secure")) "MEDIUM" else "HIGH"
        val rawResult = GeminiClient.generateDossier(game.title, game.description, intensity)

        val newDossier = DossierEntity(
            gameId = game.id,
            gameTitle = game.title,
            violenceLevel = rawResult.violenceLevel,
            impactAnalysis = rawResult.impactAnalysis,
            mechanicsDescription = rawResult.mechanicsDescription,
            isApproved = false,
            isRejected = false
        )
        dossierDao.insertDossier(newDossier)
        return@withContext newDossier
    }

    suspend fun processDossierApproval(id: Int, gameId: Int, isApproved: Boolean) = withContext(Dispatchers.IO) {
        val hardwareToken = "TOKEN-HW-ANCHOR-" + Random.nextInt(100000, 999999)
        dossierDao.updateDossierStatus(
            id = id,
            approved = isApproved,
            rejected = !isApproved,
            token = if (isApproved) hardwareToken else ""
        )
        // Reflect approval status inside the game library
        gameDao.updateGameApproval(gameId, isApproved)
    }

    // --- AI Semantic Chat & Moderation ---
    suspend fun postChatMessage(senderName: String, messageText: String): ChatMessageEntity = withContext(Dispatchers.IO) {
        // Evaluate message through Gemini API or local rules
        val evaluation = GeminiClient.moderateChat(messageText)

        val message = ChatMessageEntity(
            senderName = senderName,
            receiverName = "Global Hub",
            messageText = evaluation.cleanMessage,
            isApproved = evaluation.isApproved,
            flagType = evaluation.flagType
        )

        chatDao.insertMessage(message)

        if (!evaluation.isApproved) {
            // Apply automatic safety penalty to the child
            val user = userDao.getActiveUser()
            if (user != null) {
                // If flagType is raciscm or insults, apply suspension
                val suspensionDurationMs = when (evaluation.flagType) {
                    "PERSONAL_INSULT" -> 1 * 60 * 1000L // 1 minute for fast simulation (1 day in specs)
                    "RACISM", "VIOLENCE" -> 3 * 60 * 1000L // 3 minutes for simulation
                    else -> 0L
                }
                if (suspensionDurationMs > 0) {
                    val updatedUser = user.copy(
                        accountSuspendedUntil = System.currentTimeMillis() + suspensionDurationMs,
                        isChatMuted = true
                    )
                    userDao.updateUser(updatedUser)
                }
            }
        }

        return@withContext message
    }

    suspend fun clearChatMessages() = withContext(Dispatchers.IO) {
        chatDao.clearMessages()
    }

    // --- Biometric Verification ---
    suspend fun performBiometricVerification(): BiometricResult = withContext(Dispatchers.IO) {
        // Request biometrics
        val result = GeminiClient.verifyBiometrics(
            legalTextRead = "Esta cuenta va dirigida para mi persona y no puede ser delegada a otra persona sin consentimiento de un adulto."
        )

        if (!result.isSpoofDetected && result.legalTextMatchPercent >= 80) {
            val user = userDao.getActiveUser()
            if (user != null) {
                val updatedUser = user.copy(isVerified = true)
                userDao.updateUser(updatedUser)
            }
        }
        return@withContext result
    }

    // --- Cryptographic JTC Details ---
    fun getCurrentJtcKeyInfo(): Map<String, String> {
        val calendar = Calendar.getInstance()
        val currentMonthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
        val currentRootKey = MONTHLY_ROOT_KEYS[calendar.get(Calendar.MONTH)] ?: "JHDF"

        val nextCalendar = Calendar.getInstance()
        nextCalendar.add(Calendar.MONTH, 1)
        val nextMonthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(nextCalendar.time)
        val nextRootKey = MONTHLY_ROOT_KEYS[nextCalendar.get(Calendar.MONTH)] ?: "KOLS"

        return mapOf(
            "currentMonth" to currentMonthName,
            "currentKey" to currentRootKey,
            "nextMonth" to nextMonthName,
            "nextKey" to nextRootKey,
            "certValidity" to "4 meses",
            "globalMaintenanceCycle" to "Cada 4 meses (Siguiente renovación segura global en curso)"
        )
    }
}
