package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.UserAccount
import com.example.model.VIBNESS_APK_DOWNLOAD_URL
import com.example.model.computeProfileCompletion
import com.example.ui.theme.AuroraCyan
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
import com.example.ui.theme.VerifiedBlue

@Composable
fun SettingsScreen(
    user: UserAccount,
    onBack: () -> Unit,
    onTogglePrivacy: (Boolean) -> Unit,
    onToggleAutoEngagement: (Boolean) -> Unit = {},
    onChangePassword: (
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onOpenEditProfile: () -> Unit,
    onLogout: () -> Unit
) {
    BackHandler(onBack = onBack)

    val uriHandler = LocalUriHandler.current
    val completion = remember(user) { computeProfileCompletion(user) }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var passwordMessage by remember { mutableStateOf<String?>(null) }
    var passwordSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("settings_screen")
    ) {
        // Top App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SlateSurface,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Settings & Privacy",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${user.fullName} • ${user.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Account Privacy (Public / Private)
            SettingsSectionCard(
                title = "Account Privacy",
                icon = if (user.isPrivateAccount) Icons.Filled.Lock else Icons.Filled.Public,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = if (user.isPrivateAccount) "Private Account" else "Public Account",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (user.isPrivateAccount) {
                                "Only approved followers can see your posts. Personal details are always hidden."
                            } else {
                                "Anyone on Vibness can see your posts & reels. Personal info stays strictly private."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = user.isPrivateAccount,
                        onCheckedChange = onTogglePrivacy,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AuroraCyan,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SlateBorder
                        ),
                        modifier = Modifier.testTag("settings_privacy_switch")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IceBlueTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = OceanCobalt,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Phone, email, DOB, gender & location are always kept strictly private.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 2. Change Password
            SettingsSectionCard(
                title = "Password & Security",
                icon = Icons.Filled.Lock,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it; passwordMessage = null },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = settingsTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_current_password_input")
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; passwordMessage = null },
                    label = { Text("New Password") },
                    placeholder = { Text("Minimum 6 characters", color = TextMuted) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = settingsTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_new_password_input")
                )

                OutlinedTextField(
                    value = confirmNewPassword,
                    onValueChange = { confirmNewPassword = it; passwordMessage = null },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = settingsTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_confirm_password_input")
                )

                if (passwordMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (passwordSuccess) EmeraldSuccess.copy(alpha = 0.14f) else RoseError.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (passwordSuccess) EmeraldSuccess.copy(alpha = 0.5f) else RoseError.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = passwordMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (passwordSuccess) EmeraldSuccess else RoseError,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onChangePassword(currentPassword, newPassword, confirmNewPassword) { ok, msg ->
                            passwordSuccess = ok
                            passwordMessage = msg
                            if (ok) {
                                currentPassword = ""
                                newPassword = ""
                                confirmNewPassword = ""
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraCyan,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_save_password_button")
                ) {
                    Text("Change Password", fontWeight = FontWeight.Bold)
                }
            }

            // 3. Private Personal Information (Owner Only)
            SettingsSectionCard(
                title = "Personal Information (Only You)",
                icon = Icons.Filled.Person,
                trailingAction = {
                    OutlinedButton(
                        onClick = {
                            onBack()
                            onOpenEditProfile()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AuroraCyan),
                        modifier = Modifier.testTag("settings_edit_personal_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = AuroraCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = AuroraCyan, fontWeight = FontWeight.Bold)
                    }
                },
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                PrivateInfoRow(Icons.Filled.PhoneAndroid, "Phone Number", user.phoneNumber.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.Email, "Email Address", user.email.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.CalendarToday, "Date of Birth", user.dateOfBirth.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.Person, "Gender", user.gender.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.LocationCity, "City", user.city.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.Home, "Hometown", user.hometown.ifBlank { "Not added" })
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                PrivateInfoRow(Icons.Filled.Public, "Country", user.country.ifBlank { "Not added" })
            }

            // 4. Blue Verified Badge Status
            SettingsSectionCard(
                title = "Blue Verified Badge",
                icon = if (user.isVerified) Icons.Filled.Verified else Icons.Filled.CheckCircle,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (user.isVerified) {
                                "Verified Badge Active"
                            } else {
                                "Profile Setup: ${completion.percent}% Complete"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (user.isVerified) {
                                "Your profile is verified automatically."
                            } else {
                                "Finish ${completion.totalCount - completion.completedCount} more field(s) to auto-unlock."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (!user.isVerified) {
                        Button(
                            onClick = {
                                onBack()
                                onOpenEditProfile()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerifiedBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("settings_complete_profile_button")
                        ) {
                            Text("Complete", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (!user.isVerified) {
                    LinearProgressIndicator(
                        progress = { completion.percent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = VerifiedBlue,
                        trackColor = SlateBorder
                    )
                }
            }

            // 4.5 Auto Engagement (Demo Preview)
            SettingsSectionCard(
                title = "Auto Engagement (Demo)",
                icon = Icons.Filled.TrendingUp,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = if (user.autoEngagementEnabled) "Demo Growth Active" else "Demo Growth Paused",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gradually adds simulated views, occasional likes/comments, and very slow follower growth on your posts for testing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = user.autoEngagementEnabled,
                        onCheckedChange = onToggleAutoEngagement,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldSuccess,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SlateBorder
                        ),
                        modifier = Modifier.testTag("settings_auto_engagement_switch")
                    )
                }
            }

            // 5. App Download & Log Out
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { runCatching { uriHandler.openUri(VIBNESS_APK_DOWNLOAD_URL) } },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraCyan,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_download_apk_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download Vibness App (APK)", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseError.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = RoseError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out", color = RoseError, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(IceBlueTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = AuroraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (trailingAction != null) trailingAction()
            }
            content()
        }
    }
}

@Composable
private fun PrivateInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OceanCobalt,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Private",
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun settingsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuroraCyan,
    unfocusedBorderColor = SlateBorder,
    focusedContainerColor = SlateElevated,
    unfocusedContainerColor = SlateElevated,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
