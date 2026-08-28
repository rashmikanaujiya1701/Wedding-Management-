package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.WeddingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(viewModel: WeddingViewModel) {
    val photos by viewModel.galleryPhotos.collectAsState()
    var showUploadDialog by remember { mutableStateOf(false) }

    var captionInput by remember { mutableStateOf("") }
    var uploaderInput by remember { mutableStateOf("") }
    var selectedPhotoUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1519741497674-611481863552") }

    val samplePresets = listOf(
        "https://images.unsplash.com/photo-1519741497674-611481863552",
        "https://images.unsplash.com/photo-1511285560929-80b456fea0bc",
        "https://images.unsplash.com/photo-1465495976277-4387d4b0b4c6",
        "https://images.unsplash.com/photo-1583939003579-730e3918a45a"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shared Memory Gallery", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showUploadDialog = true }) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = "Upload Photo")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showUploadDialog = true }) {
                Icon(Icons.Default.AddAPhoto, contentDescription = "Upload Photo")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(photos) { photo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column {
                        AsyncImage(
                            model = photo.imageUrl,
                            contentDescription = photo.caption,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(photo.caption, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            Text("By ${photo.uploaderName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.likePhoto(photo.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Like", tint = MaterialTheme.colorScheme.error)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${photo.likesCount}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(
                                    onClick = { viewModel.deletePhoto(photo) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Memory Photo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uploaderInput,
                        onValueChange = { uploaderInput = it },
                        label = { Text("Your Name / Guest Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = captionInput,
                        onValueChange = { captionInput = it },
                        label = { Text("Caption (e.g. Beautiful ceremony!)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Sample Photo Preset:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    samplePresets.forEach { preset ->
                        OutlinedButton(
                            onClick = { selectedPhotoUrl = preset },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedPhotoUrl == preset) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                            )
                        ) {
                            Text("Preset Photo Option", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (uploaderInput.isNotBlank() && captionInput.isNotBlank()) {
                        viewModel.uploadPhoto(
                            imageUrl = selectedPhotoUrl,
                            uploaderName = uploaderInput,
                            caption = captionInput
                        )
                        uploaderInput = ""
                        captionInput = ""
                        showUploadDialog = false
                    }
                }) {
                    Text("Upload")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
