package com.example.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "CITIZEN", // CITIZEN, RECYCLER, ADMIN
    val points: Int = 0,
    val isVerifiedRecycler: Boolean = false,
    val profileImageUrl: String = ""
)
