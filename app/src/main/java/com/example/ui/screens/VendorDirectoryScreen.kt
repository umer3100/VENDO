package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContractorProfile
import com.example.data.model.RankingEngine
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.VendorRankBadge
import com.example.ui.theme.GoldStar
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
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import com.example.ui.viewmodel.VendoViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDirectoryScreen(
    viewModel: VendoViewModel,
    modifier: Modifier = Modifier
) {
    val contractors by viewModel.filteredContractors.collectAsState()
    val searchQuery by viewModel.vendorSearchQuery.collectAsState()
    val selectedRankFilter by viewModel.selectedRankFilter.collectAsState()
    var selectedContractorForDetail by remember { mutableStateOf<ContractorProfile?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GoogleGrey50)
    ) {
        // Hero Header: Rank 1-10 Vendor Trust Directory
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = "Rank System",
                                tint = GoogleBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Vendor Ranks (1 to 10)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoogleGrey800
                            )
                        }
                        Text(
                            text = "Rank 1 (Top Elite) to Rank 10 (Least Profile). Ranked by CNIC, Police & Tax verifications.",
                            fontSize = 11.sp,
                            color = GoogleGrey600
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoogleBlueBg,
                        border = BorderStroke(1.dp, GoogleBlue.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${contractors.size} Vendors",
                            color = GoogleBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setVendorSearchQuery(it) },
                    placeholder = { Text("Search skilled vendors, companies, trades...", fontSize = 13.sp, color = GoogleGrey600) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = GoogleGrey600,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setVendorSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = GoogleGrey600,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoogleBlue,
                        unfocusedBorderColor = GoogleGrey200,
                        focusedContainerColor = GoogleGrey50,
                        unfocusedContainerColor = GoogleGrey50
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("vendor_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Horizontal Rank Tier Filters (All, Rank 1 Elite, Rank 2, ... Rank 10)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedRankFilter == null,
                        onClick = { viewModel.setRankFilter(null) },
                        label = { Text("All Ranks (1-10)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoogleBlue,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )

                    (1..10).forEach { rank ->
                        val tier = RankingEngine.getTier(rank)
                        FilterChip(
                            selected = selectedRankFilter == rank,
                            onClick = { viewModel.setRankFilter(if (selectedRankFilter == rank) null else rank) },
                            label = { Text("Rank #$rank ${tier.title.split(" ").first()}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (rank == 1) Color(0xFFF59E0B) else GoogleBlue,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }
        }

        // Contractor List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(contractors, key = { it.id }) { contractor ->
                VendorCard(
                    contractor = contractor,
                    onClick = { selectedContractorForDetail = contractor },
                    onContactClick = {
                        viewModel.showSnackbar("Invited ${contractor.businessName} (Rank #${contractor.rank}) to bid on your project!")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Modal Bottom Sheet for Vendor Details & Legal Verification Breakdown
    selectedContractorForDetail?.let { contractor ->
        ModalBottomSheet(
            onDismissRequest = { selectedContractorForDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            VendorDetailSheetContent(
                contractor = contractor,
                onClose = { selectedContractorForDetail = null },
                onInviteToBid = {
                    viewModel.showSnackbar("Formal RFP bid invitation sent to ${contractor.businessName}!")
                    selectedContractorForDetail = null
                }
            )
        }
    }
}

@Composable
fun VendorCard(
    contractor: ContractorProfile,
    onClick: () -> Unit,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rank = contractor.rank
    val score = contractor.rankScore

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (rank == 1) Color(0xFFF59E0B).copy(alpha = 0.6f) else GoogleGrey200
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (rank == 1) 3.dp else 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("vendor_card_${contractor.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top: Rank Badge + Trust Score + Business Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VendorRankBadge(
                    rank = rank,
                    trustScore = score
                )

                // Trust Score Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (score >= 80) GoogleGreenBg else GoogleYellowBg,
                    border = BorderStroke(
                        1.dp,
                        if (score >= 80) GoogleGreen.copy(alpha = 0.4f) else GoogleYellow.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Score",
                            tint = if (score >= 80) GoogleGreenDark else Color(0xFFB45309),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Score: $score/100",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (score >= 80) GoogleGreenDark else Color(0xFFB45309)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Vendor Row: Avatar + Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with trade icon badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (rank == 1) Color(0xFFFEF3C7) else GoogleBlueBg)
                        .border(
                            1.5.dp,
                            if (rank == 1) Color(0xFFF59E0B) else GoogleBlue.copy(alpha = 0.5f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    TradeIconBadge(category = contractor.tradeSpecialty, size = 24)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contractor.businessName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${contractor.fullName} • ${contractor.tradeSpecialty.displayName}",
                        fontSize = 12.sp,
                        color = GoogleGrey600
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary info / bio snippet
            if (contractor.bio.isNotBlank()) {
                Text(
                    text = contractor.bio,
                    fontSize = 11.sp,
                    color = GoogleGrey600,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Legal verification chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (contractor.cnicVerified) {
                    VerificationMiniPill(label = "CNIC Verified", icon = Icons.Filled.Security, isGreen = true)
                }
                if (contractor.policeCertVerified) {
                    VerificationMiniPill(label = "Police Cleared", icon = Icons.Filled.Policy, isGreen = true)
                }
                if (contractor.educationVerified) {
                    VerificationMiniPill(label = "Degree / Diploma", icon = Icons.Filled.School, isGreen = true)
                }
                if (contractor.companyTaxVerified) {
                    VerificationMiniPill(label = "NTN Tax SECP", icon = Icons.Filled.AccountBalance, isGreen = true)
                }
                if (contractor.isInsured) {
                    VerificationMiniPill(label = "Insured", icon = Icons.Filled.Shield, isGreen = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = GoogleGrey100)
            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Bar: Stats (Jobs, Rating, On-Time) & Invite button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = GoldStar,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", contractor.rating),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoogleGrey800
                        )
                    }

                    Text(
                        text = "${contractor.completedProjects} Jobs",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoogleGrey600
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoogleBlue,
                    modifier = Modifier.clickable { onContactClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Invite",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Invite to Bid",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationMiniPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isGreen: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isGreen) GoogleGreenBg else GoogleGrey100,
        border = BorderStroke(
            1.dp,
            if (isGreen) GoogleGreen.copy(alpha = 0.3f) else GoogleGrey200
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isGreen) GoogleGreenDark else GoogleGrey600,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                color = if (isGreen) GoogleGreenDark else GoogleGrey600,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VendorDetailSheetContent(
    contractor: ContractorProfile,
    onClose: () -> Unit,
    onInviteToBid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = contractor.rankTier

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VendorRankBadge(rank = tier.rank, trustScore = contractor.rankScore)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Rank Tier: ${tier.title}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoogleGrey800
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = GoogleGrey600)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Vendor Headline
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(GoogleBlueBg)
                    .border(2.dp, GoogleBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                TradeIconBadge(category = contractor.tradeSpecialty, size = 28)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = contractor.businessName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoogleGrey800
                )
                Text(
                    text = "${contractor.fullName} • ${contractor.experienceYears} yrs experience",
                    fontSize = 12.sp,
                    color = GoogleGrey600
                )
                Text(
                    text = "Specialty: ${contractor.tradeSpecialty.displayName}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GoogleBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Verification Status Grid
        Text(
            text = "A-to-Z Legal & Identity Verification Breakdown",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = GoogleGrey800
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            VerificationRowItem(
                label = "CNIC / Identity Card",
                detail = if (contractor.cnicVerified) "Verified: ${contractor.cnicNumber}" else "Pending Submission",
                verified = contractor.cnicVerified,
                icon = Icons.Filled.Security
            )
            VerificationRowItem(
                label = "Police Verification Certificate",
                detail = if (contractor.policeCertVerified) "Verified Clearance: ${contractor.policeCertificateNo} (${contractor.policeStation})" else "Pending Clearance",
                verified = contractor.policeCertVerified,
                icon = Icons.Filled.Policy
            )
            VerificationRowItem(
                label = "Education & Trade Certifications",
                detail = if (contractor.educationVerified) "${contractor.educationDegree} • ${contractor.educationInstitute}" else "Not Verified",
                verified = contractor.educationVerified,
                icon = Icons.Filled.School
            )
            VerificationRowItem(
                label = "Company Registration & Tax (NTN / SECP)",
                detail = if (contractor.companyTaxVerified) "${contractor.companyRegistrationNo} • ${contractor.chamberOfCommerce}" else "Unregistered",
                verified = contractor.companyTaxVerified,
                icon = Icons.Filled.AccountBalance
            )
            VerificationRowItem(
                label = "Commercial Liability & Surety Bond",
                detail = if (contractor.isInsured && contractor.isBonded) "${contractor.insurancePolicyNo} • ${contractor.bondCertificateNo}" else "Standard Coverage",
                verified = contractor.isInsured,
                icon = Icons.Filled.Shield
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom CTA: Invite to Bid / Direct Message
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GoogleBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onInviteToBid() }
        ) {
            Row(
                modifier = Modifier.padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Send, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Invite ${contractor.businessName} to Bid",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun VerificationRowItem(
    label: String,
    detail: String,
    verified: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (verified) GoogleGreenBg else GoogleGrey50,
        border = BorderStroke(
            1.dp,
            if (verified) GoogleGreen.copy(alpha = 0.3f) else GoogleGrey200
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (verified) GoogleGreenDark else GoogleGrey600,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )
                    Text(
                        text = detail,
                        fontSize = 10.sp,
                        color = if (verified) GoogleGreenDark else GoogleGrey600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = if (verified) Icons.Filled.CheckCircle else Icons.Filled.Info,
                contentDescription = "Status",
                tint = if (verified) GoogleGreen else GoogleGrey600,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
