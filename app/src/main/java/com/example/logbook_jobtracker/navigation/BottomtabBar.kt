package com.example.logbook_jobtracker.navigation

import android.graphics.drawable.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.example.logbook_jobtracker.components.CustomText
import com.example.logbook_jobtracker.data.NavigationItem
import androidx.compose.material.icons.filled.Settings
import com.example.logbook_jobtracker.navigation.Home
import com.example.logbook_jobtracker.navigation.NewJob
import com.example.logbook_jobtracker.navigation.Settings

var navigationItensList=listOf(
    NavigationItem(
        title = "Home",
        icon = Icons.Default.Home,
        route = Home
    ),
    NavigationItem(
        title = "New Job",
        icon = Icons.Default.Add,
        route = NewJob()
    ),
    NavigationItem(
        title = "Settings",
        icon = Icons.Default.Settings,
        route = Settings
    )
)
@Composable
fun BottomTabBar(navController: NavController){
    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
        var selectedDestination by rememberSaveable { mutableIntStateOf(0) }

        navigationItensList.forEachIndexed { index, destination ->
            NavigationBarItem(
                selected = selectedDestination == index,
                onClick = {
                    navController.navigate(route = destination.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    selectedDestination = index
                },
                icon = {
                    Icon(
                        destination.icon,
                        contentDescription = destination.title
                    )
                },
                label = { CustomText(text = destination.title) }
            )
        }
    }
}


