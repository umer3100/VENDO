package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GpsLeadAlert
import com.example.data.model.JobPost
import com.example.ui.components.TenderBadge
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.BackgroundPolish
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueBg
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleGreenBg
import com.example.ui.theme.GoogleGreenDark
import com.example.ui.theme.GoogleGrey100
import com.example.ui.theme.GoogleGrey200
import com.example.ui.theme.GoogleGrey50
import com.example.ui.theme.GoogleGrey600
import com.example.ui.theme.GoogleGrey800
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceCard
import com.example.ui.viewmodel.GpsLocationPreset
import com.example.ui.viewmodel.GpsSignalQuality
import com.example.ui.viewmodel.LocationViewModel
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun GpsRadarScreen(
    locationViewModel: LocationViewModel,
    currentLocationPreset: GpsLocationPreset,
    locationPresets: List<GpsLocationPreset>,
    onSelectPreset: (GpsLocationPreset) -> Unit,
    jobs: List<JobPost>,
    alerts: List<GpsLeadAlert>,
    onSelectJob: (Long) -> Unit,
    onPlaceBid: (JobPost) -> Unit,
    onMarkAllAlertsRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locationState by locationViewModel.uiState.collectAsState()
    var selectedRadiusKm by remember { mutableDoubleStateOf(35.0) }
    var locationMenuExpanded by remember { mutableStateOf(false) }

    // Launcher for GPS runtime permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        locationViewModel.onPermissionResult(isFineGranted = fine, isCoarseGranted = coarse)
    }

    // Determine the active origin coordinates (Live GPS or selected preset)
    val activeLat = if (locationState.usingLiveGps && locationState.coordinates != null) {
        locationState.coordinates!!.latitude
    } else {
        currentLocationPreset.lat
    }

    val activeLng = if (locationState.usingLiveGps && locationState.coordinates != null) {
        locationState.coordinates!!.longitude
    } else {
        currentLocationPreset.lng
    }

    val activeDisplayName = if (locationState.usingLiveGps && locationState.coordinates != null) {
        locationState.coordinates?.addressLabel ?: "Live GPS Fix (${String.format(Locale.US, "%.3f, %.3f", activeLat, activeLng)})"
    } else {
        currentLocationPreset.name
    }

    // Distance calculation helper relative to active coordinates
    val calculateDistanceToJob = remember(activeLat, activeLng) {
        { job: JobPost ->
            val earthRadiusKm = 6371.0
            val dLat = Math.toRadians(job.latitude - activeLat)
            val dLng = Math.toRadians(job.longitude - activeLng)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                    cos(Math.toRadians(activeLat)) * cos(Math.toRadians(job.latitude)) *
                    sin(dLng / 2) * sin(dLng / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            val dist = earthRadiusKm * c
            (Math.round(dist * 10.0) / 10.0)
        }
    }

    val nearbyJobs = jobs.filter { job ->
        val dist = calculateDistanceToJob(job)
        dist <= selectedRadiusKm
    }.sortedBy { calculateDistanceToJob(it) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GoogleGrey50)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Location Selector Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gps_radar_header")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (locationState.usingLiveGps) GoogleGreen.copy(alpha = 0.2f) else GoogleBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (locationState.usingLiveGps) Icons.Filled.GpsFixed else Icons.Filled.Radar,
                                    contentDescription = "Radar",
                                    tint = if (locationState.usingLiveGps) GoogleGreen else GoogleBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "GPS LEAD RADAR",
                                        color = if (locationState.usingLiveGps) Emerald400 else GoogleBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (locationState.usingLiveGps) GoogleGreenBg else GoogleBlueBg
                                    ) {
                                        Text(
                                            text = if (locationState.usingLiveGps) "LIVE GPS" else "PRESET",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (locationState.usingLiveGps) GoogleGreenDark else GoogleBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Proximity Bidding & Tender Beacon",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Location Switcher Dropdown Anchor
                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate800,
                                modifier = Modifier
                                    .clickable { locationMenuExpanded = true }
                                    .testTag("change_location_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Pin",
                                        tint = if (locationState.usingLiveGps) GoogleGreen else GoogleBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Source",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = locationMenuExpanded,
                                onDismissRequest = { locationMenuExpanded = false }
                            ) {
                                // Live GPS Item
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Real-Time Device GPS",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = GoogleGreenDark
                                                )
                                                if (locationState.usingLiveGps) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = GoogleGreen,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (locationState.hasAnyPermission) "Fused Location Provider (GPS/Cell)" else "Requires Location Permission",
                                                color = Slate500,
                                                fontSize = 11.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        locationMenuExpanded = false
                                        if (locationState.hasAnyPermission) {
                                            locationViewModel.startLocationUpdates()
                                            locationViewModel.fetchLastKnownLocation()
                                        } else {
                                            permissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.MyLocation,
                                            contentDescription = null,
                                            tint = GoogleGreen
                                        )
                                    }
                                )

                                HorizontalDivider(color = GoogleGrey200)

                                // Simulation Presets
                                locationPresets.forEach { preset ->
                                    val isSelected = !locationState.usingLiveGps && preset.name == currentLocationPreset.name
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(preset.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(preset.description, color = Slate500, fontSize = 11.sp)
                                            }
                                        },
                                        onClick = {
                                            locationViewModel.setPresetLocation(preset.name, preset.description, preset.lat, preset.lng)
                                            onSelectPreset(preset)
                                            locationMenuExpanded = false
                                        },
                                        leadingIcon = {
                                            if (isSelected) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = GoogleBlue)
                                            } else {
                                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoogleGrey600)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Base Location & Coordinates Bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Slate800.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Active Base: $activeDisplayName",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = String.format(Locale.US, "%.5f° N, %.5f° W", activeLat, activeLng),
                                    color = Slate400,
                                    fontSize = 11.sp
                                )
                            }

                            if (locationState.usingLiveGps) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GoogleGreenBg,
                                    border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = locationState.coordinates?.formattedAccuracy ?: "±5m",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoogleGreenDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Radius selector pills (10km, 25km, 40km, 60km)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10.0, 25.0, 40.0, 60.0).forEach { radius ->
                            val isSelected = selectedRadiusKm == radius
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoogleBlue else Slate800,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedRadiusKm = radius }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${radius.toInt()} km",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // GPS Permission Prompt Banner (if permission not granted)
        if (!locationState.hasAnyPermission) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, GoogleYellow),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gps_permission_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(GoogleYellowBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GpsNotFixed,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Enable Live Device GPS Radar",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoogleGrey800
                                )
                                Text(
                                    text = "Detect local tenders & jobs within your exact GPS radius",
                                    fontSize = 11.sp,
                                    color = GoogleGrey600
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoogleBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_gps_permission_button")
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Grant GPS Location Access", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Live GPS Telemetry Dashboard (when live GPS is active)
        if (locationState.usingLiveGps && locationState.coordinates != null) {
            val coords = locationState.coordinates!!
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(GoogleGreenBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CompassCalibration,
                                        contentDescription = null,
                                        tint = GoogleGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Satellite GPS Telemetry",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoogleGrey800
                                    )
                                    Text(
                                        text = "Fused Location Provider • Continuous Fix",
                                        fontSize = 10.sp,
                                        color = GoogleGrey600
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { locationViewModel.requestFreshCurrentLocation() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Refresh GPS",
                                        tint = GoogleBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (locationState.isTracking) GoogleGreenBg else GoogleGrey100
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (locationState.isTracking) GoogleGreen else GoogleGrey600)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (locationState.isTracking) "TRACKING" else "PAUSED",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (locationState.isTracking) GoogleGreenDark else GoogleGrey600
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = GoogleGrey100)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Telemetry Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryMetricCard(
                                title = "Accuracy",
                                value = coords.formattedAccuracy,
                                icon = Icons.Filled.CheckCircle,
                                color = GoogleGreenDark,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMetricCard(
                                title = "Altitude",
                                value = "${coords.altitudeMeters.toInt()}m MSL",
                                icon = Icons.Filled.Terrain,
                                color = GoogleBlue,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMetricCard(
                                title = "Speed",
                                value = String.format(Locale.US, "%.1f m/s", coords.speedMps),
                                icon = Icons.Filled.Speed,
                                color = Color(0xFFB45309),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Animated Interactive Radar Sweep Canvas
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    RadarCanvasView(
                        nearbyJobsCount = nearbyJobs.size,
                        isLive = locationState.usingLiveGps
                    )

                    // Overlay Center Contractor Beacon
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (locationState.usingLiveGps) GoogleGreen else GoogleBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${nearbyJobs.size} Leads in Range",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live Alerts Ticker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = GoogleBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Real-Time Proximity Leads (${nearbyJobs.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )
                }

                Text(
                    text = "Clear Alerts",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoogleBlue,
                    modifier = Modifier.clickable { onMarkAllAlertsRead() }
                )
            }
        }

        // List of Nearby Leads
        if (nearbyJobs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, GoogleGrey200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No jobs detected within ${selectedRadiusKm.toInt()} km. Expand your radar radius above.",
                            fontSize = 13.sp,
                            color = GoogleGrey600
                        )
                    }
                }
            }
        } else {
            items(nearbyJobs) { job ->
                val dist = calculateDistanceToJob(job)
                NearbyLeadCard(
                    job = job,
                    distanceKm = dist,
                    onViewDetails = { onSelectJob(job.id) },
                    onPlaceBid = { onPlaceBid(job) }
                )
            }
        }
    }
}

