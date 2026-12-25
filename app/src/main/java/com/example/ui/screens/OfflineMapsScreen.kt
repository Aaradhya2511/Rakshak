package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.OfflineWaypointEntity
import com.example.ui.theme.CyanTelemetry
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RescueCrimson
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextSecondary
import com.example.util.HardwareSurvivalController
import com.example.util.TelemetryState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun OfflineMapsScreen(
    telemetry: TelemetryState,
    waypoints: List<OfflineWaypointEntity>,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
    onRequestLiveGps: () -> Unit,
    onRotateHeading: (Float) -> Unit,
    onToggleCompassLock: () -> Unit,
    onAddWaypoint: (String, String, Double, Double, Int, String) -> Unit,
    onSetTargetWaypoint: (Int) -> Unit,
    onDeleteWaypoint: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    // Lifecycle-aware sensor management: start compass ONLY while this screen is active & resumed
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        onStartCompass()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> onStartCompass()
                Lifecycle.Event.ON_PAUSE -> onStopCompass()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onStopCompass()
        }
    }

    var showAddWaypointDialog by remember { mutableStateOf(false) }

    val displayAzimuth = telemetry.azimuthDegrees ?: 0f
    var continuousAzimuth by remember { mutableFloatStateOf(displayAzimuth) }
    LaunchedEffect(displayAzimuth) {
        val delta = HardwareSurvivalController.shortestAngleDelta(
            fromDeg = (continuousAzimuth % 360f + 360f) % 360f,
            toDeg = displayAzimuth
        )
        continuousAzimuth += delta
    }

    val animatedAzimuth by animateFloatAsState(
        targetValue = continuousAzimuth,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "stabilizedCompassAzimuth"
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestLiveGps()
        }
    }

    val activeTarget = waypoints.firstOrNull { it.isTarget } ?: waypoints.firstOrNull()
    val hasValidGps = telemetry.latitude != null && telemetry.longitude != null
    val targetDistanceKm = if (activeTarget != null && hasValidGps) {
        HardwareSurvivalController.calculateDistanceKm(
            telemetry.latitude!!,
            telemetry.longitude!!,
            activeTarget.latitude,
            activeTarget.longitude
        )
    } else null
    val targetBearingDeg = if (activeTarget != null && hasValidGps) {
        HardwareSurvivalController.calculateBearingDegrees(
            telemetry.latitude!!,
            telemetry.longitude!!,
            activeTarget.latitude,
            activeTarget.longitude
        )
    } else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("offline_maps_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Stabilized Tactical Compass Rose & Topographic Waypoint Radar Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(
                    1.dp,
                    if (telemetry.isCompassLocked) TacticalAmber else TacticalBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SENSOR-FUSED COMPASS & RADAR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = when {
                                    telemetry.isCompassLocked ->
                                        "Heading Locked • Sighting Hold Active"
                                    telemetry.azimuthDegrees != null ->
                                        "${telemetry.compassAccuracyStatus}${telemetry.magneticFieldUt?.let { " • ${it.roundToInt()} µT" } ?: ""}"
                                    telemetry.hasCompassHardware ->
                                        "Acquiring Magnetometer & Accelerometer..."
                                    else ->
                                        "No Hardware Magnetometer • Manual Bearing Mode"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    telemetry.compassNeedsCalibration -> RescueCrimson
                                    telemetry.isCompassLocked -> TacticalAmber
                                    telemetry.azimuthDegrees != null -> EmeraldReady
                                    else -> TextSecondary
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onToggleCompassLock,
                                enabled = telemetry.azimuthDegrees != null,
                                modifier = Modifier.testTag("compass_lock_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (telemetry.isCompassLocked) TacticalAmber else EmeraldReady
                                )
                            ) {
                                Icon(
                                    imageVector = if (telemetry.isCompassLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = "Lock Compass Heading",
                                    tint = if (telemetry.isCompassLocked) TacticalAmber else EmeraldReady,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (telemetry.isCompassLocked) "LOCKED" else "HOLD",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (telemetry.isCompassLocked) TacticalAmber else EmeraldReady
                                )
                            }

                            OutlinedButton(
                                onClick = {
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
                                },
                                modifier = Modifier.testTag("gps_sync_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CyanTelemetry)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GpsFixed,
                                    contentDescription = "Sync GPS",
                                    tint = CyanTelemetry,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (telemetry.isLiveGpsFix) "GPS OK" else "SYNC GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanTelemetry
                                )
                            }
                        }
                    }

                    // Magnetic Interference / Calibration Guidance Banner
                    if (telemetry.compassNeedsCalibration) {
                        Surface(
                            color = RescueCrimson.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RescueCrimson.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = "Calibration Needed",
                                    tint = RescueCrimson
                                )
                                Text(
                                    text = "Magnetic interference detected. Move away from metal/electronics and wave your phone in a Figure-8 motion to calibrate.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFCDD2)
                                )
                            }
                        }
                    }

                    // Interactive Stabilized Compass & Radar Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TacticalCompassRadarCanvas(
                            azimuthDegrees = animatedAzimuth,
                            targetBearingDegrees = targetBearingDeg,
                            modifier = Modifier.size(215.dp)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = telemetry.azimuthDegrees?.let { "${it.roundToInt()}°" } ?: "--°",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = telemetry.cardinalDirection ?: "NO SENSOR",
                                style = MaterialTheme.typography.labelLarge,
                                color = TacticalAmber
                            )
                            Text(
                                text = when {
                                    telemetry.isCompassLocked -> "HOLD ON"
                                    telemetry.azimuthDegrees != null -> "STABLE"
                                    else -> "TAP -15°/+15°"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (telemetry.isCompassLocked) TacticalAmber else EmeraldReady
                            )
                        }
                    }

                    // Manual Heading Fine-Tune Controls + Honest GPS Coordinates Readout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onRotateHeading(-15f) },
                            enabled = !telemetry.isCompassLocked,
                            modifier = Modifier.testTag("rotate_compass_left"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.RotateLeft, contentDescription = "Rotate -15°", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("-15°", style = MaterialTheme.typography.labelMedium)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (hasValidGps) {
                                Text(
                                    text = "LAT %.4f° N • LON %.4f° E".format(telemetry.latitude, telemetry.longitude),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanTelemetry
                                )
                                Text(
                                    text = buildString {
                                        append(telemetry.altitudeMeters?.let { "ALT ${it}m " } ?: "ALT N/A ")
                                        append(telemetry.gpsAccuracyMeters?.let { "• ±${it.roundToInt()}m" } ?: "")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldReady
                                )
                            } else {
                                Text(
                                    text = if (!telemetry.hasLocationPermission) "GPS PERMISSION NEEDED" else "GPS FIX NOT ACQUIRED",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TacticalAmber
                                )
                                Text(
                                    text = "Tap 'SYNC GPS' above for live coordinates",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onRotateHeading(15f) },
                            enabled = !telemetry.isCompassLocked,
                            modifier = Modifier.testTag("rotate_compass_right"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+15°", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.RotateRight, contentDescription = "Rotate +15°", modifier = Modifier.size(18.dp))
                        }
                    }

                    // Active Target Bearing Strip
                    if (activeTarget != null) {
                        Surface(
                            color = SlateSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        tint = EmeraldReady
                                    )
                                    Column {
                                        Text(
                                            text = "TARGET: ${activeTarget.title.uppercase()}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmeraldReady
                                        )
                                        Text(
                                            text = activeTarget.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = targetDistanceKm?.let { "%.2f km".format(it) } ?: "Need GPS",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = targetBearingDeg?.let { "BRG ${it.roundToInt()}°" } ?: "Sync GPS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TacticalAmber
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Offline Waypoints Vault Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "OFFLINE SURVIVAL WAYPOINTS",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Tap any waypoint to lock compass bearing",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = { showAddWaypointDialog = true },
                    modifier = Modifier.testTag("add_waypoint_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RescueOrange)
                ) {
                    Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MARK SPOT", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(waypoints, key = { it.id }) { wp ->
            val distKm = if (hasValidGps) {
                HardwareSurvivalController.calculateDistanceKm(
                    telemetry.latitude!!,
                    telemetry.longitude!!,
                    wp.latitude,
                    wp.longitude
                )
            } else null
            val brg = if (hasValidGps) {
                HardwareSurvivalController.calculateBearingDegrees(
                    telemetry.latitude!!,
                    telemetry.longitude!!,
                    wp.latitude,
                    wp.longitude
                )
            } else null
            WaypointCard(
                waypoint = wp,
                distanceKm = distKm,
                bearingDeg = brg,
                onSelectTarget = { onSetTargetWaypoint(wp.id) },
                onDelete = { onDeleteWaypoint(wp.id) }
            )
        }
    }

    if (showAddWaypointDialog) {
        AddWaypointDialog(
            currentLat = telemetry.latitude,
            currentLon = telemetry.longitude,
            currentAlt = telemetry.altitudeMeters,
            onDismiss = { showAddWaypointDialog = false },
            onConfirm = { title, cat, lat, lon, alt, notes ->
                onAddWaypoint(title, cat, lat, lon, alt, notes)
                showAddWaypointDialog = false
            }
        )
    }
}

@Composable
private fun TacticalCompassRadarCanvas(
    azimuthDegrees: Float,
    targetBearingDegrees: Float?,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = Color(0xFF161D2A),
            radius = radius,
            center = center
        )
        drawCircle(
            color = TacticalBorder,
            radius = radius,
            center = center,
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = TacticalBorder.copy(alpha = 0.6f),
            radius = radius * 0.68f,
            center = center,
            style = Stroke(width = 1.5f)
        )
        drawCircle(
            color = TacticalBorder.copy(alpha = 0.4f),
            radius = radius * 0.36f,
            center = center,
            style = Stroke(width = 1.5f)
        )

        // Fixed Top Sighting Lubber Line
        drawLine(
            color = TacticalAmber,
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y - radius * 0.86f),
            strokeWidth = 5f
        )

        rotate(degrees = -azimuthDegrees, pivot = center) {
            for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians(deg.toDouble() - 90.0)
                val isMajor = deg % 90 == 0
                val innerFactor = if (isMajor) 0.80f else 0.88f
                val start = Offset(
                    x = center.x + (radius * innerFactor * cos(rad)).toFloat(),
                    y = center.y + (radius * innerFactor * sin(rad)).toFloat()
                )
                val end = Offset(
                    x = center.x + (radius * 0.96f * cos(rad)).toFloat(),
                    y = center.y + (radius * 0.96f * sin(rad)).toFloat()
                )
                drawLine(
                    color = when (deg) {
                        0 -> RescueCrimson
                        90, 180, 270 -> TacticalAmber
                        else -> Color(0xFF64748B)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 4.5f else 2f
                )
            }

            val northPath = Path().apply {
                moveTo(center.x, center.y - radius * 0.95f)
                lineTo(center.x - 10f, center.y - radius * 0.78f)
                lineTo(center.x + 10f, center.y - radius * 0.78f)
                close()
            }
            drawPath(path = northPath, color = RescueCrimson)
        }

        if (targetBearingDegrees != null) {
            val relativeTargetAngle = targetBearingDegrees - azimuthDegrees
            rotate(degrees = relativeTargetAngle, pivot = center) {
                drawLine(
                    color = EmeraldReady.copy(alpha = 0.7f),
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.72f),
                    strokeWidth = 3.5f
                )
                drawCircle(
                    color = EmeraldReady,
                    radius = 7f,
                    center = Offset(center.x, center.y - radius * 0.72f)
                )
            }
        }
    }
}

