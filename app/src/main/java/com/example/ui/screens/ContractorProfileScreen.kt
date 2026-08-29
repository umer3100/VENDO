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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContractorProfile
import com.example.data.model.RankingEngine
import com.example.data.model.Review
import com.example.ui.components.StarRatingBar
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.VendorRankBadge
import com.example.ui.components.formatCurrency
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
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ContractorProfileScreen(
    profile: ContractorProfile?,
    reviews: List<Review>,
    modifier: Modifier = Modifier,
    onNavigateToVerify: () -> Unit = {}
) {
    val p = profile ?: ContractorProfile(
        fullName = "Marcus Vance",
        businessName = "Apex Master Contractors LLC",
        bio = "Master Commercial & Industrial Electrical Contractor with 15+ years experience specializing in high-voltage infrastructure, civic tenders, and commercial builds.",
        rating = 4.95f,
        reviewCount = 38,
        completedProjects = 38,
        totalEarningsLifetime = 94200.0,
        totalCommissionPaidLifetime = 9420.0,
        walletBalance = 16450.0,
        escrowLockedBalance = 7800.0
    )
    val rankTier = p.rankTier

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GoogleGrey50)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card with Rank & Google Colors
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, if (rankTier.rank == 1) Color(0xFFF59E0B) else GoogleGrey200),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contractor_profile_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Top: Rank Badge & Trust score
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VendorRankBadge(
                            rank = rankTier.rank,
                            trustScore = p.rankScore
                        )

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = GoogleGreenBg,
                            border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable { onNavigateToVerify() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = GoogleGreenDark,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Trust Score: ${p.rankScore}/100",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoogleGreenDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(GoogleBlueBg)
                                .border(2.dp, GoogleBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            TradeIconBadge(category = p.tradeSpecialty, size = 28)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = p.businessName,
                                    color = GoogleGrey800,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = GoogleGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${p.fullName} • ${p.tradeSpecialty.displayName}",
                                color = GoogleGrey600,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            StarRatingBar(rating = p.rating, reviewCount = p.reviewCount)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = p.bio,
                        color = GoogleGrey800,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // A-to-Z Legal Credentials Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CredentialChip(label = "CNIC Verified", icon = Icons.Filled.Security, isVerified = p.cnicVerified, modifier = Modifier.weight(1f))
                        CredentialChip(label = "Police Clear", icon = Icons.Filled.Policy, isVerified = p.policeCertVerified, modifier = Modifier.weight(1f))
                        CredentialChip(label = "NTN Tax", icon = Icons.Filled.AccountBalance, isVerified = p.companyTaxVerified, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Financial & Escrow Performance Ledger
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GoogleGrey200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Financial & Billing Ledger",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerMetric(
                            title = "Wallet Available",
                            value = formatCurrency(p.walletBalance),
                            color = GoogleBlue,
                            icon = Icons.Filled.AccountBalanceWallet,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMetric(
                            title = "Escrow In Trust",
                            value = formatCurrency(p.escrowLockedBalance),
                            color = GoogleGreenDark,
                            icon = Icons.Filled.Lock,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerMetric(
                            title = "Gross Completed",
                            value = formatCurrency(p.totalEarningsLifetime),
                            color = GoogleGrey800,
                            icon = Icons.Filled.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMetric(
                            title = "10% Platform Fee",
                            value = "-${formatCurrency(p.totalCommissionPaidLifetime)}",
                            color = Color(0xFFB45309),
                            icon = Icons.Filled.Handyman,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Reviews Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Client Reviews & Verified Deliverables (${reviews.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoogleGrey800
                )
            }
        }

        if (reviews.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, GoogleGrey200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No client reviews yet. Reviews are posted upon project completion.",
                            color = GoogleGrey600,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(reviews) { review ->
                ReviewItemCard(review = review)
            }
        }
    }
}

@Composable
fun CredentialChip(
    label: String,
    icon: ImageVector,
    isVerified: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isVerified) GoogleGreenBg else GoogleGrey100,
        border = BorderStroke(1.dp, if (isVerified) GoogleGreen.copy(alpha = 0.4f) else GoogleGrey200),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isVerified) GoogleGreenDark else GoogleGrey600,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = if (isVerified) GoogleGreenDark else GoogleGrey600,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LedgerMetric(
    title: String,
    value: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GoogleGrey50,
        border = BorderStroke(1.dp, GoogleGrey200),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, GoogleGrey200, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontSize = 10.sp, color = GoogleGrey600)
                Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Black, color = color)
            }
        }
    }
}

@Composable
fun ReviewItemCard(review: Review) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    val dateStr = dateFormat.format(Date(review.date))

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GoogleGrey200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(review.reviewerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GoogleGrey800)
                    Text(dateStr, fontSize = 10.sp, color = GoogleGrey600)
                }
                StarRatingBar(rating = review.rating)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = review.comment,
                fontSize = 12.sp,
                color = GoogleGrey800,
                lineHeight = 17.sp
            )

            if (!review.tags.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoogleGreenBg,
                    border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = review.tags,
                        fontSize = 10.sp,
                        color = GoogleGreenDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
