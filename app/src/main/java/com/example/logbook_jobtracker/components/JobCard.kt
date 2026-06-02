package com.example.logbook_jobtracker.components

import android.graphics.drawable.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.logbook_jobtracker.ui.theme.TextCompany
import com.example.logbook_jobtracker.ui.theme.TextDate
import com.example.logbook_jobtracker.ui.theme.TextDescription
import com.example.logbook_jobtracker.ui.theme.TextTitle
import com.example.logbook_jobtracker.viewModel.JobStatus

@Composable
fun JobCard(
    modifier: Modifier = Modifier,
    jobTitle: String,
    companyName: String,
    description: String,
    statusText: String,
    dateString: String,
    onDeletePress: () -> Unit,
    onEditPress: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 300.dp) // Optional: You can remove this to let the card grow naturally
            .background(color = Color.White, shape = RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                color = Color(0xFFE5E5EA), // Light gray border
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp),
        // This automatically adds space between the title, company, description, and date
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Row: Title and Status Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top, // Align to top in case title goes to 2 lines
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // The weight(1f) makes the title take up available space without pushing the badge off screen
            CustomText(
                text = jobTitle,
                maxLines = 2,
                color = TextTitle,
                fontWeight = fontWeights.Bold,
                fontSize = fontSizes.L,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp) // Keeps title from touching the badge
            )
            val backColor = when (statusText) {
                "Pending" -> Color(0xFFFEF7E0)
                "Applied" -> Color(0xFFE3F2FD)
                "Interviewing" -> Color(0xFFE8F5E9)
                "Rejected" -> Color(0xFFFFEBEE)
                else -> Color(0xFFF4F4F4)
            }

            val contentColor = when (statusText) {
                "Pending" -> Color(0xFFB06000)
                "Applied" -> Color(0xFF1976D2)
                "Interviewing" -> Color(0xFF2E7D32)
                "Rejected" -> Color(0xFFC62828)
                else -> Color(0xFF616161)
            }

            // The Status Badge
            Box(
                modifier = Modifier
                    .background(
                        color = backColor,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                CustomText(
                    text = statusText,
                    color = contentColor,
                    fontSize = fontSizes.S,
                    fontWeight = fontWeights.Bold
                )
            }
        }

        CustomText(
            text = companyName,
            maxLines = 1,
            color = TextCompany,
            fontSize = fontSizes.S,
            fontWeight = fontWeights.Medium
        )

        CustomText(
            text = description,
            maxLines = 3,
            color = TextDescription,
            fontSize = fontSizes.S,
            fontWeight = fontWeights.Normal
        )

        // Pushing the date slightly further down
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomText(
                text = dateString,
                maxLines = 1,
                color = TextDate,
                modifier = Modifier.padding(top = 4.dp),
                fontSize = fontSizes.S,
                fontWeight = fontWeights.Normal
            )
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit icon",
                    tint = Color.White,
                    modifier = Modifier
//                        .padding(6.dp) // Less outer spacing
                        .clip(RoundedCornerShape(8.dp)) // Slightly smaller corners to match the smaller size
                        .background(Color.Gray.copy(alpha = 0.4f))
                        .clickable {

                            onEditPress()
                        }
                        .padding(8.dp) // Reduced inner padding (shrinks the background)
                        .size(18.dp) // Reduced icon size (standard is 24.dp, 18.dp is noticeably smaller)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete icon",
                    tint = Color.White,
                    modifier = Modifier
//                        .padding(6.dp) // Less outer spacing
                        .clip(RoundedCornerShape(8.dp)) // Slightly smaller corners to match the smaller size
                        .background(Color.Red.copy(alpha = 0.4f))
                        .clickable {
                            onDeletePress()
                        }
                        .padding(8.dp) // Reduced inner padding (shrinks the background)
                        .size(18.dp) // Reduced icon size (standard is 24.dp, 18.dp is noticeably smaller)
                )
            }

        }
    }
}

@Composable
@Preview(showBackground = true)
fun JobCardPreview() {
    JobCard(
        jobTitle = "Software Developer",
        companyName = "Tech Corp",
        description = "Lorem ipsum dolor sit amet...",
        statusText = "Pending",
        dateString = "12-10-2026",
        onDeletePress = {},
        onEditPress = {}
    )
}