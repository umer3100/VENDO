package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.Milestone
import com.example.data.model.TenderType
import com.example.data.model.TradeCategory
import com.example.ui.components.CommissionBadge
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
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
import com.example.ui.viewmodel.VendoViewModel

data class MilestoneInput(
    val title: String,
    val description: String,
    val amount: Double
)

@Composable
fun PostJobDialog(
    viewModel: VendoViewModel,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TradeCategory.ELECTRICAL) }
    var tenderType by remember { mutableStateOf(TenderType.STANDARD_JOB) }
    var refNo by remember { mutableStateOf("") }
    var budgetMinText by remember { mutableStateOf("2500") }
    var budgetMaxText by remember { mutableStateOf("6000") }
    var locationName by remember { mutableStateOf("Metro Industrial District") }
    var complianceReqs by remember { mutableStateOf("Licensed C-10 Electrical, \$1M Liability Insurance, OSHA compliant") }
    var deadlineDaysText by remember { mutableStateOf("14") }

    val milestoneInputs = remember {
        mutableStateListOf(
            MilestoneInput("Phase 1: Rough-in & Conduit Wiring", "Initial material delivery and electrical rough-in installation.", 1800.0),
            MilestoneInput("Phase 2: Panel Installation & Final Inspection", "Breakers wiring, load distribution test and permit sign-off.", 3200.0)
        )
    }

    var showCategoryMenu by remember { mutableStateOf(false) }
    var showTenderMenu by remember { mutableStateOf(false) }

    var newMilestoneTitle by remember { mutableStateOf("") }
    var newMilestoneAmount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Indigo600),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PostAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Publish Project / Tender",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    Text(
                        text = "With Milestone Escrow & Compliance",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Title
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project Title") },
                        placeholder = { Text("e.g. Commercial HVAC Upgrade RFP") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_job_title_input")
                    )
                }

                // Tender Type & Category Pickers
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Category
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate50,
                                border = BorderStroke(1.dp, Slate200),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCategoryMenu = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TradeIconBadge(category = category, size = 16)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(category.displayName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                }
                            }
                            DropdownMenu(
                                expanded = showCategoryMenu,
                                onDismissRequest = { showCategoryMenu = false }
                            ) {
                                TradeCategory.values().forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.displayName) },
                                        onClick = {
                                            category = cat
                                            showCategoryMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // Tender Type
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate900,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showTenderMenu = true }
                            ) {
                                Text(
                                    text = tenderType.displayName,
                                    color = Emerald400,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showTenderMenu,
                                onDismissRequest = { showTenderMenu = false }
                            ) {
                                TenderType.values().forEach { tt ->
                                    DropdownMenuItem(
                                        text = { Text(tt.displayName) },
                                        onClick = {
                                            tenderType = tt
                                            showTenderMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (tenderType != TenderType.STANDARD_JOB) {
                    item {
                        OutlinedTextField(
                            value = refNo,
                            onValueChange = { refNo = it },
                            label = { Text("Tender / RFP Reference ID") },
                            placeholder = { Text("e.g. RFP-2026-CA-8842") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Scope description
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Scope of Work Description") },
                        placeholder = { Text("Detail specific project specifications, materials, and criteria...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }

                // Budget Min & Max
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = budgetMinText,
                            onValueChange = { budgetMinText = it },
                            label = { Text("Budget Min ($)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = budgetMaxText,
                            onValueChange = { budgetMaxText = it },
                            label = { Text("Budget Max ($)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Compliance Mandates
                item {
                    OutlinedTextField(
                        value = complianceReqs,
                        onValueChange = { complianceReqs = it },
                        label = { Text("Compliance / Licensing Requirements") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Milestones Builder Header
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Project Milestone Escrow Schedule (${milestoneInputs.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                }

                itemsIndexed(milestoneInputs) { index, item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Slate50),
                        border = BorderStroke(1.dp, Slate100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${item.title}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = formatCurrency(item.amount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Indigo600
                                )
                            }
                            IconButton(
                                onClick = { milestoneInputs.removeAt(index) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Add Milestone row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newMilestoneTitle,
                            onValueChange = { newMilestoneTitle = it },
                            placeholder = { Text("New Milestone Phase", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.5f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newMilestoneAmount,
                            onValueChange = { newMilestoneAmount = it },
                            placeholder = { Text("Amount ($)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                val amt = newMilestoneAmount.toDoubleOrNull() ?: 1000.0
                                if (newMilestoneTitle.isNotBlank()) {
                                    milestoneInputs.add(
                                        MilestoneInput(newMilestoneTitle, "Deliverable criteria specified by client.", amt)
                                    )
                                    newMilestoneTitle = ""
                                    newMilestoneAmount = ""
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add", tint = Indigo600)
                        }
                    }
                }

                // 10% Vendo Platform Fee Notice
                item {
                    CommissionBadge(grossAmount = budgetMaxText.toDoubleOrNull() ?: 5000.0)
                }
            }
        },
        confirmButton = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Indigo600,
                modifier = Modifier
                    .clickable {
                        val min = budgetMinText.toDoubleOrNull() ?: 2000.0
                        val max = budgetMaxText.toDoubleOrNull() ?: 5000.0
                        val days = deadlineDaysText.toIntOrNull() ?: 14

                        val milestonesToCreate = milestoneInputs.mapIndexed { idx, mi ->
                            Milestone(
                                id = 0,
                                jobId = 0,
                                title = mi.title,
                                description = mi.description,
                                amount = mi.amount,
                                orderIndex = idx + 1
                            )
                        }

                        viewModel.publishJobWithMilestones(
                            title = title.ifBlank { "Commercial Service RFP Opportunity" },
                            description = description.ifBlank { "Full requirements and deliverable specifications to be executed per building code standards." },
                            category = category,
                            tenderType = tenderType,
                            tenderRefNo = refNo.ifBlank { if (tenderType != TenderType.STANDARD_JOB) "TND-2026-${(1000..9999).random()}" else null },
                            budgetMin = min,
                            budgetMax = max,
                            locationName = locationName,
                            latitude = 37.7749 + (Math.random() - 0.5) * 0.05,
                            longitude = -122.4194 + (Math.random() - 0.5) * 0.05,
                            complianceReqs = complianceReqs,
                            deadlineDays = days,
                            milestones = milestonesToCreate
                        )
                        onDismiss()
                    }
                    .testTag("confirm_publish_job_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish Opportunity", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate600)
            }
        }
    )
}
