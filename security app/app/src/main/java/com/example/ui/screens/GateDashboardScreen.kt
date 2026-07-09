package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccessPass
import com.example.data.model.EntryLog
import com.example.data.model.PassCategory
import com.example.data.model.ValidationStatus
import com.example.ui.viewmodel.GateProcessingMode
import com.example.ui.viewmodel.GateViewModel
import com.example.ui.viewmodel.ValidationUiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GateDashboardScreen(
    viewModel: GateViewModel,
    onNavigateToScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMode by viewModel.currentMode.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val unsyncedCount by viewModel.unsyncedCount.collectAsState()
    val allLogs by viewModel.allEntryLogs.collectAsState()
    val validationState by viewModel.validationState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B1329)) // Ultra Dark Slate
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Header panel with branding and Network status toggle
            GateHeaderPanel(
                isOnline = isOnline,
                unsyncedCount = unsyncedCount,
                onToggleOnline = { viewModel.toggleOnlineStatus() },
                onTriggerSync = { viewModel.triggerSync() }
            )

            // Main Tabs for Processing Modes
            GateProcessingTabs(
                currentMode = currentMode,
                onModeSelected = { viewModel.setProcessingMode(it) }
            )

            // Tactical Action Dashboard
            GateActionsCard(
                currentMode = currentMode,
                viewModel = viewModel,
                onNavigateToScanner = onNavigateToScanner
            )

            // History Log Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "History",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RECENT ENTRY LOGS",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "${allLogs.size} logs",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )
            }

            // Recent scan logs
            RecentLogsList(
                logs = allLogs,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }

        // ACCESS VALIDATION OVERLAYS (Full-screen bottom sheets)
        AccessValidationOverlay(
            validationState = validationState,
            viewModel = viewModel
        )
    }
}

