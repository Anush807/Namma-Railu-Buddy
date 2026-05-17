package com.nammarailu.buddy.ui.screens.alarm

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.ui.components.*
import com.nammarailu.buddy.ui.theme.*
import com.nammarailu.buddy.ui.viewmodel.DestinationAlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationAlarmScreen(
    onBackClick: () -> Unit,
    viewModel: DestinationAlarmViewModel = viewModel()
) {
    val context = LocalContext.current

    val selectedStation by viewModel.selectedStation.collectAsStateWithLifecycle()
    val isAlarmActive by viewModel.isAlarmActive.collectAsStateWithLifecycle()
    val radiusKm by viewModel.radiusKm.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val showStationPicker by viewModel.showStationPicker.collectAsStateWithLifecycle()
    val filteredStations by viewModel.filteredStations.collectAsStateWithLifecycle()

    val hasLocationPermission = remember(context) {
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Refresh alarm state when screen resumes
    LaunchedEffect(Unit) {
        viewModel.refreshAlarmState()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    GradientAccentStart.copy(alpha = 0.3f),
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
                                text = "Destination Alarm",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(48.dp))
                        }

                        // Pulsing Alarm Icon
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PulsingCircle(
                                isActive = isAlarmActive,
                                size = 100.dp,
                                activeGradient = listOf(RedAlert, OrangeWarning),
                                inactiveGradient = listOf(GradientAccentStart, AccentGold)
                            ) {
                                Icon(
                                    Icons.Filled.Alarm,
                                    contentDescription = "Alarm",
                                    modifier = Modifier.size(56.dp),
                                    tint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (isAlarmActive) "Alarm Active! 🔔" else "Wake-Up Alarm",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isAlarmActive) AccentGoldLight else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (isAlarmActive)
                                    "Tracking your location. We'll wake you up!"
                                else
                                    "Get alerted when you're ${radiusKm.toInt()} km from your destination",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Station Selection Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { viewModel.toggleStationPicker() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "DESTINATION STATION",
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentGold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                if (showStationPicker) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (selectedStation != null) {
                            SelectedStationRow(station = selectedStation!!)
                        } else {
                            Text(
                                text = "Tap to select your destination station",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Station Picker (Expandable)
            if (showStationPicker) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text("Search station...", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, "Search", tint = AccentGold)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                items(filteredStations.take(8), key = { it.id }) { station ->
                    StationPickerRow(
                        station = station,
                        onClick = { viewModel.onStationSelected(station) }
                    )
                }
            }

            // Radius Slider
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.RadioButtonChecked,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "ALERT RADIUS",
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentGold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${radiusKm.toInt()} km",
                                style = MaterialTheme.typography.headlineSmall,
                                color = AccentGoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Slider(
                            value = radiusKm,
                            onValueChange = { viewModel.onRadiusChanged(it) },
                            valueRange = 1f..15f,
                            steps = 13,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentGold,
                                activeTrackColor = AccentGold,
                                inactiveTrackColor = SurfaceLight,
                                activeTickColor = AccentGoldLight,
                                inactiveTickColor = TextMuted
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1 km", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text("15 km", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }

            // Missing permission warning
            if (!hasLocationPermission) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RedAlert.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.GpsOff,
                                contentDescription = null,
                                tint = RedAlert,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Location Permission Required",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RedAlert,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Location access is needed for the alarm to work. Please grant it from Settings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Alarm Toggle Button
            item {
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (isAlarmActive) {
                            viewModel.stopAlarm(context)
                        } else if (selectedStation != null && hasLocationPermission) {
                            viewModel.startAlarm(context)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(60.dp),
                    enabled = selectedStation != null || isAlarmActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAlarmActive) RedAlert else AccentGold,
                        disabledContainerColor = SurfaceLight
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(
                        if (isAlarmActive) Icons.Filled.AlarmOff else Icons.Filled.AlarmOn,
                        contentDescription = null,
                        tint = if (isAlarmActive) Color.White else Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isAlarmActive) "STOP ALARM" else "SET ALARM",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isAlarmActive) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }

            // How it works card
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = PrimaryLight,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "How it works",
                                style = MaterialTheme.typography.titleSmall,
                                color = PrimaryLight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "1. Select your destination station\n2. Set the alert radius (default 5 km)\n3. Press SET ALARM and rest!\n4. When you enter the ${radiusKm.toInt()} km zone, your phone vibrates and shows a wake-up notification.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Permissions info
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = OrangeWarning.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.GpsFixed,
                            contentDescription = null,
                            tint = OrangeWarning,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Required Permissions",
                                style = MaterialTheme.typography.titleSmall,
                                color = OrangeWarning,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Location (always-on for background tracking)\n• Notifications (for alarm alerts)\n• Vibration (for wake-up alert)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedStationRow(station: Station) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PrimaryBlue.copy(alpha = 0.15f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StationCodeBadge(code = station.code, size = 44.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = station.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap to change",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun StationPickerRow(
    station: Station,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = station.code.take(3),
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryLight,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = station.name,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
            Text(
                text = "${station.zone} • ${station.division}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}
