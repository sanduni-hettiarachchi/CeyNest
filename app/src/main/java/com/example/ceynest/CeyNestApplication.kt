package com.example.ceynest

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class CeyNestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Enable Firestore offline persistence
        val db = FirebaseFirestore.getInstance()
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true) // Enable offline persistence
            .build()
        db.firestoreSettings = settings
        
        /*
         * How Offline Persistence Works:
         * 
         * 1. When online: Firestore syncs data with the server
         * 2. When offline: Firestore uses cached data from local storage
         * 3. When back online: Firestore automatically syncs any pending writes
         * 
         * Benefits:
         * - App works without internet connection
         * - Data is cached locally for fast access
         * - Changes are queued and synced when connection is restored
         * - Perfect for travel apps where network can be unreliable
         */
    }
}

