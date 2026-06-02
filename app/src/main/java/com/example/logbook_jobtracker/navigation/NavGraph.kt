package com.example.logbook_jobtracker.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.logbook_jobtracker.screens.Home
import com.example.logbook_jobtracker.screens.Login
import com.example.logbook_jobtracker.screens.NewJob
import com.example.logbook_jobtracker.screens.Signup
import com.example.logbook_jobtracker.utils.UserPreferences
import com.example.logbook_jobtracker.viewModel.HomeViewModel
import com.example.logbook_jobtracker.viewModel.LoginViewModel
import com.example.logbook_jobtracker.viewModel.NewJobViewModel
import com.example.logbook_jobtracker.viewModel.SignUpViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(modifier: Modifier,navController: NavHostController) {
    val context = LocalContext.current
    rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context) }
    val isLoggedIn by userPreferences.isLoggedIn.collectAsState(false)

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) navRoutes.HOME else navRoutes.LOGIN
    ) {
        composable(navRoutes.LOGIN) {
            Login(viewModel = viewModel<LoginViewModel>(), navController = navController)
        }
        composable(navRoutes.SIGNUP) {
            Signup(viewModel = viewModel<SignUpViewModel>(), navController = navController)
        }
        composable(navRoutes.HOME) {
            Home(viewModel=viewModel<HomeViewModel>(),navController = navController)
        }
        composable(navRoutes.NEWJOB) {
            NewJob(viewModel = viewModel<NewJobViewModel>(), navController = navController)
        }
    }

}