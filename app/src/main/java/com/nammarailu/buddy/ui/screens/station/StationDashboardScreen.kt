package com.nammarailu.buddy.ui.screens.station

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.data.model.TrainStatus
import com.nammarailu.buddy.data.model.TrainType
import com.nammarailu.buddy.data.repository.StationRepository
import com.nammarailu.buddy.ui.theme.*
import com.nammarailu.buddy.ui.viewmodel.StationDashboardViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDashboardScreen(
    stationId: String,
    onBackClick: () -> Unit,
    onCoachClick: (String) -> Unit,
    onPlatformPingClick: () -> Unit,
    onAlarmClick: () -> Unit,
    onDelayReportClick: () -> Unit = {},
    viewModel: StationDashboardViewModel = viewModel()
) {
    val station by viewModel.station.collectAsStateWithLifecycle()
    val trains by viewModel.trains.collectAsStateWithLifecycle()

    if (station == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark),
            contentAlignment = Alignment.Center
        ) {
            Text("Station not found", color = TextPrimary)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Station Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(GradientStart, GradientEnd, BackgroundDark)
                        )
                    )
                    .padding(top = 16.dp, bottom = 24.dp)
            ) {
                Column {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = onAlarmClick) {
                            Icon(
                                Icons.Filled.Alarm,
                                contentDescription = "Alarm",
                                tint = AccentGold
                            )
                        }
                    }

                    // Station Info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentGold)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = station?.code ?: "",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = station?.name ?: "",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${station?.zone ?: ""} Division • ${station?.platforms ?: 0} Platforms",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Cards Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionMiniCard(
                    icon = Icons.Filled.Campaign,
                    title = "Platform\nPing",
                    color = GreenConfirm,
                    modifier = Modifier.weight(1f),
                    onClick = onPlatformPingClick
                )
                ActionMiniCard(
                    icon = Icons.Filled.Alarm,
                    title = "Set\nAlarm",
                    color = AccentGold,
                    modifier = Modifier.weight(1f),
                    onClick = onAlarmClick
                )
                ActionMiniCard(
                    icon = Icons.Filled.Schedule,
                    title = "Delay\nUpdates",
                    color = OrangeWarning,
                    modifier = Modifier.weight(1f),
                    onClick = onDelayReportClick
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Trains Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.DirectionsRailway,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TRAINS AT THIS STATION",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentGold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${trains.size} trains",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Train Cards
        items(trains) { train ->
            TrainCard(
                train = train,
                onCoachClick = { onCoachClick(train.id) }
            )
        }

        if (trains.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.Train,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = TextMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No trains scheduled",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionMiniCard(
    icon: ImageVector,
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(80.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun TrainCard(
    train: Train,
    onCoachClick: () -> Unit
) {
    val statusColor = when (train.status) {
        TrainStatus.ON_TIME -> GreenConfirm
        TrainStatus.DELAYED -> OrangeWarning
        TrainStatus.CANCELLED -> RedAlert
        TrainStatus.ARRIVED -> PrimaryLight
    }

    val statusText = when (train.status) {
        TrainStatus.ON_TIME -> "On Time"
        TrainStatus.DELAYED -> "Delayed"
        TrainStatus.CANCELLED -> "Cancelled"
        TrainStatus.ARRIVED -> "Arrived"
    }

    val typeLabel = when (train.trainType) {
        TrainType.PASSENGER -> "PASS"
        TrainType.EXPRESS -> "EXP"
        TrainType.MEMU -> "MEMU"
        TrainType.DEMU -> "DEMU"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onCoachClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Train number + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#${train.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Status badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusColor.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Train Name
            Text(
                text = train.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Route with times
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Departure
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = train.departureTime,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AccentGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = train.fromStation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                // Route line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.align(Alignment.Center),
                        color = TextMuted.copy(alpha = 0.3f),
                        thickness = 2.dp
                    )
                    Icon(
                        Icons.Filled.Train,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                            .padding(2.dp),
                        tint = AccentGold
                    )
                }

                // Arrival
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = train.arrivalTime,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AccentGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = train.toStation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Coach Layout Button
            OutlinedButton(
                onClick = onCoachClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryLight
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(listOf(PrimaryBlue, PrimaryLight))
                )
            ) {
                Icon(
                    Icons.Filled.ViewColumn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "View Coach Position",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

