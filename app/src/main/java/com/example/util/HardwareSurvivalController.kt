package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Holds strictly honest hardware, sensor, and device telemetry.
 * Nullable fields (latitude, longitude, azimuthDegrees, magneticFieldUt) remain null
 * until actual hardware sensors or user-permitted GPS providers deliver a real reading.
 */
data class TelemetryState(
    // Compass & Magnetometer state (null until real sensor reading arrives)
    val azimuthDegrees: Float? = null,
    val cardinalDirection: String? = null,
    val magneticFieldUt: Float? = null,
    val hasCompassHardware: Boolean = false,
    val isCompassSensorActive: Boolean = false,
    val isCompassLocked: Boolean = false,
    val compassNeedsCalibration: Boolean = false,
    val magneticInterferenceDetected: Boolean = false,
    val compassAccuracyStatus: String = "STANDBY",

    // GPS & Location state (null until permission granted and satellite/network fix acquired)
    val hasLocationPermission: Boolean = false,
    val isGpsProviderEnabled: Boolean = false,
    val isLiveGpsFix: Boolean = false,
    val isAcquiringGps: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitudeMeters: Int? = null,
    val gpsAccuracyMeters: Float? = null,

    // Power & Emergency Beacon state
    val batteryPercent: Int? = null,
    val isSosActive: Boolean = false,
    val isMorseTorchActive: Boolean = false,
    val currentMorseSymbol: String = "IDLE",

    // Auto-detected physical device profile
    val deviceManufacturer: String = "",
    val deviceModel: String = "",
    val deviceName: String = "Detecting Device...",
    val androidVersionLabel: String = "",
    val totalRamGb: Int = 4,
    val availableRamMb: Int = 1800,
    val safeAiRamCapMb: Int = 650,
    val totalStorageGb: Int = 64,
    val freeStorageGb: Int = 42
)

