package com.example.data.repository

import com.example.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db: FirebaseFirestore? = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    private val auth: FirebaseAuth? = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
    
    suspend fun getCurrentUser(): User? {
        val firebaseUser = auth?.currentUser ?: return null
        
        return try {
            val document = db?.collection("users")?.document(firebaseUser.uid)?.get()?.await()
            if (document != null && document.exists()) {
                document.toObject(User::class.java)
            } else {
                // Create a default Citizen user
                val newUser = User(
                    id = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "New User",
                    email = firebaseUser.email ?: "",
                    role = "CITIZEN",
                    points = 0
                )
                db?.collection("users")?.document(firebaseUser.uid)?.set(newUser)?.await()
                newUser
            }
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun setRole(role: String) {
        val uid = auth?.currentUser?.uid ?: return
        db?.collection("users")?.document(uid)?.update("role", role)?.await()
    }
}
