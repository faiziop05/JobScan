package com.example.logbook_jobtracker.navigation

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

// --- Authentication Routes ---
@Serializable
object Splash

@Serializable
object Login

@Serializable
object Signup

// --- Main App Routes ---
@Serializable
object Home

@Serializable
object Settings

// Route for adding a new job or editing an existing one
@Serializable
data class NewJob(
    val id: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val description: String="",
    val statusText: String="",
    val dateString: String="",
    val createdAt: String=""
)