@Composable
fun GateHeaderPanel(
    isOnline: Boolean,
    unsyncedCount: Int,
    onToggleOnline: () -> Unit,
    onTriggerSync: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ACCESSPASS",
                        color = Color(0xFF38BDF8), // Radiant Sky Blue
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Security Gate Portal",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Interactive Online/Offline Switcher for testing
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        onClick = onToggleOnline,
                        color = if (isOnline) Color(0xFF065F46) else Color(0xFF7F1D1D),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("network_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = if (isOnline) Color(0xFF34D399) else Color(0xFFF87171),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isOnline) "ONLINE" else "OFFLINE MODE",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            // Sync queue indicator
            if (unsyncedCount > 0 || !isOnline) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0B1329), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (unsyncedCount > 0) Icons.Default.CloudSync else Icons.Default.CloudQueue,
                            contentDescription = "Cloud Queue",
                            tint = if (unsyncedCount > 0) Color(0xFFF59E0B) else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (unsyncedCount > 0) "$unsyncedCount entry logs pending upload" else "All logs synchronized",
                            color = if (unsyncedCount > 0) Color(0xFFFFB020) else Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (unsyncedCount > 0 && isOnline) {
                        TextButton(
                            onClick = onTriggerSync,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF38BDF8)),
                            modifier = Modifier.testTag("force_sync_button")
                        ) {
                            Text("FORCE SYNC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GateProcessingTabs(
    currentMode: GateProcessingMode,
    onModeSelected: (GateProcessingMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(Color(0xFF1C2541), RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        GateProcessingMode.values().forEach { mode ->
            val isSelected = currentMode == mode
            val activeColor = when (mode) {
                GateProcessingMode.VEHICLE -> Color(0xFF3B82F6) // Blue
                GateProcessingMode.PEDESTRIAN -> Color(0xFF10B981) // Emerald Green
                GateProcessingMode.GROUP -> Color(0xFF8B5CF6) // Purple
            }
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .clickable { onModeSelected(mode) }
                    .padding(vertical = 12.dp)
                    .testTag("tab_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (mode) {
                            GateProcessingMode.VEHICLE -> Icons.Default.DirectionsCar
                            GateProcessingMode.PEDESTRIAN -> Icons.Default.DirectionsWalk
                            GateProcessingMode.GROUP -> Icons.Default.Groups
                        },
                        contentDescription = mode.displayName,
                        tint = if (isSelected) Color.White else Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = mode.displayName.uppercase(),
                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun GateActionsCard(
    currentMode: GateProcessingMode,
    viewModel: GateViewModel,
    onNavigateToScanner: () -> Unit
) {
    val vehicleReg by viewModel.vehicleRegInput.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF3A4E7A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ACTIVE GATE VERIFICATION",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Primary scanning touch target: Big scanner button
            Button(
                onClick = onNavigateToScanner,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("open_scanner_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan QR",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "LAUNCH HIGH-SPEED QR SCANNER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Custom UI elements tailored per mode (e.g. Plate matching)
            if (currentMode == GateProcessingMode.VEHICLE) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "VEHICLE PLATE MANUAL MATCHING",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = vehicleReg,
                        onValueChange = { viewModel.updateVehicleRegInput(it) },
                        placeholder = { Text("Enter Number Plate (e.g. KCA 123B)", color = Color(0xFF64748B), fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF3B82F6),
                            unfocusedBorderColor = Color(0xFF3A4E7A),
                            focusedContainerColor = Color(0xFF0B1329),
                            unfocusedContainerColor = Color(0xFF0B1329)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("vehicle_reg_input"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Text
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { viewModel.lookupVehicleRegistration() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .border(1.dp, Color(0xFF3A4E7A), RoundedCornerShape(8.dp))
                            .testTag("lookup_plate_button"),
                        enabled = vehicleReg.trim().isNotEmpty()
                    ) {
                        Text("SEARCH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else if (currentMode == GateProcessingMode.GROUP) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0B1329), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Group mode info",
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Group mode validates high-pax vehicle codes, allowing security guards to adjust passenger limit verification at the gate.",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RecentLogsList(
    logs: List<EntryLog>,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Column(
            modifier = modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = "No logs",
                tint = Color(0xFF3A4E7A),
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No logs available for today yet",
                color = Color(0xFF64748B),
                fontSize = 14.sp
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(logs, key = { it.id }) { log ->
                EntryLogItemRow(log)
            }
        }
    }
}

@Composable
fun EntryLogItemRow(log: EntryLog) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val scanTime = formatter.format(Date(log.timestamp))

    val statusColor = when (log.status) {
        ValidationStatus.SUCCESS -> Color(0xFF10B981)
        ValidationStatus.EXPIRED -> Color(0xFFEF4444)
        ValidationStatus.BLACKLISTED -> Color(0xFFF59E0B)
        ValidationStatus.NOT_FOUND -> Color(0xFF64748B)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("log_row_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541).copy(alpha = 0.8f)),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, Color(0xFF3A4E7A).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Status vertical indicator line
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(38.dp)
                        .background(statusColor, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = log.visitorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (log.passengerCount > 1) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "${log.passengerCount} Pax",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = log.entryMode,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!log.vehicleRegistration.isNullOrEmpty()) {
                            Text(
                                text = " • ${log.vehicleRegistration}",
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = scanTime,
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when (log.status) {
                            ValidationStatus.SUCCESS -> "GRANTED"
                            ValidationStatus.EXPIRED -> "DENIED"
                            ValidationStatus.BLACKLISTED -> "BLACKLIST"
                            ValidationStatus.NOT_FOUND -> "INVALID"
                        },
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (log.synced) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = if (log.synced) "Synced" else "Offline queued",
                        tint = if (log.synced) Color(0xFF10B981) else Color(0xFFF59E0B),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AccessValidationOverlay(
    validationState: ValidationUiState,
    viewModel: GateViewModel
) {
    AnimatedVisibility(
        visible = validationState !is ValidationUiState.Idle,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f))
                .clickable { /* Block taps */ }
        ) {
            when (validationState) {
                is ValidationUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF3B82F6), strokeWidth = 4.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("VERIFYING WITH FIRESTORE LOCAL SYNC...", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                is ValidationUiState.Validated -> {
                    ValidatedOverlayContent(
                        pass = validationState.pass,
                        resolvedStatus = validationState.actualStatus,
                        viewModel = viewModel
                    )
                }
                is ValidationUiState.NotFound -> {
                    NotFoundOverlayContent(
                        code = validationState.code,
                        viewModel = viewModel
                    )
                }
                ValidationUiState.Idle -> {}
            }
        }
    }
}

@Composable
fun ValidatedOverlayContent(
    pass: AccessPass,
    resolvedStatus: ValidationStatus,
    viewModel: GateViewModel
) {
    var actualPassengerCount by remember { mutableStateOf(pass.passengerCount) }
    var guardNotes by remember { mutableStateOf("") }
    var showManualOverrideForm by remember { mutableStateOf(false) }

    val containerColor = when (resolvedStatus) {
        ValidationStatus.SUCCESS -> Color(0xFF047857) // Solid Deep Emerald
        ValidationStatus.EXPIRED -> Color(0xFF991B1B) // Solid Red
        ValidationStatus.BLACKLISTED -> Color(0xFF1E1B4B) // Dark purple-blue with yellow flashing warning
        else -> Color(0xFF1E293B)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(containerColor)
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Info Card
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.dismissValidation() },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                    
                    Surface(
                        color = Color.Black.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = pass.category.displayName.uppercase(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // STATUS HEADER
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (resolvedStatus) {
                            ValidationStatus.SUCCESS -> Icons.Default.CheckCircle
                            ValidationStatus.EXPIRED -> Icons.Default.Error
                            ValidationStatus.BLACKLISTED -> Icons.Default.Warning
                            else -> Icons.Default.Info
                        },
                        contentDescription = "Status",
                        tint = when (resolvedStatus) {
                            ValidationStatus.SUCCESS -> Color(0xFF34D399)
                            ValidationStatus.EXPIRED -> Color(0xFFFCA5A5)
                            ValidationStatus.BLACKLISTED -> Color(0xFFFBBF24)
                            else -> Color.White
                        },
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = resolvedStatus.displayName.uppercase(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Blacklisted Special Banner
                if (resolvedStatus == ValidationStatus.BLACKLISTED) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(12.dp)) // Yellow alert border
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = "Alert", tint = Color(0xFFFBBF24))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SUSPICIOUS VEHICLE / INDIVIDUAL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pass.blacklistReason ?: "Banned from entering the estate premises.",
                                color = Color(0xFFFCA5A5),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // VISITOR DETAILS SHEET
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        DetailItem(label = "VISITOR NAME", value = pass.visitorName, valueColor = Color.White)
                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))
                        DetailItem(
                            label = "VEHICLE REGISTRATION",
                            value = pass.vehicleRegistration ?: "NO VEHICLE (PEDESTRIAN)",
                            valueColor = if (pass.vehicleRegistration != null) Color(0xFF38BDF8) else Color(0xFF94A3B8)
                        )
                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DetailItem(label = "RESIDENT HOST", value = pass.residentName, modifier = Modifier.weight(1f), valueColor = Color.White)
                            DetailItem(label = "ESTATE UNIT", value = pass.estateUnit, modifier = Modifier.weight(1f), valueColor = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tactical adjustment: actual passenger counter (for Groups/Vehicles)
                if (resolvedStatus == ValidationStatus.SUCCESS) {
                    Text(
                        text = "VERIFY PASSENGER COUNT IN VEHICLE",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(6.dp)
                    ) {
                        IconButton(
                            onClick = { if (actualPassengerCount > 1) actualPassengerCount-- },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Dec count", tint = Color.White)
                        }
                        
                        Text(
                            text = "$actualPassengerCount Passengers",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { actualPassengerCount++ },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Inc count", tint = Color.White)
                        }
                    }
                }

                // Guard notes entry (Highly descriptive feedback)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = guardNotes,
                    onValueChange = { guardNotes = it },
                    placeholder = { Text("Add gate guard observations (optional)...", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("guard_notes_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // ACTION BUTTONS (Highly responsive, >= 48dp height)
            Column {
                if (resolvedStatus == ValidationStatus.SUCCESS) {
                    Button(
                        onClick = { viewModel.confirmEntry(pass, resolvedStatus, actualPassengerCount, guardNotes) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), // Confirm Green
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .testTag("grant_entry_button")
                    ) {
                        Text("GRANT VEHICLE ENTRY", fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                } else if (resolvedStatus == ValidationStatus.EXPIRED) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.dismissValidation() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("deny_access_button")
                        ) {
                            Text("DENY & CLOSE", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { showManualOverrideForm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(56.dp)
                                .testTag("trigger_override_button")
                        ) {
                            Text("FORCE OVERRIDE", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    if (showManualOverrideForm) {
                        AlertDialog(
                            onDismissRequest = { showManualOverrideForm = false },
                            containerColor = Color(0xFF1E293B),
                            title = { Text("CONFIRM OVERRIDE ENTRY", color = Color.White, fontWeight = FontWeight.Bold) },
                            text = {
                                Column {
                                    Text("Executing a force override bypasses system validation. Please log the resident authorization confirmation below:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = guardNotes,
                                        onValueChange = { guardNotes = it },
                                        placeholder = { Text("E.g. Resident called and authorized verbally", color = Color(0xFF64748B)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = Color(0xFFF59E0B),
                                            unfocusedBorderColor = Color(0xFF475569)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.confirmEntry(pass, ValidationStatus.SUCCESS, actualPassengerCount, "OVERRIDE: $guardNotes")
                                        showManualOverrideForm = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    Text("CONFIRM OVERRIDE")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showManualOverrideForm = false }) {
                                    Text("CANCEL", color = Color(0xFF94A3B8))
                                }
                            }
                        )
                    }
                } else if (resolvedStatus == ValidationStatus.BLACKLISTED) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                // Simulate sending alert SMS
                                viewModel.confirmEntry(pass, ValidationStatus.BLACKLISTED, actualPassengerCount, "ALERT TRIGGERED: Supervisor & Police notified of blacklist attempt.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("alert_escalation_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = "Alert logo")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("TRIGGER SILENT ARMED ALARM", fontSize = 14.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.dismissValidation() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .border(1.dp, Color(0xFF475569), RoundedCornerShape(12.dp))
                                .testTag("blacklist_close_button")
                        ) {
                            Text("DISMISS ALERT", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotFoundOverlayContent(
    code: String,
    viewModel: GateViewModel
) {
    var visitorName by remember { mutableStateOf("") }
    var vehicleReg by remember { mutableStateOf("") }
    var guardNotes by remember { mutableStateOf("") }
    var showManualForm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF78350F)) // Deep Ochre/Amber background
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.dismissValidation() },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "UNKNOWN CODE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Icon(
                    imageVector = Icons.Default.Help,
                    contentDescription = "Not Found",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "PASS CODE NOT VALIDATED",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "The scanned code or PIN \"$code\" was not found in the local database or AccessPass cloud systems. This visitor has no active invitation.",
                    color = Color(0xFFFEF3C7),
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (!showManualForm) {
                    Button(
                        onClick = { showManualForm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("open_manual_form_button")
                    ) {
                        Text("MANUALLY LOG ACCESS RECORD", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("LOG MANUAL EMERGENCY VISIT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = visitorName,
                                onValueChange = { visitorName = it },
                                placeholder = { Text("Visitor Full Name (Required)", color = Color.White.copy(alpha = 0.4f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = vehicleReg,
                                onValueChange = { vehicleReg = it },
                                placeholder = { Text("Vehicle Registration (If applicable)", color = Color.White.copy(alpha = 0.4f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = guardNotes,
                                onValueChange = { guardNotes = it },
                                placeholder = { Text("Emergency reason / unit destination...", color = Color.White.copy(alpha = 0.4f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Column {
                if (showManualForm) {
                    Button(
                        onClick = {
                            if (visitorName.trim().isNotEmpty()) {
                                viewModel.logManualEntry(
                                    visitorName = visitorName,
                                    regNo = vehicleReg.takeIf { it.isNotEmpty() },
                                    passengerCount = 1,
                                    status = ValidationStatus.NOT_FOUND,
                                    notes = "MANUAL: $guardNotes"
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("submit_manual_form_button"),
                        enabled = visitorName.trim().isNotEmpty()
                    ) {
                        Text("SAVE EMERGENCY ACCESS LOG", color = Color(0xFF78350F), fontWeight = FontWeight.Black)
                    }
                } else {
                    Button(
                        onClick = { viewModel.dismissValidation() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("not_found_close_button")
                    ) {
                        Text("RETURN TO HOME", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
