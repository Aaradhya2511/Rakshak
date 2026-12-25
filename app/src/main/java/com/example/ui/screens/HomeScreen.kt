package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.RakshakScreen
import com.example.ui.theme.CyanTelemetry
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RescueCrimson
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextSecondary
import com.example.util.TelemetryState
import kotlin.math.roundToInt

private data class VerifiedSurvivalTip(
    val category: String,
    val title: String,
    val guidance: String,
    val doNotNote: String,
    val sourceAttribution: String
)

private val OFFLINE_SURVIVAL_TIPS = listOf(
    VerifiedSurvivalTip(
        category = "FIRST AID • SNAKEBITE",
        title = "Reassure Victim, Immobilize Limb & Transport to ASV Hospital",
        guidance = "Keep the victim calm and still to slow venom circulation. Remove rings, watches, and tight clothing before swelling starts, immobilize the limb in a comfortable neutral position with a splint, and transport immediately to a hospital with Anti-Snake Venom (ASV). [Medical Note: Limb positioning relative to heart level should follow emergency clinician guidance based on snake species.]",
        doNotNote = "DO NOT cut the wound, suck venom, apply ice, or tie a tight arterial tourniquet.",
        sourceAttribution = "WHO / Ministry of Health (MoHFW) India Snakebite Guidelines"
    ),
    VerifiedSurvivalTip(
        category = "RESUSCITATION • ADULT CPR",
        title = "Hands-Only Chest Compressions (100–120 BPM)",
        guidance = "If an adult collapses and is not breathing normally, call 112 on speakerphone and push hard and fast in the center of the chest (5–6 cm deep) at 100 to 120 compressions per minute.",
        doNotNote = "DO NOT pause chest compressions for more than 10 seconds.",
        sourceAttribution = "American Heart Association / Indian Red Cross First Aid"
    ),
    VerifiedSurvivalTip(
        category = "DISASTER • EARTHQUAKE & RUBBLE",
        title = "Drop, Cover, Hold On & Pipe Signaling",
        guidance = "During shaking, drop to your knees and take cover under sturdy furniture away from glass. If trapped in debris, cover your mouth with cloth and tap 3 times repeatedly on metal pipes or walls.",
        doNotNote = "DO NOT light matches or lighters after an earthquake due to gas leaks.",
        sourceAttribution = "NDMA India Earthquake Preparedness Guidelines"
    ),
    VerifiedSurvivalTip(
        category = "WILDERNESS • S.T.O.P. RULE",
        title = "Lost Outdoors? Sit, Think, Observe, Plan",
        guidance = "Panic causes disorientation. Conserve energy, check your GPS or compass bearing before moving, insulate yourself from ground cold before nightfall, and signal with 3 whistle blasts.",
        doNotNote = "DO NOT wander after dark or drink untreated stagnant water.",
        sourceAttribution = "Wilderness Medical Society / Field Survival Manual"
    ),
    VerifiedSurvivalTip(
        category = "TRAUMA • SEVERE BLEEDING",
        title = "Continuous Direct Pressure on Wounds",
        guidance = "Press firmly on the bleeding site with clean gauze or cloth using both hands for at least 5–10 minutes. If blood soaks through, stack another pad on top without lifting the first layer.",
        doNotNote = "DO NOT remove soaked dressings or use thin wire/cord as a tourniquet.",
        sourceAttribution = "Stop the Bleed / Red Cross Trauma Guidelines"
    )
)

