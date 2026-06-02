package com.example.logbook_jobtracker.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.logbook_jobtracker.components.ButtonTypes
import com.example.logbook_jobtracker.components.CustomButton
import com.example.logbook_jobtracker.components.CustomText
import com.example.logbook_jobtracker.components.CustomTextInput
import com.example.logbook_jobtracker.components.fontSizes
import com.example.logbook_jobtracker.components.fontWeights
import com.example.logbook_jobtracker.navigation.Home
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.example.logbook_jobtracker.viewModel.JobStatus
import com.example.logbook_jobtracker.viewModel.NewJobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewJob(
    navController: NavController,
    viewModel: NewJobViewModel,
    id: String,
) {
    val dateState = rememberDatePickerState(viewModel.selectedDateMillis)

    // This looks at the ID passed down from NavGraph.
    // If NavGraph passes args.id, this becomes TRUE instantly.
    val isEditing = id.isNotEmpty()

    LaunchedEffect(viewModel.addJobUiState) {
        if (viewModel.addJobUiState is UiState.Success) {
            navController.navigate(Home) {
                popUpTo(Home) { inclusive = true }
                launchSingleTop = true
            }
        }
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            CustomText(
                text = if (isEditing) "Edit Job" else "New Job", // Dynamic title
                fontSize = fontSizes.L,
                fontWeight = fontWeights.Bold,
                marginBottom = 10.dp
            )
            CustomTextInput(
                value = viewModel.jobTitle,
                onValueChange = { viewModel.updateJobTitle(it) },
                placeholder = "Enter Job Title",
                marginBottom = 10.dp,
                leftIcon = Icons.Default.Title
            )
            CustomTextInput(
                value = viewModel.companyName,
                onValueChange = { viewModel.updateCompanyName(it) },
                placeholder = "Enter Company Name",
                marginBottom = 10.dp,
                leftIcon = Icons.Default.Business

            )
            CustomTextInput(
                value = viewModel.description,
                onValueChange = { viewModel.updateDescription(it) },
                placeholder = "Enter Job Description",
                marginBottom = 10.dp,
                multiline = true,
                modifier = Modifier.height(200.dp),
                leftIcon = Icons.Default.Description
            )
            CustomTextInput(
                modifier = Modifier.clickable(onClick = { viewModel.updateShowStatusModel(true) }),
                value = viewModel.statusText.name,
                onValueChange = { },
                placeholder = "Select Job Status",
                marginBottom = 10.dp,
                disabled = true,
                leftIcon = Icons.Default.Description
            )
            CustomTextInput(
                modifier = Modifier.clickable(onClick = { viewModel.updateShowModal(true) }),
                value = viewModel.formattedDate,
                onValueChange = { },
                placeholder = "Enter Job Date",
                disabled = true,
                leftIcon = Icons.Default.DateRange
            )
            if (viewModel.addJobUiState is UiState.Error) {
                CustomText(
                    text = (viewModel.addJobUiState as UiState.Error).message,
                    color = Color.Red,
                    marginTop = 16.dp
                )
            }
        }

        item {
            CustomButton(
                buttonType = ButtonTypes.FullText,
                onClick = {
                    if (isEditing) {
                        viewModel.handleUpdateJobClick(id) // Calls the update method with the document ID
                    } else {
                        viewModel.handleAddNewJobClick()
                    }
                },
                text = if (isEditing) "Save Changes" else "Add", // Dynamic text
                isLoading = viewModel.addJobUiState is UiState.Loading,
                disabled = viewModel.addJobUiState is UiState.Loading,
                marginTop = 16.dp
            )

            Spacer(modifier = Modifier.height(10.dp))
            CustomButton(
                buttonType = ButtonTypes.FullTextOutline,
                onClick = { navController.popBackStack() }, // Safely takes the user back to Home
                text = "Cancel",
            )
            
            // Critical Spacer to avoid content being hidden by bottom navigation bar
            Spacer(modifier = Modifier.height(120.dp))
        }
    }

    // --- DIALOGS ---
    if (viewModel.showModal) {
        Dialog(
            onDismissRequest = {
                if (dateState.selectedDateMillis != null) {
                    viewModel.updateSelectedDateMillis(dateState.selectedDateMillis!!)
                }
                viewModel.updateShowModal(false)
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(shape = RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(5.dp)
            ) {
                DatePicker(
                    state = dateState,
                    modifier = Modifier,
                    // The colors parameter controls all the inner parts of the calendar
                    colors = DatePickerDefaults.colors(
                        // The main background of the calendar
                        containerColor = Color.White,
                        // The small "Select date" text at the very top
                        titleContentColor = Color.DarkGray,
                        // The large date text that shows what you clicked
                        headlineContentColor = Color.Black,
                        // The days of the week (S, M, T, W, T, F, S)
                        weekdayContentColor = Color.Gray,
                        // The numbers on the calendar
                        dayContentColor = Color.Black,
                        // The circle background for the day you click
                        selectedDayContainerColor = Color.Black,
                        // The number text inside the clicked circle
                        selectedDayContentColor = Color.White,
                        // The text color for today's current date
                        todayContentColor = Color.Black,
                        // The outline circle around today's current date
                        todayDateBorderColor = Color.Black
                    )
                )
                CustomButton(
                    buttonType = ButtonTypes.SmallText,
                    onClick = {
                        if (dateState.selectedDateMillis != null) {
                            viewModel.updateSelectedDateMillis(dateState.selectedDateMillis!!)
                        }
                        viewModel.updateShowModal(false)
                    },
                    text = "Done",
                    modifier = Modifier.align(Alignment.End),
                    marginBottom = 11.dp,
                    marginEnd = 11.dp,

                    )

            }
        }
    }
    if (viewModel.showStatusModel) {
        Dialog(
            onDismissRequest = {
                viewModel.updateShowStatusModel(false)
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(shape = RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                val optionsList = listOf<JobStatus>(
                    JobStatus.Pending,
                    JobStatus.Applied,
                    JobStatus.Interviewing,
                    JobStatus.Rejected
                )

                optionsList.forEach { item ->
                    CustomButton(
                        text = item.name,
                        onClick = {
                            viewModel.updateStatusText(item)
                            viewModel.updateShowStatusModel(false)
                        },
                        buttonType = ButtonTypes.FullTextOutline
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                CustomButton(
                    buttonType = ButtonTypes.SmallText,
                    onClick = {
                        viewModel.updateShowStatusModel(false)
                    },
                    text = "Cancel",
                    modifier = Modifier.align(Alignment.End),
                    marginBottom = 11.dp,
                    marginEnd = 11.dp,

                    )

            }
        }
    }
}
