package com.example.logbook_jobtracker.screens

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.logbook_jobtracker.R
import com.example.logbook_jobtracker.components.ButtonTypes
import com.example.logbook_jobtracker.components.CustomButton
import com.example.logbook_jobtracker.components.CustomText
import com.example.logbook_jobtracker.components.CustomTextInput
import com.example.logbook_jobtracker.components.fontSizes
import com.example.logbook_jobtracker.components.fontWeights
import com.example.logbook_jobtracker.navigation.Signup
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.example.logbook_jobtracker.utils.UserPreferences
import com.example.logbook_jobtracker.viewModel.LoginViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException


@Composable
fun Login(viewModel: LoginViewModel, navController: NavController) {
    val context = LocalContext.current
    val webClientId = stringResource(R.string.web_client_id)
    rememberCoroutineScope()
    val userPreference = remember { UserPreferences(context) }
    val googleSignInClient = remember(webClientId) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        GoogleSignIn.getClient(context, options)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

        try {
            val account = task.getResult(ApiException::class.java)
            account.idToken?.let {
                viewModel.signInWithGoogle(it)
            }
        } catch (e: ApiException) {
            Log.e("LoginScreen", "Google Sign-in Error: Code ${e.statusCode}, Message: ${e.message}")
            viewModel.setGoogleError("Google Error: ${e.statusCode} (check SHA-1/Client ID)")
        } catch (e: Exception) {
            Log.e("LoginScreen", "Other error: ${e.message}", e)
            viewModel.setGoogleError("Unexpected error: ${e.message}")
        }
    }


    val errors = (viewModel.signInWithGoogleState as? UiState.Error)?.message
        ?: (viewModel.signInWithEmailState as? UiState.Error)?.message

    val success = viewModel.signInWithGoogleState as? UiState.Success
        ?: viewModel.signInWithEmailState as? UiState.Success

    val isSignInWithGoogleLoading = viewModel.signInWithGoogleState is UiState.Loading
    val isSignInWithEmailLoading = viewModel.signInWithEmailState is UiState.Loading

    LaunchedEffect(success) {
        if (success != null) {
            userPreference.saveLoginStatus(true)
            navController.navigate(com.example.logbook_jobtracker.navigation.Home) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.padding(bottom = 30.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            CustomText(
                text = "Welcome back! Glad",
                color = Color.Black,
                fontSize = fontSizes.XL,
                fontWeight = fontWeights.Bold,
                marginBottom = 5.dp
            )

            CustomText(
                text = "to see you again",
                color = Color.Black,
                fontSize = fontSizes.XL,
                fontWeight = fontWeights.Bold
            )

        }
        Column(
            modifier = Modifier, horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CustomTextInput(
                value = viewModel.email,
                onValueChange = { viewModel.onEmailChange(it) },
                placeholder = "Enter Email",
                modifier = Modifier,
                marginBottom = 16.dp,
                leftIcon = Icons.Default.Email
            )
            CustomTextInput(
                value = viewModel.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                placeholder = "Enter Password",
                modifier = Modifier,
                leftIcon = Icons.Default.Lock,
                rightIcon = if (viewModel.showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                onRightIconClick = { viewModel.toggleShowPassword() },
                visualTransformation = if (viewModel.showPassword) VisualTransformation.None else PasswordVisualTransformation()
            )
            TextButton(
                onClick = {}, modifier = Modifier
                    .align(Alignment.End)
                    .padding(0.dp)
            ) {
                CustomText(
                    text = "Forgot password?",
                    fontSize = fontSizes.S,
                    color = Color.Black,
                    fontWeight = fontWeights.Medium,
                    marginTop = 0.dp
                )
            }

            errors?.let {
                Text(
                    text = it,
                    color = Color.Red
                )
            }


            CustomButton(
                text = "Login",
                buttonType = ButtonTypes.FullText,
                isLoading = isSignInWithEmailLoading,
                disabled = isSignInWithEmailLoading,
                onClick = { viewModel.onLoginPress() })
            Spacer(modifier = Modifier.height(26.dp))
            CustomText(
                text = "Or Register With",
                fontSize = fontSizes.S,
                fontWeight = fontWeights.Light
            )
            Spacer(modifier = Modifier.height(26.dp))
            CustomButton(
                text = "Continue with Google",
                isLoading = isSignInWithGoogleLoading,
                disabled = isSignInWithGoogleLoading,
                buttonType = ButtonTypes.FullWithTextAndIconOutline,
                onClick = {
                    val intent = googleSignInClient.signInIntent
                    launcher.launch(intent)
                },
                icon = ImageVector.vectorResource(id = R.drawable.ic_google_logo)
            )
            Spacer(modifier = Modifier.height(26.dp))
            TextButton(
                onClick = {
                    navController.navigate(Signup)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                CustomText(
                    text = "Don't have an account? Register Now",
                    fontSize = fontSizes.S,
                    color = Color.Black,
                    fontWeight = fontWeights.Medium,
                    marginTop = 0.dp
                )
            }
        }

    }

}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    val viewModel = LoginViewModel()
    val navController = rememberNavController()
    Login(viewModel = viewModel, navController = navController)
}