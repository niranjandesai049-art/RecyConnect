package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.User
import com.example.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val userRepository = UserRepository()
    private val auth: FirebaseAuth? = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthStatus()
    }
    
    fun checkAuthStatus() {
        if (auth?.currentUser != null) {
            viewModelScope.launch {
                _authState.value = AuthState.Loading
                val user = userRepository.getCurrentUser()
                if (user != null) {
                    _authState.value = AuthState.Authenticated(user)
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            }
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    // Fallback for prototype testing without real Google Sign-In setup
    fun loginAsCitizen() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            kotlinx.coroutines.delay(1000)
            _authState.value = AuthState.Authenticated(
                User(id = "user1", name = "Niranjan", role = "CITIZEN", points = 850)
            )
        }
    }

    // Fallback for prototype testing without real Google Sign-In setup
    fun loginAsRecycler() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            kotlinx.coroutines.delay(1000)
            _authState.value = AuthState.Authenticated(
                User(id = "recycler1", name = "EcoRecycle Ltd", role = "RECYCLER", isVerifiedRecycler = true)
            )
        }
    }

    fun logout() {
        auth?.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}
