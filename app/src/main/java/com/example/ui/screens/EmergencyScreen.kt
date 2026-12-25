package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EmergencyContactEntity
import com.example.ui.theme.CyanTelemetry
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RescueCrimson
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextSecondary
import com.example.util.TelemetryState
import kotlin.math.roundToInt

@Composable
fun EmergencyScreen(
    telemetry: TelemetryState,
    contacts: List<EmergencyContactEntity>,
    onToggleSosSiren: () -> Unit,
    onToggleMorseTorch: () -> Unit,
    onDialNumber: (String) -> Unit,
    onSendSosSms: (String) -> Unit,
    onAddContact: (String, String, String) -> Unit,
    onDeleteContact: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showAddDialog by remember { mutableStateOf(false) }
    var pendingCallNumber by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("emergency_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. High-Priority SOS Command Center
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (telemetry.isSosActive) Color(0xFF2D1014) else SlateSurface
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (telemetry.isSosActive) RescueCrimson else RescueOrange.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EMERGENCY SOS BEACON",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Acoustic Siren • Camera Morse Strobe • GPS SMS",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = RescueCrimson.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (telemetry.isSosActive) "ACTIVE ALARM" else "STANDBY",
                                style = MaterialTheme.typography.labelMedium,
                                color = RescueCrimson,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleSosSiren,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("emergency_siren_toggle"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (telemetry.isSosActive) RescueCrimson else RescueOrange
                            )
                        ) {
                            Icon(Icons.Default.Sos, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (telemetry.isSosActive) "STOP SIREN" else "TRIGGER SIREN",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = onToggleMorseTorch,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("emergency_morse_toggle"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (telemetry.isMorseTorchActive) TacticalAmber else SlateSurfaceVariant,
                                contentColor = if (telemetry.isMorseTorchActive) Color.Black else Color.White
                            )
                        ) {
                            Icon(Icons.Default.FlashlightOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (telemetry.isMorseTorchActive) telemetry.currentMorseSymbol else "SOS FLASH (... --- ...)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Honest GPS Beacon Payload Preview
                    Surface(
                        color = SlateSurfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TacticalBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShareLocation,
                                    contentDescription = null,
                                    tint = if (telemetry.latitude != null) CyanTelemetry else TacticalAmber
                                )
                                Column {
                                    Text(
                                        text = if (telemetry.latitude != null) "LIVE GPS PAYLOAD READY" else "GPS FIX NOT YET ACQUIRED",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (telemetry.latitude != null) CyanTelemetry else TacticalAmber
                                    )
                                    Text(
                                        text = if (telemetry.latitude != null && telemetry.longitude != null) {
                                            "Lat %.4f, Lon %.4f%s".format(
                                                telemetry.latitude,
                                                telemetry.longitude,
                                                telemetry.azimuthDegrees?.let { " • ${it.roundToInt()}° ${telemetry.cardinalDirection}" } ?: ""
                                            )
                                        } else {
                                            "SMS will include device status; grant GPS permission for coordinates"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { onSendSosSms("112") },
                                modifier = Modifier.testTag("broadcast_sos_sms_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, TacticalAmber)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sms,
                                    contentDescription = "Send SOS SMS",
                                    tint = TacticalAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SOS SMS", color = TacticalAmber, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // 2. Trusted Contacts & National Helplines Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EMERGENCY CONTACTS & HELPLINES",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Stored locally in Room SQLite • Explicit confirmation before calling",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_emergency_contact_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldReady, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contact", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ADD", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(contacts, key = { it.id }) { contact ->
            EmergencyContactCard(
                contact = contact,
                onDial = { pendingCallNumber = contact.phoneNumber },
                onSms = { onSendSosSms(contact.phoneNumber) },
                onDelete = { onDeleteContact(contact.id) }
            )
        }
    }

    if (showAddDialog) {
        AddEmergencyContactDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, role, phone ->
                onAddContact(name, role, phone)
                showAddDialog = false
            }
        )
    }

    if (pendingCallNumber != null) {
        val numberToCall = pendingCallNumber!!
        AlertDialog(
            onDismissRequest = { pendingCallNumber = null },
            containerColor = SlateSurface,
            title = {
                Text("Confirm Emergency Call ($numberToCall)", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            text = {
                Text(
                    "Open your phone dialer to call $numberToCall?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingCallNumber = null
                        onDialNumber(numberToCall)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RescueCrimson)
                ) {
                    Text("Open Dialer")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCallNumber = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun EmergencyContactCard(
    contact: EmergencyContactEntity,
    onDial: () -> Unit,
    onSms: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_card_${contact.phoneNumber}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (contact.isOfficialHelpline) RescueCrimson.copy(alpha = 0.16f) else EmeraldReady.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (contact.isOfficialHelpline) Icons.Default.VerifiedUser else Icons.Default.Call,
                        contentDescription = null,
                        tint = if (contact.isOfficialHelpline) RescueCrimson else EmeraldReady
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "${contact.role} • ${contact.phoneNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            IconButton(
                onClick = onSms,
                modifier = Modifier.testTag("sms_contact_${contact.phoneNumber}")
            ) {
                Icon(
                    imageVector = Icons.Default.Sms,
                    contentDescription = "Send SOS Coordinates SMS",
                    tint = TacticalAmber
                )
            }

            Button(
                onClick = onDial,
                modifier = Modifier.testTag("dial_contact_${contact.phoneNumber}"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RescueCrimson),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(contact.phoneNumber, style = MaterialTheme.typography.labelLarge)
            }

            if (!contact.isOfficialHelpline) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_contact_${contact.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Contact",
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AddEmergencyContactDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text("Add Trusted SOS Contact", style = MaterialTheme.typography.titleLarge, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Contact Name (e.g., Papa / Family Doctor)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_contact_name")
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Relation / Role (e.g., Primary Family SOS)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_contact_role")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_contact_phone")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onConfirm(name, role, phone)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RescueOrange),
                modifier = Modifier.testTag("save_contact_confirm_button")
            ) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
