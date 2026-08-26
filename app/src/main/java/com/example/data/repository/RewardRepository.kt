package com.example.data.repository

import com.example.data.model.Reward
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RewardRepository {
    private val db: FirebaseFirestore? = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }

    suspend fun getTopRewards(limit: Int = 2): List<Reward> = withContext(Dispatchers.IO) {
        try {
            if (db == null) return@withContext getMockRewards().take(limit)
            
            val snapshot = db.collection("rewards")
                .orderBy("pointsCost")
                .limit(limit.toLong())
                .get()
                .await()
            
            if (snapshot.isEmpty) {
                getMockRewards().take(limit)
            } else {
                snapshot.toObjects(Reward::class.java)
            }
        } catch (e: Exception) {
            getMockRewards().take(limit)
        }
    }
    
    private fun getMockRewards(): List<Reward> {
        return listOf(
            Reward("1", "₹50 Amazon Pay", "Gift Card", 500, ""),
            Reward("2", "Free Starbucks Coffee", "Beverage", 800, ""),
            Reward("3", "₹100 Swiggy Voucher", "Food Delivery", 1000, "")
        )
    }
}
