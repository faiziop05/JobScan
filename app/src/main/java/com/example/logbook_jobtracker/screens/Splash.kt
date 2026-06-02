package com.example.logbook_jobtracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.logbook_jobtracker.navigation.Home
import com.example.logbook_jobtracker.navigation.Login
import com.example.logbook_jobtracker.utils.UserPreferences
import kotlinx.coroutines.flow.first

@Composable
fun Splash(navController: NavController) {
    val context = LocalContext.current
    val userPreferences = UserPreferences(context)

    LaunchedEffect(Unit) {
        // Read the login status once and navigate accordingly
        val isLoggedIn = userPreferences.isLoggedIn.first()
        
        if (isLoggedIn) {
            navController.navigate(Home) {
                popUpTo(0) { inclusive = true }
            }
        } else {
            navController.navigate(Login) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.Black)
    }
}
