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
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Invoice
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatCurrencyExact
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InvoicesScreen(
    invoices: List<Invoice>,
    activeInvoicePreview: Invoice?,
    onOpenPreview: (Invoice) -> Unit,
    onClosePreview: () -> Unit,
    onShareInvoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalBilled = invoices.sumOf { it.grossAmount }
    val totalCommission = invoices.sumOf { it.commissionAmount }
    val totalNetPaid = invoices.sumOf { it.netContractorPayout }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPolish)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Billing Summary Hero Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("invoices_summary_card")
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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Indigo600.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = Indigo100,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "VENDO BILLING ENGINE",
                                    color = Emerald400,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Automated Project Invoicing",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Indigo600
                        ) {
                            Text(
                                text = "10% Platform Fee",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryColumn(
                            title = "Total Invoiced",
                            value = formatCurrency(totalBilled),
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryColumn(
                            title = "10% Commission",
                            value = "-${formatCurrency(totalCommission)}",
                            color = Amber400,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryColumn(
                            title = "Net Payouts",
                            value = formatCurrency(totalNetPaid),
                            color = Emerald400,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Generated Invoices (${invoices.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
        }

        if (invoices.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, Slate100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No invoices generated yet. Invoices are auto-created when milestone payments are released.",
                            color = Slate500,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(invoices, key = { it.id }) { invoice ->
                InvoiceListItemCard(
                    invoice = invoice,
                    onClick = { onOpenPreview(invoice) }
                )
            }
        }
    }

    // Digital PDF-Style Invoice Dialog Preview
    if (activeInvoicePreview != null) {
        InvoicePdfPreviewDialog(
            invoice = activeInvoicePreview,
            onDismiss = onClosePreview,
            onShare = { onShareInvoice("Invoice #${activeInvoicePreview.invoiceNumber} exported successfully as PDF!") }
        )
    }
}

@Composable
fun SummaryColumn(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Slate800,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, fontSize = 10.sp, color = Slate400)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InvoiceListItemCard(
    invoice: Invoice,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    val dateString = dateFormat.format(Date(invoice.issueDate))

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Slate100),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("invoice_card_${invoice.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = "PDF",
                        tint = Indigo600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = invoice.invoiceNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Slate900
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Emerald50,
                    border = BorderStroke(1.dp, Emerald100)
                ) {
                    Text(
                        text = invoice.status.displayName,
                        color = Emerald700,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = invoice.jobTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Slate900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!invoice.milestoneTitle.isNullOrBlank()) {
                Text(
                    text = "Milestone: ${invoice.milestoneTitle}",
                    fontSize = 12.sp,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Gross vs Net breakdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate50)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gross: ${formatCurrency(invoice.grossAmount)} (Fee: -${formatCurrency(invoice.commissionAmount)})",
                    fontSize = 11.sp,
                    color = Slate500
                )
                Text(
                    text = "Net: ${formatCurrency(invoice.netContractorPayout)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Indigo600
                )
            }
        }
    }
}

@Composable
fun InvoicePdfPreviewDialog(
    invoice: Invoice,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMMM dd, yyyy - HH:mm", Locale.US)
    val dateString = dateFormat.format(Date(invoice.issueDate))

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(),
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                // PDF Invoice Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Indigo600),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "VENDO BILLING",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                    }

                    Text(
                        text = "INVOICE",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Indigo600
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Slate100)
                Spacer(modifier = Modifier.height(10.dp))

                // Invoice metadata
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("INVOICE TO (CLIENT):", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate400)
                        Text(invoice.clientName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("INVOICE NUMBER:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate400)
                        Text(invoice.invoiceNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        Text(dateString, fontSize = 10.sp, color = Slate400)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text("CONTRACTOR PAYEE:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate400)
                    Text(invoice.contractorName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Line Items Table
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ITEM / DELIVERABLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate800)
                            Text("AMOUNT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate800)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = invoice.milestoneTitle ?: invoice.jobTitle,
                                fontSize = 11.sp,
                                color = Slate700,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatCurrencyExact(invoice.grossAmount),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Slate200)
                        Spacer(modifier = Modifier.height(8.dp))

                        // 10% Vendo Fee Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Vendo Platform Escrow Fee (10%)", fontSize = 11.sp, color = CrimsonAlert)
                            Text("-${formatCurrencyExact(invoice.commissionAmount)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonAlert)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Net Contractor Settlement
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("NET CONTRACTOR SETTLEMENT", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Indigo600)
                            Text(formatCurrencyExact(invoice.netContractorPayout), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Indigo600)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Verification Stamp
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
                            text = "ESCROW VERIFIED & SETTLED AUTOMATICALLY",
                            fontSize = 9.sp,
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
                modifier = Modifier.clickable {
                    onShare()
                    onDismiss()
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export / Share PDF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Slate600)
            }
        }
    )
}
