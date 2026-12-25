package com.example.data.local

import kotlinx.coroutines.flow.Flow

class RakshakRepository(private val dao: RakshakDao) {

    val allContacts: Flow<List<EmergencyContactEntity>> = dao.getAllContacts()
    val allGuides: Flow<List<SurvivalGuideEntity>> = dao.getAllGuides()
    val allWaypoints: Flow<List<OfflineWaypointEntity>> = dao.getAllWaypoints()
    val allPacks: Flow<List<OfflinePackEntity>> = dao.getAllPacks()
    val allChatMessages: Flow<List<AiChatMessageEntity>> = dao.getAllChatMessages()

    suspend fun ensureSeedData() {
        if (dao.getContactsCount() == 0) {
            dao.insertContacts(OfflineSurvivalEngine.defaultContacts())
        }
        // Upsert bundled guides and module packs by primary key
        // so corrected medical text and honest module descriptions stay up-to-date
        // without altering user-added emergency contacts or waypoints.
        dao.insertGuides(OfflineSurvivalEngine.defaultGuides())
        if (dao.getWaypointsCount() == 0) {
            dao.insertWaypoints(OfflineSurvivalEngine.defaultWaypoints())
        }
        dao.insertPacks(OfflineSurvivalEngine.defaultPacks())

        if (dao.getChatMessagesCount() == 0) {
            dao.insertChatMessage(
                AiChatMessageEntity(
                    isUser = false,
                    text = "Namaste! Main Rakshak Offline Survival Triage Assistant hoon (Local Rule-Based Keyword Matcher).\n\nInternet band hone par bhi aap mujhse CPR, Snakebite (Saanp kaatna), Severe Bleeding, Water Purification, Thermal Burn, Earthquake/Flood ya Forest Survival ke baare mein pooch sakte hain.",
                    triageTag = "KEYWORD MATCHER • OFFLINE",
                    latencyMs = 2
                )
            )
        }
    }

    suspend fun addContact(name: String, role: String, phone: String) {
        dao.insertContact(
            EmergencyContactEntity(
                name = name.trim(),
                role = role.trim().ifEmpty { "Personal Emergency Contact" },
                phoneNumber = phone.trim(),
                isOfficialHelpline = false,
                priorityOrder = 20
            )
        )
    }

    suspend fun deleteContact(id: Int) = dao.deleteContactById(id)

    suspend fun toggleGuideBookmark(id: Int, bookmarked: Boolean) =
        dao.updateGuideBookmark(id, bookmarked)

    suspend fun addWaypoint(
        title: String,
        category: String,
        lat: Double,
        lon: Double,
        elevation: Int,
        notes: String
    ) {
        dao.insertWaypoint(
            OfflineWaypointEntity(
                title = title.trim(),
                category = category,
                latitude = lat,
                longitude = lon,
                elevationMeters = elevation,
                notes = notes.trim().ifEmpty { "Field logged offline coordinate" },
                isTarget = false
            )
        )
    }

    suspend fun setActiveTargetWaypoint(id: Int) = dao.setActiveTargetWaypoint(id)

    suspend fun deleteWaypoint(id: Int) = dao.deleteWaypointById(id)

    suspend fun updatePackInstalled(packId: String, installed: Boolean) =
        dao.updatePackInstallStatus(packId, installed)

    suspend fun sendOfflineAiQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        dao.insertChatMessage(
            AiChatMessageEntity(
                isUser = true,
                text = trimmed,
                triageTag = "USER QUERY",
                latencyMs = 0
            )
        )
        val response = OfflineSurvivalEngine.generateOfflineResponse(trimmed)
        dao.insertChatMessage(
            AiChatMessageEntity(
                isUser = false,
                text = response.answer,
                triageTag = response.triageTag,
                latencyMs = response.latencyMs
            )
        )
    }

    suspend fun clearChatHistory() {
        dao.clearChatHistory()
        ensureSeedData()
    }
}
