package com.example.ui

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.VendoDatabase
import com.example.data.repository.VendoRepository
import com.example.ui.components.GlobalLoadingOverlay
import com.example.ui.components.LoadingOverlayType
import com.example.ui.components.VendoTopHeader
import com.example.ui.screens.ContractorProfileScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GpsRadarScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.JobsExplorerScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.PlaceBidDialog
import com.example.ui.screens.PostJobDialog
import com.example.ui.screens.ProjectManagerScreen
import com.example.ui.screens.RegistrationVerificationScreen
import com.example.ui.screens.ReviewDialog
import com.example.ui.screens.VendorDirectoryScreen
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
import android.app.Application
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LocationViewModel
import com.example.ui.viewmodel.UserRole
import com.example.ui.viewmodel.VendoViewModel
import com.example.ui.viewmodel.VendoViewModelFactory

@Composable
fun VendoApp() {
    val context = LocalContext.current
    val database = remember { VendoDatabase.getDatabase(context) }
    val repository = remember { VendoRepository(database.vendoDao()) }
    val viewModel: VendoViewModel = viewModel(factory = VendoViewModelFactory(repository))
    val application = context.applicationContext as Application
    val locationViewModel: LocationViewModel = viewModel(factory = LocationViewModel.provideFactory(application))

    val currentTab by viewModel.currentTab.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val jobs by viewModel.filteredJobs.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()
    val allBids by viewModel.allBids.collectAsState()
    val allInvoices by viewModel.allInvoices.collectAsState()
    val allReviews by viewModel.allReviews.collectAsState()
    val gpsAlerts by viewModel.gpsAlerts.collectAsState()
    val selectedJobId by viewModel.selectedJobId.collectAsState()
    val selectedJob by viewModel.selectedJob.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedTenderType by viewModel.selectedTenderType.collectAsState()
    val maxDistanceKm by viewModel.maxDistanceKm.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()

    val showPostJobDialog by viewModel.showPostJobDialog.collectAsState()
    val activeBidJob by viewModel.activeBidJob.collectAsState()
    val activeInvoicePreview by viewModel.activeInvoicePreview.collectAsState()
    val activeReviewJob by viewModel.activeReviewJob.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    val isGlobalLoading by viewModel.isGlobalLoading.collectAsState()
    val globalLoadingTitle by viewModel.globalLoadingTitle.collectAsState()
    val globalLoadingSubtitle by viewModel.globalLoadingSubtitle.collectAsState()
    val globalLoadingType by viewModel.globalLoadingType.collectAsState()

    val locationState by locationViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    val unreadAlertsCount = gpsAlerts.count { !it.isRead }
    val escrowBalance = profile?.escrowLockedBalance ?: 7800.0

    // Compute effective loading overlay parameters
    val isOverlayActive = isGlobalLoading || locationState.isLoading
    val effectiveTitle = if (isGlobalLoading) {
        globalLoadingTitle
    } else if (locationState.isLoading) {
        "Acquiring GPS Geolocation Fix..."
    } else {
        "Loading..."
    }

    val effectiveSubtitle = if (isGlobalLoading) {
        globalLoadingSubtitle
    } else if (locationState.isLoading) {
        "Connecting to Google Fused Location Provider & Satellite Mesh..."
    } else {
        null
    }

    val effectiveType = if (isGlobalLoading) {
        globalLoadingType
    } else if (locationState.isLoading) {
        LoadingOverlayType.GEOLOCATION
    } else {
        LoadingOverlayType.GENERAL_SYNC
    }

    Scaffold(
        topBar = {
            VendoTopHeader(
                currentRole = currentRole,
                onToggleRole = { viewModel.toggleRole() },
                locationName = currentLocation.name,
                unreadAlertsCount = unreadAlertsCount,
                escrowBalance = escrowBalance,
                onGpsClick = { viewModel.selectTab(AppTab.GPS_RADAR) },
                onAlertsClick = { viewModel.selectTab(AppTab.GPS_RADAR) },
                onSyncClick = { viewModel.refreshBackendData() }
            )
        },
        bottomBar = {
            VendoBottomNavBar(
                currentTab = currentTab,
                unreadAlerts = unreadAlertsCount,
                onSelectTab = { tab ->
                    if (tab == AppTab.JOBS_EXPLORER && selectedJob != null) {
                        viewModel.selectJob(null)
                    }
                    viewModel.selectTab(tab)
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = GoogleGrey50
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                when (tab) {
                    AppTab.DASHBOARD -> {
                        DashboardScreen(
                            currentRole = currentRole,
                            profile = profile,
                            jobs = allJobs,
                            bids = allBids,
                            invoices = allInvoices,
                            gpsAlerts = gpsAlerts,
                            onNavigateTab = { viewModel.selectTab(it) },
                            onSelectJob = { id -> viewModel.selectJob(id) },
                            onOpenPostJob = { viewModel.openPostJobDialog() },
                            onOpenBidDialog = { job -> viewModel.openBidDialog(job) }
                        )
                    }
                    AppTab.JOBS_EXPLORER -> {
                        if (selectedJob != null) {
                            JobDetailScreen(
                                viewModel = viewModel,
                                job = selectedJob!!,
                                currentRole = currentRole,
                                distanceKm = viewModel.calculateDistance(selectedJob!!),
                                onBack = { viewModel.selectJob(null) },
                                onOpenBidDialog = { job -> viewModel.openBidDialog(job) },
                                onNavigateTab = { viewModel.selectTab(it) }
                            )
                        } else {
                            JobsExplorerScreen(
                                jobs = jobs,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                selectedCategory = selectedCategory,
                                onCategorySelect = { viewModel.setCategory(it) },
                                selectedTenderType = selectedTenderType,
                                onTenderTypeSelect = { viewModel.setTenderType(it) },
                                maxDistanceKm = maxDistanceKm,
                                onDistanceChange = { viewModel.setMaxDistance(it) },
                                calculateDistance = { viewModel.calculateDistance(it) },
                                onSelectJob = { id -> viewModel.selectJob(id) },
                                onPlaceBid = { job -> viewModel.openBidDialog(job) }
                            )
                        }
                    }
                    AppTab.VENDOR_RANKINGS -> {
                        VendorDirectoryScreen(
                            viewModel = viewModel
                        )
                    }
                    AppTab.REGISTRATION_VERIFY -> {
                        RegistrationVerificationScreen(
                            viewModel = viewModel
                        )
                    }
                    AppTab.GPS_RADAR -> {
                        GpsRadarScreen(
                            locationViewModel = locationViewModel,
                            currentLocationPreset = currentLocation,
                            locationPresets = viewModel.locationPresets,
                            onSelectPreset = { viewModel.setLocation(it) },
                            jobs = allJobs,
                            alerts = gpsAlerts,
                            onSelectJob = { id ->
                                viewModel.selectJob(id)
                                viewModel.selectTab(AppTab.JOBS_EXPLORER)
                            },
                            onPlaceBid = { job -> viewModel.openBidDialog(job) },
                            onMarkAllAlertsRead = { viewModel.markAllAlertsRead() }
                        )
                    }
                    AppTab.PROJECTS -> {
                        ProjectManagerScreen(
                            viewModel = viewModel,
                            jobs = allJobs,
                            selectedJobId = selectedJobId,
                            currentRole = currentRole,
                            onSelectJob = { id -> viewModel.selectJob(id) },
                            onNavigateTab = { viewModel.selectTab(it) },
                            onOpenReview = { job -> viewModel.openReviewDialog(job) }
                        )
                    }
                    AppTab.INVOICES -> {
                        InvoicesScreen(
                            invoices = allInvoices,
                            activeInvoicePreview = activeInvoicePreview,
                            onOpenPreview = { viewModel.openInvoicePreview(it) },
                            onClosePreview = { viewModel.closeInvoicePreview() },
                            onShareInvoice = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    AppTab.MESSAGES -> {
                        MessagesScreen(
                            viewModel = viewModel,
                            jobs = allJobs,
                            selectedJobId = selectedJobId,
                            currentRole = currentRole,
                            onSelectJob = { id -> viewModel.selectJob(id) }
                        )
                    }
                    AppTab.PROFILE -> {
                        ContractorProfileScreen(
                            profile = profile,
                            reviews = allReviews,
                            onNavigateToVerify = { viewModel.selectTab(AppTab.REGISTRATION_VERIFY) }
                        )
                    }
                }
            }
        }
    }

    // Modal Dialogs
    if (showPostJobDialog) {
        PostJobDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closePostJobDialog() }
        )
    }

    if (activeBidJob != null) {
        PlaceBidDialog(
            viewModel = viewModel,
            job = activeBidJob!!,
            onDismiss = { viewModel.closeBidDialog() }
        )
    }

    if (activeReviewJob != null) {
        ReviewDialog(
            viewModel = viewModel,
            job = activeReviewJob!!,
            onDismiss = { viewModel.closeReviewDialog() }
        )
    }

    // Global Loading Overlay Layer (Covers screens and active dialogs when syncing data or GPS fix)
    GlobalLoadingOverlay(
        isVisible = isOverlayActive,
        title = effectiveTitle,
        subtitle = effectiveSubtitle,
        type = effectiveType,
        onDismiss = {
            if (isGlobalLoading) viewModel.dismissGlobalLoading()
        }
    )
}

@Composable
fun VendoBottomNavBar(
    currentTab: AppTab,
    unreadAlerts: Int,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, GoogleGrey200)
    ) {
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = currentTab == AppTab.DASHBOARD,
                onClick = { onSelectTab(AppTab.DASHBOARD) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Dashboard,
                        contentDescription = "Dashboard",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_dashboard")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.JOBS_EXPLORER,
                onClick = { onSelectTab(AppTab.JOBS_EXPLORER) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = "Bids",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Jobs", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_tenders")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.VENDOR_RANKINGS,
                onClick = { onSelectTab(AppTab.VENDOR_RANKINGS) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.MilitaryTech,
                        contentDescription = "Ranks (1-10)",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Ranks 1-10", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_ranks")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.REGISTRATION_VERIFY,
                onClick = { onSelectTab(AppTab.REGISTRATION_VERIFY) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = "Verify",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("ID Verify", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_verify")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.PROJECTS,
                onClick = { onSelectTab(AppTab.PROJECTS) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Construction,
                        contentDescription = "Milestones",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Escrow", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_milestones")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.MESSAGES,
                onClick = { onSelectTab(AppTab.MESSAGES) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = "Messages",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_chat")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.PROFILE,
                onClick = { onSelectTab(AppTab.PROFILE) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Profile",
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text("Profile", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = navigationBarItemColors(),
                modifier = Modifier.testTag("nav_profile")
            )
        }
    }
}

@Composable
fun navigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = GoogleBlue,
    selectedTextColor = GoogleBlue,
    indicatorColor = GoogleBlueBg,
    unselectedIconColor = GoogleGrey600,
    unselectedTextColor = GoogleGrey600
)