@Composable
fun HomeScreen(
    telemetry: TelemetryState,
    installedPacksCount: Int,
    totalPacksCount: Int,
    guidesCount: Int,
    contactsCount: Int,
    waypointsCount: Int,
    onNavigate: (RakshakScreen) -> Unit,
    onToggleSosSiren: () -> Unit,
    onToggleMorseTorch: () -> Unit,
    onDialEmergencyNumber: (String) -> Unit,
    onRequestLiveGps: () -> Unit
) {
    var showEmergencyCallConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var currentTipIndex by rememberSaveable { mutableIntStateOf(0) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestLiveGps()
        }
    }

    // Honest GPS display string & color
    val (gpsLabel, gpsValue, gpsColor) = when {
        telemetry.latitude != null && telemetry.longitude != null -> Triple(
            "GPS (LIVE FIX)",
            "%.4fN, %.4fE".format(telemetry.latitude, telemetry.longitude),
            CyanTelemetry
        )
        !telemetry.hasLocationPermission -> Triple(
            "GPS (TAP TO GRANT)",
            "PERMISSION NEEDED",
            TacticalAmber
        )
        !telemetry.isGpsProviderEnabled -> Triple(
            "GPS STATUS",
            "LOCATION OFF IN OS",
            RescueCrimson
        )
        telemetry.isAcquiringGps -> Triple(
            "GPS STATUS",
            "ACQUIRING SATELLITES...",
            CyanTelemetry
        )
        else -> Triple(
            "GPS (TAP TO SYNC)",
            "FIX NOT ACQUIRED",
            TacticalAmber
        )
    }

    // Honest Compass display string & color (sensors stay on standby on Home Screen)
    val (compassLabel, compassValue, compassColor) = when {
        telemetry.azimuthDegrees != null && telemetry.cardinalDirection != null -> Triple(
            if (telemetry.isCompassSensorActive) "COMPASS (LIVE)" else "LAST HEADING",
            "${telemetry.azimuthDegrees.roundToInt()}° ${telemetry.cardinalDirection}",
            TacticalAmber
        )
        telemetry.hasCompassHardware -> Triple(
            "COMPASS SENSOR",
            "STANDBY (OPEN MAPS)",
            EmeraldReady
        )
        else -> Triple(
            "COMPASS SENSOR",
            "NO MAGNETOMETER",
            TextSecondary
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Tactical Hero Status Panel (Dynamic Height — Zero Clipping on 720x1600)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tactical_radar_banner),
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xB80B0E14),
                                        Color(0xF50B0E14)
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Status Row: Offline Readiness + Real Battery Level
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = EmeraldReady.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldReady)
                                    )
                                    Text(
                                        text = stringResource(R.string.status_offline_ready),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldReady
                                    )
                                }
                            }
                            Text(
                                text = telemetry.batteryPercent?.let { "BAT $it%" } ?: "BAT OK",
                                style = MaterialTheme.typography.labelMedium,
                                color = TacticalAmber
                            )
                        }

                        // Brand Identity Row: Shield Emblem + RAKSHAK AI + Tagline + Detected Device
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                modifier = Modifier.size(60.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0E131B),
                                border = BorderStroke(1.5.dp, RescueOrange.copy(alpha = 0.85f))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_rakshak_logo),
                                        contentDescription = "Rakshak AI Shield Emblem",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RAKSHAK AI",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.tagline),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TacticalAmber,
                                    letterSpacing = 1.3.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${telemetry.deviceName} • ${telemetry.androidVersionLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 2x2 Responsive Tactical Telemetry Grid (No Cramped 3-Column Truncation)
                        Surface(
                            color = SlateSurfaceVariant.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TelemetryCell(
                                        label = gpsLabel,
                                        value = gpsValue,
                                        color = gpsColor,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (!telemetry.hasLocationPermission) {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                } else {
                                                    onRequestLiveGps()
                                                }
                                            }
                                            .testTag("hero_gps_status_cell")
                                    )
                                    TelemetryCell(
                                        label = compassLabel,
                                        value = compassValue,
                                        color = compassColor,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onNavigate(RakshakScreen.OFFLINE_MAPS) }
                                            .testTag("hero_compass_status_cell")
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TelemetryCell(
                                        label = "DETECTED HARDWARE",
                                        value = "${telemetry.totalRamGb}GB RAM • ${telemetry.freeStorageGb}GB FREE",
                                        color = EmeraldReady,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TelemetryCell(
                                        label = "BUNDLED MODULES",
                                        value = "$guidesCount GUIDES • $installedPacksCount ACTIVE",
                                        color = RescueOrange,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Emergency Quick Actions (4 Prominent Actions in 2x2 Responsive Grid)
        item {
            val sirenBg by animateColorAsState(
                targetValue = if (telemetry.isSosActive) RescueCrimson else SlateSurfaceVariant,
                label = "sirenBg"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (telemetry.isSosActive || telemetry.isMorseTorchActive) RescueCrimson else TacticalBorder
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EMERGENCY QUICK ACTIONS",
                            style = MaterialTheme.typography.labelMedium,
                            color = RescueCrimson
                        )
                        Text(
                            text = "EXPLICIT CONFIRMATION PROTECTED",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    // Row 1: SOS Siren & Emergency Call (112)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleSosSiren,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_sos_siren_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (telemetry.isSosActive) RescueCrimson else RescueOrange
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (telemetry.isSosActive) Icons.Default.VolumeUp else Icons.Default.Sos,
                                contentDescription = "SOS Siren",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (telemetry.isSosActive) "STOP SIREN" else "SOS SIREN",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { showEmergencyCallConfirmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_emergency_call_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RescueCrimson
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Emergency Call 112",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CALL 112",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Row 2: Morse Torch & Emergency Contacts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleMorseTorch,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_morse_torch_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (telemetry.isMorseTorchActive) TacticalAmber else TacticalBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (telemetry.isMorseTorchActive) TacticalAmber.copy(alpha = 0.16f) else sirenBg.copy(alpha = 0.2f),
                                contentColor = if (telemetry.isMorseTorchActive) TacticalAmber else Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashlightOn,
                                contentDescription = "Morse Torch",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (telemetry.isMorseTorchActive) telemetry.currentMorseSymbol else "MORSE TORCH",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigate(RakshakScreen.EMERGENCY) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_emergency_contacts_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(1.dp, CyanTelemetry.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SlateSurfaceVariant,
                                contentColor = CyanTelemetry
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = "Emergency Contacts",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CONTACTS ($contactsCount)",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Section Header: 5 Core Survival Modules
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CORE SURVIVAL MODULES",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "LOCAL SQLITE VAULT",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldReady
                )
            }
        }

        // Card 1: Emergency Assistance (Implemented)
        item {
            PrototypeModuleCard(
                title = stringResource(R.string.emergency_assistance_title),
                subtitle = stringResource(R.string.emergency_assistance_sub),
                badgeText = "IMPLEMENTED • $contactsCount SAVED CONTACTS",
                accentColor = RescueCrimson,
                icon = Icons.Default.HealthAndSafety,
                testTag = "card_emergency_assistance",
                onClick = { onNavigate(RakshakScreen.EMERGENCY) }
            )
        }

        // Card 2: Offline Survival Triage (Honest Status Badge: Rule-Based Keyword Matcher)
        item {
            PrototypeModuleCard(
                title = stringResource(R.string.offline_ai_title),
                subtitle = stringResource(R.string.offline_ai_sub),
                badgeText = "PARTIAL • RULE-BASED KEYWORD MATCHER",
                accentColor = TacticalAmber,
                icon = Icons.Default.Psychology,
                testTag = "card_offline_ai",
                onClick = { onNavigate(RakshakScreen.OFFLINE_AI) }
            )
        }

        // Card 3: Compass & Waypoint Bearing (Honest Sensor & Waypoint Badge)
        item {
            val mapsBadge = when {
                telemetry.azimuthDegrees != null && telemetry.cardinalDirection != null ->
                    "${telemetry.azimuthDegrees.roundToInt()}° ${telemetry.cardinalDirection} • $waypointsCount SAVED WAYPOINTS"
                telemetry.hasCompassHardware ->
                    "COMPASS SENSOR READY • $waypointsCount SAVED WAYPOINTS"
                else ->
                    "WAYPOINT BEARING TOOL • $waypointsCount SAVED WAYPOINTS"
            }
            PrototypeModuleCard(
                title = stringResource(R.string.offline_maps_title),
                subtitle = stringResource(R.string.offline_maps_sub),
                badgeText = mapsBadge,
                accentColor = CyanTelemetry,
                icon = Icons.Default.Explore,
                testTag = "card_offline_maps",
                onClick = { onNavigate(RakshakScreen.OFFLINE_MAPS) }
            )
        }

        // Card 4: Survival & First Aid (Implemented)
        item {
            PrototypeModuleCard(
                title = stringResource(R.string.survival_first_aid_title),
                subtitle = stringResource(R.string.survival_first_aid_sub),
                badgeText = "IMPLEMENTED • $guidesCount OFFLINE GUIDES",
                accentColor = EmeraldReady,
                icon = Icons.Default.MedicalServices,
                testTag = "card_survival_first_aid",
                onClick = { onNavigate(RakshakScreen.SURVIVAL_GUIDES) }
            )
        }

        // Card 5: Offline Resource Vault (Honest Bundled vs Planned Status)
        item {
            val plannedCount = (totalPacksCount - installedPacksCount).coerceAtLeast(0)
            PrototypeModuleCard(
                title = stringResource(R.string.offline_downloads_title),
                subtitle = stringResource(R.string.offline_downloads_sub),
                badgeText = "$installedPacksCount BUNDLED ACTIVE • $plannedCount PLANNED (PHASE 4/5)",
                accentColor = RescueOrange,
                icon = Icons.Default.CloudDownload,
                testTag = "card_offline_downloads",
                onClick = { onNavigate(RakshakScreen.OFFLINE_DOWNLOADS) }
            )
        }

        // 4. Survival Intelligence Card (Verified Offline Guidance with Revised Snakebite Note)
        item {
            val activeTip = OFFLINE_SURVIVAL_TIPS[currentTipIndex % OFFLINE_SURVIVAL_TIPS.size]
            SurvivalIntelligenceCard(
                tip = activeTip,
                tipNumber = (currentTipIndex % OFFLINE_SURVIVAL_TIPS.size) + 1,
                totalTips = OFFLINE_SURVIVAL_TIPS.size,
                onNextTip = { currentTipIndex = (currentTipIndex + 1) % OFFLINE_SURVIVAL_TIPS.size },
                onOpenGuides = { onNavigate(RakshakScreen.SURVIVAL_GUIDES) }
            )
        }
    }

    // Explicit User Confirmation Dialog for Emergency Calling (112)
    if (showEmergencyCallConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showEmergencyCallConfirmDialog = false },
            containerColor = SlateSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = RescueCrimson
                    )
                    Text(
                        text = "Confirm Emergency Call (112)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            },
            text = {
                Text(
                    text = "This will open your phone's dialer with India's National Emergency Number (112) pre-filled. Rakshak AI never places calls automatically without your confirmation.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEmergencyCallConfirmDialog = false
                        onDialEmergencyNumber("112")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RescueCrimson),
                    modifier = Modifier.testTag("confirm_call_112_button")
                ) {
                    Text("Open 112 Dialer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEmergencyCallConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_call_112_button")
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0E131B).copy(alpha = 0.65f))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SurvivalIntelligenceCard(
    tip: VerifiedSurvivalTip,
    tipNumber: Int,
    totalTips: Int,
    onNextTip: () -> Unit,
    onOpenGuides: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("survival_intelligence_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = TacticalAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "SURVIVAL INTELLIGENCE ($tipNumber/$totalTips)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TacticalAmber
                    )
                }
                Surface(
                    color = EmeraldReady.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = tip.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldReady,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = tip.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Text(
                text = tip.guidance,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Surface(
                color = RescueCrimson.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, RescueCrimson.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "⛔ ${tip.doNotNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFCDD2),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = CyanTelemetry,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = tip.sourceAttribution,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanTelemetry
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNextTip,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("next_survival_tip_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Next Survival Tip",
                        modifier = Modifier.size(16.dp),
                        tint = TacticalAmber
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NEXT TIP", style = MaterialTheme.typography.labelMedium, color = TacticalAmber)
                }

                OutlinedButton(
                    onClick = onOpenGuides,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_guides_from_tip_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Read All Guides",
                        modifier = Modifier.size(16.dp),
                        tint = EmeraldReady
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("FULL GUIDES", style = MaterialTheme.typography.labelMedium, color = EmeraldReady)
                }
            }
        }
    }
}

@Composable
private fun PrototypeModuleCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Open $title",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
