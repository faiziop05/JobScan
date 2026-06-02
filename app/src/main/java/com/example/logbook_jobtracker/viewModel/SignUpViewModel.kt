package com.example.logbook_jobtracker.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest

class SignUpViewModel : ViewModel() {
    var SignUpWithEmailState by mutableStateOf<UiState<FirebaseUser>>(UiState.Idle)
        private set
    var SignUpWithGoogleState by mutableStateOf<UiState<FirebaseUser>>(UiState.Idle)
        private set
    var fullName by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmPassword by mutableStateOf("")
        private set
    var showPassword by mutableStateOf(false)
        private set
    var showConfirmPassword by mutableStateOf(false)
        private set


    fun setUserFullName(value: String) {
        fullName = value
    }

    fun setUserEmail(value: String) {
        email = value
    }

    fun setUserPassword(value: String) {
        password = value
    }

    fun setUserConfirmPassword(value: String) {
        confirmPassword = value
    }

    fun setUserShowPassword() {
        showPassword = !showPassword
    }

    fun setUserShowConfirmPassword() {
        showConfirmPassword = !showConfirmPassword
    }

    fun isValidated(): Boolean {
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            SignUpWithEmailState = UiState.Error(message = "All fields are required!")
            return false
        }
        if (fullName.length < 3) {
            SignUpWithEmailState =
                UiState.Error(message = "Full name must be at least 3 characters")
            return false
        }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$".toRegex()
        if (!email.matches(emailRegex)) {
            SignUpWithEmailState = UiState.Error(message = "Invalid email address")
            return false
        }
        if (password.length < 6) {
            SignUpWithEmailState = UiState.Error(message = "Password must be at least 6 characters")
            return false
        }
        if (password != confirmPassword) {
            SignUpWithEmailState = UiState.Error(message = "Passwords do not match")
            return false
        }

        return true
    }

    fun onSignUpClick() {
        if (!isValidated()) {
            SignUpWithEmailState = SignUpWithEmailState
            return
        }
        SignUpWithEmailState = UiState.Loading

        val auth = FirebaseAuth.getInstance()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { task ->
                val user = auth.currentUser
                val profileUpdates = userProfileChangeRequest {
                    displayName = fullName
                }
                user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                    SignUpWithEmailState = if (profileTask.isSuccessful) {
                        UiState.Success(user)
                    } else {
                        UiState.Error(
                            profileTask.exception?.message
                                ?: "Failed to create user with full name "
                        )
                    }

                }
            }.addOnFailureListener { failure ->
                SignUpWithEmailState = UiState.Error(failure.message ?: "Sign Up Failed")
            }
    }

    fun signInWithGoogle(idToken: String) {

        SignUpWithGoogleState = UiState.Loading

        val credential = GoogleAuthProvider.getCredential(idToken, null)

        FirebaseAuth.getInstance()
            .signInWithCredential(credential)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val user = task.result.user
                    SignUpWithGoogleState = UiState.Success(user!!)
                } else {
                    SignUpWithGoogleState = UiState.Error(
                        task.exception?.message ?: "Google sign-in failed"
                    )
                }
            }
    }
}