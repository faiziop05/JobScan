package com.example.logbook_jobtracker.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    marginStart: Dp = 0.dp,
    marginBottom: Dp = 0.dp,
    marginEnd: Dp = 0.dp,
    marginTop: Dp = 0.dp,
    multiline: Boolean = false, // <-- Kept exactly as you had it!
    leftIcon: ImageVector? = null,
    rightIcon: ImageVector? = null,
    onRightIconClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    disabled: Boolean= false,


    ) {

    BasicTextField(
        singleLine = !multiline, // Automatically handles multiline based on your boolean
        value = value,
        onValueChange = onValueChange,
        enabled = !disabled,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        modifier = modifier
            .padding(
                start = marginStart,
                top = marginTop,
                end = marginEnd,
                bottom = marginBottom
            )
            .fillMaxWidth()
            .height(55.dp)
            .background(Color.Transparent, shape = RoundedCornerShape(12.dp))
            .border(

                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = if (multiline) 16.dp else 0.dp),

        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 16.sp
        ),

        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxSize(),
                // Aligns icons to the top if multiline, otherwise centers them
                verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically
            ) {
                if (leftIcon != null) {
                    Icon(
                        imageVector = leftIcon,
                        contentDescription = "Left icon",
                        tint = Color.Gray,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, color = Color.Gray, fontSize = 16.sp)
                    }
                    innerTextField()
                }

                if (rightIcon != null) {
                    Icon(
                        imageVector = rightIcon,
                        contentDescription = "Right icon",
                        tint = Color.Gray,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .clickable { onRightIconClick?.invoke() }
                    )
                }
            }
        }
    )
}

@Composable
@Preview(showBackground = true)
fun CustomTextInputPreview() {
    Column(modifier = Modifier.padding(16.dp)) {
        CustomTextInput(
            value = "",
            onValueChange = {},
            placeholder = "Email Address",
            leftIcon = Icons.Default.Email, // Testing the left icon!
            marginBottom = 16.dp
        )

        CustomTextInput(
            value = "mysecretpassword",
            onValueChange = {},
            placeholder = "Password",
            leftIcon = Icons.Default.Lock,
            rightIcon = Icons.Default.RemoveRedEye // Testing the right icon!
        )
    }
}