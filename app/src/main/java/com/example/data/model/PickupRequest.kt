package com.example.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class PickupRequest(
    val id: String = "",
    val citizenId: String = "",
    val recyclerId: String? = null,
    val materialCategory: String = "",
    val estimatedQuantity: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, IN_PROGRESS, COLLECTED, VERIFIED, COMPLETED, CANCELLED
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val imageUrl: String = "",
    val confidence: Double = 0.0,
    val recyclability: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
)
