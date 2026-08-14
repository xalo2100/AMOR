package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    suspend fun clearHistory(conversationId: String)

    @Query("UPDATE chat_messages SET isMediaUnlocked = 1 WHERE id = :messageId")
    suspend fun unlockMedia(messageId: Long)

    @Query("SELECT * FROM user_profiles WHERE id = 'current_user'")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM persona_customizations WHERE personaId = :personaId")
    suspend fun getPersonaCustomization(personaId: String): PersonaCustomizationEntity?

    @Query("SELECT * FROM persona_customizations")
    fun getAllPersonaCustomizations(): Flow<List<PersonaCustomizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePersonaCustomization(customization: PersonaCustomizationEntity)

    @Query("DELETE FROM persona_customizations WHERE personaId = :personaId")
    suspend fun deletePersonaCustomization(personaId: String)

    @Query("SELECT * FROM system_configs WHERE id = 'global_config'")
    fun getSystemConfig(): Flow<SystemConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSystemConfig(config: SystemConfigEntity)

    @Query("SELECT * FROM saved_accounts ORDER BY createdAt DESC")
    fun getAllSavedAccounts(): Flow<List<SavedAccountEntity>>

    @Query("SELECT * FROM saved_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): SavedAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAccount(account: SavedAccountEntity)

    @Query("DELETE FROM saved_accounts WHERE email = :email")
    suspend fun deleteAccount(email: String)
}
