package com.example.logbook_jobtracker.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class fontSizes(val value: TextUnit) {
    XS(12.sp),
    S(14.sp),
    M(16.sp),   // Usually the standard body text size
    L(20.sp),   // Good for subtitles
    XL(28.sp)   // Good for main headers
}

enum class fontWeights(val value: FontWeight) {
    Light(FontWeight.Light),       // Thinner than normal (Weight 300)
    Normal(FontWeight.Normal),     // Standard text (Weight 400)
    Medium(FontWeight.Medium),     // Slightly thicker (Weight 500)
    SemiBold(FontWeight.SemiBold), // Great for subtitles (Weight 600)
    Bold(FontWeight.Bold)          // Great for main headers (Weight 700)
}
@Composable
fun CustomText(
    text: String?,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    fontSize: fontSizes = fontSizes.M,
    fontWeight: fontWeights = fontWeights.Normal,
    maxLines: Int = 1,
    textAlign: TextAlign? =null,
    textOverflow: TextOverflow = TextOverflow.Clip,
    textDecoration: TextDecoration? =null,
    marginStart: Dp =0.dp,
    marginBottom: Dp =0.dp,
    marginEnd: Dp =0.dp,
    marginTop: Dp =0.dp,
    ) {
    Text(
        maxLines = maxLines,
        text = text ?: "",

        modifier = modifier.padding(
            start = marginStart,
            top = marginTop,
            end = marginEnd,
            bottom = marginBottom
        ),
        textAlign = textAlign,
        textDecoration = textDecoration,
        overflow = textOverflow,
        style = androidx.compose.ui.text.TextStyle(
            color=color,
            fontSize= fontSize.value,
            fontWeight = fontWeight.value,

        )
    )
}

@Composable
@Preview(showBackground = true)
fun CustomTextPreview() {
    CustomText(
        text = "This is text"
    )
}