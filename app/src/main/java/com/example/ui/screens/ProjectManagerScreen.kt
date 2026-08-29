package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JobPost
import com.example.data.model.JobStatus
import com.example.data.model.Milestone
import com.example.data.model.MilestoneStatus
import com.example.ui.components.AmberButton
import com.example.ui.components.CommissionBadge
import com.example.ui.components.EmeraldButton
import com.example.ui.components.MilestoneStatusBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.TenderBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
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
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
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
import com.example.ui.viewmodel.VendoViewModel

@Composable
fun ProjectManagerScreen(
    viewModel: VendoViewModel,
    jobs: List<JobPost>,
    selectedJobId: Long?,
    currentRole: UserRole,
    onSelectJob: (Long?) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenReview: (JobPost) -> Unit,
    modifier: Modifier = Modifier
) {
    // If a specific job is selected, show its full milestone escrow manager
    val activeJob = jobs.find { it.id == selectedJobId } ?: jobs.firstOrNull { it.status == JobStatus.IN_PROGRESS } ?: jobs.firstOrNull()
    val milestonesState = remember(activeJob?.id) {
        activeJob?.id?.let { viewModel.getMilestonesFlow(it) }
    }?.collectAsState(initial = emptyList())
    val milestones = milestonesState?.value ?: emptyList()

    var submitMilestoneTarget by remember { mutableStateOf<Milestone?>(null) }
    var submissionNotesInput by remember { mutableStateOf("") }

    var releaseConfirmTarget by remember { mutableStateOf<Milestone?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPolish)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (jobs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, Slate100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No projects in the system. Post a job or place a bid.",
                            color = Slate500,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else if (activeJob != null) {
            // Project Selector Header Dropdown or Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Project Milestone Escrow",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sync Escrow shortcut
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Indigo50,
                            border = BorderStroke(1.dp, Indigo100),
                            modifier = Modifier
                                .clickable { viewModel.fetchProjectBids(activeJob.id, activeJob.title) }
                                .testTag("sync_escrow_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Sync",
                                    tint = Indigo700,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Sync",
                                    color = Indigo700,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Chat quick shortcut
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Slate900,
                            modifier = Modifier
                                .clickable {
                                    viewModel.selectJob(activeJob.id)
                                    onNavigateTab(AppTab.MESSAGES)
                                }
                                .testTag("open_project_chat_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = "Chat",
                                    tint = Emerald400,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Project Chat",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Project Details Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TenderBadge(tenderType = activeJob.tenderType, refNumber = activeJob.tenderReferenceNo)
                            StatusBadge(status = activeJob.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = activeJob.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Contractor: ${activeJob.acceptedContractorName ?: "Apex Master Contractors"} • Client: ${activeJob.clientName}",
                            fontSize = 12.sp,
                            color = Slate400
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Escrow Stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate800,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Funded in Escrow", color = Slate400, fontSize = 10.sp)
                                    Text(
                                        formatCurrency(activeJob.totalEscrowFunded),
                                        color = Emerald400,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate800,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Settled & Paid Out", color = Slate400, fontSize = 10.sp)
                                    Text(
                                        formatCurrency(activeJob.totalPaidOut),
                                        color = Amber400,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // Project Completed Review button
                        if (activeJob.status == JobStatus.COMPLETED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Amber500,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenReview(activeJob) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.RateReview, contentDescription = null, tint = Slate900, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Submit Project Review & Rating", color = Slate900, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Milestone List Title
            item {
                Text(
                    text = "Project Milestones & Escrow Releases",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            }

            if (milestones.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, Slate100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No milestones configured for this project yet.",
                                color = Slate500,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(milestones) { milestone ->
                    MilestoneCard(
                        milestone = milestone,
                        currentRole = currentRole,
                        onSubmitWork = {
                            submitMilestoneTarget = milestone
                            submissionNotesInput = ""
                        },
                        onReleasePayment = {
                            releaseConfirmTarget = milestone
                        }
                    )
                }
            }
        }
    }

    // Submit Work Deliverable Dialog
    if (submitMilestoneTarget != null) {
        val target = submitMilestoneTarget!!
        AlertDialog(
            onDismissRequest = { submitMilestoneTarget = null },
            title = {
                Text(
                    text = "Submit Deliverable for Review",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Slate900
                )
            },
            text = {
                Column {
                    Text(
                        text = target.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Amount: ${formatCurrency(target.amount)}",
                        fontSize = 12.sp,
                        color = Indigo600,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = submissionNotesInput,
                        onValueChange = { submissionNotesInput = it },
                        label = { Text("Completion Notes / Inspection Proof") },
                        placeholder = { Text("e.g. Completed pressure test, permits signed...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Indigo600,
                    modifier = Modifier.clickable {
                        viewModel.submitMilestoneWork(
                            target.id,
                            target.jobId,
                            submissionNotesInput.ifBlank { "Deliverable completed per project specifications." }
                        )
                        submitMilestoneTarget = null
                    }
                ) {
                    Text(
                        "Submit Work",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { submitMilestoneTarget = null }) {
                    Text("Cancel", color = Slate600)
                }
            }
        )
    }

    // Release Escrow Payment Confirmation Dialog
    if (releaseConfirmTarget != null) {
        val target = releaseConfirmTarget!!
        val gross = target.amount
        val fee = gross * 0.10
        val net = gross - fee

        AlertDialog(
            onDismissRequest = { releaseConfirmTarget = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = Emerald600)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Release Escrow Payment",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = "Are you sure you want to approve and release escrow funds for '${target.title}'?",
                        fontSize = 13.sp,
                        color = Slate700
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    CommissionBadge(grossAmount = gross)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "An automated PDF invoice will be generated and funds will transfer immediately to contractor.",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            },
            confirmButton = {
                EmeraldButton(
                    text = "Release ${formatCurrency(gross)}",
                    onClick = {
                        viewModel.releaseMilestonePayment(target.id, target.jobId)
                        releaseConfirmTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { releaseConfirmTarget = null }) {
                    Text("Cancel", color = Slate600)
                }
            }
        )
    }
}

@Composable
fun MilestoneCard(
    milestone: Milestone,
    currentRole: UserRole,
    onSubmitWork: () -> Unit,
    onReleasePayment: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Slate100),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Milestone Header & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Indigo50),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${milestone.orderIndex}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Indigo700
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = milestone.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                }

                MilestoneStatusBadge(status = milestone.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = milestone.description,
                fontSize = 12.sp,
                color = Slate600
            )

            // Submission notes if any
            if (!milestone.submissionNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Emerald50,
                    border = BorderStroke(1.dp, Emerald100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Submission Note: ${milestone.submissionNotes}",
                        fontSize = 11.sp,
                        color = Emerald700,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amount, 10% Fee Breakdown & Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Milestone Amount",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                    Text(
                        text = formatCurrency(milestone.amount),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Indigo600
                    )
                }

                // Dynamic Action Button based on status
                when (milestone.status) {
                    MilestoneStatus.FUNDED_IN_ESCROW -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Indigo600,
                            modifier = Modifier
                                .clickable { onSubmitWork() }
                                .testTag("submit_deliverable_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Upload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Submit Work",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    MilestoneStatus.WORK_SUBMITTED -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Emerald600,
                            modifier = Modifier
                                .clickable { onReleasePayment() }
                                .testTag("release_escrow_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Release Escrow",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    MilestoneStatus.APPROVED_PAID -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Paid",
                                tint = Emerald600,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Settled (Net ${formatCurrency(milestone.amount * 0.90)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald600
                            )
                        }
                    }
                    MilestoneStatus.PENDING_ESCROW -> {
                        Text(
                            text = "Awaiting Client Funding",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                    MilestoneStatus.DISPUTED -> {
                        Text(
                            text = "In Mediation",
                            fontSize = 11.sp,
                            color = CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}
