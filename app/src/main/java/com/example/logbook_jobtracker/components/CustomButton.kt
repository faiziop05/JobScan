package com.example.logbook_jobtracker.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ButtonTypes {
    SmallText,
    SmallTextOutline,
    SmallIcon,
    SmallOutlineIcon,
    FullText,
    FullTextOutline,
    FullWithTextAndIcon,
    FullWithTextAndIconOutline
}

@Composable
fun CustomButton(
    buttonType: ButtonTypes,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    disabled: Boolean = false,
    marginStart: Dp = 0.dp,
    marginBottom: Dp = 0.dp,
    marginEnd: Dp = 0.dp,
    marginTop: Dp = 0.dp,
    isLoading: Boolean = false

) {
    val isOutlineButton = when (buttonType) {
        ButtonTypes.FullTextOutline,
        ButtonTypes.FullWithTextAndIconOutline,
        ButtonTypes.SmallOutlineIcon,
        ButtonTypes.SmallTextOutline -> true

        else -> false
    }

    val isSmallButton = when (buttonType) {
        ButtonTypes.SmallIcon,
        ButtonTypes.SmallText,
        ButtonTypes.SmallTextOutline,
        ButtonTypes.SmallOutlineIcon -> true

        else -> false
    }
    Button(

        onClick = onClick, modifier = modifier
            .then(if (isSmallButton) Modifier.wrapContentSize() else Modifier.fillMaxWidth())
            .padding(
                start = marginStart,
                top = marginTop,
                end = marginEnd,
                bottom = marginBottom
            )
            .height(55.dp)
            .border(
                width = if (isOutlineButton) 1.dp else 0.dp,
                color = if (isOutlineButton) Color.LightGray else Color.Transparent,
                shape = RoundedCornerShape(50)
            )
            .background(Color.Transparent),
        enabled = !disabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOutlineButton) {
                Color.Transparent
            } else {
                Color.Black
            },
            disabledContainerColor = Color.DarkGray,
        )
    ) {

        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Image(
                    imageVector = icon,
                    contentDescription = "Icon Image",
                    modifier = Modifier.size(24.dp)
                )

            }
            if (text != null) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = if (isOutlineButton) Color.Black else Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    CustomText(
                        text = text,
                        fontWeight = fontWeights.Bold,
                        color = if (isOutlineButton) Color.Black else Color.White,
                        marginStart = if (icon != null) 10.dp else 0.dp
                    )
                }
            }
        }
    }


}


@Composable
@Preview(showBackground = true)
fun CustomButtonPreview() {
    // A Column lets us stack multiple buttons in the preview to test them out!
    Column(modifier = Modifier.padding(16.dp)) {

        // 1. Previewing a full-width text button
        CustomButton(
            buttonType = ButtonTypes.FullText,
            text = "Login",
            onClick = { },
            isLoading = true
        )

        // Adding a little space between them
        Spacer(modifier = Modifier.height(16.dp))

        // 2. Previewing a small outline button
        CustomButton(
            buttonType = ButtonTypes.FullTextOutline,
            onClick = { },
            text = "Login",
        )
        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(
            buttonType = ButtonTypes.FullWithTextAndIconOutline,
            icon = Icons.Default.AddAPhoto, // (Make sure to import this!)
            onClick = { },
            text = "Login",
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(
            buttonType = ButtonTypes.SmallText,
            text = "Login",
            onClick = { },
        )

        // Adding a little space between them
        Spacer(modifier = Modifier.height(16.dp))

        // 2. Previewing a small outline button
        CustomButton(
            buttonType = ButtonTypes.SmallTextOutline,
            onClick = { },
            text = "Login",
        )
        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(
            buttonType = ButtonTypes.SmallIcon,
            icon = Icons.Default.AddAPhoto, // (Make sure to import this!)
            onClick = { },
            text = "Login",
        )
        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(
            buttonType = ButtonTypes.SmallOutlineIcon,
            icon = Icons.Default.AddAPhoto, // (Make sure to import this!)
            onClick = { },
        )
    }
}