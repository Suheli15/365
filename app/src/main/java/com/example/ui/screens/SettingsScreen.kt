package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.DhakaTime
import com.example.data.LocalPreferences
import com.example.data.ThemeMode
import com.example.reminder.ReminderScheduler
import com.example.ui.components.BankingCard
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@Composable
fun SettingsScreen(
    displayName: String?,
    email: String?,
    cutCount: Int,
    prefs: LocalPreferences,
    strings: AppStrings,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateLanguage: (AppLanguage) -> Unit,
    onUpdateBackup: (Boolean) -> Unit,
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onExportCsv: () -> Unit,
    onSignOut: () -> Unit,
    onResetAllData: () -> Unit
) {
    val context = LocalContext.current
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminder(true, prefs.reminderHour, prefs.reminderMinute)
            ReminderScheduler.scheduleDaily(context, prefs.reminderHour, prefs.reminderMinute)
        }
    }

    val openTimePicker: () -> Unit = {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onUpdateReminder(prefs.reminderEnabled, hour, minute)
                if (prefs.reminderEnabled) {
                    ReminderScheduler.scheduleDaily(context, hour, minute)
                }
            },
            prefs.reminderHour,
            prefs.reminderMinute,
            false
        ).show()
    }

    val isDark = prefs.themeMode == ThemeMode.DARK

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Deep Green Header Bar matching 06. Settings
            item(key = "settings_header") {
                Surface(
                    color = TakaTheme.extra.headerGreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 14.dp, bottom = 52.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.settingsTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            IconButton(
                                onClick = {
                                    onUpdateTheme(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                                },
                                modifier = Modifier.testTag("settings_quick_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = strings.appearance,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Overlapping Profile Card matching 06. Settings
            item(key = "profile_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-36).dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    BankingCard(
                        contentPadding = PaddingValues(
                            top = 38.dp,
                            bottom = 18.dp,
                            start = 18.dp,
                            end = 18.dp
                        ),
                        shadowElevation = if (TakaTheme.extra.isDark) 0.dp else 3.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = displayName?.ifBlank { "Saver" } ?: "Saver",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = email ?: "Google Account",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = TakaTheme.extra.successContainer,
                                border = BorderStroke(1.dp, TakaTheme.extra.success.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "$cutCount / 365 ${strings.daysCompleted}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TakaTheme.extra.success,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Overlapping circular avatar
                    val initial = (displayName?.firstOrNull() ?: email?.firstOrNull() ?: 'U')
                        .uppercaseChar()
                        .toString()
                    Surface(
                        modifier = Modifier
                            .offset(y = (-28).dp)
                            .size(62.dp),
                        shape = CircleShape,
                        color = TakaTheme.extra.headerGreen,
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface),
                        shadowElevation = 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initial,
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Grouped Settings Rows Card matching 06. Settings
            item(key = "settings_list_card") {
                BankingCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .offset(y = (-20).dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    // Notification Settings row with Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = openTimePicker)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("reminder_time_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.notificationSettings,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (prefs.reminderEnabled) {
                                    "${DhakaTime.formatReminderTime(prefs.reminderHour, prefs.reminderMinute)} (Asia/Dhaka)"
                                } else {
                                    strings.reminderTimeLabel
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val hasPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPerm) {
                                            onUpdateReminder(true, prefs.reminderHour, prefs.reminderMinute)
                                            ReminderScheduler.scheduleDaily(
                                                context,
                                                prefs.reminderHour,
                                                prefs.reminderMinute
                                            )
                                        } else {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        }
                                    } else {
                                        onUpdateReminder(true, prefs.reminderHour, prefs.reminderMinute)
                                        ReminderScheduler.scheduleDaily(
                                            context,
                                            prefs.reminderHour,
                                            prefs.reminderMinute
                                        )
                                    }
                                } else {
                                    onUpdateReminder(false, prefs.reminderHour, prefs.reminderMinute)
                                    ReminderScheduler.cancel(context)
                                }
                            },
                            modifier = Modifier.testTag("reminder_toggle_switch")
                        )
                    }

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Backup & Sync row with Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (prefs.backupEnabled) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = if (prefs.backupEnabled) TakaTheme.extra.success else TakaTheme.extra.warning,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.backupAndSync,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (prefs.backupEnabled) strings.backupOnDesc else strings.backupOffDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.backupEnabled,
                            onCheckedChange = onUpdateBackup,
                            modifier = Modifier.testTag("backup_toggle_switch")
                        )
                    }

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Language Switcher Row
                    SettingsActionRow(
                        icon = Icons.Outlined.Translate,
                        title = strings.language,
                        trailingText = if (prefs.language == AppLanguage.ENGLISH) "English" else "বাংলা",
                        onClick = {
                            val next = if (prefs.language == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                            onUpdateLanguage(next)
                        },
                        modifier = Modifier.testTag("settings_language_row")
                    )

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Theme Cycle Row
                    SettingsActionRow(
                        icon = Icons.Outlined.Palette,
                        title = strings.appearance,
                        trailingText = when (prefs.themeMode) {
                            ThemeMode.LIGHT -> strings.light
                            ThemeMode.DARK -> strings.dark
                            ThemeMode.SYSTEM -> strings.system
                        },
                        onClick = {
                            val next = when (prefs.themeMode) {
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.SYSTEM
                                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                            }
                            onUpdateTheme(next)
                        },
                        modifier = Modifier.testTag("settings_theme_row")
                    )

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Download CSV Row
                    SettingsActionRow(
                        icon = Icons.Outlined.Download,
                        title = strings.downloadCsv,
                        onClick = onExportCsv,
                        modifier = Modifier.testTag("settings_export_csv_button")
                    )

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // About App Row
                    SettingsActionRow(
                        icon = Icons.Outlined.Info,
                        title = strings.aboutApp,
                        onClick = { showAboutDialog = true }
                    )

                    HorizontalDivider(color = TakaTheme.extra.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Reset All Data Row (double confirmation)
                    SettingsActionRow(
                        icon = Icons.Outlined.DeleteForever,
                        title = strings.resetData,
                        tint = MaterialTheme.colorScheme.error,
                        onClick = { if (cutCount > 0) showResetStep1 = true },
                        modifier = Modifier.testTag("reset_data_button")
                    )
                }
            }

            // Full-width Deep Forest Green Logout Button matching 06. Settings
            item(key = "logout_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("logout_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TakaTheme.extra.headerGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.logout,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = strings.blessingFooter,
                        style = MaterialTheme.typography.bodySmall,
                        color = TakaTheme.extra.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(strings.appTitle) },
            text = {
                Text(
                    if (strings.isBangla) {
                        "1 থেকে 365 নম্বর কেটে মোট 66,795 ৳ সঞ্চয়ের নমনীয় ট্র্যাকার। সব তারিখ Asia/Dhaka সময়ে সংরক্ষিত হয়।"
                    } else {
                        "Flexible 1–365 daily Taka savings challenge totaling 66,795 ৳. All dates are recorded in Asia/Dhaka timezone with Google cloud backup."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text(strings.close) }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(if (strings.isBangla) "লগআউট করবেন?" else "Logout?") },
            text = {
                Text(
                    if (strings.isBangla) "আপনার ক্লাউড ডেটা নিরাপদ থাকবে। একই Gmail দিয়ে আবার লগইন করলে ফিরে পাবেন।"
                    else "Your cloud-backed savings stay safe. Sign in again with the same Google account anytime."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(strings.logout) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(strings.cancel) }
            }
        )
    }

    if (showResetStep1) {
        AlertDialog(
            onDismissRequest = { showResetStep1 = false },
            icon = {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            title = { Text(if (strings.isBangla) "প্রথম ধাপ: সব মুছবেন?" else "Step 1: Reset All Data?") },
            text = {
                Text(
                    if (strings.isBangla) "আপনার কাটা ${cutCount}টি নম্বর ও ইতিহাস মুছে যাবে।"
                    else "This will delete all $cutCount saved entries and reset your balance to 0 ৳."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetStep1 = false
                        showResetStep2 = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(if (strings.isBangla) "এগিয়ে যান" else "Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep1 = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showResetStep2) {
        AlertDialog(
            onDismissRequest = { showResetStep2 = false },
            icon = {
                Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            title = { Text(if (strings.isBangla) "চূড়ান্ত নিশ্চিতকরণ" else "Final Confirmation") },
            text = {
                Text(
                    if (strings.isBangla) "এই কাজটি আর ফেরানো যাবে না। 0 ৳ থেকে নতুনভাবে শুরু হবে।"
                    else "This action cannot be undone. Everything will reset to 0 ৳."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetStep2 = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reset_final_button")
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep2 = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = TakaTheme.extra.textMuted
        )
    }
}
