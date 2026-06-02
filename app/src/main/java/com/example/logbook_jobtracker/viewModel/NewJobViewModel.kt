package com.example.logbook_jobtracker.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class JobStatus {
    Pending,
    Applied,
    Interviewing,
    Rejected
}

class NewJobViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    var addJobUiState by mutableStateOf<UiState<FirebaseFirestore>>(UiState.Idle)

    var jobTitle by mutableStateOf("")
        private set
    var companyName by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var statusText by mutableStateOf(JobStatus.Pending)
        private set
    var selectedDateMillis by mutableLongStateOf(System.currentTimeMillis())
        private set
    var showModal by mutableStateOf(false)
        private set
    var showStatusModel by mutableStateOf(false)
        private set

    val formattedDate: String
        get() {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            return formatter.format(Date(selectedDateMillis))
        }

    // --- NEW: Initialize state properties safely before the screen loads ---
    fun initEditJob(
        title: String,
        company: String,
        desc: String,
        status: String,
        dateString: String
    ) {
        // Only seed data if fields are currently empty (prevents losing user input on recompositions)
        if (this.jobTitle.isEmpty()) this.jobTitle = title
        if (this.companyName.isEmpty()) this.companyName = company
        if (this.description.isEmpty()) this.description = desc

        val matchingStatus = JobStatus.values().find { it.name.equals(status, ignoreCase = true) }
        if (matchingStatus != null) {
            this.statusText = matchingStatus
        }

        if (dateString.isNotEmpty()) {
            try {
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = formatter.parse(dateString)
                if (date != null) {
                    this.selectedDateMillis = date.time
                }
            } catch (e: Exception) {
                // Fallback to current time if parsing fails
            }
        }
    }

    fun updateJobTitle(value: String) {
        jobTitle = value
    }

    fun updateCompanyName(value: String) {
        companyName = value
    }

    fun updateDescription(value: String) {
        description = value
    }

    fun updateStatusText(value: JobStatus) {
        statusText = value
    }

    fun updateSelectedDateMillis(value: Long) {
        selectedDateMillis = value
    }

    fun updateShowModal(value: Boolean) {
        showModal = value
    }

    fun updateShowStatusModel(value: Boolean) {
        showStatusModel = value
    }

    // --- Existing Function: Create a new Firestore document ---
    fun handleAddNewJobClick() {
        if (jobTitle.isEmpty() || companyName.isEmpty()) {
            addJobUiState = UiState.Error(message = "Job title and company name are required")
            return
        }

        addJobUiState = UiState.Loading
        val jobData = hashMapOf(
            "jobTitle" to jobTitle,
            "companyName" to companyName,
            "description" to description,
            "statusText" to statusText.name,
            "dateString" to formattedDate,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("jobs")
            .add(jobData)
            .addOnSuccessListener {
                addJobUiState = UiState.Success(db)
                clearForm()
            }
            .addOnFailureListener { exception ->
                addJobUiState = UiState.Error(exception.message ?: "Unknown error occurred")
            }
    }

    // --- NEW: Update an existing document using its unique Firestore ID ---
    fun handleUpdateJobClick(id: String) {
        if (id.isEmpty()) {
            addJobUiState = UiState.Error(message = "Invalid job identifier reference")
            return
        }
        if (jobTitle.isEmpty() || companyName.isEmpty()) {
            addJobUiState = UiState.Error(message = "Job title and company name are required")
            return
        }

        addJobUiState = UiState.Loading

        // Target map fields to update
        val updatedData = hashMapOf(
            "jobTitle" to jobTitle,
            "companyName" to companyName,
            "description" to description,
            "statusText" to statusText.name,
            "dateString" to formattedDate
            // We purposely exclude 'createdAt' so the original post date stays unchanged
        )

        db.collection("jobs").document(id)
            .update(updatedData as Map<String, Any>)
            .addOnSuccessListener {
                addJobUiState = UiState.Success(db)
                clearForm()
            }
            .addOnFailureListener { exception ->
                addJobUiState = UiState.Error(exception.message ?: "Failed to update job details")
            }
    }

    private fun clearForm() {
        jobTitle = ""
        companyName = ""
        description = ""
        statusText = JobStatus.Pending
        selectedDateMillis = System.currentTimeMillis()
    }
}