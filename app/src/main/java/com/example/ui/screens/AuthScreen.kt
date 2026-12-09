package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AuthMode
import com.example.model.SimulatedSmsToast
import com.example.ui.components.VibnessLogoMark
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    authMode: AuthMode,
    isBusy: Boolean,
    authError: String?,
    simulatedSmsToast: SimulatedSmsToast?,
    onSwitchAuthMode: (AuthMode) -> Unit,
    onDismissSmsToast: () -> Unit,
    onSendOtpForRegister: (phone: String) -> Unit,
    onSendOtpForReset: (phone: String) -> Unit,
    onRegister: (
        fullName: String,
        username: String,
        phone: String,
        otp: String,
        password: String,
        confirmPassword: String
    ) -> Unit,
    onLogin: (phone: String, password: String) -> Unit,
    onUpdatePassword: (
        phone: String,
        otp: String,
        newPassword: String,
        confirmNewPassword: String
    ) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1F111A), ObsidianVoid)
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            VibnessLogoMark(size = 62.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Vibness",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Connect, share & vibe",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = RoundedCornerShape(24.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (authError != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = RoseError.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoseError,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (authMode != AuthMode.FORGOT_PASSWORD) {
                        val selectedTab = if (authMode == AuthMode.LOGIN) 0 else 1
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = SlateSurface,
                            contentColor = AuroraCyan,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = AuroraCyan
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { onSwitchAuthMode(AuthMode.LOGIN) },
                                text = {
                                    Text(
                                        "Log In",
                                        color = if (selectedTab == 0) TextPrimary else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier.testTag("auth_tab_login")
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { onSwitchAuthMode(AuthMode.REGISTER) },
                                text = {
                                    Text(
                                        "Register",
                                        color = if (selectedTab == 1) TextPrimary else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier.testTag("auth_tab_register")
                            )
                        }
                    }

                    when (authMode) {
                        AuthMode.LOGIN -> LoginPhonePanel(
                            isBusy = isBusy,
                            onLogin = onLogin,
                            onForgotPasswordClick = { onSwitchAuthMode(AuthMode.FORGOT_PASSWORD) }
                        )
                        AuthMode.REGISTER -> RegisterPhonePanel(
                            isBusy = isBusy,
                            onSendOtp = onSendOtpForRegister,
                            onRegister = onRegister
                        )
                        AuthMode.FORGOT_PASSWORD -> ForgotPasswordPanel(
                            isBusy = isBusy,
                            onSendOtp = onSendOtpForReset,
                            onUpdatePassword = onUpdatePassword,
                            onBackToLogin = { onSwitchAuthMode(AuthMode.LOGIN) }
                        )
                    }
                }
            }
        }

        // Simulated SMS OTP Popup at top of screen
        AnimatedVisibility(
            visible = simulatedSmsToast != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            simulatedSmsToast?.let { sms ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .testTag("simulated_sms_toast"),
                    shape = RoundedCornerShape(18.dp),
                    color = SlateElevated,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.5.dp, OceanCobalt)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(OceanCobalt.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Sms, contentDescription = null, tint = OceanCobalt)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMS OTP • ${sms.purpose}",
                                style = MaterialTheme.typography.labelLarge,
                                color = OceanCobalt,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "To ${sms.phoneNumber}: Your Vibness OTP is ${sms.otpCode}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = onDismissSmsToast) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss SMS", tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginPhonePanel(
    isBusy: Boolean,
    onLogin: (phone: String, password: String) -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 13) phone = it },
            label = { Text("Phone Number") },
            placeholder = { Text("01XXXXXXXXX", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = AuroraCyan) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_phone_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onForgotPasswordClick,
                modifier = Modifier.testTag("forgot_password_link")
            ) {
                Text("Forgot Password?", color = OceanCobalt, fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = { onLogin(phone, password) },
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuroraCyan,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
            } else {
                Text("Log In", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RegisterPhonePanel(
    isBusy: Boolean,
    onSendOtp: (phone: String) -> Unit,
    onRegister: (
        fullName: String,
        username: String,
        phone: String,
        otp: String,
        password: String,
        confirmPassword: String
    ) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            placeholder = { Text("e.g. Rafiq Hasan", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = AuroraCyan) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_fullname_input")
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("@username") },
            placeholder = { Text("e.g. @rafiq.creates", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = AuroraCyan) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_username_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 13) phone = it },
                label = { Text("Phone Number") },
                placeholder = { Text("01XXXXXXXXX", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = AuroraCyan) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = authTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("register_phone_input")
            )

            OutlinedButton(
                onClick = { onSendOtp(phone) },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OceanCobalt),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("register_send_otp_button")
            ) {
                Text("Send OTP", color = OceanCobalt, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = otp,
            onValueChange = { if (it.length <= 6) otp = it },
            label = { Text("OTP Code") },
            placeholder = { Text("6-digit SMS code", color = TextMuted) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_otp_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_password_input")
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_confirm_password_input")
        )

        Button(
            onClick = {
                onRegister(fullName, username, phone, otp, password, confirmPassword)
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuroraCyan,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("register_submit_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
            } else {
                Text("Create Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ForgotPasswordPanel(
    isBusy: Boolean,
    onSendOtp: (phone: String) -> Unit,
    onUpdatePassword: (
        phone: String,
        otp: String,
        newPassword: String,
        confirmNewPassword: String
    ) -> Unit,
    onBackToLogin: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Reset Password",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Enter your phone number to receive a 6-digit recovery OTP.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 13) phone = it },
                label = { Text("Phone Number") },
                placeholder = { Text("01XXXXXXXXX", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = AuroraCyan) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = authTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("forgot_phone_input")
            )
            OutlinedButton(
                onClick = { onSendOtp(phone) },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OceanCobalt),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("forgot_send_otp_button")
            ) {
                Text("Send OTP", color = OceanCobalt, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = otp,
            onValueChange = { if (it.length <= 6) otp = it },
            label = { Text("OTP Code") },
            placeholder = { Text("6-digit SMS code", color = TextMuted) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forgot_otp_input")
        )

        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forgot_new_password_input")
        )

        OutlinedTextField(
            value = confirmNewPassword,
            onValueChange = { confirmNewPassword = it },
            label = { Text("Confirm New Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forgot_confirm_password_input")
        )

        Button(
            onClick = { onUpdatePassword(phone, otp, newPassword, confirmNewPassword) },
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonDeep,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("update_password_button")
        ) {
            Text("Update Password", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Back to Log In", color = OceanCobalt)
        }
    }
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuroraCyan,
    unfocusedBorderColor = SlateBorder,
    focusedContainerColor = SlateSurface,
    unfocusedContainerColor = SlateSurface,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
