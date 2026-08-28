package com.example.data

import kotlinx.coroutines.flow.Flow

class WeddingRepository(private val weddingDao: WeddingDao) {
    val allGuests: Flow<List<GuestEntity>> = weddingDao.getAllGuests()
    val allBudgetItems: Flow<List<BudgetEntity>> = weddingDao.getAllBudgetItems()
    val allVendors: Flow<List<VendorEntity>> = weddingDao.getAllVendors()
    val allDocuments: Flow<List<DocumentEntity>> = weddingDao.getAllDocuments()
    val allGalleryPhotos: Flow<List<GalleryEntity>> = weddingDao.getAllGalleryPhotos()
    val allAlerts: Flow<List<AlertEntity>> = weddingDao.getAllAlerts()

    suspend fun insertGuest(guest: GuestEntity) = weddingDao.insertGuest(guest)
    suspend fun deleteGuest(guest: GuestEntity) = weddingDao.deleteGuest(guest)

    suspend fun insertBudgetItem(item: BudgetEntity) = weddingDao.insertBudgetItem(item)
    suspend fun deleteBudgetItem(item: BudgetEntity) = weddingDao.deleteBudgetItem(item)

    suspend fun insertVendor(vendor: VendorEntity) = weddingDao.insertVendor(vendor)
    suspend fun deleteVendor(vendor: VendorEntity) = weddingDao.deleteVendor(vendor)

    suspend fun insertDocument(document: DocumentEntity) = weddingDao.insertDocument(document)
    suspend fun deleteDocument(document: DocumentEntity) = weddingDao.deleteDocument(document)

    suspend fun insertPhoto(photo: GalleryEntity) = weddingDao.insertPhoto(photo)
    suspend fun likePhoto(photoId: Long) = weddingDao.likePhoto(photoId)
    suspend fun deletePhoto(photo: GalleryEntity) = weddingDao.deletePhoto(photo)

    suspend fun insertAlert(alert: AlertEntity) = weddingDao.insertAlert(alert)
    suspend fun markAlertRead(alertId: Long) = weddingDao.markAlertRead(alertId)
    suspend fun deleteAlert(alert: AlertEntity) = weddingDao.deleteAlert(alert)
}
