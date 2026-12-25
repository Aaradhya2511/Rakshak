package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.OfflinePackEntity
import com.example.data.local.OfflineWaypointEntity
import com.example.data.local.RakshakDatabase
import com.example.data.local.RakshakRepository
import com.example.data.local.SurvivalGuideEntity
import com.example.util.HardwareSurvivalController
import com.example.util.TelemetryState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RakshakScreen {
    HOME,
    EMERGENCY,
    OFFLINE_AI,
    OFFLINE_MAPS,
    SURVIVAL_GUIDES,
    OFFLINE_DOWNLOADS
}

class RakshakViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RakshakDatabase.getInstance(application)
    private val repository = RakshakRepository(database.rakshakDao())
    val hardwareController = HardwareSurvivalController(application)

    private val _currentScreen = MutableStateFlow(RakshakScreen.HOME)
    val currentScreen: StateFlow<RakshakScreen> = _currentScreen.asStateFlow()

    private val _selectedGuideCategory = MutableStateFlow("All")
    val selectedGuideCategory: StateFlow<String> = _selectedGuideCategory.asStateFlow()

    private val _guideSearchQuery = MutableStateFlow("")
    val guideSearchQuery: StateFlow<String> = _guideSearchQuery.asStateFlow()

    private val _downloadingPackId = MutableStateFlow<String?>(null)
    val downloadingPackId: StateFlow<String?> = _downloadingPackId.asStateFlow()

    private val _showDeviceLabSheet = MutableStateFlow(false)
    val showDeviceLabSheet: StateFlow<Boolean> = _showDeviceLabSheet.asStateFlow()

    val telemetry: StateFlow<TelemetryState> = hardwareController.telemetry

    val contacts: StateFlow<List<EmergencyContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val guides: StateFlow<List<SurvivalGuideEntity>> = repository.allGuides
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waypoints: StateFlow<List<OfflineWaypointEntity>> = repository.allWaypoints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val packs: StateFlow<List<OfflinePackEntity>> = repository.allPacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<AiChatMessageEntity>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Seed offline database and probe device RAM/Storage/Permissions on IO thread.
        // Do NOT start continuous compass sensors on Home Screen startup.
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeedData()
            hardwareController.refreshHardwareProfileAsync()
        }
    }

    fun navigateTo(screen: RakshakScreen) {
        _currentScreen.value = screen
    }

    fun navigateHome(): Boolean {
        return if (_currentScreen.value != RakshakScreen.HOME) {
            _currentScreen.value = RakshakScreen.HOME
            true
        } else {
            false
        }
    }

    fun startCompassForActiveScreen() {
        hardwareController.startCompassSensors()
    }

    fun stopCompassForInactiveScreen() {
        hardwareController.stopCompassSensors()
    }

    fun refreshPermissionsAndLocation() {
        hardwareController.refreshPermissionAndGpsStatus()
    }

    fun setShowDeviceLabSheet(visible: Boolean) {
        _showDeviceLabSheet.value = visible
    }

    fun setGuideCategory(category: String) {
        _selectedGuideCategory.value = category
    }

    fun setGuideSearchQuery(query: String) {
        _guideSearchQuery.value = query
    }

    fun toggleSosSiren() {
        hardwareController.toggleSosSiren(viewModelScope)
    }

    fun toggleMorseTorch() {
        hardwareController.toggleMorseTorch(viewModelScope)
    }

    fun dialNumber(phone: String) {
        hardwareController.dialEmergencyNumber(phone)
    }

    fun sendSosSms(phone: String) {
        hardwareController.sendSosSmsBroadcast(phone)
    }

    fun requestLiveGps() {
        hardwareController.requestLiveGpsUpdates()
    }

    fun rotateHeading(delta: Float) {
        hardwareController.adjustManualBearing(delta)
    }

    fun toggleCompassLock() {
        hardwareController.toggleCompassLock()
    }

    fun addEmergencyContact(name: String, role: String, phone: String) {
        viewModelScope.launch {
            repository.addContact(name, role, phone)
        }
    }

    fun deleteEmergencyContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }

    fun toggleGuideBookmark(id: Int, currentBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleGuideBookmark(id, !currentBookmarked)
        }
    }

    fun addOfflineWaypoint(
        title: String,
        category: String,
        lat: Double,
        lon: Double,
        elevation: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addWaypoint(title, category, lat, lon, elevation, notes)
        }
    }

    fun setTargetWaypoint(id: Int) {
        viewModelScope.launch {
            repository.setActiveTargetWaypoint(id)
        }
    }

    fun deleteWaypoint(id: Int) {
        viewModelScope.launch {
            repository.deleteWaypoint(id)
        }
    }

    fun togglePackInstall(pack: OfflinePackEntity) {
        viewModelScope.launch {
            if (!pack.isInstalled) {
                _downloadingPackId.value = pack.packId
                delay(750)
                repository.updatePackInstalled(pack.packId, true)
                _downloadingPackId.value = null
            } else {
                repository.updatePackInstalled(pack.packId, false)
            }
        }
    }

    fun sendAiMessage(query: String) {
        viewModelScope.launch {
            repository.sendOfflineAiQuery(query)
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        hardwareController.stopSosSiren()
        hardwareController.stopMorseTorch()
        hardwareController.stopAllSensorsAndGps()
    }
}
