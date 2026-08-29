package com.example.ui.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Data representation of current GPS coordinates and telemetry.
 */
data class UserGpsCoordinates(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float = 0f,
    val altitudeMeters: Double = 0.0,
    val speedMps: Float = 0f,
    val bearing: Float = 0f,
    val timestamp: Long = System.currentTimeMillis(),
    val addressLabel: String? = null,
    val isLiveGps: Boolean = false
) {
    val formattedCoordinates: String
        get() = String.format(Locale.US, "%.5f° N, %.5f° W", latitude, longitude)

    val formattedAccuracy: String
        get() = if (accuracyMeters > 0) "±${accuracyMeters.toInt()}m" else "N/A"
}

enum class GpsSignalQuality {
    DISCONNECTED,
    PERMISSION_REQUIRED,
    ACQUIRING,
    LOCKED_COARSE,
    LOCKED_HIGH_PRECISION,
    PRESET_SIMULATION
}

data class LocationUiState(
    val coordinates: UserGpsCoordinates? = null,
    val isTracking: Boolean = false,
    val isLoading: Boolean = false,
    val hasFinePermission: Boolean = false,
    val hasCoarsePermission: Boolean = false,
    val signalQuality: GpsSignalQuality = GpsSignalQuality.PERMISSION_REQUIRED,
    val errorMessage: String? = null,
    val lastUpdatedTimeMillis: Long = 0L,
    val usingLiveGps: Boolean = false,
    val activeLocationName: String = "Civic Center / Downtown"
) {
    val hasAnyPermission: Boolean
        get() = hasFinePermission || hasCoarsePermission
}

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication<Application>().applicationContext
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private var locationCallback: LocationCallback? = null

    init {
        checkPermissions()
    }

    /**
     * Inspects runtime permissions for fine and coarse location.
     */
    fun checkPermissions() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        _uiState.update { current ->
            current.copy(
                hasFinePermission = fineGranted,
                hasCoarsePermission = coarseGranted,
                signalQuality = if (fineGranted) {
                    if (current.coordinates != null) GpsSignalQuality.LOCKED_HIGH_PRECISION else GpsSignalQuality.ACQUIRING
                } else if (coarseGranted) {
                    GpsSignalQuality.LOCKED_COARSE
                } else {
                    GpsSignalQuality.PERMISSION_REQUIRED
                }
            )
        }

        if (fineGranted || coarseGranted) {
            fetchLastKnownLocation()
        }
    }

    /**
     * Handles the result of the runtime permission request dialog.
     */
    fun onPermissionResult(isFineGranted: Boolean, isCoarseGranted: Boolean) {
        val hasAny = isFineGranted || isCoarseGranted
        _uiState.update { current ->
            current.copy(
                hasFinePermission = isFineGranted,
                hasCoarsePermission = isCoarseGranted,
                errorMessage = if (!hasAny) "Location permission is required for live GPS radar." else null,
                signalQuality = if (isFineGranted) GpsSignalQuality.ACQUIRING
                else if (isCoarseGranted) GpsSignalQuality.LOCKED_COARSE
                else GpsSignalQuality.PERMISSION_REQUIRED
            )
        }

        if (hasAny) {
            fetchLastKnownLocation()
            startLocationUpdates()
        }
    }

    /**
     * Obtains the last known location for instant coordinate population.
     */
    @SuppressLint("MissingPermission")
    fun fetchLastKnownLocation() {
        if (!_uiState.value.hasAnyPermission) return

        _uiState.update { it.copy(isLoading = true) }

        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        applyAndroidLocation(location, isLive = true)
                    } else {
                        // If last location is null, trigger a fresh one-shot request
                        requestFreshCurrentLocation()
                    }
                }
                .addOnFailureListener { exception ->
                    Log.w("LocationViewModel", "Could not fetch last location", exception)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Unable to read cached GPS: ${exception.localizedMessage}"
                        )
                    }
                }
        } catch (e: SecurityException) {
            Log.e("LocationViewModel", "Security exception fetching location", e)
            _uiState.update { it.copy(isLoading = false, errorMessage = "Location permission denied.") }
        }
    }

    /**
     * Requests high-accuracy current location from GPS/Network provider.
     */
    @SuppressLint("MissingPermission")
    fun requestFreshCurrentLocation() {
        if (!_uiState.value.hasAnyPermission) return

        _uiState.update { it.copy(isLoading = true, signalQuality = GpsSignalQuality.ACQUIRING) }

        try {
            val priority = if (_uiState.value.hasFinePermission) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            val request = CurrentLocationRequest.Builder()
                .setPriority(priority)
                .setMaxUpdateAgeMillis(10_000)
                .setDurationMillis(15_000)
                .build()

            fusedLocationClient.getCurrentLocation(request, null)
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        applyAndroidLocation(location, isLive = true)
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "GPS signal weak or unavailable."
                            )
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "GPS fix failed: ${exception.localizedMessage}"
                        )
                    }
                }
        } catch (e: SecurityException) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Location permission error.") }
        }
    }

    /**
     * Starts continuous real-time GPS tracking for live radar beacons.
     */
    @SuppressLint("MissingPermission")
    fun startLocationUpdates(intervalMillis: Long = 5000L, minIntervalMillis: Long = 2000L) {
        if (!_uiState.value.hasAnyPermission) return

        stopLocationUpdates() // Avoid multiple callbacks

        val priority = if (_uiState.value.hasFinePermission) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val locationRequest = LocationRequest.Builder(priority, intervalMillis)
            .setMinUpdateIntervalMillis(minIntervalMillis)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    applyAndroidLocation(location, isLive = true)
                }
            }
        }

        locationCallback = callback

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()
            )
            _uiState.update {
                it.copy(
                    isTracking = true,
                    usingLiveGps = true,
                    signalQuality = if (it.hasFinePermission) GpsSignalQuality.LOCKED_HIGH_PRECISION else GpsSignalQuality.LOCKED_COARSE
                )
            }
        } catch (e: SecurityException) {
            Log.e("LocationViewModel", "Failed to start location updates", e)
            _uiState.update { it.copy(isTracking = false, errorMessage = "Permission revoked.") }
        }
    }

    /**
     * Halts continuous GPS updates to preserve battery.
     */
    fun stopLocationUpdates() {
        locationCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
            locationCallback = null
        }
        _uiState.update { it.copy(isTracking = false) }
    }

    /**
     * Switches from live GPS to a preset simulation beacon (e.g. San Francisco downtown, Silicon Valley).
     */
    fun setPresetLocation(name: String, description: String, lat: Double, lng: Double) {
        stopLocationUpdates()
        val coordinates = UserGpsCoordinates(
            latitude = lat,
            longitude = lng,
            accuracyMeters = 5f,
            altitudeMeters = 15.0,
            addressLabel = "$name ($description)",
            isLiveGps = false
        )
        _uiState.update {
            it.copy(
                coordinates = coordinates,
                usingLiveGps = false,
                activeLocationName = name,
                signalQuality = GpsSignalQuality.PRESET_SIMULATION,
                lastUpdatedTimeMillis = System.currentTimeMillis(),
                errorMessage = null
            )
        }
    }

    /**
     * Converts Android [Location] to internal state and performs reverse geocoding.
     */
    private fun applyAndroidLocation(location: Location, isLive: Boolean) {
        val coords = UserGpsCoordinates(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = location.accuracy,
            altitudeMeters = location.altitude,
            speedMps = location.speed,
            bearing = location.bearing,
            timestamp = location.time,
            isLiveGps = isLive
        )

        _uiState.update { current ->
            current.copy(
                coordinates = coords,
                isLoading = false,
                usingLiveGps = isLive,
                activeLocationName = if (isLive) "Live GPS Location" else current.activeLocationName,
                signalQuality = if (location.accuracy < 20) GpsSignalQuality.LOCKED_HIGH_PRECISION else GpsSignalQuality.LOCKED_COARSE,
                lastUpdatedTimeMillis = System.currentTimeMillis(),
                errorMessage = null
            )
        }

        // Reverse geocoding in background
        resolveAddressInBackground(location.latitude, location.longitude)
    }

    private fun resolveAddressInBackground(latitude: Double, longitude: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val addr = addresses[0]
                            val label = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Nearby"
                            _uiState.update { current ->
                                current.copy(
                                    coordinates = current.coordinates?.copy(addressLabel = label),
                                    activeLocationName = label
                                )
                            }
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val label = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Nearby"
                        withContext(Dispatchers.Main) {
                            _uiState.update { current ->
                                current.copy(
                                    coordinates = current.coordinates?.copy(addressLabel = label),
                                    activeLocationName = label
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("LocationViewModel", "Geocoder resolution skipped: ${e.message}")
            }
        }
    }

    /**
     * Computes Haversine distance in kilometers from current user coordinates to target latitude/longitude.
     */
    fun calculateDistanceTo(targetLat: Double, targetLng: Double): Double {
        val userCoords = _uiState.value.coordinates ?: return 0.0
        val earthRadiusKm = 6371.0

        val dLat = Math.toRadians(targetLat - userCoords.latitude)
        val dLng = Math.toRadians(targetLng - userCoords.longitude)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(userCoords.latitude)) * cos(Math.toRadians(targetLat)) *
                sin(dLng / 2) * sin(dLng / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
                        return LocationViewModel(application) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
