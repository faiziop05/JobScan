package com.example.logbook_jobtracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.logbook_jobtracker.components.CustomText
import com.example.logbook_jobtracker.components.CustomTextInput
import com.example.logbook_jobtracker.components.HomeFiltersList
import com.example.logbook_jobtracker.components.JobCard
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.example.logbook_jobtracker.viewModel.HomeViewModel

@Composable
fun Home(viewModel: HomeViewModel, navController: NavController) {
//    val context = LocalContext.current
//    val scope = rememberCoroutineScope()
//    val userPreferences = remember { UserPreferences(context) }

    val state = viewModel.homeDataState
    val data = viewModel.jobsData

    LaunchedEffect(Unit) {
        viewModel.fetchJobs(isLoadMore = false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .background(Color.White)
            .padding(16.dp)
    ) {
//        CustomButton(
//            text = "Logout",
//            buttonType = ButtonTypes.FullText,
//            onClick = {
//                scope.launch {
//                    userPreferences.saveLoginStatus(false) // 3. Change this to false
//                }
//            }
//        )
        CustomTextInput(
            value = viewModel.searchString,
            onValueChange = { viewModel.updateSearchString(it) },
            placeholder = "Search for applied and saved jobs...",
            leftIcon = Icons.Default.Search,
        )
        Spacer(modifier = Modifier.height(6.dp))

        HomeFiltersList(
            selectedFilter = viewModel.selectedFilter,
            onFilterClick = { viewModel.updateSelectedFilter(it) })
        Spacer(modifier = Modifier.height(6.dp))
        when (state) {
            is UiState.Loading -> {
                CustomText(text = "Loading jobs...")
            }

            is UiState.Error -> {
                // If something goes wrong, this will print the exact Firebase error on your screen
                CustomText(text = "Error: ${state.message}", maxLines = 10)
            }

            is UiState.Success -> {
                if (data.isNotEmpty()) {
                    LazyColumn {
                        itemsIndexed(data) { index, item ->
                            JobCard(
                                jobTitle = item.jobTitle,
                                companyName = item.companyName,
                                description = item.description,
                                statusText = item.statusText,
                                dateString = item.dateString
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Load more when we hit the bottom
                            if (index == data.size - 1) {
                                // Use 'index' inside LaunchedEffect so it knows to trigger again on new pages
                                LaunchedEffect(index) {
                                    viewModel.fetchJobs(isLoadMore = true)
                                }
                            }
                        }
                    }
                } else {
                    CustomText(text = "No jobs found in database.")
                }
            }

            else -> {}
        }

    }


}
