package com.example.logbook_jobtracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.logbook_jobtracker.components.ButtonTypes
import com.example.logbook_jobtracker.components.CustomButton
import com.example.logbook_jobtracker.components.CustomText
import com.example.logbook_jobtracker.components.fontSizes
import com.example.logbook_jobtracker.components.fontWeights
import com.example.logbook_jobtracker.navigation.Login
import com.example.logbook_jobtracker.utils.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun Settings(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userPreferences = UserPreferences(context)
    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .background(Color.White)
            .padding(16.dp)
    ) {
        CustomText(
            text = "Settings",
            fontSize = fontSizes.XL,
            fontWeight = fontWeights.Bold,
            marginBottom = 20.dp
        )

        CustomText(
            text = "Account",
            fontSize = fontSizes.L,
            fontWeight = fontWeights.SemiBold,
            marginBottom = 10.dp
        )

        val currentUser = auth.currentUser
        if (currentUser != null) {
            CustomText(
                text = "Email: ${currentUser.email}",
                fontSize = fontSizes.M,
                marginBottom = 20.dp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        CustomButton(
            buttonType = ButtonTypes.FullWithTextAndIconOutline,
            text = "Log Out",
            icon = Icons.AutoMirrored.Filled.Logout,
            onClick = {
                auth.signOut()
                scope.launch {
                    userPreferences.saveLoginStatus(false)
                    navController.navigate(Login) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            marginBottom = 80.dp // Extra space to avoid overlap with bottom bar if needed
        )
    }
}
