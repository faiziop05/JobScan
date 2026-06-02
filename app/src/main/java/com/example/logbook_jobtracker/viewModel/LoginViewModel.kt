package com.example.logbook_jobtracker.viewModel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider

class LoginViewModel : ViewModel() {
    var signInWithGoogleState by mutableStateOf<UiState<FirebaseUser>>(UiState.Idle)
        private set
    var signInWithEmailState by mutableStateOf<UiState<FirebaseUser>>(UiState.Idle)
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var showPassword by mutableStateOf(false)
        private set


    fun onEmailChange(value: String) {
        email = value
    }

    fun onPasswordChange(value: String) {
        password = value
    }

    fun setGoogleError(message: String) {
        signInWithGoogleState = UiState.Error(message)
    }

    fun toggleShowPassword() {
        showPassword = !showPassword
    }

    fun isValidated(): Boolean {
        if (email.isEmpty() || password.isEmpty()) {
            signInWithEmailState = UiState.Error(message = "All fields are required!")
            return false
        }

        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$".toRegex()
        if (!email.matches(emailRegex)) {
            signInWithEmailState = UiState.Error(message = "Invalid email address")
            return false
        }

        return true
    }

    fun onLoginPress() {
        if (isValidated()) {
            signInWithEmailState = UiState.Loading
            val auth = FirebaseAuth.getInstance()
            Log.d("LoginViewModel", "Attempting login for: $email")
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    Log.d("LoginViewModel", "Login successful: ${user?.email}")
                    signInWithEmailState = if (user != null) {
                        UiState.Success(user)
                    } else {
                        UiState.Error("User is null")
                    }
                }.addOnFailureListener { failure ->
                    Log.e("LoginViewModel", "Login failed: ${failure.message}")
                    signInWithEmailState = UiState.Error(failure.message ?: "Login Failed")
                }

        } else {
            // Keep existing error state from validation
        }
    }


    fun signInWithGoogle(idToken: String) {

        signInWithGoogleState = UiState.Loading

        val credential = GoogleAuthProvider.getCredential(idToken, null)

        FirebaseAuth.getInstance()
            .signInWithCredential(credential)
            .addOnSuccessListener { task ->
                val user = task.user
                Log.d("LoginViewModel", "Google sign-in successful: ${user?.email}")
                signInWithGoogleState = UiState.Success(user!!)
            }.addOnFailureListener { task ->
                Log.d("LoginViewModel", "Google sign-in failed")
                signInWithGoogleState = UiState.Error(
                    task.message ?: "Google sign-in failed"
                )
            }
    }
}