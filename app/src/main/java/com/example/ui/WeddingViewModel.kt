package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WeddingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WeddingRepository

    val guests: StateFlow<List<GuestEntity>>
    val budgetItems: StateFlow<List<BudgetEntity>>
    val vendors: StateFlow<List<VendorEntity>>
    val documents: StateFlow<List<DocumentEntity>>
    val galleryPhotos: StateFlow<List<GalleryEntity>>
    val alerts: StateFlow<List<AlertEntity>>

    // Simulated Traffic Load & Server Metrics for High Traffic Scalability monitoring
    private val _serverLoad = MutableStateFlow(18) // % capacity
    val serverLoad: StateFlow<Int> = _serverLoad.asStateFlow()

    private val _concurrentUsers = MutableStateFlow(1240)
    val concurrentUsers: StateFlow<Int> = _concurrentUsers.asStateFlow()

    private val _serverLatencyMs = MutableStateFlow(42)
    val serverLatencyMs: StateFlow<Int> = _serverLatencyMs.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    init {
        val dao = WeddingDatabase.getDatabase(application).weddingDao()
        repository = WeddingRepository(dao)

        guests = repository.allGuests.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        budgetItems = repository.allBudgetItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        vendors = repository.allVendors.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        documents = repository.allDocuments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        galleryPhotos = repository.allGalleryPhotos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        alerts = repository.allAlerts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun toggleOfflineMode() {
        _isOfflineMode.value = !_isOfflineMode.value
    }

    fun simulateTrafficSpike() {
        _serverLoad.value = 89
        _concurrentUsers.value = 8420
        _serverLatencyMs.value = 115
    }

    fun resetTrafficLoad() {
        _serverLoad.value = 18
        _concurrentUsers.value = 1240
        _serverLatencyMs.value = 42
    }

    // Guest operations
    fun addGuest(name: String, email: String, rsvpStatus: String, dietaryRequirements: String, tableNumber: Int, plusOne: Boolean) {
        viewModelScope.launch {
            repository.insertGuest(GuestEntity(name = name, email = email, rsvpStatus = rsvpStatus, dietaryRequirements = dietaryRequirements, tableNumber = tableNumber, plusOne = plusOne))
        }
    }

    fun deleteGuest(guest: GuestEntity) {
        viewModelScope.launch { repository.deleteGuest(guest) }
    }

    // Budget operations
    fun addBudgetItem(category: String, estimatedCost: Double, actualCost: Double, paidStatus: String, notes: String) {
        viewModelScope.launch {
            repository.insertBudgetItem(BudgetEntity(category = category, estimatedCost = estimatedCost, actualCost = actualCost, paidStatus = paidStatus, notes = notes))
        }
    }

    fun deleteBudgetItem(item: BudgetEntity) {
        viewModelScope.launch { repository.deleteBudgetItem(item) }
    }

    // Vendor operations
    fun addVendor(name: String, category: String, contactInfo: String, contractStatus: String, totalCost: Double, paymentDeadline: String, automatedMessage: String) {
        viewModelScope.launch {
            repository.insertVendor(VendorEntity(name = name, category = category, contactInfo = contactInfo, contractStatus = contractStatus, totalCost = totalCost, paymentDeadline = paymentDeadline, automatedMessage = automatedMessage))
        }
    }

    fun deleteVendor(vendor: VendorEntity) {
        viewModelScope.launch { repository.deleteVendor(vendor) }
    }

    // Document operations
    fun addDocument(title: String, category: String, content: String, lastUpdated: String) {
        viewModelScope.launch {
            repository.insertDocument(DocumentEntity(title = title, category = category, content = content, lastUpdated = lastUpdated))
        }
    }

    fun deleteDocument(doc: DocumentEntity) {
        viewModelScope.launch { repository.deleteDocument(doc) }
    }

    // Gallery operations
    fun uploadPhoto(imageUrl: String, uploaderName: String, caption: String) {
        viewModelScope.launch {
            repository.insertPhoto(GalleryEntity(imageUrl = imageUrl, uploaderName = uploaderName, caption = caption))
        }
    }

    fun likePhoto(photoId: Long) {
        viewModelScope.launch { repository.likePhoto(photoId) }
    }

    fun deletePhoto(photo: GalleryEntity) {
        viewModelScope.launch { repository.deletePhoto(photo) }
    }

    // Alert operations
    fun sendAlert(title: String, message: String, type: String) {
        viewModelScope.launch {
            repository.insertAlert(AlertEntity(title = title, message = message, type = type))
        }
    }

    fun markAlertRead(alertId: Long) {
        viewModelScope.launch { repository.markAlertRead(alertId) }
    }

    fun deleteAlert(alert: AlertEntity) {
        viewModelScope.launch { repository.deleteAlert(alert) }
    }
}
