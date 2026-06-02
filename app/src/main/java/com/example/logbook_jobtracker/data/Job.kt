package com.example.logbook_jobtracker.data

import androidx.annotation.Keep
import com.google.firebase.firestore.PropertyName

@Keep
data class Job(
    @get:PropertyName("jobTitle")
    @set:PropertyName("jobTitle")
    var jobTitle: String = "",

    @get:PropertyName("companyName")
    @set:PropertyName("companyName")
    var companyName: String = "",

    @get:PropertyName("description")
    @set:PropertyName("description")
    var description: String = "",

    @get:PropertyName("statusText")
    @set:PropertyName("statusText")
    var statusText: String = "",

    @get:PropertyName("dateString")
    @set:PropertyName("dateString")
    var dateString: String = "",

    @get:PropertyName("createdAt")
    @set:PropertyName("createdAt")
    var createdAt: Long = 0L,

    @get:PropertyName("id")
    @set:PropertyName("id")
    var id: String=""
)