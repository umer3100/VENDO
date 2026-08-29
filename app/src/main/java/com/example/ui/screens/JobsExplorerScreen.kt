package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JobPost
import com.example.data.model.TenderType
import com.example.data.model.TradeCategory
import com.example.ui.components.TenderBadge
import com.example.ui.components.TradeIconBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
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
import java.util.Locale

@Composable
fun JobsExplorerScreen(
    jobs: List<JobPost>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: TradeCategory?,
    onCategorySelect: (TradeCategory?) -> Unit,
    selectedTenderType: TenderType?,
    onTenderTypeSelect: (TenderType?) -> Unit,
    maxDistanceKm: Double,
    onDistanceChange: (Double) -> Unit,
    calculateDistance: (JobPost) -> Double,
    onSelectJob: (Long) -> Unit,
    onPlaceBid: (JobPost) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDistanceFilter by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("job_search_input"),
            placeholder = { Text("Search government tenders, RFPs, trades...", fontSize = 13.sp, color = Slate400) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = Indigo600
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = "Clear", tint = Slate400)
                        }
                    }
                    IconButton(onClick = { showDistanceFilter = !showDistanceFilter }) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Filter",
                            tint = if (showDistanceFilter) Indigo600 else Slate400
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                focusedIndicatorColor = Indigo600,
                unfocusedIndicatorColor = Slate200
            )
        )

        // Distance & Radius Slider dropdown
        AnimatedVisibility(visible = showDistanceFilter) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, Slate100),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GPS Proximity Radius Filter",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate800
                        )
                        Text(
                            text = "${maxDistanceKm.toInt()} km",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo600
                        )
                    }
                    Slider(
                        value = maxDistanceKm.toFloat(),
                        onValueChange = { onDistanceChange(it.toDouble()) },
                        valueRange = 5f..100f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = Indigo600,
                            activeTrackColor = Indigo600,
                            inactiveTrackColor = Slate100
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tender Type Segmented Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                TenderFilterChip(
                    label = "All (${jobs.size})",
                    isSelected = selectedTenderType == null,
                    onClick = { onTenderTypeSelect(null) }
                )
            }
            item {
                TenderFilterChip(
                    label = "🏛️ Government Tenders",
                    isSelected = selectedTenderType == TenderType.GOVERNMENT,
                    onClick = { onTenderTypeSelect(TenderType.GOVERNMENT) }
                )
            }
            item {
                TenderFilterChip(
                    label = "🏢 Private RFPs",
                    isSelected = selectedTenderType == TenderType.PRIVATE_RFP,
                    onClick = { onTenderTypeSelect(TenderType.PRIVATE_RFP) }
                )
            }
            item {
                TenderFilterChip(
                    label = "🏬 Commercial",
                    isSelected = selectedTenderType == TenderType.COMMERCIAL,
                    onClick = { onTenderTypeSelect(TenderType.COMMERCIAL) }
                )
            }
            item {
                TenderFilterChip(
                    label = "🏡 Local Service",
                    isSelected = selectedTenderType == TenderType.STANDARD_JOB,
                    onClick = { onTenderTypeSelect(TenderType.STANDARD_JOB) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Trade Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                TradeCategoryChip(
                    label = "All Trades",
                    isSelected = selectedCategory == null,
                    onClick = { onCategorySelect(null) }
                )
            }
            items(TradeCategory.values()) { category ->
                TradeCategoryChip(
                    label = category.displayName,
                    isSelected = selectedCategory == category,
                    onClick = { onCategorySelect(if (selectedCategory == category) null else category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // List of Matching Jobs & Tenders
        if (jobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No opportunities found matching your criteria.",
                        color = Slate600,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try increasing the distance slider or clearing filters.",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(jobs, key = { it.id }) { job ->
                    val distance = calculateDistance(job)
                    JobExplorerCard(
                        job = job,
                        distanceKm = distance,
                        onViewDetails = { onSelectJob(job.id) },
                        onPlaceBid = { onPlaceBid(job) }
                    )
                }
            }
        }
    }
}

@Composable
fun TenderFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Indigo600 else SurfaceCard,
        border = if (isSelected) null else BorderStroke(1.dp, Slate200),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Slate700,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun TradeCategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Indigo50 else SurfaceCard,
        border = BorderStroke(1.dp, if (isSelected) Indigo100 else Slate200),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) Indigo700 else Slate600,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun JobExplorerCard(
    job: JobPost,
    distanceKm: Double,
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
            .testTag("job_card_${job.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Tender Badge & Expiry Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TenderBadge(tenderType = job.tenderType, refNumber = job.tenderReferenceNo)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NearMe,
                        contentDescription = "Distance",
                        tint = Emerald600,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$distanceKm km away",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Emerald600
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Job Title
            Row(verticalAlignment = Alignment.Top) {
                TradeIconBadge(category = job.category, size = 22)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = job.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Client: ${job.clientName} • ${job.locationName}",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Description
            Text(
                text = job.description,
                fontSize = 12.sp,
                color = Slate500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Compliance requirements tag
            if (job.complianceRequirements.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "Compliance",
                            tint = Indigo600,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Requirements: ${job.complianceRequirements}",
                            fontSize = 10.sp,
                            color = Slate700,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Budget, Bids count & Action Row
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
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Emerald700
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Emerald50,
                        border = BorderStroke(1.dp, Emerald100)
                    ) {
                        Text(
                            text = "${job.bidsCount} Bids",
                            color = Emerald700,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Indigo600,
                        modifier = Modifier
                            .clickable { onPlaceBid() }
                            .testTag("bid_button_${job.id}")
                    ) {
                        Text(
                            text = "Bid / Proposal",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}
