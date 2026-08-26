package com.example.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class RecyPointTransaction(
    val id: String = "",
    val userId: String = "",
    val event: String = "",
    val pointsChange: Int = 0,
    val referenceId: String = "",
    @ServerTimestamp val timestamp: Date? = null
)
