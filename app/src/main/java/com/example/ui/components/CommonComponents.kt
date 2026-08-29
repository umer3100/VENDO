package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JobStatus
import com.example.data.model.MilestoneStatus
import com.example.data.model.RankingEngine
import com.example.data.model.TenderType
import com.example.data.model.TradeCategory
import com.example.data.model.VerificationStatus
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
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueBg
import com.example.ui.theme.GoogleBlueDark
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleGreenBg
import com.example.ui.theme.GoogleGreenDark
import com.example.ui.theme.GoogleGrey100
import com.example.ui.theme.GoogleGrey200
import com.example.ui.theme.GoogleGrey50
import com.example.ui.theme.GoogleGrey600
import com.example.ui.theme.GoogleGrey800
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleRedBg
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.GoogleYellowBg
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo900
import com.example.ui.theme.Navy100
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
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
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.UserRole
import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.maximumFractionDigits = 0
    return format.format(amount)
}

fun formatCurrencyExact(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.maximumFractionDigits = 2
    return format.format(amount)
}

/**
 * Google-style colorful 4-color 'V' emblem (Google Blue, Red, Yellow, Green)
 */
@Composable
fun GoogleVendoLogo(modifier: Modifier = Modifier, size: Int = 36) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.28).dp))
            .background(Color.White)
            .border(1.dp, GoogleGrey200, RoundedCornerShape((size * 0.28).dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size((size * 0.75).dp)) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = w * 0.22f

            // Left upper arm: Google Blue
            drawLine(
                color = GoogleBlue,
                start = Offset(w * 0.15f, h * 0.15f),
                end = Offset(w * 0.35f, h * 0.55f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Left bottom tip: Google Red
            drawLine(
                color = GoogleRed,
                start = Offset(w * 0.35f, h * 0.55f),
                end = Offset(w * 0.50f, h * 0.85f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Right bottom tip: Google Yellow
            drawLine(
                color = GoogleYellow,
                start = Offset(w * 0.50f, h * 0.85f),
                end = Offset(w * 0.65f, h * 0.55f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Right upper arm: Google Green
            drawLine(
                color = GoogleGreen,
                start = Offset(w * 0.65f, h * 0.55f),
                end = Offset(w * 0.85f, h * 0.15f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Modern Google-style top bar with colorful V logo, role switch, search, and notification pill
 */
@Composable
fun VendoTopHeader(
    currentRole: UserRole,
    onToggleRole: () -> Unit,
    locationName: String,
    unreadAlertsCount: Int,
    escrowBalance: Double,
    onGpsClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onSyncClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, GoogleGrey200)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Primary Header: Colorful Google-style V Logo + Greeting & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Google-like Brand + User Profile
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("brand_header")
                ) {
                    GoogleVendoLogo(size = 38)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Vendo",
                                color = GoogleGrey800,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoogleBlueBg,
                                border = BorderStroke(1.dp, GoogleBlue.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = if (currentRole == UserRole.CONTRACTOR) "VENDOR" else "CLIENT",
                                    color = GoogleBlue,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { onGpsClick() }
                                .padding(top = 1.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Location",
                                tint = GoogleRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = locationName,
                                color = GoogleGrey600,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Action Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Role Toggle Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (currentRole == UserRole.CONTRACTOR) GoogleBlueBg else GoogleGreenBg,
                        border = BorderStroke(1.dp, if (currentRole == UserRole.CONTRACTOR) GoogleBlue.copy(alpha = 0.4f) else GoogleGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .testTag("role_toggle_button")
                            .clickable { onToggleRole() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "Toggle Role",
                                tint = if (currentRole == UserRole.CONTRACTOR) GoogleBlue else GoogleGreenDark,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (currentRole == UserRole.CONTRACTOR) "Contractor" else "Client",
                                color = if (currentRole == UserRole.CONTRACTOR) GoogleBlue else GoogleGreenDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Radar Button
                    Surface(
                        shape = CircleShape,
                        color = GoogleGrey100,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onGpsClick() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Radar,
                                contentDescription = "Radar",
                                tint = GoogleBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Cloud Sync Button
                    if (onSyncClick != null) {
                        Surface(
                            shape = CircleShape,
                            color = GoogleGrey100,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onSyncClick() }
                                .testTag("top_bar_sync_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Sync Data",
                                    tint = GoogleGrey800,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Notification Button with badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoogleGrey100)
                            .clickable { onAlertsClick() }
                            .testTag("notifications_icon"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Alerts",
                            tint = GoogleGrey800,
                            modifier = Modifier.size(18.dp)
                        )
                        if (unreadAlertsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 7.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(GoogleRed)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-bar: GPS Active Lead Bar & Escrow Trust Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // GPS Active Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoogleGrey50,
                    border = BorderStroke(1.dp, GoogleGrey200),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .clickable { onGpsClick() }
                        .testTag("gps_location_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(GoogleGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GPS RADAR ACTIVE • $locationName",
                            color = GoogleGrey800,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Escrow in Trust Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoogleGreenBg,
                    border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.4f)),
                    modifier = Modifier
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Escrow",
                            tint = GoogleGreenDark,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Escrow: ${formatCurrency(escrowBalance)}",
                            color = GoogleGreenDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 1 to 10 Vendor Rank Badge with color tiers and icons
 */
@Composable
fun VendorRankBadge(
    rank: Int,
    trustScore: Int? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val tier = RankingEngine.getTier(rank)
    val (bgColor, textColor, borderColor) = when (rank) {
        1 -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFF59E0B)) // Gold
        2 -> Triple(Color(0xFFEDE9FE), Color(0xFF6D28D9), Color(0xFF8B5CF6)) // Purple/Platinum
        3 -> Triple(Color(0xFFE0F2FE), Color(0xFF0369A1), Color(0xFF0284C7)) // Diamond Blue
        4 -> Triple(Color(0xFFECFDF5), Color(0xFF047857), Color(0xFF10B981)) // Emerald
        5 -> Triple(Color(0xFFF0FDF4), Color(0xFF15803D), Color(0xFF22C55E)) // Green
        6 -> Triple(Color(0xFFF1F5F9), Color(0xFF334155), Color(0xFF64748B)) // Slate
        7 -> Triple(Color(0xFFF8FAFC), Color(0xFF475569), Color(0xFF94A3B8)) // Grey
        8 -> Triple(Color(0xFFFFFBEB), Color(0xFF92400E), Color(0xFFD97706)) // Amber
        9 -> Triple(Color(0xFFFEF2F2), Color(0xFFB91C1C), Color(0xFFEF4444)) // Light Red
        else -> Triple(Color(0xFFF3F4F6), Color(0xFF6B7280), Color(0xFF9CA3AF)) // Gray
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 6.dp else 9.dp, vertical = if (compact) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (rank <= 3) Icons.Filled.MilitaryTech else Icons.Filled.Shield,
                contentDescription = "Rank #$rank",
                tint = textColor,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Rank #$rank",
                color = textColor,
                fontSize = if (compact) 9.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (!compact) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "• ${tier.title}",
                    color = textColor.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Verification Document Status Card for CNIC, Police, Education, Tax, etc.
 */
@Composable
fun LegalDocumentCard(
    docTitle: String,
    docNumber: String,
    issuer: String,
    isAttached: Boolean,
    isVerified: Boolean,
    icon: ImageVector,
    onVerifyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isVerified) GoogleGreenBg else if (isAttached) GoogleYellowBg else GoogleGrey50
        ),
        border = BorderStroke(
            1.dp,
            if (isVerified) GoogleGreen.copy(alpha = 0.4f) else if (isAttached) GoogleYellow.copy(alpha = 0.4f) else GoogleGrey200
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            1.dp,
                            if (isVerified) GoogleGreen else if (isAttached) GoogleYellow else GoogleGrey200,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = docTitle,
                        tint = if (isVerified) GoogleGreenDark else if (isAttached) Color(0xFFB45309) else GoogleGrey600,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = docTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )
                    if (docNumber.isNotBlank()) {
                        Text(
                            text = docNumber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GoogleGrey600
                        )
                    }
                    if (issuer.isNotBlank()) {
                        Text(
                            text = issuer,
                            fontSize = 10.sp,
                            color = GoogleGrey600,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Status chip & toggle action
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isVerified) GoogleGreen else if (isAttached) Color(0xFFF59E0B) else GoogleBlue,
                modifier = Modifier.clickable { onVerifyClick() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isVerified) Icons.Filled.CheckCircle else if (isAttached) Icons.Filled.HourglassEmpty else Icons.Filled.UploadFile,
                        contentDescription = "Action",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isVerified) "VERIFIED" else if (isAttached) "UNDER REVIEW" else "UPLOAD",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TradeIconBadge(category: TradeCategory, size: Int = 20, modifier: Modifier = Modifier) {
    val (icon, color) = when (category) {
        TradeCategory.ELECTRICAL -> Icons.Filled.Bolt to GoogleYellow
        TradeCategory.PLUMBING -> Icons.Filled.WaterDrop to GoogleBlue
        TradeCategory.HVAC -> Icons.Filled.Air to GoogleBlue
        TradeCategory.GENERAL_CONTRACTING -> Icons.Filled.Construction to GoogleRed
        TradeCategory.ROOFING -> Icons.Filled.Roofing to Color(0xFFB45309)
        TradeCategory.CARPENTRY -> Icons.Filled.Handyman to Color(0xFFB45309)
        TradeCategory.MASONRY -> Icons.Filled.Engineering to GoogleGrey800
        TradeCategory.PAINTING -> Icons.Filled.FormatPaint to GoogleGreen
        TradeCategory.CIVIL_INFRASTRUCTURE -> Icons.Filled.Engineering to GoogleBlue
        TradeCategory.LANDSCAPING -> Icons.Filled.Park to GoogleGreen
    }
    Icon(
        imageVector = icon,
        contentDescription = category.displayName,
        tint = color,
        modifier = modifier.size(size.dp)
    )
}

@Composable
fun CommissionBadge(
    grossAmount: Double,
    commissionRate: Double = 0.10,
    modifier: Modifier = Modifier
) {
    val fee = grossAmount * commissionRate
    val net = grossAmount - fee

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GoogleGreenBg),
        border = BorderStroke(1.dp, GoogleGreen.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.dp, GoogleGreen.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Fee",
                        tint = GoogleGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "10% Vendo Platform Fee",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoogleGrey800
                    )
                    Text(
                        text = "Fee: -${formatCurrencyExact(fee)} (Gross: ${formatCurrency(grossAmount)})",
                        fontSize = 10.sp,
                        color = GoogleGrey600
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Net Payout",
                    fontSize = 10.sp,
                    color = GoogleGrey600,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formatCurrencyExact(net),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = GoogleGreenDark
                )
            }
        }
    }
}

data class StatusBadgeInfo(val bgColor: Color, val borderColor: Color, val textColor: Color, val text: String)
data class TenderBadgeInfo(val bgColor: Color, val borderColor: Color, val textColor: Color, val label: String)

@Composable
fun StatusBadge(status: JobStatus) {
    val info = when (status) {
        JobStatus.OPEN_FOR_BIDS -> StatusBadgeInfo(GoogleYellowBg, GoogleYellow.copy(alpha = 0.4f), Color(0xFFB45309), "Open for Bids")
        JobStatus.IN_PROGRESS -> StatusBadgeInfo(GoogleBlueBg, GoogleBlue.copy(alpha = 0.4f), GoogleBlue, "In Progress")
        JobStatus.UNDER_REVIEW -> StatusBadgeInfo(GoogleYellowBg, GoogleYellow.copy(alpha = 0.4f), Color(0xFFB45309), "Under Review")
        JobStatus.COMPLETED -> StatusBadgeInfo(GoogleGreenBg, GoogleGreen.copy(alpha = 0.4f), GoogleGreenDark, "Completed")
        JobStatus.PAID -> StatusBadgeInfo(GoogleGreenBg, GoogleGreen.copy(alpha = 0.4f), GoogleGreenDark, "Paid & Closed")
        JobStatus.CANCELLED -> StatusBadgeInfo(GoogleRedBg, GoogleRed.copy(alpha = 0.4f), GoogleRed, "Cancelled")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = info.bgColor,
        border = BorderStroke(1.dp, info.borderColor)
    ) {
        Text(
            text = info.text,
            color = info.textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TenderBadge(tenderType: TenderType, refNumber: String? = null) {
    val info = when (tenderType) {
        TenderType.GOVERNMENT -> TenderBadgeInfo(GoogleBlueBg, GoogleBlue.copy(alpha = 0.4f), GoogleBlue, "GOVERNMENT TENDER")
        TenderType.PRIVATE_RFP -> TenderBadgeInfo(GoogleGrey800, GoogleGrey800, Color.White, "PRIVATE RFP")
        TenderType.COMMERCIAL -> TenderBadgeInfo(GoogleGrey100, GoogleGrey200, GoogleGrey800, "COMMERCIAL CONTRACT")
        TenderType.STANDARD_JOB -> TenderBadgeInfo(GoogleGrey50, GoogleGrey200, GoogleGrey600, "STANDARD JOB")
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = info.bgColor,
            border = BorderStroke(1.dp, info.borderColor)
        ) {
            Text(
                text = info.label,
                color = info.textColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        if (!refNumber.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Ref: $refNumber",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = GoogleGrey600
            )
        }
    }
}

@Composable
fun GoogleLogoBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoogleVendoLogo(size = 36)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GoogleGrey800
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = GoogleGrey600
            )
        }
    }
}

data class MilestoneBadgeInfo(val bgColor: Color, val borderColor: Color, val textColor: Color, val text: String)

@Composable
fun MilestoneStatusBadge(status: MilestoneStatus) {
    val info = when (status) {
        MilestoneStatus.PENDING_ESCROW -> MilestoneBadgeInfo(GoogleGrey100, GoogleGrey200, GoogleGrey600, "Pending Escrow")
        MilestoneStatus.FUNDED_IN_ESCROW -> MilestoneBadgeInfo(GoogleGreenBg, GoogleGreen.copy(alpha = 0.4f), GoogleGreenDark, "Escrow Funded")
        MilestoneStatus.WORK_SUBMITTED -> MilestoneBadgeInfo(GoogleYellowBg, GoogleYellow.copy(alpha = 0.4f), Color(0xFFB45309), "Review Submitted")
        MilestoneStatus.APPROVED_PAID -> MilestoneBadgeInfo(GoogleGreen, GoogleGreen, Color.White, "Approved & Paid")
        MilestoneStatus.DISPUTED -> MilestoneBadgeInfo(GoogleRedBg, GoogleRed.copy(alpha = 0.4f), GoogleRed, "Disputed")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = info.bgColor,
        border = BorderStroke(1.dp, info.borderColor)
    ) {
        Text(
            text = info.text,
            color = info.textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StarRatingBar(rating: Float, reviewCount: Int? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Rating",
            tint = GoogleYellow,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoogleGrey800
        )
        if (reviewCount != null) {
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "($reviewCount)",
                fontSize = 11.sp,
                color = GoogleGrey600
            )
        }
    }
}

@Composable
fun AmberButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "amber_button"
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) GoogleBlue else GoogleGrey100,
        modifier = modifier
            .testTag(testTag)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else GoogleGrey600,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else GoogleGrey600,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun EmeraldButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "emerald_button"
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) GoogleGreen else GoogleGrey100,
        modifier = modifier
            .testTag(testTag)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else GoogleGrey600,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else GoogleGrey600,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

