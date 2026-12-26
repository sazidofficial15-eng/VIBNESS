package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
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
    isRegisterOtpVerified: Boolean = false,
    onSwitchAuthMode: (AuthMode) -> Unit,
    onDismissSmsToast: () -> Unit,
    onSetAuthError: (String) -> Unit = {},
    onClearAuthError: () -> Unit = {},
    onSendOtpForRegister: (phone: String) -> Unit,
    onVerifyRegisterOtp: (phone: String, otp: String, onVerified: () -> Unit) -> Unit = { _, _, cb -> cb() },
    onResetRegisterOtp: () -> Unit = {},
    onSendOtpForReset: (phone: String) -> Unit,
    onRegister: (
        fullName: String,
        username: String,
        phone: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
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
                    colors = listOf(Color(0xFFE7F3FF), ObsidianVoid)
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
                            isOtpVerified = isRegisterOtpVerified,
                            onSetError = onSetAuthError,
                            onClearError = onClearAuthError,
                            onSendOtp = onSendOtpForRegister,
                            onVerifyOtp = onVerifyRegisterOtp,
                            onResetOtp = onResetRegisterOtp,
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
    isOtpVerified: Boolean,
    onSetError: (String) -> Unit,
    onClearError: () -> Unit,
    onSendOtp: (phone: String) -> Unit,
    onVerifyOtp: (phone: String, otp: String, onVerified: () -> Unit) -> Unit,
    onResetOtp: () -> Unit,
    onRegister: (
        fullName: String,
        username: String,
        phone: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        otp: String,
        password: String,
        confirmPassword: String
    ) -> Unit
) {
    val totalSteps = 7
    var step by remember { mutableIntStateOf(1) }

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var dateOfBirth by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var hometown by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Bangladesh") }
    var email by remember { mutableStateOf("") }

    BackHandler(enabled = step > 1) {
        onClearError()
        step -= 1
    }

    val stepTitle = when (step) {
        1 -> "What's your name?"
        2 -> "Verify your phone number"
        3 -> "Create a password"
        4 -> "What's your gender?"
        5 -> "When's your birthday?"
        6 -> "Where are you from?"
        else -> "Add your email address"
    }
    val stepSubtitle = when (step) {
        1 -> "Enter your full name and choose a unique @username."
        2 -> "We'll send a 6-digit OTP to confirm your phone."
        3 -> "Use at least 6 characters to keep your account safe."
        4 -> "You can keep this private inside Settings anytime."
        5 -> "Your birthday is strictly private and never shown publicly."
        6 -> "Tell us your city, hometown & country (kept private)."
        else -> "Almost done! All personal info stays strictly private & secure."
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Progress Header
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step $step of $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    color = AuroraCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("register_step_label")
                )
                Text(
                    text = "${(step * 100) / totalSteps}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
            LinearProgressIndicator(
                progress = { step.toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = AuroraCyan,
                trackColor = SlateBorder
            )
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 3 } + fadeOut())
                }
            },
            label = "register_wizard_step"
        ) { currentStep ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stepTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stepSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                when (currentStep) {
                    1 -> {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; onClearError() },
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
                            onValueChange = { username = it; onClearError() },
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
                    }

                    2 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = {
                                    if (it.length <= 13) {
                                        phone = it
                                        onResetOtp()
                                        onClearError()
                                    }
                                },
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
                            onValueChange = {
                                if (it.length <= 6) {
                                    otp = it
                                    if (isOtpVerified) onResetOtp()
                                    onClearError()
                                }
                            },
                            label = { Text("6-Digit OTP Code") },
                            placeholder = { Text("Enter SMS code", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.Sms, contentDescription = null, tint = AuroraCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_otp_input")
                        )

                        if (isOtpVerified) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Phone OTP verified! Tap Next to continue.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; onClearError() },
                            label = { Text("Password") },
                            placeholder = { Text("Minimum 6 characters", color = TextMuted) },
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
                            onValueChange = { confirmPassword = it; onClearError() },
                            label = { Text("Confirm Password") },
                            placeholder = { Text("Re-enter password", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AuroraCyan) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_confirm_password_input")
                        )
                    }

                    4 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Male", "Female", "Custom").forEach { option ->
                                val selected = gender == option
                                Surface(
                                    onClick = { gender = option; onClearError() },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) IceBlueTint else SlateSurface,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) AuroraCyan else SlateBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("register_gender_${option.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) AuroraCyan else TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = AuroraCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    5 -> {
                        OutlinedTextField(
                            value = dateOfBirth,
                            onValueChange = { dateOfBirth = it; onClearError() },
                            label = { Text("Date of Birth") },
                            placeholder = { Text("DD/MM/YYYY", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AuroraCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_dob_input")
                        )
                    }

                    6 -> {
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it; onClearError() },
                            label = { Text("Current City") },
                            placeholder = { Text("e.g. Dhaka", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null, tint = AuroraCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_city_input")
                        )

                        OutlinedTextField(
                            value = hometown,
                            onValueChange = { hometown = it; onClearError() },
                            label = { Text("Hometown") },
                            placeholder = { Text("e.g. Chattogram", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = AuroraCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_hometown_input")
                        )

                        OutlinedTextField(
                            value = country,
                            onValueChange = { country = it; onClearError() },
                            label = { Text("Country") },
                            placeholder = { Text("e.g. Bangladesh", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null, tint = AuroraCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_country_input")
                        )
                    }

                    else -> {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; onClearError() },
                            label = { Text("Email Address") },
                            placeholder = { Text("you@example.com", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = AuroraCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_email_input")
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = IceBlueTint,
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = OceanCobalt,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Your phone, email, birthday, gender & location are strictly private and never visible to others. Finish your bio, photo & cover after signup to auto-unlock the Blue Verified Badge!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OceanCobalt
                                )
                            }
                        }
                    }
                }
            }
        }

        // Back / Next Navigation Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 1) {
                OutlinedButton(
                    onClick = {
                        onClearError()
                        step -= 1
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(52.dp)
                        .testTag("register_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Back", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    onClearError()
                    when (step) {
                        1 -> {
                            val cleanHandle = username.trim().replace(" ", "").removePrefix("@")
                            when {
                                fullName.trim().isEmpty() -> onSetError("Please enter your full name.")
                                cleanHandle.length < 3 -> onSetError("Choose a valid @username (at least 3 characters).")
                                else -> step = 2
                            }
                        }
                        2 -> {
                            if (isOtpVerified) {
                                step = 3
                            } else {
                                onVerifyOtp(phone, otp) {
                                    step = 3
                                }
                            }
                        }
                        3 -> {
                            when {
                                password.length < 6 -> onSetError("Password must be at least 6 characters.")
                                password != confirmPassword -> onSetError("Passwords do not match.")
                                else -> step = 4
                            }
                        }
                        4 -> {
                            if (gender.isBlank()) onSetError("Please select your gender.") else step = 5
                        }
                        5 -> {
                            if (dateOfBirth.trim().length < 6) {
                                onSetError("Please enter your Date of Birth (DD/MM/YYYY).")
                            } else {
                                step = 6
                            }
                        }
                        6 -> {
                            when {
                                city.trim().isEmpty() -> onSetError("Please enter your current city.")
                                country.trim().isEmpty() -> onSetError("Please enter your country.")
                                else -> step = 7
                            }
                        }
                        else -> {
                            onRegister(
                                fullName,
                                username,
                                phone,
                                email,
                                dateOfBirth,
                                gender,
                                city,
                                hometown,
                                country,
                                otp,
                                password,
                                confirmPassword
                            )
                        }
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(if (step > 1) 0.58f else 1f)
                    .height(52.dp)
                    .testTag(if (step == totalSteps) "register_submit_button" else "register_next_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
                } else if (step == totalSteps) {
                    Text("Create Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                } else if (step == 2 && !isOtpVerified) {
                    Text("Confirm OTP & Next", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                } else {
                    Text("Next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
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
