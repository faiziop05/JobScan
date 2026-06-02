package com.example.logbook_jobtracker.screens

import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
import com.example.logbook_jobtracker.navigation.Home
import com.example.logbook_jobtracker.navigation.Login
import com.example.logbook_jobtracker.sealedclasses.UiState
import com.example.logbook_jobtracker.viewModel.SignUpViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlin.jvm.java

@Composable
fun Signup(
    viewModel: SignUpViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val webClientId = stringResource(R.string.web_client_id)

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
        } catch (e: Exception) {
            // optional: send error to VM
        }
    }

    val emailState = viewModel.SignUpWithEmailState
    val googleState = viewModel.SignUpWithGoogleState

    val errorMessage =
        (emailState as? UiState.Error)?.message
            ?: (googleState as? UiState.Error)?.message

    val successEmail =
        (emailState as? UiState.Success)?.data?.email
            ?: (googleState as? UiState.Success)?.data?.email
    LaunchedEffect(successEmail) {
        if (successEmail != null) {
            val userPreference = com.example.logbook_jobtracker.utils.UserPreferences(context)
            userPreference.saveLoginStatus(true)
            navController.navigate(route = Home) {
                popUpTo(0) { inclusive = true }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
            CustomText("Welcome!", color=Color.Black, fontSize = fontSizes.XL, fontWeight = fontWeights.Bold)
            CustomText("Create an account", color=Color.Black, fontSize = fontSizes.XL, fontWeight = fontWeights.Bold)
        }

        CustomTextInput(
            value = viewModel.fullName,
            onValueChange = viewModel::setUserFullName,
            placeholder = "Enter Full Name",
            leftIcon = Icons.Default.Person,
            marginBottom = 16.dp
        )

        CustomTextInput(
            value = viewModel.email,
            onValueChange = viewModel::setUserEmail,
            placeholder = "Enter Email",
            leftIcon = Icons.Default.Email,
            marginBottom = 16.dp

        )

        CustomTextInput(
            value = viewModel.password,
            onValueChange = viewModel::setUserPassword,
            placeholder = "Enter Password",
            leftIcon = Icons.Default.Lock,
            rightIcon = if (viewModel.showPassword)
                Icons.Default.VisibilityOff else Icons.Default.Visibility,
            onRightIconClick = viewModel::setUserShowPassword,
            visualTransformation =
                if (viewModel.showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            marginBottom = 16.dp

        )

        CustomTextInput(
            value = viewModel.confirmPassword,
            onValueChange = viewModel::setUserConfirmPassword,
            placeholder = "Confirm Password",
            leftIcon = Icons.Default.Lock,
            rightIcon = if (viewModel.showConfirmPassword)
                Icons.Default.VisibilityOff else Icons.Default.Visibility,
            onRightIconClick = viewModel::setUserShowConfirmPassword,
            visualTransformation =
                if (viewModel.showConfirmPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            marginBottom = 16.dp

        )

        // ERROR
        errorMessage?.let {
            CustomText(
                text = it,
                color = Color.Red
            )
        }

        // SUCCESS
        successEmail?.let {
            CustomText(
                text = it,
                color = Color.Green
            )
        }

        CustomButton(
            onClick = { viewModel.onSignUpClick() },
            buttonType = ButtonTypes.FullText,
            text = "Create Account",
            disabled = emailState is UiState.Loading,
            isLoading = emailState is UiState.Loading,
            marginTop = 16.dp
        )

        Spacer(Modifier.height(26.dp))

        CustomText("Or Continue With", fontWeight = fontWeights.Light)

        Spacer(Modifier.height(26.dp))

        CustomButton(
            onClick = {
                val intent = googleSignInClient.signInIntent
                launcher.launch(intent)
            },
            disabled = googleState is UiState.Loading,
            isLoading = googleState is UiState.Loading,
            buttonType = ButtonTypes.FullWithTextAndIconOutline,
            icon = ImageVector.vectorResource(R.drawable.ic_google_logo),
            text = "Continue with Google"
        )

        Spacer(Modifier.height(26.dp))

        TextButton(onClick = {
            navController.popBackStack()
        }, modifier = Modifier.fillMaxWidth()) {
            CustomText("Already have an account? Login")
        }
    }
}
@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun SignupPreview() {

    val viewModel = SignUpViewModel()
    val navController= rememberNavController()

    Signup(viewModel = viewModel,navController=navController)
}