package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BidProposal
import com.example.data.model.ContractorProfile
import com.example.data.model.GpsLeadAlert
import com.example.data.model.Invoice
import com.example.data.model.JobPost
import com.example.data.model.JobStatus
import com.example.data.model.TenderType
import com.example.ui.components.StatusBadge
import com.example.ui.components.TenderBadge
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatCurrencyExact
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.BackgroundPolish
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo900
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceBorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.UserRole

@Composable
fun DashboardScreen(
    currentRole: UserRole,
    profile: ContractorProfile?,
    jobs: List<JobPost>,
    bids: List<BidProposal>,
    invoices: List<Invoice>,
    gpsAlerts: List<GpsLeadAlert>,
    onNavigateTab: (AppTab) -> Unit,
    onSelectJob: (Long) -> Unit,
    onOpenPostJob: () -> Unit,
    onOpenBidDialog: (JobPost) -> Unit,
    modifier: Modifier = Modifier
) {
    val openJobsCount = jobs.count { it.status == JobStatus.OPEN_FOR_BIDS }
    val inProgressJobs = jobs.filter { it.status == JobStatus.IN_PROGRESS }
    val completedJobsCount = jobs.count { it.status == JobStatus.COMPLETED || it.status == JobStatus.PAID }
    val tenderOpportunitiesCount = jobs.count { it.tenderType != TenderType.STANDARD_JOB }

    val walletBalance = profile?.walletBalance ?: 4280.50
    val escrowLocked = profile?.escrowLockedBalance ?: 7800.0
    val lifetimeEarnings = profile?.totalEarningsLifetime ?: 94200.0
    val lifetimeCommissionPaid = profile?.totalCommissionPaidLifetime ?: 9420.0
    val activeBidsCount = bids.size.takeIf { it > 0 } ?: 12

    val activeProject = inProgressJobs.firstOrNull() ?: jobs.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPolish)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Professional Polish Two-Metric Highlights (Monthly Revenue & Active Bids)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Monthly Revenue (Indigo Theme)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Indigo50,
                    border = BorderStroke(1.dp, Indigo100),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_monthly_revenue")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Indigo600,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (currentRole == UserRole.CONTRACTOR) "Monthly Revenue" else "Committed Budget",
                            color = Indigo700,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatCurrencyExact(walletBalance),
                            color = Indigo900,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Card 2: Active Bids / Escrow (Emerald Theme)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Emerald50,
                    border = BorderStroke(1.dp, Emerald100),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_active_bids")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = "Active Bids",
                            tint = Emerald600,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (currentRole == UserRole.CONTRACTOR) "Active Bids" else "Escrow Held",
                            color = Emerald700,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (currentRole == UserRole.CONTRACTOR) "$activeBidsCount" else formatCurrency(escrowLocked),
                            color = Emerald900,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Section 2: Priority Leads (White Card Container with Slate Lead Items)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, Slate100),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("priority_leads_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRIORITY LEADS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate800,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Slate100
                        ) {
                            Text(
                                text = "GPS ACTIVE",
                                color = Slate600,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Lead Items
                    val displayLeads = jobs.take(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        displayLeads.forEach { job ->
                            PriorityLeadItem(
                                job = job,
                                onClick = {
                                    onSelectJob(job.id)
                                    onNavigateTab(AppTab.JOBS_EXPLORER)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Current Status Dark Banner (Slate 900 with Emerald Progress)
        if (activeProject != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Slate900,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("current_status_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CURRENT STATUS",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Project: ${activeProject.title}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                // Progress Bar (Slate 700 track, Emerald 400 fill)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Slate700)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.75f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(Emerald400)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "75%",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Invoicing Action Button
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Indigo600,
                            modifier = Modifier
                                .clickable { onNavigateTab(AppTab.INVOICES) }
                                .testTag("invoicing_action_btn")
                        ) {
                            Text(
                                text = "Invoicing",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Quick Actions Bar
        item {
            Text(
                text = "Quick Actions",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Slate800
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    title = "Post Job",
                    icon = Icons.Filled.PostAdd,
                    color = Indigo600,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenPostJob
                )
                QuickActionButton(
                    title = "GPS Radar",
                    icon = Icons.Filled.MyLocation,
                    color = Emerald600,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(AppTab.GPS_RADAR) }
                )
                QuickActionButton(
                    title = "Tenders",
                    icon = Icons.Filled.Gavel,
                    color = Slate800,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(AppTab.JOBS_EXPLORER) }
                )
                QuickActionButton(
                    title = "Invoices",
                    icon = Icons.Filled.ReceiptLong,
                    color = Amber600,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(AppTab.INVOICES) }
                )
            }
        }

        // Section 5: Pipeline Overview Tracker
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, Slate100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pipeline Tracking",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate800
                        )
                        Text(
                            text = "${jobs.size} Active Leads",
                            fontSize = 11.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PipelineStage(
                            count = openJobsCount,
                            label = "Open Bids",
                            color = Amber500,
                            icon = Icons.Filled.Gavel
                        )
                        PipelineStage(
                            count = inProgressJobs.size,
                            label = "In Progress",
                            color = Indigo600,
                            icon = Icons.Filled.Construction
                        )
                        PipelineStage(
                            count = tenderOpportunitiesCount,
                            label = "Gov / RFPs",
                            color = Slate800,
                            icon = Icons.Filled.AccountBalance
                        )
                        PipelineStage(
                            count = completedJobsCount,
                            label = "Completed",
                            color = Emerald600,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }
            }
        }

        // Section 6: Open Tender Opportunities
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High-Value Tenders & RFPs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Explore All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Indigo600,
                    modifier = Modifier.clickable { onNavigateTab(AppTab.JOBS_EXPLORER) }
                )
            }
        }

        val openJobs = jobs.filter { it.status == JobStatus.OPEN_FOR_BIDS }.take(3)
        items(openJobs) { job ->
            OpportunityCard(
                job = job,
                onViewDetails = {
                    onSelectJob(job.id)
                    onNavigateTab(AppTab.JOBS_EXPLORER)
                },
                onPlaceBid = { onOpenBidDialog(job) }
            )
        }
    }
}

