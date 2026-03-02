package com.imantha.traveller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.viewmodel.OperationState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = Firebase.auth
    private val _uiState = MutableStateFlow<OperationState>(OperationState.Idle)
    val uiState: StateFlow<OperationState> = _uiState
    val currentUser get() = auth.currentUser
    val displayName get() = auth.currentUser?.displayName ?: ""

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) { _uiState.value = OperationState.Error("Please fill all fields"); return }
        viewModelScope.launch {
            _uiState.value = OperationState.Loading
            try { auth.signInWithEmailAndPassword(email, password).await(); _uiState.value = OperationState.Success }
            catch (e: Exception) { _uiState.value = OperationState.Error(e.message ?: "Login failed") }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) { _uiState.value = OperationState.Error("Please fill all fields"); return }
        if (password.length < 6) { _uiState.value = OperationState.Error("Password must be at least 6 characters"); return }
        viewModelScope.launch {
            _uiState.value = OperationState.Loading
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                auth.currentUser?.updateProfile(userProfileChangeRequest { displayName = name })?.await()
                _uiState.value = OperationState.Success
            } catch (e: Exception) { _uiState.value = OperationState.Error(e.message ?: "Registration failed") }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = OperationState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                _uiState.value = OperationState.Success
            } catch (e: Exception) { _uiState.value = OperationState.Error(e.message ?: "Google sign-in failed") }
        }
    }

    fun logout() { auth.signOut() }
    fun resetState() { _uiState.value = OperationState.Idle }
}