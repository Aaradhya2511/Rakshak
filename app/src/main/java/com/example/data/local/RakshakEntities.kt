package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val role: String,
    val phoneNumber: String,
    val isOfficialHelpline: Boolean = false,
    val priorityOrder: Int = 10
)

@Entity(tableName = "survival_guides")
data class SurvivalGuideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val hindiSubtitle: String,
    val category: String,
    val severity: String, // CRITICAL, HIGH, ESSENTIAL
    val summary: String,
    val stepsJoined: String, // separated by "||"
    val doNotWarning: String,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "offline_waypoints")
data class OfflineWaypointEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // SHELTER, HOSPITAL, WATER, CAMP, EXTRACTION
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Int,
    val notes: String,
    val isTarget: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val packId: String,
    val title: String,
    val category: String, // AI_MODEL, TOPO_MAP, MEDICAL_DB, VOICE_PACK
    val description: String,
    val sizeMb: Int,
    val ramImpactMb: Int,
    val isInstalled: Boolean,
    val version: String
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isUser: Boolean,
    val text: String,
    val triageTag: String = "OFFLINE RAG",
    val latencyMs: Int = 18,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklist_steps")
data class ChecklistStepEntity(
    @PrimaryKey val stepId: String,
    val phase: String,
    val stepNumber: Int,
    val title: String,
    val detailHinglish: String,
    val commandHint: String = "",
    val isCompleted: Boolean = false
)
