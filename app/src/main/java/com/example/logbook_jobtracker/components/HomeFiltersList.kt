package com.example.logbook_jobtracker.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun HomeFiltersList(modifier: Modifier = Modifier, selectedFilter: String = "All", onFilterClick:(String)->Unit) {
    var listOfFilters = listOf<String>("All", "By Date", "Today", "This Week", "This Month")
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(listOfFilters.size) { index ->

            val backgroundColor by animateColorAsState(
                if (selectedFilter == listOfFilters[index]) Color.Black else Color.Transparent
            )
            TextButton(
                onClick = {onFilterClick(listOfFilters[index])},
                modifier = modifier.border(
                    width = 1.dp,
                    color = Color.LightGray,
                    shape = RoundedCornerShape(50)
                ).height(45.dp),
                colors = ButtonColors(
                    containerColor = backgroundColor,
                    contentColor = if (selectedFilter == listOfFilters[index]) Color.White else Color.Black,
                    disabledContainerColor = backgroundColor,
                    disabledContentColor = if (selectedFilter == listOfFilters[index]) Color.White else Color.Black,
                )
            ) {
                CustomText(
                    text = listOfFilters[index],
                    color = if (selectedFilter == listOfFilters[index]) Color.White else Color.Black,
                    fontSize = fontSizes.S,
                    fontWeight = if (selectedFilter == listOfFilters[index]) fontWeights.Bold else fontWeights.Normal,
                )
            }
        }
    }
}


@Composable
@Preview(showBackground = true)
fun HomeFiltersListPreview() {
    HomeFiltersList(modifier = Modifier, onFilterClick = {})
}
