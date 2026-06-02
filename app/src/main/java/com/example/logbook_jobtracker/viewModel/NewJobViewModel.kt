package com.example.logbook_jobtracker.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.logbook_jobtracker.data.Job
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class NewJobViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    var addJobUiState by mutableStateOf<UiState<FirebaseFirestore>>(UiState.Idle)
    var jobTitle by mutableStateOf("")
        private set
    var companyName by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var selectedDateMillis by mutableLongStateOf(System.currentTimeMillis())
        private set
    var showModal by mutableStateOf(false)
        private set
    val formattedDate: String
        get() {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            return formatter.format(Date(selectedDateMillis))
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

    fun updateSelectedDateMillis(value: Long) {
        selectedDateMillis = value
    }

    fun updateShowModal(value: Boolean) {
        showModal = value
    }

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
            "statusText" to "Applied",
            "dateString" to formattedDate,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("jobs")
            .add(jobData)
            .addOnSuccessListener {
                addJobUiState = UiState.Success(db)
                jobTitle = ""
                companyName = ""
                description = ""
            }
            .addOnFailureListener { exception ->
                addJobUiState = UiState.Error(exception.message ?: "Unknown error occurred")
            }
    }
}