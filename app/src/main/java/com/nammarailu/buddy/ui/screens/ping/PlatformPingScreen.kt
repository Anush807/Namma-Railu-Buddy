package com.nammarailu.buddy.ui.screens.ping

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammarailu.buddy.data.model.PlatformPing
import com.nammarailu.buddy.ui.components.*
import com.nammarailu.buddy.ui.theme.*
import com.nammarailu.buddy.ui.viewmodel.PlatformPingViewModel
import com.nammarailu.buddy.ui.viewmodel.SubmissionState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformPingScreen(
    stationId: String,
    onBackClick: () -> Unit,
    viewModel: PlatformPingViewModel = viewModel()
) {
    val pings by viewModel.pings.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val submissionState by viewModel.submissionState.collectAsStateWithLifecycle()

    val station = viewModel.station
    val trains = viewModel.trains

    var showSubmitDialog by remember { mutableStateOf(false) }

    // Show success snackbar on submission
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(submissionState) {
        if (submissionState is SubmissionState.Success) {
            snackbarHostState.showSnackbar("Platform ping reported! 🎉")
            viewModel.resetSubmissionState()
        }
    }

    // Submit Dialog
    if (showSubmitDialog) {
        SubmitPingDialog(
            trains = trains.map { Pair(it.number, it.name) },
            maxPlatforms = station?.platforms ?: 3,
            onDismiss = { showSubmitDialog = false },
            onSubmit = { trainNumber, trainName, platform ->
                viewModel.submitPing(trainNumber, trainName, platform)
                showSubmitDialog = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showSubmitDialog = true },
                containerColor = GreenConfirm,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = "Report") },
                text = { Text("Report Platform", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = BackgroundDark
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    GreenConfirm.copy(alpha = 0.3f),
                                    BackgroundDark
                                )
                            )
                        )
                ) {
                    Column {
                        // Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBackClick) {
                                Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Platform Ping",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(48.dp))
                        }

                        // Station Info
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(GreenConfirm, GreenLight)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Campaign,
                                    contentDescription = "Platform Ping",
                                    modifier = Modifier.size(36.dp),
                                    tint = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = station?.name ?: "Station",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Community-reported platform updates",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Loading
            if (isLoading) {
                item { LoadingSpinner(modifier = Modifier.padding(vertical = 32.dp)) }
            }

            // Active Pings Header
            item {
                SectionHeader(
                    icon = Icons.Filled.Campaign,
                    title = "ACTIVE PLATFORM PINGS",
                    trailing = "${pings.size} active",
                    iconTint = GreenConfirm,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Empty or Ping Cards
            if (!isLoading && pings.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.Info,
                        title = "No active platform updates",
                        subtitle = "Be the first to report!"
                    )
                }
            }

            items(pings, key = { it.id }) { ping ->
                PingCard(
                    ping = ping,
                    confirmed = viewModel.isConfirmed(ping.id),
                    onConfirm = { viewModel.confirmPing(ping.id) }
                )
            }
        }
    }
}

@Composable
fun PingCard(
    ping: PlatformPing,
    confirmed: Boolean,
    onConfirm: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val minutesAgo = ((System.currentTimeMillis() - ping.timestamp) / 60000).toInt()
    val timeLabel = when {
        minutesAgo < 1 -> "Just now"
        minutesAgo == 1 -> "1 min ago"
        minutesAgo < 60 -> "$minutesAgo min ago"
        else -> timeFormat.format(Date(ping.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Platform Badge
            PlatformBadge(platformNumber = ping.platformNumber, size = 56.dp)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (ping.trainName.isNotEmpty()) ping.trainName else "#${ping.trainNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Train,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = AccentGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "#${ping.trainNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentGold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            // Confirmation Chip
            ConfirmationChip(
                count = ping.confirmations,
                confirmed = confirmed,
                onClick = onConfirm
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitPingDialog(
    trains: List<Pair<String, String>>,
    maxPlatforms: Int,
    onDismiss: () -> Unit,
    onSubmit: (trainNumber: String, trainName: String, platform: Int) -> Unit
) {
    var selectedTrainIndex by remember { mutableStateOf(0) }
    var selectedPlatform by remember { mutableStateOf(1) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                "Report Platform",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    "Select train and platform number",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Train Dropdown
                Text("Train:", color = AccentGold, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = if (trains.isNotEmpty())
                            "${trains[selectedTrainIndex].first} - ${trains[selectedTrainIndex].second}"
                        else "No trains",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = TextMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        trains.forEachIndexed { index, (number, name) ->
                            DropdownMenuItem(
                                text = { Text("$number - $name") },
                                onClick = {
                                    selectedTrainIndex = index
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Platform Selection
                Text("Platform:", color = AccentGold, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..maxPlatforms.coerceAtMost(6)).forEach { platform ->
                        val isSelected = selectedPlatform == platform
                        PlatformSelectButton(
                            number = platform,
                            selected = isSelected,
                            onClick = { selectedPlatform = platform },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (trains.isNotEmpty()) {
                        val (number, name) = trains[selectedTrainIndex]
                        onSubmit(number, name, selectedPlatform)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenConfirm),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Send, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
private fun PlatformSelectButton(
    number: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AccentGold else SurfaceLight,
        tonalElevation = if (selected) 4.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) Color.Black else TextSecondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
