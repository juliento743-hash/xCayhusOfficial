package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val parentEmail: String,
    val age: Int,
    val ageTier: String, // "Kids" (0-8), "Select" (9-15), "+16" (16+)
    val isVerified: Boolean = false,
    val faceVideoPath: String = "",
    val stationCertificateKey: String = "",
    val stationCertificateExpiry: Long = 0L,
    val passwordHash: String = "", // Saved securely
    val isChatMuted: Boolean = false,
    val isMicMuted: Boolean = false,
    val accountSuspendedUntil: Long = 0L,
    val isLoggedIn: Boolean = false
)

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val genre: String,
    val isViolent: Boolean,
    val isApprovedByParent: Boolean, // Toggles search display: if parent rejects, appears as "Juego inexistente"
    val creatorName: String,
    val playCount: Int,
    val rating: Float
)

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val deviceName: String,
    val ipAddress: String,
    val macAddress: String,
    val role: String, // "Kid's Device", "Mother's Device", "Father's Device", "Unknown"
    val isBlocked: Boolean = false
)

@Entity(tableName = "dossiers")
data class DossierEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameId: Int,
    val gameTitle: String,
    val violenceLevel: String, // "LOW", "MEDIUM", "HIGH"
    val impactAnalysis: String,
    val mechanicsDescription: String,
    val isApproved: Boolean = false,
    val isRejected: Boolean = false,
    val parentHardwareToken: String = "", // Physical device anchoring
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val receiverName: String,
    val messageText: String,
    val isApproved: Boolean,
    val flagType: String, // "NONE", "PERSONAL_INSULT", "RACISM", "VIOLENCE"
    val timestamp: Long = System.currentTimeMillis()
)
