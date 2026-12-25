package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RakshakDao {

    // Emergency Contacts
    @Query("SELECT * FROM emergency_contacts ORDER BY priorityOrder ASC, id ASC")
    fun getAllContacts(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun getContactsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<EmergencyContactEntity>)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteContactById(id: Int)

    // Survival & First Aid Guides
    @Query("SELECT * FROM survival_guides ORDER BY isBookmarked DESC, id ASC")
    fun getAllGuides(): Flow<List<SurvivalGuideEntity>>

    @Query("SELECT COUNT(*) FROM survival_guides")
    suspend fun getGuidesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuides(guides: List<SurvivalGuideEntity>)

    @Query("UPDATE survival_guides SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun updateGuideBookmark(id: Int, bookmarked: Boolean)

    // Offline Waypoints
    @Query("SELECT * FROM offline_waypoints ORDER BY isTarget DESC, createdAt DESC")
    fun getAllWaypoints(): Flow<List<OfflineWaypointEntity>>

    @Query("SELECT COUNT(*) FROM offline_waypoints")
    suspend fun getWaypointsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaypoint(waypoint: OfflineWaypointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaypoints(waypoints: List<OfflineWaypointEntity>)

    @Query("UPDATE offline_waypoints SET isTarget = CASE WHEN id = :targetId THEN 1 ELSE 0 END")
    suspend fun setActiveTargetWaypoint(targetId: Int)

    @Query("DELETE FROM offline_waypoints WHERE id = :id")
    suspend fun deleteWaypointById(id: Int)

    // Offline Resource Packs
    @Query("SELECT * FROM offline_packs ORDER BY isInstalled DESC, sizeMb ASC")
    fun getAllPacks(): Flow<List<OfflinePackEntity>>

    @Query("SELECT COUNT(*) FROM offline_packs")
    suspend fun getPacksCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPacks(packs: List<OfflinePackEntity>)

    @Query("UPDATE offline_packs SET isInstalled = :installed WHERE packId = :packId")
    suspend fun updatePackInstallStatus(packId: String, installed: Boolean)

    // Offline AI Chat Messages
    @Query("SELECT * FROM ai_chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<AiChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM ai_chat_messages")
    suspend fun getChatMessagesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearChatHistory()
}
