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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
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
import com.example.ui.components.CommissionBadge
import com.example.ui.components.TenderBadge
import com.example.ui.components.formatCurrency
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

@Composable
fun PlaceBidDialog(
    viewModel: VendoViewModel,
    job: JobPost,
    onDismiss: () -> Unit
) {
    var proposedAmountText by remember { mutableStateOf("${((job.budgetMin + job.budgetMax) / 2).toInt()}") }
    var estimatedDaysText by remember { mutableStateOf("10") }
    var coverLetter by remember {
        mutableStateOf(
            "Apex Master Contractors is fully bonded and licensed for this trade. We have completed over 38 commercial projects with a 4.95★ rating and can guarantee immediate mobilization."
        )
    }

    val proposedAmount = proposedAmountText.toDoubleOrNull() ?: 0.0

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
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Submit Bid Proposal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    Text(
                        text = "Transparent Escrow & Billing",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Job Summary
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate50),
                    border = BorderStroke(1.dp, Slate100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        TenderBadge(tenderType = job.tenderType, refNumber = job.tenderReferenceNo)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(job.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                        Text("Budget Guide: ${formatCurrency(job.budgetMin)} - ${formatCurrency(job.budgetMax)}", fontSize = 11.sp, color = Indigo600, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Proposal Amount & Days
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = proposedAmountText,
                        onValueChange = { proposedAmountText = it },
                        label = { Text("Proposed Bid ($)") },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("bid_amount_input")
                    )

                    OutlinedTextField(
                        value = estimatedDaysText,
                        onValueChange = { estimatedDaysText = it },
                        label = { Text("Duration (Days)") },
                        modifier = Modifier.weight(0.8f)
                    )
                }

                // Dynamic 10% Vendo Fee Breakdown
                CommissionBadge(grossAmount = proposedAmount)

                // Cover Letter / Contractor Qualifications
                OutlinedTextField(
                    value = coverLetter,
                    onValueChange = { coverLetter = it },
                    label = { Text("Proposal Notes / Qualifications") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                // Verified badge assurance
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Emerald50,
                    border = BorderStroke(1.dp, Emerald100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Licensed Contractor Bidding Protected by Vendo Escrow",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald700
                        )
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Indigo600,
                modifier = Modifier
                    .clickable {
                        val days = estimatedDaysText.toIntOrNull() ?: 7
                        viewModel.submitBid(
                            jobId = job.id,
                            proposedAmount = proposedAmount,
                            estimatedDays = days,
                            coverLetter = coverLetter.ifBlank { "Proposal submitted per RFP requirements." }
                        )
                        onDismiss()
                    }
                    .testTag("confirm_submit_bid_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Submit Proposal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
