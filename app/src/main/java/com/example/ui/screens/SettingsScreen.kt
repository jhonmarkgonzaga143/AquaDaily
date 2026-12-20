package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.content.LocalizationProvider
import com.example.domain.HydrationCalculator
import com.example.notifications.ReminderScheduler
import com.example.ui.AquaUiState
import com.example.ui.components.AquaDropletLogo
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.WarmGoldAccent
import com.example.ui.theme.WarmOrange
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onUpdateGoalAndServing: (Int, Int, String) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateReminderSettings: (Boolean, Int, Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val strings = uiState.strings

    var showReminderDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = false
            onUpdateReminderSettings(
                true,
                settings.reminderIntervalMinutes,
                settings.reminderStartMinutes,
                settings.reminderEndMinutes
            )
        } else {
            permissionDeniedNotice = true
            onUpdateReminderSettings(
                false,
                settings.reminderIntervalMinutes,
                settings.reminderStartMinutes,
                settings.reminderEndMinutes
            )
        }
    }

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AquaTopBar(title = strings.settings, onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Branding Header Card
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AquaDropletLogo(size = 58.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Text(
                                text = "v1.0 • Offline Hydration Tracker",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateBody
                            )
                        }
                    }
                }

                // Main Settings Card
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Daily Reminder Row with Switch
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showReminderDialog = true }
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("settings_reminder_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(icon = Icons.Filled.Notifications, tint = WarmOrange)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.dailyReminder,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyHeading
                                )
                                Text(
                                    text = if (settings.reminderEnabled) {
                                        "Every ${settings.reminderIntervalMinutes} min • ${formatMinutes(settings.reminderStartMinutes)} – ${formatMinutes(settings.reminderEndMinutes)}"
                                    } else {
                                        "Off • Tap to configure schedule"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBody
                                )
                            }
                            Switch(
                                checked = settings.reminderEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !ReminderScheduler.hasNotificationPermission(context)
                                        ) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            permissionDeniedNotice = false
                                            onUpdateReminderSettings(
                                                true,
                                                settings.reminderIntervalMinutes,
                                                settings.reminderStartMinutes,
                                                settings.reminderEndMinutes
                                            )
                                        }
                                    } else {
                                        onUpdateReminderSettings(
                                            false,
                                            settings.reminderIntervalMinutes,
                                            settings.reminderStartMinutes,
                                            settings.reminderEndMinutes
                                        )
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AquaPrimary
                                ),
                                modifier = Modifier.testTag("settings_reminder_switch")
                            )
                        }

                        if (permissionDeniedNotice) {
                            Text(
                                text = "Notification permission was denied. Enable notifications in Android Settings to receive reminders.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        HorizontalDivider(color = AquaCardBorder)

                        // Daily Goal & Serving Size
                        SettingsActionRow(
                            icon = AquaIcons.Tune,
                            iconTint = AquaPrimary,
                            title = "Hydration Goal & Glass Size",
                            trailingValue = "${HydrationCalculator.formatVolume(settings.dailyGoalMl, settings.measurementUnit)} • ${settings.servingSizeMl}ml",
                            onClick = { showGoalDialog = true },
                            testTag = "settings_goal_row"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        // Language
                        SettingsActionRow(
                            icon = AquaIcons.Language,
                            iconTint = AquaPrimary,
                            title = strings.languageLabel,
                            trailingValue = LocalizationProvider.languageDisplayName(settings.language),
                            onClick = { showLanguageDialog = true },
                            testTag = "settings_language_row"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        // Privacy Policy
                        SettingsActionRow(
                            icon = AquaIcons.Shield,
                            iconTint = AquaPrimary,
                            title = strings.privacyPolicy,
                            onClick = onOpenPrivacyPolicy,
                            testTag = "settings_privacy_row"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        // About App
                        SettingsActionRow(
                            icon = Icons.Filled.Info,
                            iconTint = AquaPrimary,
                            title = strings.aboutApp,
                            onClick = { showAboutDialog = true },
                            testTag = "settings_about_row"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        // Rate This App
                        SettingsActionRow(
                            icon = Icons.Filled.Star,
                            iconTint = WarmGoldAccent,
                            title = strings.rateThisApp,
                            onClick = { showRateDialog = true },
                            testTag = "settings_rate_row"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        // Share App
                        SettingsActionRow(
                            icon = Icons.Filled.Share,
                            iconTint = AquaPrimary,
                            title = strings.shareApp,
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "AquaDaily — Drink Water. Live Healthier.")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "I'm tracking my daily water intake offline with AquaDaily! Drink Water. Live Healthier."
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share AquaDaily"))
                            },
                            testTag = "settings_share_row"
                        )
                    }
                }

                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AquaPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                Text(
                    text = "Credit: Jhon Mark Gonzaga",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLabel,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("settings_credit_label")
                )
            }
        }
    }

    if (showReminderDialog) {
        ReminderConfigDialog(
            enabled = settings.reminderEnabled,
            intervalMinutes = settings.reminderIntervalMinutes,
            startMinutes = settings.reminderStartMinutes,
            endMinutes = settings.reminderEndMinutes,
            onDismiss = { showReminderDialog = false },
            onSave = { enabled, interval, start, end ->
                showReminderDialog = false
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !ReminderScheduler.hasNotificationPermission(context)
                ) {
                    onUpdateReminderSettings(false, interval, start, end)
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onUpdateReminderSettings(enabled, interval, start, end)
                }
            },
            onTestNotification = onSendTestNotification
        )
    }

    if (showGoalDialog) {
        GoalAndServingDialog(
            currentGoalMl = settings.dailyGoalMl,
            currentServingMl = settings.servingSizeMl,
            currentUnit = settings.measurementUnit,
            onDismiss = { showGoalDialog = false },
            onSave = { goal, serving, unit ->
                onUpdateGoalAndServing(goal, serving, unit)
                showGoalDialog = false
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language", fontWeight = FontWeight.Bold, color = NavyHeading) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LocalizationProvider.supportedLanguages.forEach { (code, name) ->
                        val active = settings.language == code
                        OutlinedButton(
                            onClick = {
                                onUpdateLanguage(code)
                                showLanguageDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) AquaSoftSurface else Color.White,
                                contentColor = if (active) AquaPrimary else NavyHeading
                            ),
                            border = BorderStroke(1.dp, if (active) AquaPrimary else AquaCardBorder)
                        ) {
                            Text(name, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About AquaDaily", fontWeight = FontWeight.Bold, color = NavyHeading) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AquaDaily v1.0", fontWeight = FontWeight.Bold, color = AquaPrimary)
                    Text("Drink Water. Live Healthier.", color = NavyHeading)
                    Text(
                        "AquaDaily is an offline-first hydration companion designed to help you log daily water intake, track streaks, and explore evidence-based hydration tips without accounts or cloud tracking.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBody
                    )
                    Text(
                        "Developer: Jhon Mark Gonzaga",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MutedLabel
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) { Text("OK") }
            }
        )
    }

    if (showRateDialog) {
        val playStorePackageUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = { Text("Rate AquaDaily", fontWeight = FontWeight.Bold, color = NavyHeading) },
            text = {
                Text(
                    "Store rating link is configured for package ${context.packageName} ($playStorePackageUrl) once published on Google Play.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateBody
                )
            },
            confirmButton = {
                Button(
                    onClick = { showRateDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) { Text("Got It") }
            }
        )
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            AquaTopBar(title = "Privacy Policy", onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "100% Local & Offline Privacy",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "AquaDaily is built offline-first. No user account, login, email address, or cloud profile is ever required or created.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                        Text(
                            text = "Local SQLite Data Storage",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "All water intake entries, daily goals, reminder preferences, and quiz results are stored exclusively in a local SQLite database on your device. Nothing is uploaded to external servers, and there is no analytics tracking.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                        Text(
                            text = "Permissions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "Notification permission is requested only if you enable Daily Reminders. You can disable reminders or revoke permission at any time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                        Text(
                            text = "Deleting Your Data",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "You can edit or delete individual entries directly on the Home screen, or clear app storage / uninstall the app from Android settings to remove all local data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    trailingValue: String? = null,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = NavyHeading,
            modifier = Modifier.weight(1f)
        )
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.bodySmall,
                color = MutedLabel,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AquaPrimary
        )
    }
}

