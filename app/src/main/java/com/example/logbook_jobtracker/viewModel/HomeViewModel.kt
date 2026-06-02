package com.example.logbook_jobtracker.viewModel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.logbook_jobtracker.data.Job
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import java.util.Calendar

class HomeViewModel : ViewModel() {

    // Function to reset the clock to midnight (00:00:00)
    fun setToMidnight(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }
    var searchString by mutableStateOf("")
        private set
    var selectedFilter by mutableStateOf("All")
        private set
    var showStatusModel by mutableStateOf(false)
        private set


    var homeDataState by mutableStateOf<UiState<List<Job>>>(UiState.Idle)
    var isPaginationLoading by mutableStateOf(false)
    val pageSize: Long = 10

    // Keep track of the last document we saw (our "bookmark")
    private var lastVisibleDocument: DocumentSnapshot? = null

    // Check if we have reached the end of the list
    private var isLastPage = false

    var jobsData = mutableStateListOf<Job>()
        private set
    var page by mutableIntStateOf(1)
        private set

    fun updateSearchString(value:String){
        searchString=value
        fetchJobs(isLoadMore = false, forceRefresh = true)
    }
    fun updateSelectedFilter(value: String){
        selectedFilter=value
        fetchJobs(isLoadMore = false, forceRefresh = true)
    }

    fun updateShowStatusModel(value: Boolean) {
        showStatusModel = value
    }

    fun updatePage(value: Int) {
        page = value
    }

    fun removeJob(job: Job) {
        jobsData.remove(job)
    }

    fun deleteJob(id: String) {
        val db = Firebase.firestore
        db.collection("jobs").document(id)
            .delete()
            .addOnSuccessListener {
                jobsData.removeAll { it.id == id }
            }
            .addOnFailureListener { e ->
                Log.e("HomeViewModel", "Error deleting document", e)
            }
    }
    fun fetchJobs(isLoadMore: Boolean = false, forceRefresh: Boolean = false) {
        // Prevent redundant calls
        if (!forceRefresh && !isLoadMore && jobsData.isNotEmpty()) {
            return
        }

        if (isLoadMore) {
            if (isPaginationLoading || isLastPage) return
            isPaginationLoading = true
        } else {
            if (homeDataState is UiState.Loading) return
            homeDataState = UiState.Loading
        }

        val db = Firebase.firestore
        var query: Query = db.collection("jobs")

        // 1. Get the FRESH time exactly when the user asks for data
        val calendar = Calendar.getInstance()
        val rightNow = System.currentTimeMillis()

        // 2. SEARCH VS FILTER LOGIC
        if (searchString.isNotEmpty()) {
            // If searching: We ONLY search by title.
            // (Firebase does not allow mixing this with date ranges)
            query = query.whereGreaterThanOrEqualTo("jobTitle", searchString)
                .whereLessThanOrEqualTo("jobTitle", searchString + "\uf8ff")
                .orderBy("jobTitle")

        } else {
            // If NOT searching: We apply the date filters
            when (selectedFilter.lowercase()) {
                "by date" -> {
                    query = query.orderBy("createdAt", Query.Direction.DESCENDING)
                }
                "today" -> {
                    setToMidnight(calendar)
                    val startOfToday = calendar.timeInMillis
                    query = query.orderBy("createdAt", Query.Direction.DESCENDING)
                        .whereGreaterThanOrEqualTo("createdAt", startOfToday)
                        .whereLessThanOrEqualTo("createdAt", rightNow)
                }
                "this week" -> {
                    calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                    setToMidnight(calendar)
                    val startOfWeek = calendar.timeInMillis
                    query = query.orderBy("createdAt", Query.Direction.DESCENDING)
                        .whereGreaterThanOrEqualTo("createdAt", startOfWeek)
                        .whereLessThanOrEqualTo("createdAt", rightNow)
                }
                "this month" -> {
                    calendar.set(Calendar.DAY_OF_MONTH, 1)
                    setToMidnight(calendar)
                    val startOfMonth = calendar.timeInMillis
                    query = query.orderBy("createdAt", Query.Direction.DESCENDING)
                        .whereGreaterThanOrEqualTo("createdAt", startOfMonth)
                        .whereLessThanOrEqualTo("createdAt", rightNow)
                }
                else -> {
                    query = query.orderBy("createdAt")
                }
            }
        }

        // Apply the limit
        query = query.limit(pageSize)

        // 3. Decide where to start fetching
        if (isLoadMore && lastVisibleDocument != null) {
            query = query.startAfter(lastVisibleDocument!!)
        } else if (!isLoadMore) {
            jobsData.clear()
            lastVisibleDocument = null
            isLastPage = false
        }

        // 4. Run the query
        query.get()
            .addOnSuccessListener { result ->
                if (isLoadMore) isPaginationLoading = false

                if (result.isEmpty) {
                    isLastPage = true
                    homeDataState = UiState.Success(jobsData)
                    return@addOnSuccessListener
                }

                lastVisibleDocument = result.documents[result.size() - 1]

                for (document in result) {
                    try {
                        val job = document.toObject(Job::class.java)
                        job.id=document.id
                        Log.d("data", "new Document data: $job")
                        jobsData.add(job)
                    } catch (e: Exception) {
                        println("FIREBASE ERROR: Failed to load document ${document.id}")
                        e.printStackTrace()
                    }
                }

                if (result.size() < pageSize) {
                    isLastPage = true
                }

                homeDataState = UiState.Success(jobsData)
            }
            .addOnFailureListener { exception ->
                if (isLoadMore) isPaginationLoading = false
                homeDataState = UiState.Error(exception.message ?: "Unknown Error")
            }
    }
}