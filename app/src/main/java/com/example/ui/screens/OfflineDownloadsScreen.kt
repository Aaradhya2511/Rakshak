package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflinePackEntity
import com.example.ui.theme.CyanTelemetry
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextSecondary
import com.example.util.TelemetryState

@Composable
fun OfflineDownloadsScreen(
    telemetry: TelemetryState,
    packs: List<OfflinePackEntity>,
    onOpenDeviceDiagnostics: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val bundledModules = packs.filter { it.isInstalled }
    val plannedModules = packs.filter { !it.isInstalled }
    val usedStorageMb = bundledModules.sumOf { it.sizeMb }
    val activeRamMb = bundledModules.sumOf { it.ramImpactMb }
    val safeRamCapMb = telemetry.safeAiRamCapMb.coerceAtLeast(350)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("offline_downloads_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Auto-Detected Hardware & Memory Budget Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = EmeraldReady,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text(
                                    text = "${telemetry.deviceName.uppercase()} HARDWARE",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "${telemetry.totalRamGb} GB RAM (${telemetry.availableRamMb} MB Free) • ${telemetry.totalStorageGb} GB Storage",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Surface(
                            color = EmeraldReady.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "AUTO-DETECTED",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldReady,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // RAM Usage Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Active Bundled Modules RAM Footprint",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "$activeRamMb MB / $safeRamCapMb MB Safe Limit",
                                style = MaterialTheme.typography.labelMedium,
                                color = TacticalAmber
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (activeRamMb.toFloat() / safeRamCapMb.toFloat()).coerceIn(0.03f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = EmeraldReady,
                            trackColor = SlateSurfaceVariant
                        )
                    }

                    // Offline Storage & Diagnostics Button Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = CyanTelemetry,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Bundled SQLite: $usedStorageMb MB (${telemetry.freeStorageGb} GB Free)",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanTelemetry
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenDeviceDiagnostics,
                            modifier = Modifier.testTag("open_device_diagnostics_from_vault"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DIAGNOSTICS", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 2. Active Bundled Offline Modules
        item {
            Text(
                text = "BUNDLED & ACTIVE OFFLINE MODULES (${bundledModules.size})",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldReady
            )
        }

        items(bundledModules, key = { it.packId }) { pack ->
            OfflinePackCard(pack = pack)
        }

        // 3. Unimplemented Modules (Honest Disclosure)
        if (plannedModules.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "FUTURE MODULES (${plannedModules.size} • NOT YET IMPLEMENTED)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TacticalAmber
                )
                Text(
                    text = "Regional map tile downloads and on-device GGUF LLM inference are not yet active in this build.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            items(plannedModules, key = { it.packId }) { pack ->
                OfflinePackCard(pack = pack)
            }
        }
    }
}

@Composable
private fun OfflinePackCard(
    pack: OfflinePackEntity
) {
    val isBundledActive = pack.isInstalled
    val accent = if (isBundledActive) EmeraldReady else TacticalAmber

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pack_card_${pack.packId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(
            1.dp,
            if (isBundledActive) EmeraldReady.copy(alpha = 0.45f) else TacticalBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = pack.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${pack.sizeMb} MB • RAM +${pack.ramImpactMb} MB • ${pack.version}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pack.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = pack.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isBundledActive) Icons.Default.CloudDone else Icons.Default.Schedule,
                        contentDescription = null,
                        tint = if (isBundledActive) EmeraldReady else TacticalAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isBundledActive) "BUNDLED IN APK & SQLITE VAULT" else "NOT INCLUDED IN THIS BUILD",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isBundledActive) EmeraldReady else TacticalAmber
                    )
                }

                Surface(
                    color = if (isBundledActive) EmeraldReady.copy(alpha = 0.15f) else SlateSurfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isBundledActive) EmeraldReady.copy(alpha = 0.5f) else TacticalBorder
                    )
                ) {
                    Text(
                        text = if (isBundledActive) "ACTIVE" else "NOT IMPLEMENTED",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isBundledActive) EmeraldReady else TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDiagnosticsBottomSheet(
    telemetry: TelemetryState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("device_diagnostics_sheet"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "DEVICE & SENSOR DIAGNOSTICS",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Live hardware and sensor telemetry detected via Android OS APIs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Dynamic Hardware & Sensor Telemetry Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceVariant),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiagnosticRow("Detected Device", telemetry.deviceName, Color.White)
                        DiagnosticRow("Manufacturer / Model", "${telemetry.deviceManufacturer} / ${telemetry.deviceModel}", TextSecondary)
                        DiagnosticRow("Android OS Version", telemetry.androidVersionLabel, CyanTelemetry)
                        DiagnosticRow("Physical RAM", "${telemetry.totalRamGb} GB Total (${telemetry.availableRamMb} MB Available)", EmeraldReady)
                        DiagnosticRow("Internal Storage", "${telemetry.freeStorageGb} GB Free / ${telemetry.totalStorageGb} GB Total", EmeraldReady)
                        DiagnosticRow("Battery Level", telemetry.batteryPercent?.let { "$it%" } ?: "Unknown", TacticalAmber)
                        DiagnosticRow(
                            "Compass Sensors",
                            if (telemetry.hasCompassHardware) "Magnetometer + Accelerometer Present" else "Not Detected on Device",
                            if (telemetry.hasCompassHardware) EmeraldReady else RescueOrange
                        )
                        DiagnosticRow(
                            "Compass Listener State",
                            if (telemetry.isCompassSensorActive) "ACTIVE (Maps Screen)" else "STANDBY (Battery Saved)",
                            if (telemetry.isCompassSensorActive) CyanTelemetry else EmeraldReady
                        )
                        DiagnosticRow(
                            "Location Permission",
                            if (telemetry.hasLocationPermission) "GRANTED" else "NOT GRANTED",
                            if (telemetry.hasLocationPermission) EmeraldReady else TacticalAmber
                        )
                        DiagnosticRow(
                            "Location Provider",
                            if (telemetry.isGpsProviderEnabled) "ENABLED IN OS" else "DISABLED IN OS",
                            if (telemetry.isGpsProviderEnabled) EmeraldReady else RescueOrange
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor
        )
    }
}
