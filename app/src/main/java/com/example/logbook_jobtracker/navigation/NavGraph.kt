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
import androidx.navigation.toRoute // CRITICAL IMPORT FOR TYPE-SAFE NAV
import com.example.logbook_jobtracker.screens.Home
import com.example.logbook_jobtracker.screens.Login
import com.example.logbook_jobtracker.screens.Splash
import com.example.logbook_jobtracker.screens.NewJob as NewJobScreen
import com.example.logbook_jobtracker.screens.Settings as SettingsScreen
import com.example.logbook_jobtracker.screens.Signup
import com.example.logbook_jobtracker.utils.UserPreferences
import com.example.logbook_jobtracker.viewModel.HomeViewModel
import com.example.logbook_jobtracker.viewModel.LoginViewModel
import com.example.logbook_jobtracker.viewModel.NewJobViewModel
import com.example.logbook_jobtracker.viewModel.SignUpViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(modifier: Modifier, navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Splash
    ) {
        composable<Splash> {
            Splash(navController = navController)
        }
        composable<Login> {
            Login(viewModel = viewModel<LoginViewModel>(), navController = navController)
        }
        composable<Signup> {
            Signup(viewModel = viewModel<SignUpViewModel>(), navController = navController)
        }
        composable<Home> {
            Home(viewModel = viewModel<HomeViewModel>(), navController = navController)
        }
        composable<Settings> {
            SettingsScreen(navController = navController)
        }

        // --- FIXED COMPOSABLE ROUTE ---
        composable<NewJob> { backStackEntry ->
            // 1. Extract the bundle containing your true database parameters
            val args = backStackEntry.toRoute<NewJob>()

            // 2. Get your viewmodel instance
            val newJobViewModel = viewModel<NewJobViewModel>()

            // 3. Force seed the text properties BEFORE the first frame paints
            if (args.id.isNotEmpty()) {
                newJobViewModel.initEditJob(
                    title = args.jobTitle,
                    company = args.companyName,
                    desc = args.description,
                    status = args.statusText,
                    dateString = args.dateString
                )
            }

            // 4. Pass the real arguments into the Screen parameters
            NewJobScreen(
                viewModel = newJobViewModel,
                navController = navController,
                id = args.id,                 // Changed from "" to args.id
            )
        }
    }
}