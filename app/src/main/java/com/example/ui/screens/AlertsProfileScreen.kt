package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.WeddingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsProfileScreen(viewModel: WeddingViewModel) {
    val alerts by viewModel.alerts.collectAsState()
    var showBroadcastDialog by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }
    var alertTypeInput by remember { mutableStateOf("Emergency") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerts & Encrypted Profile", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showBroadcastDialog = true }) {
                        Icon(Icons.Default.BroadcastOnPersonal, contentDescription = "Broadcast Alert")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showBroadcastDialog = true }) {
                Icon(Icons.Default.Campaign, contentDescription = "Send Alert")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Secure Profile & Encryption Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Secure Encrypted Profile", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("AES-256 Local Encryption & Secure Cloud Sync", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Account Holder:", style = MaterialTheme.typography.bodyMedium)
                            Text("Eleanor & Julian (Couple)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Encryption Status:", style = MaterialTheme.typography.bodyMedium)
                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text("Active & Verified")
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Desktop Sync:", style = MaterialTheme.typography.bodyMedium)
                            Text("Seamless Cloud Sync (Online)", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Push Notifications & Emergency Broadcasts Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Push Notifications & Emergency Alerts", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { showBroadcastDialog = true }) {
                        Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send Alert")
                    }
                }
            }

            items(alerts) { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (alert.type == "Emergency") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (alert.type == "Emergency") Icons.Default.Warning else Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (alert.type == "Emergency") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(alert.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            Badge(
                                containerColor = if (alert.type == "Emergency") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(alert.type, color = if (alert.type == "Emergency") MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(alert.message, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dispatched to all mobile devices & push channels", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            IconButton(onClick = { viewModel.deleteAlert(alert) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBroadcastDialog) {
        AlertDialog(
            onDismissRequest = { showBroadcastDialog = false },
            title = { Text("Send Push Notification / Emergency Alert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Alert Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        label = { Text("Message details") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { alertTypeInput = "Emergency" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (alertTypeInput == "Emergency") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("Emergency")
                        }
                        Button(
                            onClick = { alertTypeInput = "Update" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (alertTypeInput == "Update") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("Update")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titleInput.isNotBlank() && messageInput.isNotBlank()) {
                        viewModel.sendAlert(
                            title = titleInput,
                            message = messageInput,
                            type = alertTypeInput
                        )
                        titleInput = ""
                        messageInput = ""
                        showBroadcastDialog = false
                    }
                }) {
                    Text("Broadcast")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBroadcastDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
