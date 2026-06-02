package com.example.logbook_jobtracker.sealedclasses

sealed class Screen(val route: String) {
    object Home: Screen("Home")
    object NewJob: Screen("NewJob")
}