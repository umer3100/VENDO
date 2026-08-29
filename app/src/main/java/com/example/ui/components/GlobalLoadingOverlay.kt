package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900

enum class LoadingOverlayType {
    GEOLOCATION,
    PROJECT_BIDS,
    GENERAL_SYNC,
    ESCROW_SETTLEMENT,
    SUBMIT_PROPOSAL
}

/**
 * A polished, non-intrusive Global Loading Overlay providing real-time feedback
 * when fetching geolocation coordinates, synchronizing project bids from the backend,
 * or processing escrow transactions.
 */
@Composable
fun GlobalLoadingOverlay(
    isVisible: Boolean,
    title: String,
    subtitle: String? = null,
    type: LoadingOverlayType = LoadingOverlayType.GENERAL_SYNC,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(220, easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(200, easing = LinearEasing))
    ) {
        val interactionSource = remember { MutableInteractionSource() }

        // Dimmed Scrim Backdrop that absorbs clicks
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { /* Intercept background touch events */ }
                )
                .testTag("global_loading_overlay"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = scaleIn(initialScale = 0.9f, animationSpec = tween(250, easing = FastOutSlowInEasing)) + fadeIn(),
                exit = scaleOut(targetScale = 0.9f, animationSpec = tween(180, easing = FastOutSlowInEasing)) + fadeOut()
            ) {
                LoadingCard(
                    title = title,
                    subtitle = subtitle,
                    type = type,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun LoadingCard(
    title: String,
    subtitle: String?,
    type: LoadingOverlayType,
    onDismiss: (() -> Unit)?
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    val primaryColor = when (type) {
        LoadingOverlayType.GEOLOCATION -> GoogleGreen
        LoadingOverlayType.PROJECT_BIDS -> GoogleBlue
        LoadingOverlayType.ESCROW_SETTLEMENT -> Emerald600
        LoadingOverlayType.SUBMIT_PROPOSAL -> Indigo600
        LoadingOverlayType.GENERAL_SYNC -> GoogleBlue
    }

    val iconVector: ImageVector = when (type) {
        LoadingOverlayType.GEOLOCATION -> Icons.Filled.MyLocation
        LoadingOverlayType.PROJECT_BIDS -> Icons.Filled.Gavel
        LoadingOverlayType.ESCROW_SETTLEMENT -> Icons.Filled.Security
        LoadingOverlayType.SUBMIT_PROPOSAL -> Icons.Filled.CloudSync
        LoadingOverlayType.GENERAL_SYNC -> Icons.Filled.Sync
    }

    val badgeBg = when (type) {
        LoadingOverlayType.GEOLOCATION -> GoogleGreenBg
        LoadingOverlayType.PROJECT_BIDS -> GoogleBlueBg
        LoadingOverlayType.ESCROW_SETTLEMENT -> Emerald50
        LoadingOverlayType.SUBMIT_PROPOSAL -> Indigo50
        LoadingOverlayType.GENERAL_SYNC -> GoogleBlueBg
    }

    val telemetryLabel = when (type) {
        LoadingOverlayType.GEOLOCATION -> "GPS SATELLITE TELEMETRY"
        LoadingOverlayType.PROJECT_BIDS -> "BACKEND PROPOSALS SYNC"
        LoadingOverlayType.ESCROW_SETTLEMENT -> "ESCROW VAULT TRANSACTION"
        LoadingOverlayType.SUBMIT_PROPOSAL -> "PROPOSAL ENCRYPTION"
        LoadingOverlayType.GENERAL_SYNC -> "VENDO CLOUD ENGINE"
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth(0.88f)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Telemetry Badge & Dismiss Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = telemetryLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryColor,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss Loading",
                            tint = Slate400,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Animated Dual-Ring & Icon Centerpiece
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer rotating gradient circle
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(76.dp)
                        .rotate(rotationAngle),
                    strokeWidth = 3.5.dp,
                    color = primaryColor,
                    trackColor = GoogleGrey100,
                    strokeCap = StrokeCap.Round
                )

                // Pulsing Center Icon Badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Title
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GoogleGrey800,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("global_loading_title")
            )

            // Subtitle / Feedback Text
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = GoogleGrey600,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Linear Progress Track
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = primaryColor,
                trackColor = GoogleGrey100
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Security / Network Status Subtext
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "High-Precision Fused Telemetry • 256-bit Secure",
                    fontSize = 10.sp,
                    color = Slate400,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
