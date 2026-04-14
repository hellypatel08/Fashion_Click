package com.example.fashionclick.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
    data class Message(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Check if user is already logged in
    init {
        if (auth.currentUser != null) {
            _authState.value = AuthState.Success
        }
    }

    fun login(email: String, pass: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Fields cannot be empty")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(trimmedEmail, pass).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val errorMsg = e.localizedMessage ?: "Login failed"
                if (errorMsg.contains("credential is incorrect, malformed or has expired", ignoreCase = true) || errorMsg.contains("INVALID_CREDENTIAL")) {
                    _authState.value = AuthState.Error("Incorrect email or password. Are you sure you signed up?")
                } else {
                    _authState.value = AuthState.Error(errorMsg)
                }
            }
        }
    }

    fun signup(name: String, email: String, pass: String, confirmPass: String) {
        val trimmedEmail = email.trim()
        if (name.isBlank() || trimmedEmail.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            _authState.value = AuthState.Error("All fields are required")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }
        if (pass.length < 6) {
            _authState.value = AuthState.Error("Password must be at least 6 characters")
            return
        }
        if (pass != confirmPass) {
            _authState.value = AuthState.Error("Passwords do not match")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Create user in Firebase Auth
                val result = auth.createUserWithEmailAndPassword(trimmedEmail, pass).await()
                val userId = result.user?.uid

                // Save additional user data in Firestore
                if (userId != null) {
                    val userMap = hashMapOf(
                        "uid" to userId,
                        "name" to name,
                        "email" to trimmedEmail,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("users").document(userId).set(userMap).await()
                }

                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Signup failed")
            }
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Idle
    }

    fun resetPassword(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            _authState.value = AuthState.Error("Please enter your email to reset password")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.sendPasswordResetEmail(trimmedEmail).await()
                _authState.value = AuthState.Message("Password reset email sent to $trimmedEmail")
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Failed to send reset email")
            }
        }
    }

    fun resetState() {
        if (auth.currentUser == null) {
            _authState.value = AuthState.Idle
        }
    }

    fun googleSignIn(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                
                // Save user data to Firestore
                val user = result.user
                if (user != null) {
                    val userMap = hashMapOf(
                        "uid" to user.uid,
                        "name" to (user.displayName ?: "Google User"),
                        "email" to (user.email ?: ""),
                        "profilePictureUrl" to (user.photoUrl?.toString() ?: ""),
                        "lastLoginAt" to System.currentTimeMillis()
                    )
                    firestore.collection("users").document(user.uid)
                        .set(userMap, com.google.firebase.firestore.SetOptions.merge()).await()
                }
                
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Google Sign-In failed")
            }
        }
    }
}
