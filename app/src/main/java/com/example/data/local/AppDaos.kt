package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.DossierEntity
import com.example.data.model.GameEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getActiveUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isLoggedIn = 0")
    suspend fun clearActiveSession()

    @Query("DELETE FROM users")
    suspend fun clearUsers()
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games")
    fun getAllGames(): Flow<List<GameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>)

    @Query("UPDATE games SET isApprovedByParent = :isApproved WHERE id = :id")
    suspend fun updateGameApproval(id: Int, isApproved: Boolean)

    @Query("DELETE FROM games")
    suspend fun clearGames()
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<DeviceEntity>)

    @Query("UPDATE devices SET isBlocked = :isBlocked WHERE id = :id")
    suspend fun updateDeviceBlockStatus(id: Int, isBlocked: Boolean)

    @Query("DELETE FROM devices")
    suspend fun clearDevices()
}

@Dao
interface DossierDao {
    @Query("SELECT * FROM dossiers ORDER BY timestamp DESC")
    fun getAllDossiers(): Flow<List<DossierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDossier(dossier: DossierEntity)

    @Query("UPDATE dossiers SET isApproved = :approved, isRejected = :rejected, parentHardwareToken = :token WHERE id = :id")
    suspend fun updateDossierStatus(id: Int, approved: Boolean, rejected: Boolean, token: String)

    @Query("DELETE FROM dossiers")
    suspend fun clearDossiers()
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()
}
