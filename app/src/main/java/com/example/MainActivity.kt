package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RakshakScreen
import com.example.ui.RakshakViewModel
import com.example.ui.screens.DeviceDiagnosticsBottomSheet
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OfflineAiScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.OfflineMapsScreen
import com.example.ui.screens.SurvivalGuidesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RescueCrimson
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                RakshakAiApp()
            }
        }
    }
}

private data class NavTabItem(
    val screen: RakshakScreen,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RakshakAiApp(viewModel: RakshakViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val guides by viewModel.guides.collectAsStateWithLifecycle()
    val waypoints by viewModel.waypoints.collectAsStateWithLifecycle()
    val packs by viewModel.packs.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedGuideCategory by viewModel.selectedGuideCategory.collectAsStateWithLifecycle()
    val guideSearchQuery by viewModel.guideSearchQuery.collectAsStateWithLifecycle()
    val showDeviceLabSheet by viewModel.showDeviceLabSheet.collectAsStateWithLifecycle()

    val navItems = listOf(
        NavTabItem(
            screen = RakshakScreen.HOME,
            labelRes = R.string.nav_home,
            selectedIcon = Icons.Filled.Shield,
            unselectedIcon = Icons.Outlined.Shield,
            testTag = "nav_tab_home"
        ),
        NavTabItem(
            screen = RakshakScreen.EMERGENCY,
            labelRes = R.string.nav_emergency,
            selectedIcon = Icons.Filled.HealthAndSafety,
            unselectedIcon = Icons.Outlined.HealthAndSafety,
            testTag = "nav_tab_emergency"
        ),
        NavTabItem(
            screen = RakshakScreen.OFFLINE_AI,
            labelRes = R.string.nav_ai,
            selectedIcon = Icons.Filled.Psychology,
            unselectedIcon = Icons.Outlined.Psychology,
            testTag = "nav_tab_ai"
        ),
        NavTabItem(
            screen = RakshakScreen.OFFLINE_MAPS,
            labelRes = R.string.nav_maps,
            selectedIcon = Icons.Filled.Explore,
            unselectedIcon = Icons.Outlined.Explore,
            testTag = "nav_tab_maps"
        ),
        NavTabItem(
            screen = RakshakScreen.SURVIVAL_GUIDES,
            labelRes = R.string.nav_guides,
            selectedIcon = Icons.Filled.MedicalServices,
            unselectedIcon = Icons.Outlined.MedicalServices,
            testTag = "nav_tab_guides"
        ),
        NavTabItem(
            screen = RakshakScreen.OFFLINE_DOWNLOADS,
            labelRes = R.string.nav_downloads,
            selectedIcon = Icons.Filled.CloudDownload,
            unselectedIcon = Icons.Outlined.CloudDownload,
            testTag = "nav_tab_downloads"
        )
    )

    val topTitle = when (currentScreen) {
        RakshakScreen.HOME -> "RAKSHAK AI"
        RakshakScreen.EMERGENCY -> "Emergency Assistance"
        RakshakScreen.OFFLINE_AI -> "Offline Survival Triage"
        RakshakScreen.OFFLINE_MAPS -> "Compass & Waypoints"
        RakshakScreen.SURVIVAL_GUIDES -> "Survival & First Aid"
        RakshakScreen.OFFLINE_DOWNLOADS -> "Offline Resource Vault"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (currentScreen == RakshakScreen.HOME) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_rakshak_logo),
                                contentDescription = "Rakshak AI Logo",
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = topTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (currentScreen != RakshakScreen.HOME) {
                        IconButton(
                            onClick = { viewModel.navigateHome() },
                            modifier = Modifier.testTag("top_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = Color.White
                            )
                        }
                    }
                },
                actions = {
                    // Auto-Detected Device Diagnostics Chip
                    Surface(
                        onClick = { viewModel.setShowDeviceLabSheet(true) },
                        color = SlateSurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .widthIn(max = 175.dp)
                            .testTag("top_oppo_lab_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = "Device Hardware Lab",
                                tint = TacticalAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = telemetry.deviceName.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.sp,
                                color = TacticalAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                tonalElevation = 8.dp
            ) {
                navItems.forEach { item ->
                    val selected = currentScreen == item.screen
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.navigateTo(item.screen) },
                        modifier = Modifier.testTag(item.testTag),
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = stringResource(item.labelRes)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(item.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (item.screen == RakshakScreen.EMERGENCY) RescueCrimson else RescueOrange,
                            selectedTextColor = Color.White,
                            indicatorColor = SlateSurfaceVariant,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                RakshakScreen.HOME -> HomeScreen(
                    telemetry = telemetry,
                    installedPacksCount = packs.count { it.isInstalled },
                    totalPacksCount = packs.size.coerceAtLeast(6),
                    guidesCount = guides.size.coerceAtLeast(7),
                    contactsCount = contacts.size.coerceAtLeast(5),
                    waypointsCount = waypoints.size.coerceAtLeast(4),
                    onNavigate = { viewModel.navigateTo(it) },
                    onToggleSosSiren = { viewModel.toggleSosSiren() },
                    onToggleMorseTorch = { viewModel.toggleMorseTorch() },
                    onDialEmergencyNumber = { viewModel.dialNumber(it) },
                    onRequestLiveGps = { viewModel.requestLiveGps() }
                )

                RakshakScreen.EMERGENCY -> EmergencyScreen(
                    telemetry = telemetry,
                    contacts = contacts,
                    onToggleSosSiren = { viewModel.toggleSosSiren() },
                    onToggleMorseTorch = { viewModel.toggleMorseTorch() },
                    onDialNumber = { viewModel.dialNumber(it) },
                    onSendSosSms = { viewModel.sendSosSms(it) },
                    onAddContact = { name, role, phone ->
                        viewModel.addEmergencyContact(name, role, phone)
                    },
                    onDeleteContact = { viewModel.deleteEmergencyContact(it) },
                    onBack = { viewModel.navigateHome() }
                )

                RakshakScreen.OFFLINE_AI -> OfflineAiScreen(
                    deviceName = telemetry.deviceName,
                    totalRamGb = telemetry.totalRamGb,
                    messages = chatMessages,
                    onSendQuery = { viewModel.sendAiMessage(it) },
                    onClearChat = { viewModel.clearAiChat() },
                    onBack = { viewModel.navigateHome() }
                )

                RakshakScreen.OFFLINE_MAPS -> OfflineMapsScreen(
                    telemetry = telemetry,
                    waypoints = waypoints,
                    onStartCompass = { viewModel.startCompassForActiveScreen() },
                    onStopCompass = { viewModel.stopCompassForInactiveScreen() },
                    onRequestLiveGps = { viewModel.requestLiveGps() },
                    onRotateHeading = { viewModel.rotateHeading(it) },
                    onToggleCompassLock = { viewModel.toggleCompassLock() },
                    onAddWaypoint = { title, cat, lat, lon, alt, notes ->
                        viewModel.addOfflineWaypoint(title, cat, lat, lon, alt, notes)
                    },
                    onSetTargetWaypoint = { viewModel.setTargetWaypoint(it) },
                    onDeleteWaypoint = { viewModel.deleteWaypoint(it) },
                    onBack = { viewModel.navigateHome() }
                )

                RakshakScreen.SURVIVAL_GUIDES -> SurvivalGuidesScreen(
                    guides = guides,
                    selectedCategory = selectedGuideCategory,
                    searchQuery = guideSearchQuery,
                    onSelectCategory = { viewModel.setGuideCategory(it) },
                    onSearchQueryChange = { viewModel.setGuideSearchQuery(it) },
                    onToggleBookmark = { id, bookmarked ->
                        viewModel.toggleGuideBookmark(id, bookmarked)
                    },
                    onBack = { viewModel.navigateHome() }
                )

                RakshakScreen.OFFLINE_DOWNLOADS -> OfflineDownloadsScreen(
                    telemetry = telemetry,
                    packs = packs,
                    onOpenDeviceDiagnostics = { viewModel.setShowDeviceLabSheet(true) },
                    onBack = { viewModel.navigateHome() }
                )
            }

            if (showDeviceLabSheet) {
                DeviceDiagnosticsBottomSheet(
                    telemetry = telemetry,
                    onDismiss = { viewModel.setShowDeviceLabSheet(false) }
                )
            }
        }
    }
}