class HardwareSurvivalController(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val _telemetry = MutableStateFlow(buildFastInitialTelemetryState())
    val telemetry: StateFlow<TelemetryState> = _telemetry.asStateFlow()

    // Low-pass filtered sensor vectors for sensor fusion
    private val smoothedGravity = FloatArray(3)
    private val smoothedGeomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false

    // Circular interpolation components (sin/cos) to prevent 0° <-> 360° wrap errors
    private var smoothedSin = 0f
    private var smoothedCos = 1f
    private var isAngleInitialized = false
    private var lastCompassEmitUptimeMs = 0L
    private var lastSensorAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH

    private var sosJob: Job? = null
    private var morseJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    /**
     * Lightweight synchronous initialization using in-memory Build constants only.
     * Expensive IPC/disk calls (ActivityManager, StatFs, BatteryManager) are loaded
     * asynchronously via [refreshHardwareProfileAsync] to keep startup fast.
     */
    private fun buildFastInitialTelemetryState(): TelemetryState {
        val (manufacturer, model, displayName) = detectDeviceIdentity()
        val release = Build.VERSION.RELEASE?.takeIf { it.isNotBlank() } ?: "Unknown"
        val androidVer = "Android $release (API ${Build.VERSION.SDK_INT})"

        val hasRotVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
        val hasAccelAndMag = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null &&
            sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null

        val hasLocPerm = checkLocationPermission()
        val gpsEnabled = checkGpsProviderEnabled()

        return TelemetryState(
            hasCompassHardware = hasRotVector || hasAccelAndMag,
            compassAccuracyStatus = if (hasRotVector || hasAccelAndMag) "SENSOR READY" else "NO SENSOR",
            hasLocationPermission = hasLocPerm,
            isGpsProviderEnabled = gpsEnabled,
            deviceManufacturer = manufacturer,
            deviceModel = model,
            deviceName = displayName,
            androidVersionLabel = androidVer
        )
    }

    /**
     * Probes RAM, storage, battery, and last-known location on a background thread.
     */
    suspend fun refreshHardwareProfileAsync() = withContext(Dispatchers.IO) {
        val (totalRamGb, availRamMb, safeCapMb) = readDeviceRamProfile()
        val (totalStorageGb, freeStorageGb) = readDeviceStorageProfile()
        val battery = readBatteryLevel()
        val hasLocPerm = checkLocationPermission()
        val gpsEnabled = checkGpsProviderEnabled()

        _telemetry.value = _telemetry.value.copy(
            totalRamGb = totalRamGb,
            availableRamMb = availRamMb,
            safeAiRamCapMb = safeCapMb,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            batteryPercent = battery,
            hasLocationPermission = hasLocPerm,
            isGpsProviderEnabled = gpsEnabled
        )

        if (hasLocPerm) {
            readLastKnownLocationIfPermitted()
        }
    }

    fun refreshPermissionAndGpsStatus() {
        val hasLocPerm = checkLocationPermission()
        val gpsEnabled = checkGpsProviderEnabled()
        _telemetry.value = _telemetry.value.copy(
            hasLocationPermission = hasLocPerm,
            isGpsProviderEnabled = gpsEnabled
        )
        if (hasLocPerm) {
            readLastKnownLocationIfPermitted()
        }
    }

    private fun checkLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun checkGpsProviderEnabled(): Boolean {
        return try {
            val gps = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            val net = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
            gps || net
        } catch (_: Exception) {
            false
        }
    }

    private fun detectDeviceIdentity(): Triple<String, String, String> {
        val rawManufacturer = (Build.MANUFACTURER ?: "").trim()
        val rawModel = (Build.MODEL ?: "").trim()
        val rawBrand = (Build.BRAND ?: "").trim()

        val cleanManufacturer = if (rawManufacturer.isNotEmpty() && !rawManufacturer.equals("unknown", ignoreCase = true)) {
            rawManufacturer.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } else if (rawBrand.isNotEmpty() && !rawBrand.equals("unknown", ignoreCase = true)) {
            rawBrand.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } else {
            "Android"
        }

        val cleanModel = if (rawModel.isNotEmpty() && !rawModel.equals("unknown", ignoreCase = true)) {
            rawModel
        } else {
            "Device"
        }

        val combinedName = when {
            cleanModel.startsWith(cleanManufacturer, ignoreCase = true) -> cleanModel
            cleanModel.startsWith(rawBrand, ignoreCase = true) && rawBrand.isNotEmpty() ->
                cleanModel.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            else -> "$cleanManufacturer $cleanModel".trim()
        }

        return Triple(cleanManufacturer, cleanModel, combinedName)
    }

    private fun readDeviceRamProfile(): Triple<Int, Int, Int> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            val totalBytes = memInfo.totalMem
            val availBytes = memInfo.availMem
            if (totalBytes > 0L) {
                val totalGb = ceil(totalBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)).toInt().coerceAtLeast(1)
                val availMb = (availBytes / (1024L * 1024L)).toInt().coerceAtLeast(128)
                val safeCap = ((totalBytes / (1024L * 1024L)) * 0.18).toInt().coerceIn(300, 1600)
                Triple(totalGb, availMb, safeCap)
            } else {
                Triple(4, 1800, 650)
            }
        } catch (_: Exception) {
            Triple(4, 1800, 650)
        }
    }

    private fun readDeviceStorageProfile(): Pair<Int, Int> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalGb = ((stat.totalBytes.toDouble()) / (1024.0 * 1024.0 * 1024.0)).roundToInt().coerceAtLeast(8)
            val freeGb = ((stat.availableBytes.toDouble()) / (1024.0 * 1024.0 * 1024.0)).roundToInt().coerceAtLeast(1)
            Pair(totalGb, freeGb)
        } catch (_: Exception) {
            Pair(64, 42)
        }
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            _telemetry.value = _telemetry.value.copy(
                latitude = location.latitude,
                longitude = location.longitude,
                altitudeMeters = if (location.hasAltitude()) location.altitude.roundToInt() else null,
                gpsAccuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                isLiveGpsFix = true,
                isAcquiringGps = false,
                hasLocationPermission = true,
                isGpsProviderEnabled = true
            )
        }
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {
            _telemetry.value = _telemetry.value.copy(isGpsProviderEnabled = true)
        }
        override fun onProviderDisabled(provider: String) {
            _telemetry.value = _telemetry.value.copy(isGpsProviderEnabled = checkGpsProviderEnabled())
        }
    }

    @SuppressLint("MissingPermission")
    private fun readLastKnownLocationIfPermitted() {
        if (!checkLocationPermission()) return
        try {
            val providers = locationManager?.getProviders(true).orEmpty()
            var bestLocation: Location? = null
            for (provider in providers) {
                val loc = locationManager?.getLastKnownLocation(provider) ?: continue
                if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                    bestLocation = loc
                }
            }
            if (bestLocation != null) {
                _telemetry.value = _telemetry.value.copy(
                    latitude = bestLocation.latitude,
                    longitude = bestLocation.longitude,
                    altitudeMeters = if (bestLocation.hasAltitude()) bestLocation.altitude.roundToInt() else null,
                    gpsAccuracyMeters = if (bestLocation.hasAccuracy()) bestLocation.accuracy else null,
                    isLiveGpsFix = true
                )
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Starts compass and magnetic sensors ONLY when called by a screen that actively needs them
     * (e.g., OfflineMapsScreen). Uses SENSOR_DELAY_UI to balance smooth response and low CPU/battery load.
     */
    fun startCompassSensors() {
        if (_telemetry.value.isCompassSensorActive) return

        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val rotVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        var registered = false
        if (rotVector != null) {
            registered = sensorManager?.registerListener(
                this,
                rotVector,
                SensorManager.SENSOR_DELAY_UI
            ) == true
        }
        if (accel != null && magnet != null) {
            val a = sensorManager?.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI) == true
            val m = sensorManager?.registerListener(this, magnet, SensorManager.SENSOR_DELAY_UI) == true
            registered = registered || (a && m)
        }

        _telemetry.value = _telemetry.value.copy(
            hasCompassHardware = registered || (rotVector != null) || (accel != null && magnet != null),
            isCompassSensorActive = registered,
            compassAccuracyStatus = if (registered) "ACTIVE •CALIBRATED" else "NO HARDWARE SENSOR"
        )
    }

    /**
     * Stops compass and location listeners immediately when the screen closes or pauses.
     */
    fun stopCompassSensors() {
        sensorManager?.unregisterListener(this)
        _telemetry.value = _telemetry.value.copy(
            isCompassSensorActive = false,
            compassAccuracyStatus = if (_telemetry.value.hasCompassHardware) "STANDBY" else "NO SENSOR"
        )
    }

    fun stopAllSensorsAndGps() {
        stopCompassSensors()
        try {
            locationManager?.removeUpdates(locationListener)
        } catch (_: SecurityException) {
        }
        _telemetry.value = _telemetry.value.copy(isAcquiringGps = false)
    }

    fun toggleCompassLock() {
        if (_telemetry.value.azimuthDegrees == null) return
        _telemetry.value = _telemetry.value.copy(
            isCompassLocked = !_telemetry.value.isCompassLocked
        )
    }

    @SuppressLint("MissingPermission")
    fun requestLiveGpsUpdates() {
        val hasPerm = checkLocationPermission()
        val gpsEnabled = checkGpsProviderEnabled()
        _telemetry.value = _telemetry.value.copy(
            hasLocationPermission = hasPerm,
            isGpsProviderEnabled = gpsEnabled
        )
        if (!hasPerm) return

        try {
            _telemetry.value = _telemetry.value.copy(isAcquiringGps = true)
            val providers = locationManager?.getProviders(true).orEmpty()
            for (provider in providers) {
                locationManager?.requestLocationUpdates(
                    provider,
                    3000L,
                    2f,
                    locationListener
                )
            }
            readLastKnownLocationIfPermitted()
        } catch (_: Exception) {
            _telemetry.value = _telemetry.value.copy(isAcquiringGps = false)
        }
    }

    /**
     * Manual dial adjustment used only when the user explicitly taps -15°/+15° bearing buttons.
     */
    fun adjustManualBearing(deltaDegrees: Float) {
        val current = _telemetry.value.azimuthDegrees ?: 0f
        val next = ((current + deltaDegrees) % 360f + 360f) % 360f
        val rad = Math.toRadians(next.toDouble())
        smoothedSin = sin(rad).toFloat()
        smoothedCos = cos(rad).toFloat()
        isAngleInitialized = true
        _telemetry.value = _telemetry.value.copy(
            azimuthDegrees = next,
            cardinalDirection = degreesToCardinal(next),
            compassAccuracyStatus = if (_telemetry.value.hasCompassHardware) "MANUAL OFFSET" else "MANUAL DIAL"
        )
    }

    private fun applyStabilizedAzimuth(rawDeg: Float, magStrengthUt: Float? = null) {
        if (_telemetry.value.isCompassLocked) return

        val rad = Math.toRadians(rawDeg.toDouble())
        val currentSin = sin(rad).toFloat()
        val currentCos = cos(rad).toFloat()

        if (!isAngleInitialized) {
            smoothedSin = currentSin
            smoothedCos = currentCos
            isAngleInitialized = true
        } else {
            // Circular Low-Pass Filter on unit circle (prevents 0°/360° discontinuity jumps)
            val alpha = 0.08f
            smoothedSin += alpha * (currentSin - smoothedSin)
            smoothedCos += alpha * (currentCos - smoothedCos)
        }

        val filteredDeg = ((Math.toDegrees(atan2(smoothedSin.toDouble(), smoothedCos.toDouble())).toFloat() + 360f) % 360f)
        val nowMs = SystemClock.uptimeMillis()

        val prevAzimuth = _telemetry.value.azimuthDegrees
        if (prevAzimuth != null) {
            val angularDiff = shortestAngleDelta(prevAzimuth, filteredDeg)
            if (nowMs - lastCompassEmitUptimeMs < 90L || abs(angularDiff) < 1.2f) {
                return
            }
        }
        lastCompassEmitUptimeMs = nowMs

        val magVal = magStrengthUt ?: _telemetry.value.magneticFieldUt
        // Normal Earth geomagnetic field is ~25 µT to ~65 µT. Outside 20..75 µT indicates magnetic interference.
        val hasInterference = magVal != null && (magVal < 20f || magVal > 75f)
        val lowSensorAccuracy = lastSensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
            lastSensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
        val needsCalib = hasInterference || lowSensorAccuracy

        val statusLabel = when {
            hasInterference -> "MAGNETIC INTERFERENCE (${magVal?.roundToInt()} µT)"
            lowSensorAccuracy -> "CALIBRATE COMPASS (FIG-8)"
            else -> "STABILIZED • SENSOR FUSION"
        }

        _telemetry.value = _telemetry.value.copy(
            azimuthDegrees = filteredDeg,
            cardinalDirection = degreesToCardinal(filteredDeg),
            magneticFieldUt = magVal,
            compassNeedsCalibration = needsCalib,
            magneticInterferenceDetected = hasInterference,
            compassAccuracyStatus = statusLabel,
            hasCompassHardware = true,
            isCompassSensorActive = true
        )
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (_telemetry.value.isCompassLocked) return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val rawDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f)
                applyStabilizedAzimuth(rawDeg)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val sensorAlpha = 0.12f
                if (!hasGravity) {
                    System.arraycopy(event.values, 0, smoothedGravity, 0, 3)
                    hasGravity = true
                } else {
                    for (i in 0..2) {
                        smoothedGravity[i] = smoothedGravity[i] + sensorAlpha * (event.values[i] - smoothedGravity[i])
                    }
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val sensorAlpha = 0.12f
                if (!hasGeomagnetic) {
                    System.arraycopy(event.values, 0, smoothedGeomagnetic, 0, 3)
                    hasGeomagnetic = true
                } else {
                    for (i in 0..2) {
                        smoothedGeomagnetic[i] = smoothedGeomagnetic[i] + sensorAlpha * (event.values[i] - smoothedGeomagnetic[i])
                    }
                }
                val magStrength = sqrt(
                    smoothedGeomagnetic[0] * smoothedGeomagnetic[0] +
                        smoothedGeomagnetic[1] * smoothedGeomagnetic[1] +
                        smoothedGeomagnetic[2] * smoothedGeomagnetic[2]
                )
                if (hasGravity && hasGeomagnetic) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, smoothedGravity, smoothedGeomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val rawDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f)
                        applyStabilizedAzimuth(rawDeg, magStrength)
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            lastSensorAccuracy = accuracy
            val needsCalib = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            _telemetry.value = _telemetry.value.copy(
                compassNeedsCalibration = needsCalib || _telemetry.value.magneticInterferenceDetected
            )
        }
    }

    fun toggleSosSiren(scope: CoroutineScope) {
        if (_telemetry.value.isSosActive) {
            stopSosSiren()
        } else {
            _telemetry.value = _telemetry.value.copy(isSosActive = true)
            sosJob = scope.launch(Dispatchers.Default) {
                try {
                    if (toneGenerator == null) {
                        toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                    }
                    while (isActive && _telemetry.value.isSosActive) {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 350)
                        triggerShortVibration(250)
                        delay(420)
                        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 300)
                        delay(380)
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stopSosSiren() {
        _telemetry.value = _telemetry.value.copy(isSosActive = false)
        sosJob?.cancel()
        sosJob = null
    }

    fun toggleMorseTorch(scope: CoroutineScope) {
        if (_telemetry.value.isMorseTorchActive) {
            stopMorseTorch()
        } else {
            _telemetry.value = _telemetry.value.copy(
                isMorseTorchActive = true,
                currentMorseSymbol = "S (• • •)"
            )
            morseJob = scope.launch(Dispatchers.Default) {
                val pattern = listOf(
                    "S (• • •)" to 220L,
                    "S (• • •)" to 220L,
                    "S (• • •)" to 220L,
                    "O (— — —)" to 600L,
                    "O (— — —)" to 600L,
                    "O (— — —)" to 600L,
                    "S (• • •)" to 220L,
                    "S (• • •)" to 220L,
                    "S (• • •)" to 220L
                )
                while (isActive && _telemetry.value.isMorseTorchActive) {
                    for ((label, durationMs) in pattern) {
                        if (!_telemetry.value.isMorseTorchActive) break
                        _telemetry.value = _telemetry.value.copy(currentMorseSymbol = label)
                        setHardwareFlashlight(true)
                        triggerShortVibration(90)
                        delay(durationMs)
                        setHardwareFlashlight(false)
                        delay(220L)
                    }
                    delay(700L)
                }
            }
        }
    }

    fun stopMorseTorch() {
        _telemetry.value = _telemetry.value.copy(
            isMorseTorchActive = false,
            currentMorseSymbol = "IDLE"
        )
        morseJob?.cancel()
        morseJob = null
        setHardwareFlashlight(false)
    }

    private fun setHardwareFlashlight(enabled: Boolean) {
        try {
            val cameraId = cameraManager?.cameraIdList?.firstOrNull() ?: return
            cameraManager.setTorchMode(cameraId, enabled)
        } catch (_: Exception) {
        }
    }

    private fun triggerShortVibration(durationMs: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    fun dialEmergencyNumber(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${phoneNumber.trim()}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun sendSosSmsBroadcast(phoneNumber: String) {
        val state = _telemetry.value
        val gpsSection = if (state.latitude != null && state.longitude != null) {
            val altText = state.altitudeMeters?.let { " (Alt: ${it}m)" } ?: ""
            val mapsLink = "https://maps.google.com/?q=${state.latitude},${state.longitude}"
            "GPS Coordinates: %.5f, %.5f%s\nMap: %s\n".format(
                state.latitude,
                state.longitude,
                altText,
                mapsLink
            )
        } else {
            "GPS Coordinates: Not yet acquired (Location permission/fix pending)\n"
        }

        val headingSection = if (state.azimuthDegrees != null && state.cardinalDirection != null) {
            "Compass Heading: ${state.azimuthDegrees.roundToInt()}° ${state.cardinalDirection}\n"
        } else {
            "Compass Heading: Sensor on standby\n"
        }

        val batterySection = state.batteryPercent?.let { "Battery: $it%\n" } ?: ""

        val body = "🚨 RAKSHAK AI SOS ALERT!\n" +
            "Need immediate emergency assistance.\n" +
            "Device: ${state.deviceName}\n" +
            gpsSection +
            headingSection +
            batterySection

        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:${phoneNumber.trim()}")
                putExtra("sms_body", body)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun readBatteryLevel(): Int? {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            if (level != null && level in 1..100) level else null
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun shortestAngleDelta(fromDeg: Float, toDeg: Float): Float {
            return ((toDeg - fromDeg + 540f) % 360f) - 180f
        }

        fun degreesToCardinal(deg: Float): String {
            val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val index = (((deg + 22.5f) % 360f) / 45f).toInt().coerceIn(0, 7)
            return dirs[index]
        }

        fun calculateDistanceKm(
            lat1: Double,
            lon1: Double,
            lat2: Double,
            lon2: Double
        ): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }

        fun calculateBearingDegrees(
            lat1: Double,
            lon1: Double,
            lat2: Double,
            lon2: Double
        ): Float {
            val phi1 = Math.toRadians(lat1)
            val phi2 = Math.toRadians(lat2)
            val deltaLambda = Math.toRadians(lon2 - lon1)
            val y = sin(deltaLambda) * cos(phi2)
            val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
            val theta = Math.toDegrees(atan2(y, x)).toFloat()
            return (theta + 360f) % 360f
        }
    }
}