@Composable
private fun ReminderConfigDialog(
    enabled: Boolean,
    intervalMinutes: Int,
    startMinutes: Int,
    endMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Boolean, Int, Int, Int) -> Unit,
    onTestNotification: () -> Unit
) {
    var localEnabled by remember { mutableStateOf(enabled) }
    var localInterval by remember { mutableIntStateOf(intervalMinutes) }
    var localStart by remember { mutableIntStateOf(startMinutes) }
    var localEnd by remember { mutableIntStateOf(endMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Reminder Schedule", fontWeight = FontWeight.Bold, color = NavyHeading) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Reminders", style = MaterialTheme.typography.titleSmall, color = NavyHeading)
                    Switch(
                        checked = localEnabled,
                        onCheckedChange = { localEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AquaPrimary)
                    )
                }

                Text("Reminder Interval", style = MaterialTheme.typography.labelLarge, color = SlateBody)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(60 to "1h", 90 to "1.5h", 120 to "2h", 180 to "3h").forEach { (mins, label) ->
                        val active = localInterval == mins
                        Surface(
                            onClick = { localInterval = mins },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) AquaPrimary else AquaSoftSurface
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else NavyHeading,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Start: ${formatMinutes(localStart)}", style = MaterialTheme.typography.bodyMedium, color = NavyHeading)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { localStart = (localStart - 60).coerceAtLeast(5 * 60) }) { Text("-1h") }
                        TextButton(onClick = { localStart = (localStart + 60).coerceAtMost(localEnd - 60) }) { Text("+1h") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("End: ${formatMinutes(localEnd)}", style = MaterialTheme.typography.bodyMedium, color = NavyHeading)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { localEnd = (localEnd - 60).coerceAtLeast(localStart + 60) }) { Text("-1h") }
                        TextButton(onClick = { localEnd = (localEnd + 60).coerceAtMost(23 * 60) }) { Text("+1h") }
                    }
                }

                TextButton(
                    onClick = onTestNotification,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Send Test Notification", color = AquaPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(localEnabled, localInterval, localStart, localEnd) },
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatMinutes(minutesOfDay: Int): String {
    val h24 = (minutesOfDay / 60).coerceIn(0, 23)
    val m = (minutesOfDay % 60).coerceIn(0, 59)
    val amPm = if (h24 < 12) "AM" else "PM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format(Locale.getDefault(), "%d:%02d %s", h12, m, amPm)
}
