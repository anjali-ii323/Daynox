package com.example.daywell.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.CompletedGreen
import com.example.daywell.ui.theme.ErrorMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmCardSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var resetEmailInput by remember { mutableStateOf("") }
    var resetPasswordInput by remember { mutableStateOf("") }
    var resetPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.showForgotPasswordDialog) {
        if (uiState.showForgotPasswordDialog) {
            if (resetEmailInput.isBlank() && uiState.email.isNotBlank()) {
                resetEmailInput = uiState.email
            }
            resetPasswordInput = ""
            resetPasswordVisible = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.authSuccessEvent.collect {
            onAuthSuccess()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = OffWhiteBackground,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CharcoalDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhiteBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark,
                    fontSize = 24.sp
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Log in to resume your daily habit streaks.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CharcoalMuted,
                    fontSize = 13.5.sp
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Email Address Field
            Text(
                text = "Email Address",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = { viewModel.onEmailChange(it) },
                placeholder = { Text("aarav.sharma@gmail.com", color = CharcoalMuted) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = CharcoalDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CharcoalDark,
                    unfocusedTextColor = CharcoalDark,
                    focusedBorderColor = SagePrimary,
                    unfocusedBorderColor = SubtleBorder,
                    cursorColor = SagePrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Password Field
            Text(
                text = "Password",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                placeholder = { Text("Enter your password", color = CharcoalMuted) },
                visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                        Icon(
                            imageVector = if (uiState.isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Toggle password visibility",
                            tint = CharcoalMuted
                        )
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = CharcoalDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CharcoalDark,
                    unfocusedTextColor = CharcoalDark,
                    focusedBorderColor = SagePrimary,
                    unfocusedBorderColor = SubtleBorder,
                    cursorColor = SagePrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Forgot Password Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        resetEmailInput = uiState.email
                        viewModel.openForgotPasswordDialog()
                    }
                ) {
                    Text(
                        text = "Forgot password?",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SagePrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            // Error Message
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ErrorMuted,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Log In Button
            Button(
                onClick = { viewModel.login() },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        text = "Log In",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                )
                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SagePrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.clickable(onClick = onNavigateToRegister)
                )
            }
        }
    }

    // Forgot Password Dialog
    if (uiState.showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeForgotPasswordDialog() },
            containerColor = WarmCardSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Reset Password",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (uiState.resetEmailSent) {
                        Text(
                            text = uiState.resetSuccessMessage
                                ?: "A password reset link has been sent to your email address.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = CompletedGreen)
                        )
                    } else {
                        Text(
                            text = if (uiState.isCloudAuthEnabled) {
                                "Enter your account email to receive a password recovery link."
                            } else {
                                "Enter your registered email and choose a new password for this device."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = resetEmailInput,
                            onValueChange = {
                                resetEmailInput = it
                                viewModel.clearResetError()
                            },
                            placeholder = {
                                Text("aarav.sharma@gmail.com", color = CharcoalMuted)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = CharcoalDark),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = CharcoalDark,
                                unfocusedTextColor = CharcoalDark,
                                focusedBorderColor = SagePrimary,
                                unfocusedBorderColor = SubtleBorder,
                                focusedPlaceholderColor = CharcoalMuted,
                                unfocusedPlaceholderColor = CharcoalMuted,
                                cursorColor = SagePrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!uiState.isCloudAuthEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = resetPasswordInput,
                                onValueChange = {
                                    resetPasswordInput = it
                                    viewModel.clearResetError()
                                },
                                placeholder = {
                                    Text("New password (min 6 chars)", color = CharcoalMuted)
                                },
                                singleLine = true,
                                visualTransformation = if (resetPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { resetPasswordVisible = !resetPasswordVisible }) {
                                        Icon(
                                            imageVector = if (resetPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = "Toggle Password Visibility",
                                            tint = CharcoalMuted
                                        )
                                    }
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = CharcoalDark),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = CharcoalDark,
                                    unfocusedTextColor = CharcoalDark,
                                    focusedBorderColor = SagePrimary,
                                    unfocusedBorderColor = SubtleBorder,
                                    focusedPlaceholderColor = CharcoalMuted,
                                    unfocusedPlaceholderColor = CharcoalMuted,
                                    cursorColor = SagePrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (uiState.resetErrorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.resetErrorMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorMuted)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!uiState.resetEmailSent) {
                    Button(
                        onClick = {
                            viewModel.sendPasswordReset(resetEmailInput, resetPasswordInput)
                        },
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (uiState.isCloudAuthEnabled) "Send Reset Link" else "Update Password",
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { viewModel.closeForgotPasswordDialog() },
                        colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Done", color = Color.White, fontWeight = FontWeight.Medium)
                    }
                }
            },
            dismissButton = {
                if (!uiState.resetEmailSent) {
                    OutlinedButton(
                        onClick = { viewModel.closeForgotPasswordDialog() },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancel", color = CharcoalMuted)
                    }
                }
            }
        )
    }
}