@Composable
fun TelemetryMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GoogleGrey50,
        border = BorderStroke(1.dp, GoogleGrey200),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 9.sp, color = GoogleGrey600)
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoogleGrey800)
        }
    }
}

@Composable
fun RadarCanvasView(nearbyJobsCount: Int, isLive: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_angle"
    )

    val beamColor = if (isLive) Emerald400 else GoogleBlue

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = minOf(centerX, centerY) * 0.85f

        // Draw concentric distance rings
        listOf(0.33f, 0.66f, 1.0f).forEach { fraction ->
            drawCircle(
                color = Color(0xFF1E293B),
                radius = maxRadius * fraction,
                center = Offset(centerX, centerY),
                style = Stroke(width = 1.5f)
            )
        }

        // Draw Crosshairs
        drawLine(
            color = Color(0x33475569),
            start = Offset(centerX - maxRadius, centerY),
            end = Offset(centerX + maxRadius, centerY),
            strokeWidth = 1f
        )
        drawLine(
            color = Color(0x33475569),
            start = Offset(centerX, centerY - maxRadius),
            end = Offset(centerX, centerY + maxRadius),
            strokeWidth = 1f
        )

        // Draw sweeping radar beam
        val rad = Math.toRadians(angle.toDouble())
        val beamEndX = centerX + maxRadius * cos(rad).toFloat()
        val beamEndY = centerY + maxRadius * sin(rad).toFloat()

        drawLine(
            color = beamColor.copy(alpha = 0.8f),
            start = Offset(centerX, centerY),
            end = Offset(beamEndX, beamEndY),
            strokeWidth = 2f
        )

        // Draw simulated job blips
        val blipOffsets = listOf(
            Offset(centerX + maxRadius * 0.4f, centerY - maxRadius * 0.3f),
            Offset(centerX - maxRadius * 0.5f, centerY - maxRadius * 0.2f),
            Offset(centerX + maxRadius * 0.2f, centerY + maxRadius * 0.6f),
            Offset(centerX - maxRadius * 0.3f, centerY + maxRadius * 0.4f),
            Offset(centerX + maxRadius * 0.7f, centerY + maxRadius * 0.1f)
        ).take(nearbyJobsCount)

        blipOffsets.forEach { blip ->
            drawCircle(
                color = beamColor,
                radius = 5f,
                center = blip
            )
            drawCircle(
                color = beamColor.copy(alpha = 0.3f),
                radius = 12f,
                center = blip
            )
        }
    }
}

@Composable
fun NearbyLeadCard(
    job: JobPost,
    distanceKm: Double,
    onViewDetails: () -> Unit,
    onPlaceBid: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GoogleGrey200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TenderBadge(tenderType = job.tenderType, refNumber = job.tenderReferenceNo)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoogleGreenBg,
                    border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "⚡ $distanceKm km away",
                        color = GoogleGreenDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Top) {
                TradeIconBadge(category = job.category, size = 20)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = job.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${job.locationName} • Client: ${job.clientName}",
                        fontSize = 11.sp,
                        color = GoogleGrey600
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatCurrency(job.budgetMin)} - ${formatCurrency(job.budgetMax)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = GoogleBlue
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoogleBlue,
                    modifier = Modifier.clickable { onPlaceBid() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Bid Now",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
