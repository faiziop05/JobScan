package com.example.logbook_jobtracker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.logbook_jobtracker.ui.theme.TextCompany
import com.example.logbook_jobtracker.ui.theme.TextDate
import com.example.logbook_jobtracker.ui.theme.TextDescription
import com.example.logbook_jobtracker.ui.theme.TextTitle

@Composable
fun JobCard(
    modifier: Modifier = Modifier,
    jobTitle: String,
    companyName: String,
    description: String,
    statusText: String,
    dateString: String,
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

            // The Status Badge
            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFFFEF7E0), // Soft yellow background
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                CustomText(
                    text = statusText,
                    color = Color(0xFFB06000), // Dark orange text
                    fontSize = fontSizes.S
                    // If you have a small font size in your fontSizes, use it here!
                )
            }
        }

        CustomText(
            text = companyName,
            maxLines = 1,
            color = TextCompany,
            fontSize = fontSizes.S

        )

        CustomText(
            text = description,
            maxLines = 3,
            color = TextDescription,
            fontSize = fontSizes.S

        )

        // Pushing the date slightly further down
        CustomText(
            text = dateString,
            maxLines = 1,
            color = TextDate,
            modifier = Modifier.padding(top = 4.dp),
            fontSize = fontSizes.S

        )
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
        dateString = "12-10-2026"
    )
}