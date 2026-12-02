package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppSettingsEntity
import com.example.data.local.SubjectStatsEntity
import com.example.data.local.UserProgressEntity
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.Subject
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.GentleRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary

@Composable
fun SettingsScreen(
    settings: AppSettingsEntity,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleDailyReminder: (Boolean) -> Unit,
    onSelectBreakMinutes: (Int) -> Unit,
    onPreviewBreakReminder: () -> Unit,
    onOpenParentDashboard: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleDailyReminder(granted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = BiStrings.settings(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlueDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Language Switch Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = SkyBluePrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = BiStrings.languageLabel(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("settings_lang_en")
                        )
                        FilterChip(
                            selected = language == AppLanguage.BANGLA,
                            onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                            label = { Text("বাংলা (Bangla)", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("settings_lang_bn")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sound Effects Toggle
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = MintGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = BiStrings.soundEffectsLabel(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        modifier = Modifier.testTag("settings_sound_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Play Reminder Toggle
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = SkyBluePrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = BiStrings.dailyReminderLabel(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.BANGLA) "প্রতিদিন বিকেল ৫:০০টায়" else "Daily at 5:00 PM (Offline)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = settings.dailyReminderEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onToggleDailyReminder(true)
                                } else {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onToggleDailyReminder(wantEnable)
                            }
                        },
                        modifier = Modifier.testTag("settings_reminder_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Play-Break Reminder (20-30 minutes)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = MintGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = BiStrings.breakReminderLabel(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20, 25, 30).forEach { min ->
                            FilterChip(
                                selected = settings.breakReminderMinutes == min,
                                onClick = { onSelectBreakMinutes(min) },
                                label = {
                                    Text(
                                        text = BiStrings.minutesLabel(language, min),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onPreviewBreakReminder,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) "বিরতির বার্তা দেখুন" else "Preview Break Reminder"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onOpenParentDashboard,
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("settings_parent_button")
            ) {
                Icon(Icons.Filled.SupervisorAccount, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = BiStrings.parentDashboard(language),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ParentDashboardScreen(
    progress: UserProgressEntity,
    subjectStats: Map<Subject, SubjectStatsEntity>,
    settings: AppSettingsEntity,
    language: AppLanguage,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }
    var gateAnswer by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("parent_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = BiStrings.parentDashboard(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlueDark
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!unlocked) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = SkyBluePrimary,
                            modifier = Modifier.height(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (language == AppLanguage.BANGLA) "অভিভাবক যাচাইকরণ" else "Parent Gate",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.BANGLA) {
                                "প্রবেশ করতে উত্তর দিন: ১৪ + ৯ = ?"
                            } else {
                                "To continue, please solve: 14 + 9 = ?"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = gateAnswer,
                            onValueChange = {
                                gateAnswer = it
                                gateError = false
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = gateError,
                            label = {
                                Text(if (language == AppLanguage.BANGLA) "উত্তর লিখুন" else "Enter answer")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("parent_gate_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (gateAnswer.trim() == "23" || gateAnswer.trim() == "২৩") {
                                    unlocked = true
                                } else {
                                    gateError = true
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("parent_gate_submit")
                        ) {
                            Text(
                                text = if (language == AppLanguage.BANGLA) "প্রবেশ করুন" else "Unlock Dashboard",
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            } else {
                // Full Parent Analytics View
                val totalMinutes = (progress.totalPlaySeconds / 60L).toInt()
                val totalAttempts = progress.totalCorrect + progress.totalWrong
                val accuracy = if (totalAttempts == 0) 0 else (progress.totalCorrect * 100) / totalAttempts

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) "সার্বিক অধ্যয়ন তথ্য" else "Learning Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyBlueDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SummaryRow(
                            label = if (language == AppLanguage.BANGLA) "মোট তারা অর্জন" else "Total Stars",
                            value = "${progress.totalStars} / 500"
                        )
                        SummaryRow(
                            label = if (language == AppLanguage.BANGLA) "সর্বোচ্চ ধাপ" else "Highest Unlocked Level",
                            value = "${progress.highestUnlockedLevel} / 500"
                        )
                        SummaryRow(
                            label = if (language == AppLanguage.BANGLA) "সঠিকতার হার" else "Overall Accuracy",
                            value = "$accuracy% (${progress.totalCorrect}✓ / ${progress.totalWrong}✗)"
                        )
                        SummaryRow(
                            label = if (language == AppLanguage.BANGLA) "মোট খেলার সময়" else "Total Study Playtime",
                            value = "$totalMinutes min"
                        )
                        SummaryRow(
                            label = if (language == AppLanguage.BANGLA) "বিশ্রামের বিরতি" else "Break Reminder Interval",
                            value = "${settings.breakReminderMinutes} min"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) "বিষয়ভিত্তিক বিশ্লেষণ" else "Subject Strengths & Focus",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyBlueDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Subject.entries.forEach { subject ->
                            val st = subjectStats[subject] ?: SubjectStatsEntity(subject.name)
                            val total = st.correctCount + st.wrongCount
                            val pct = if (total == 0) 0 else (st.correctCount * 100) / total
                            SummaryRow(
                                label = subject.localizedTitle(language),
                                value = "$pct% (${st.correctCount}/${total})"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GentleRed),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("parent_reset_button")
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.BANGLA) "সব অগ্রগতি রিসেট করুন" else "Reset All Child Progress",
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(if (language == AppLanguage.BANGLA) "অগ্রগতি রিসেট করবেন?" else "Reset Progress?")
            },
            text = {
                Text(
                    if (language == AppLanguage.BANGLA) {
                        "এতে সব তারা, সম্পন্ন ধাপ ও পরিসংখ্যান মুছে ধাপ ১ থেকে শুরু হবে।"
                    } else {
                        "This will clear all earned stars and stats and restart from Level 1."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    }
                ) {
                    Text(
                        text = if (language == AppLanguage.BANGLA) "রিসেট করুন" else "Reset",
                        color = GentleRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(if (language == AppLanguage.BANGLA) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