@Composable
private fun WaypointCard(
    waypoint: OfflineWaypointEntity,
    distanceKm: Double?,
    bearingDeg: Float?,
    onSelectTarget: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = when (waypoint.category) {
        "HOSPITAL" -> RescueCrimson
        "WATER" -> CyanTelemetry
        "SHELTER" -> EmeraldReady
        else -> TacticalAmber
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectTarget)
            .testTag("waypoint_card_${waypoint.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(
            width = if (waypoint.isTarget) 1.5.dp else 1.dp,
            color = if (waypoint.isTarget) EmeraldReady else TacticalBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = accent
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = waypoint.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (waypoint.isTarget) {
                        Surface(
                            color = EmeraldReady.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "LOCKED",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldReady,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "%.4f°N, %.4f°E • Elev %dm".format(
                        waypoint.latitude,
                        waypoint.longitude,
                        waypoint.elevationMeters
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Text(
                    text = waypoint.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = distanceKm?.let { "%.2f km".format(it) } ?: "-- km",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = bearingDeg?.let {
                        "${it.roundToInt()}° ${HardwareSurvivalController.degreesToCardinal(it)}"
                    } ?: "No GPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TacticalAmber
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Waypoint",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWaypointDialog(
    currentLat: Double?,
    currentLon: Double?,
    currentAlt: Int?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, Double, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SHELTER") }
    var latInput by remember { mutableStateOf(currentLat?.let { "%.5f".format(it) } ?: "") }
    var lonInput by remember { mutableStateOf(currentLon?.let { "%.5f".format(it) } ?: "") }
    var notes by remember { mutableStateOf("") }
    val categories = listOf("SHELTER", "WATER", "HOSPITAL", "EXTRACTION")

    val parsedLat = latInput.toDoubleOrNull()
    val parsedLon = lonInput.toDoubleOrNull()
    val isValidCoord = parsedLat != null && parsedLat in -90.0..90.0 &&
        parsedLon != null && parsedLon in -180.0..180.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text("Mark Offline Field Waypoint", style = MaterialTheme.typography.titleLarge, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (currentLat != null && currentLon != null) {
                        "Live GPS Pre-filled: %.4f° N, %.4f° E".format(currentLat, currentLon)
                    } else {
                        "No live GPS fix — enter known coordinates manually:"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (currentLat != null) CyanTelemetry else TacticalAmber
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Landmark / Camp Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_waypoint_title")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = { latInput = it },
                        label = { Text("Latitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lonInput,
                        onValueChange = { lonInput = it },
                        label = { Text("Longitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Field Notes (e.g., Safe drinking water / Ridge shelter)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_waypoint_notes")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && isValidCoord) {
                        onConfirm(
                            title,
                            category,
                            parsedLat!!,
                            parsedLon!!,
                            currentAlt ?: 0,
                            notes
                        )
                    }
                },
                enabled = title.isNotBlank() && isValidCoord,
                colors = ButtonDefaults.buttonColors(containerColor = RescueOrange),
                modifier = Modifier.testTag("save_waypoint_confirm_button")
            ) {
                Text("Save Waypoint")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
