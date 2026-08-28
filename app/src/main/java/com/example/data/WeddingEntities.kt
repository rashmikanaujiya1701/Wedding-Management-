package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guests")
data class GuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val email: String,
    val rsvpStatus: String, // "Confirmed", "Pending", "Declined"
    val dietaryRequirements: String,
    val tableNumber: Int,
    val plusOne: Boolean
)

@Entity(tableName = "budget_items")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String, // "Venue", "Catering", "Photography", "Attire", "Flowers", "Music", "Decor"
    val estimatedCost: Double,
    val actualCost: Double,
    val paidStatus: String, // "Paid", "Pending"
    val notes: String
)

@Entity(tableName = "vendors")
data class VendorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val contactInfo: String,
    val contractStatus: String, // "Signed", "Pending Review"
    val totalCost: Double,
    val paymentDeadline: String,
    val automatedMessage: String
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String, // "Contracts", "Floor Plan", "Timeline", "Emergency"
    val content: String,
    val isOfflineCached: Boolean = true,
    val lastUpdated: String
)

@Entity(tableName = "gallery")
data class GalleryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val imageUrl: String,
    val uploaderName: String,
    val caption: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val message: String,
    val type: String, // "Update", "Emergency"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
