package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        GuestEntity::class,
        BudgetEntity::class,
        VendorEntity::class,
        DocumentEntity::class,
        GalleryEntity::class,
        AlertEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WeddingDatabase : RoomDatabase() {
    abstract fun weddingDao(): WeddingDao

    companion object {
        @Volatile
        private var INSTANCE: WeddingDatabase? = null

        fun getDatabase(context: Context): WeddingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WeddingDatabase::class.java,
                    "wedding_management_database"
                )
                    .addCallback(WeddingDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class WeddingDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.weddingDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: WeddingDao) {
                // Initial Guests
                dao.insertGuest(GuestEntity(name = "Priya Sharma (Bride)", email = "priya@example.com", rsvpStatus = "Confirmed", dietaryRequirements = "Vegetarian / Jain", tableNumber = 1, plusOne = true))
                dao.insertGuest(GuestEntity(name = "Rohan Verma (Groom)", email = "rohan@example.com", rsvpStatus = "Confirmed", dietaryRequirements = "Vegetarian", tableNumber = 1, plusOne = false))
                dao.insertGuest(GuestEntity(name = "Ananya Iyer", email = "ananya@example.com", rsvpStatus = "Confirmed", dietaryRequirements = "Vegetarian", tableNumber = 2, plusOne = true))
                dao.insertGuest(GuestEntity(name = "Vikram Patel", email = "vikram@example.com", rsvpStatus = "Pending", dietaryRequirements = "Non-Vegetarian", tableNumber = 2, plusOne = true))
                dao.insertGuest(GuestEntity(name = "Sunita Kapoor", email = "sunita@example.com", rsvpStatus = "Confirmed", dietaryRequirements = "Vegetarian", tableNumber = 3, plusOne = false))

                // Initial Budget
                dao.insertBudgetItem(BudgetEntity(category = "Palace Venue & Mandap", estimatedCost = 15000.0, actualCost = 14500.0, paidStatus = "Paid", notes = "Royal Palace Lawns & Grand Banquet"))
                dao.insertBudgetItem(BudgetEntity(category = "Catering (Multi-Cuisine)", estimatedCost = 10000.0, actualCost = 10500.0, paidStatus = "Pending", notes = "Sangeet buffet & Royal Wedding Feast with live Chaat counters"))
                dao.insertBudgetItem(BudgetEntity(category = "Photography & Cinematic Video", estimatedCost = 4500.0, actualCost = 4500.0, paidStatus = "Paid", notes = "Pre-wedding shoot + 3 days coverage + Drone"))
                dao.insertBudgetItem(BudgetEntity(category = "Floral & Marigold Decor", estimatedCost = 3500.0, actualCost = 3200.0, paidStatus = "Pending", notes = "Mandap floral canopy & Entrance thoranam"))
                dao.insertBudgetItem(BudgetEntity(category = "DJ & Sangeet Dhol", estimatedCost = 2200.0, actualCost = 2200.0, paidStatus = "Paid", notes = "Live Dhol tasha team & Sangeet DJ sound system"))

                // Initial Vendors
                dao.insertVendor(VendorEntity(name = "Royal Palace Banquets", category = "Venue", contactInfo = "events@royalpalace.com | +91 98765 43210", contractStatus = "Signed", totalCost = 14500.0, paymentDeadline = "Sep 15, 2026", automatedMessage = "Mandap setup schedule and baraat entry route confirmed."))
                dao.insertVendor(VendorEntity(name = "Spice Symphony Caterers", category = "Catering", contactInfo = "feast@spicesymphony.com | +91 91234 56789", contractStatus = "Signed", totalCost = 10500.0, paymentDeadline = "Oct 01, 2026", automatedMessage = "Jain and pure vegetarian menu options finalized."))
                dao.insertVendor(VendorEntity(name = "Shaadi Lens Cinematography", category = "Photography", contactInfo = "hello@shaadilens.com | +91 99887 76655", contractStatus = "Signed", totalCost = 4500.0, paymentDeadline = "Sep 20, 2026", automatedMessage = "Sangeet choreography and Haldi ceremony timeline synced."))
                dao.insertVendor(VendorEntity(name = "Marigold Dreams Decor", category = "Decorator", contactInfo = "design@marigolddreams.com | +91 98111 22334", contractStatus = "Pending Review", totalCost = 3200.0, paymentDeadline = "Oct 10, 2026", automatedMessage = "Waiting for pastel pink and gold theme color sign-off."))

                // Initial Documents (Offline Mode)
                dao.insertDocument(DocumentEntity(title = "Royal Palace Venue Contract", category = "Contracts", content = "Royal Palace Lawns Agreement #5582. Covers 3-day festivities: Day 1 Mehendi & Sangeet, Day 2 Haldi & Wedding Ceremony, Day 3 Grand Reception. Includes security and valet parking.", lastUpdated = "Aug 10, 2026"))
                dao.insertDocument(DocumentEntity(title = "Table & Mandap Seating Layout", category = "Floor Plan", content = "Table 1 (Family & VIPs): Near Mandap stage. Tables 2-4 (Guests & Friends): Garden lawn banquet setup. Kids play corner near East gazebo.", lastUpdated = "Aug 20, 2026"))
                dao.insertDocument(DocumentEntity(title = "3-Day Wedding Rituals Timeline", category = "Timeline", content = "DAY 1:\n04:00 PM - Mehendi Ceremony\n07:00 PM - Sangeet & Cocktail Night\n\nDAY 2:\n10:00 AM - Haldi Ceremony\n04:00 PM - Baraat Arrival & Jaimala\n06:00 PM - Pheras / Wedding Rituals\n\nDAY 3:\n07:30 PM - Grand Wedding Reception & Banquet", lastUpdated = "Aug 25, 2026"))
                dao.insertDocument(DocumentEntity(title = "Emergency & Vendor Contacts", category = "Emergency", content = "Venue Manager (Rajesh): +91 98700 11223\nHead Security: +91 98700 33445\nPandit Ji (Rituals): +91 98700 55667\nOn-Site Medical Support: +91 98700 99887", lastUpdated = "Aug 26, 2026"))

                // Initial Gallery Photos
                dao.insertPhoto(GalleryEntity(imageUrl = "https://images.unsplash.com/photo-1583939003579-730e3918a45a", uploaderName = "Ananya Iyer", caption = "Gorgeous Mehendi night decor!", likesCount = 28))
                dao.insertPhoto(GalleryEntity(imageUrl = "https://images.unsplash.com/photo-1519741497674-611481863552", uploaderName = "Vikram Patel", caption = "Royal Palace lawns preview 🌟", likesCount = 19))

                // Initial Alerts
                dao.insertAlert(AlertEntity(title = "Sangeet Dance Practice", message = "Family dance rehearsals scheduled for tonight at 7:00 PM in the banquet hall.", type = "Update"))
                dao.insertAlert(AlertEntity(title = "Baraat Procession Notice", message = "Band Baja team arrival confirmed at 3:30 PM sharp for the groom's entrance.", type = "Emergency"))
            }
        }
    }
}
