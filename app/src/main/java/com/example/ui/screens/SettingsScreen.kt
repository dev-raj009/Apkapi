package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LocalUserSettings
import com.example.data.model.AppSettings
import com.example.ui.components.LocalizedUiStrings
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.DividerCream
import com.example.ui.theme.FavoriteRed
import com.example.ui.theme.GoldenAccent
import com.example.ui.theme.PrimaryCoffee
import com.example.ui.theme.SecondaryText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(
    title: String,
    onBack: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkCoffee,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        ),
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
fun SettingsScreen(
    userName: String,
    userEmail: String,
    localSettings: LocalUserSettings,
    appSettings: AppSettings,
    strings: LocalizedUiStrings,
    onAppearanceChange: (String) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onClearCache: () -> Unit,
    onOpenAbout: () -> Unit,
    onContactUs: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onTerms: () -> Unit,
    onJoinWhatsApp: () -> Unit,
    onJoinTelegram: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showAppearanceDialog) {
        val options = listOf("light" to "Light", "dark" to "Dark", "system" to "System Default")
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            title = { Text(strings.appearanceMode, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    options.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAppearanceChange(key)
                                    showAppearanceDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = localSettings.appearanceMode == key,
                                onClick = {
                                    onAppearanceChange(key)
                                    showAppearanceDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryCoffee)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppearanceDialog = false }) {
                    Text("Close", color = PrimaryCoffee)
                }
            }
        )
    }

    if (showLanguageDialog) {
        val options = listOf("en" to "English", "hi" to "हिन्दी (Hindi)")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.language, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    options.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(key)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = localSettings.language == key,
                                onClick = {
                                    onLanguageChange(key)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryCoffee)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = PrimaryCoffee)
                }
            }
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text(strings.clearCache, fontWeight = FontWeight.Bold) },
            text = {
                Text("Clear cached WebView pages and search history? Your Favorites and Google account data will remain safe.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearCacheDialog = false
                        onClearCache()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoffee)
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel", color = PrimaryCoffee)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacySettings, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Free Study stores your Favorites and preferences securely in your personal Firebase account. " +
                        "WebView browsing stays isolated inside the app with HTTPS enforcement."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("OK", color = PrimaryCoffee)
                }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(strings.signOut, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to sign out of Free Study?") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FavoriteRed)
                ) {
                    Text(strings.signOut)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = PrimaryCoffee)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Card matching Screen 8
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSignOutDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo_free_study),
                            contentDescription = "Profile Logo",
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.dp, GoldenAccent, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userName.ifBlank { "Free Study" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = userEmail.ifBlank { "student@freestudy.in" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Account options",
                            tint = SecondaryText
                        )
                    }
                }
            }

            // App Settings Group
            item {
                Text(
                    text = strings.appSettings,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Outlined.Brightness6,
                            title = strings.appearanceMode,
                            trailingValue = when (localSettings.appearanceMode) {
                                "dark" -> "Dark"
                                "system" -> "System"
                                else -> "Light"
                            },
                            onClick = { showAppearanceDialog = true }
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsSwitchRow(
                            icon = Icons.AutoMirrored.Outlined.VolumeUp,
                            title = strings.soundEffects,
                            checked = localSettings.soundEnabled,
                            onCheckedChange = onSoundToggle,
                            testTag = "settings_sound_switch"
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsSwitchRow(
                            icon = Icons.Outlined.Notifications,
                            title = strings.notifications,
                            checked = localSettings.notificationsEnabled,
                            onCheckedChange = onNotificationsToggle,
                            testTag = "settings_notif_switch"
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Language,
                            title = strings.language,
                            trailingValue = if (localSettings.language == "hi") "हिन्दी" else "English",
                            onClick = { showLanguageDialog = true }
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.DeleteSweep,
                            title = strings.clearCache,
                            onClick = { showClearCacheDialog = true }
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Security,
                            title = strings.privacySettings,
                            onClick = { showPrivacyDialog = true }
                        )
                    }
                }
            }

            // About & Support Group
            item {
                Text(
                    text = strings.aboutAndSupport,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Outlined.Info,
                            title = strings.aboutFreeStudy,
                            onClick = onOpenAbout
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Call,
                            title = strings.contactUs,
                            trailingValue = appSettings.contactEmail,
                            onClick = onContactUs
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.PrivacyTip,
                            title = strings.privacyPolicy,
                            onClick = onPrivacyPolicy
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Description,
                            title = strings.termsAndConditions,
                            onClick = onTerms
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Campaign,
                            title = strings.joinWhatsApp,
                            onClick = onJoinWhatsApp
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Filled.Send,
                            title = strings.joinTelegram,
                            onClick = onJoinTelegram
                        )
                        HorizontalDivider(color = DividerCream, modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsActionRow(
                            icon = Icons.Outlined.Verified,
                            title = strings.appVersion,
                            trailingValue = "1.0.0",
                            showArrow = false,
                            onClick = {}
                        )
                    }
                }
            }

            // Sign Out Button
            item {
                Surface(
                    onClick = { showSignOutDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FavoriteRed.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_sign_out_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = FavoriteRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.signOut,
                            style = MaterialTheme.typography.titleSmall,
                            color = FavoriteRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    trailingValue: String? = null,
    showArrow: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = showArrow || trailingValue == null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryCoffee,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SecondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryCoffee,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryCoffee,
                uncheckedThumbColor = PrimaryCoffee,
                uncheckedTrackColor = DividerCream
            )
        )
    }
}