@Composable
fun PriorityLeadItem(
    job: JobPost,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Slate50,
        border = BorderStroke(1.dp, Slate100),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Icon Box: w-10 h-10 rounded-xl bg-white border border-slate-200
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    TradeIconBadge(category = job.category, size = 20)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = job.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (job.tenderType == TenderType.GOVERNMENT) "Government Tender • 2.4km away" else "Milestone 1 • 0.8km away",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrencyExact(job.budgetMax),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Indigo600
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (job.bidsCount > 0) {
                    Text(
                        text = "${job.bidsCount} Bids",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Emerald600
                    )
                } else {
                    Text(
                        text = "Urgent",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Amber600
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, Slate100),
        modifier = modifier
            .height(72.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
        }
    }
}

@Composable
fun PipelineStage(
    count: Int,
    label: String,
    color: Color,
    icon: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$count",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = Slate900
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Slate500
        )
    }
}

@Composable
fun OpportunityCard(
    job: JobPost,
    onViewDetails: () -> Unit,
    onPlaceBid: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Slate100),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header badge & tender type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TenderBadge(tenderType = job.tenderType, refNumber = job.tenderReferenceNo)
                Text(
                    text = "${job.deadlineDays}d remaining",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonAlert
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = job.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = job.description,
                fontSize = 12.sp,
                color = Slate500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Budget, Bids count & Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Budget Range",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                    Text(
                        text = "${formatCurrency(job.budgetMin)} - ${formatCurrency(job.budgetMax)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Indigo600
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${job.bidsCount} Bids",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Indigo600,
                        modifier = Modifier.clickable { onPlaceBid() }
                    ) {
                        Text(
                            text = "Bid Now",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
