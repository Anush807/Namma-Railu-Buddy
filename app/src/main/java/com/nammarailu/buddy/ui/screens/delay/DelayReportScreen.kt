package com.nammarailu.buddy.ui.screens.delay

import androidx.compose.animation.*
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
import com.nammarailu.buddy.data.model.DelayReport
import com.nammarailu.buddy.ui.components.*
import com.nammarailu.buddy.ui.theme.*
import com.nammarailu.buddy.ui.viewmodel.DelayReportViewModel
import com.nammarailu.buddy.ui.viewmodel.SubmissionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DelayReportScreen(
    stationId: String,
    onBackClick: () -> Unit,
    viewModel: DelayReportViewModel = viewModel()
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val submissionState by viewModel.submissionState.collectAsStateWithLifecycle()

    val station = viewModel.station
    val trains = viewModel.trains

    var showSubmitDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(submissionState) {
        if (submissionState is SubmissionState.Success) {
            snackbarHostState.showSnackbar("Delay reported! ⏰")
            viewModel.resetSubmissionState()
        }
    }

    // Submit Dialog
    if (showSubmitDialog) {
        SubmitDelayDialog(
            trains = trains.map { Pair(it.number, it.name) },
            onDismiss = { showSubmitDialog = false },
            onSubmit = { trainNumber, trainName, delayMinutes ->
                viewModel.submitReport(trainNumber, trainName, delayMinutes)
                showSubmitDialog = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showSubmitDialog = true },
                containerColor = OrangeWarning,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = "Report") },
                text = { Text("Report Delay", fontWeight = FontWeight.Bold) }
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
                                    OrangeWarning.copy(alpha = 0.3f),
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
                                text = "Delay Updates",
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
                                            colors = listOf(OrangeWarning, AccentGoldLight)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Schedule,
                                    contentDescription = "Delay Updates",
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
                                text = "Community-reported delay updates",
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

            // Active Reports Header
            item {
                SectionHeader(
                    icon = Icons.Filled.Schedule,
                    title = "DELAY REPORTS",
                    trailing = "${reports.size} active",
                    iconTint = OrangeWarning,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Empty or Report Cards
            if (!isLoading && reports.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.CheckCircle,
                        title = "No delays reported",
                        subtitle = "All trains running on time! 🎉"
                    )
                }
            }

            items(reports, key = { it.id }) { report ->
                DelayCard(
                    report = report,
                    confirmed = viewModel.isConfirmed(report.id),
                    onConfirm = { viewModel.confirmReport(report.id) }
                )
            }
        }
    }
}

@Composable
fun DelayCard(
    report: DelayReport,
    confirmed: Boolean,
    onConfirm: () -> Unit
) {
    val minutesAgo = ((System.currentTimeMillis() - report.timestamp) / 60000).toInt()
    val timeLabel = when {
        minutesAgo < 1 -> "Just now"
        minutesAgo == 1 -> "1 min ago"
        minutesAgo < 60 -> "$minutesAgo min ago"
        else -> "${minutesAgo / 60}h ago"
    }

    val delayColor = when {
        report.delayMinutes >= 30 -> RedAlert
        report.delayMinutes >= 15 -> OrangeWarning
        else -> YellowInfo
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
            // Delay Time Badge
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(delayColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+${report.delayMinutes}",
                        style = MaterialTheme.typography.titleMedium,
                        color = delayColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "min",
                        style = MaterialTheme.typography.labelSmall,
                        color = delayColor.copy(alpha = 0.8f),
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (report.trainName.isNotEmpty()) report.trainName else "#${report.trainNumber}",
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
                        text = "#${report.trainNumber}",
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
                count = report.confirmations,
                confirmed = confirmed,
                onClick = onConfirm
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitDelayDialog(
    trains: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onSubmit: (trainNumber: String, trainName: String, delayMinutes: Int) -> Unit
) {
    var selectedTrainIndex by remember { mutableStateOf(0) }
    var selectedDelay by remember { mutableStateOf(15) }
    var expanded by remember { mutableStateOf(false) }
    val delayOptions = listOf(5, 10, 15, 20, 30, 45, 60)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                "Report Train Delay",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    "Help other passengers — report a delay!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Train Dropdown
                Text("Train:", color = OrangeWarning, fontWeight = FontWeight.SemiBold)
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
                            focusedBorderColor = OrangeWarning,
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

                // Delay Duration Selection
                Text("Delay (minutes):", color = OrangeWarning, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    delayOptions.take(4).forEach { minutes ->
                        val isSelected = selectedDelay == minutes
                        Surface(
                            onClick = { selectedDelay = minutes },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) OrangeWarning else SurfaceLight
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "${minutes}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.Black else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    delayOptions.drop(4).forEach { minutes ->
                        val isSelected = selectedDelay == minutes
                        Surface(
                            onClick = { selectedDelay = minutes },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) OrangeWarning else SurfaceLight
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "${minutes}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.Black else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    // Add filler to balance layout
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (trains.isNotEmpty()) {
                        val (number, name) = trains[selectedTrainIndex]
                        onSubmit(number, name, selectedDelay)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeWarning),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Send, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Report", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
