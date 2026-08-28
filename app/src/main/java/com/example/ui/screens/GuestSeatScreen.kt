package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.WeddingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestSeatScreen(viewModel: WeddingViewModel) {
    val guests by viewModel.guests.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Guests, 1: Seat Planner
    var showAddDialog by remember { mutableStateOf(false) }

    // Dialog state
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var rsvpInput by remember { mutableStateOf("Confirmed") }
    var dietaryInput by remember { mutableStateOf("None") }
    var tableInput by remember { mutableStateOf("1") }
    var plusOneInput by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Guest RSVPs & Seat Planner", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Add Guest")
                        }
                    }
                )
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Guest List (${guests.size})") },
                        icon = { Icon(Icons.Default.Group, contentDescription = null) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Table Seating Planner") },
                        icon = { Icon(Icons.Default.EventSeat, contentDescription = null) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Guest")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (selectedTab == 0) {
                // Guest List View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(guests) { guest ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(guest.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Email: ${guest.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Badge(
                                            containerColor = when (guest.rsvpStatus) {
                                                "Confirmed" -> MaterialTheme.colorScheme.primaryContainer
                                                "Pending" -> MaterialTheme.colorScheme.tertiaryContainer
                                                else -> MaterialTheme.colorScheme.errorContainer
                                            }
                                        ) {
                                            Text(guest.rsvpStatus)
                                        }
                                        if (guest.tableNumber > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                                Text("Table ${guest.tableNumber}")
                                            }
                                        }
                                    }
                                    if (guest.dietaryRequirements.isNotBlank() && guest.dietaryRequirements != "None") {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Diet: ${guest.dietaryRequirements}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteGuest(guest) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Guest", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            } else {
                // Seat Planner View (Grouped by Table)
                val tables = guests.filter { it.tableNumber > 0 }.groupBy { it.tableNumber }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (tables.isEmpty()) {
                        item {
                            Text("No table assignments yet. Assign guests to tables in the guest list.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        items(tables.keys.sorted()) { tableNum ->
                            val tableGuests = tables[tableNum] ?: emptyList()
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Table #$tableNum", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Badge { Text("${tableGuests.size} Guests") }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    tableGuests.forEach { guest ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("• ${guest.name}", style = MaterialTheme.typography.bodyMedium)
                                            Text(guest.dietaryRequirements, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Guest") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Guest Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dietaryInput,
                        onValueChange = { dietaryInput = it },
                        label = { Text("Dietary Requirements (e.g. Vegan)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tableInput,
                        onValueChange = { tableInput = it },
                        label = { Text("Table Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nameInput.isNotBlank()) {
                        viewModel.addGuest(
                            name = nameInput,
                            email = emailInput,
                            rsvpStatus = "Confirmed",
                            dietaryRequirements = dietaryInput.ifBlank { "None" },
                            tableNumber = tableInput.toIntOrNull() ?: 1,
                            plusOne = true
                        )
                        nameInput = ""
                        emailInput = ""
                        dietaryInput = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
