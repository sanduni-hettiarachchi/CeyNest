package com.example.ceynest

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Date

object FirestoreHelper {
    private val db = FirebaseFirestore.getInstance()

    // Collection names
    private const val COLLECTION_USERS = "users"
    private const val COLLECTION_TRIPS = "trips"
    private const val COLLECTION_EMERGENCY_CONTACTS = "emergencyContacts"

    // ==================== USER OPERATIONS ====================

    /**
     * Save user profile to Firestore
     */
    fun saveUser(
        user: User,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_USERS)
            .document(user.id)
            .set(user)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to save user")
            }
    }

    /**
     * Get user profile from Firestore
     */
    fun getUser(
        userId: String,
        onSuccess: (User?) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = document.toObject(User::class.java)
                    onSuccess(user)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to get user")
            }
    }

    // ==================== TRIP OPERATIONS ====================

    /**
     * Save trip to Firestore
     */
    fun saveTrip(
        trip: Trip,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val tripData = hashMapOf(
            "location" to trip.location,
            "startDate" to trip.startDate,
            "endDate" to trip.endDate,
            "userId" to trip.userId,
            "tourAbout" to trip.tourAbout,
            "locations" to trip.locations,
            "remarks" to trip.remarks,
            "createdAt" to Date()
        )

        if (trip.id.isEmpty()) {
            // Create new trip
            db.collection(COLLECTION_TRIPS)
                .add(tripData)
                .addOnSuccessListener { documentReference ->
                    onSuccess(documentReference.id)
                }
                .addOnFailureListener { e ->
                    onError(e.message ?: "Failed to save trip")
                }
        } else {
            // Update existing trip
            db.collection(COLLECTION_TRIPS)
                .document(trip.id)
                .set(tripData)
                .addOnSuccessListener {
                    onSuccess(trip.id)
                }
                .addOnFailureListener { e ->
                    onError(e.message ?: "Failed to update trip")
                }
        }
    }

    /**
     * Get all trips for a user
     */
    fun getTrips(
        userId: String,
        onSuccess: (List<Trip>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_TRIPS)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val trips = documents.mapNotNull { doc ->
                    val data = doc.data
                    Trip(
                        id = doc.id,
                        location = data["location"] as? String ?: "",
                        startDate = data["startDate"] as? Date,
                        endDate = data["endDate"] as? Date,
                        userId = data["userId"] as? String ?: "",
                        tourAbout = data["tourAbout"] as? String ?: "",
                        locations = data["locations"] as? String ?: "",
                        remarks = data["remarks"] as? String ?: ""
                    )
                }
                onSuccess(trips)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to get trips")
            }
    }

    /**
     * Delete a trip
     */
    fun deleteTrip(
        tripId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_TRIPS)
            .document(tripId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to delete trip")
            }
    }

    // ==================== EMERGENCY CONTACT OPERATIONS ====================

    /**
     * Add emergency contact to Firestore
     */
    fun addEmergencyContact(
        contact: EmergencyContact,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val contactData = hashMapOf(
            "name" to contact.name,
            "phone" to contact.phone,
            "relationship" to contact.relationship,
            "userId" to contact.userId,
            "createdAt" to Date()
        )

        if (contact.id.isEmpty()) {
            // Create new contact
            db.collection(COLLECTION_EMERGENCY_CONTACTS)
                .add(contactData)
                .addOnSuccessListener { documentReference ->
                    onSuccess(documentReference.id)
                }
                .addOnFailureListener { e ->
                    onError(e.message ?: "Failed to add emergency contact")
                }
        } else {
            // Update existing contact
            db.collection(COLLECTION_EMERGENCY_CONTACTS)
                .document(contact.id)
                .set(contactData)
                .addOnSuccessListener {
                    onSuccess(contact.id)
                }
                .addOnFailureListener { e ->
                    onError(e.message ?: "Failed to update emergency contact")
                }
        }
    }

    /**
     * Get all emergency contacts for a user
     */
    fun getEmergencyContacts(
        userId: String,
        onSuccess: (List<EmergencyContact>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_EMERGENCY_CONTACTS)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val contacts = documents.mapNotNull { doc ->
                    val data = doc.data
                    EmergencyContact(
                        id = doc.id,
                        name = data["name"] as? String ?: "",
                        phone = data["phone"] as? String ?: "",
                        relationship = data["relationship"] as? String ?: "",
                        userId = data["userId"] as? String ?: ""
                    )
                }
                onSuccess(contacts)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to get emergency contacts")
            }
    }

    /**
     * Delete emergency contact
     */
    fun deleteEmergencyContact(
        contactId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_EMERGENCY_CONTACTS)
            .document(contactId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to delete emergency contact")
            }
    }
}

