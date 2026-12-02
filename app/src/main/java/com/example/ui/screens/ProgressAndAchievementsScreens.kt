package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.SubjectStatsEntity
import com.example.data.local.UserProgressEntity
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.ALL_WORLDS
import com.example.model.AchievementCategory
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.Subject
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight

@Composable
fun ProgressScreen(
    progress: UserProgressEntity,
    completions: Map<Int, LevelCompletionEntity>,
    subjectStats: Map<Subject, SubjectStatsEntity>,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val totalAttempts = progress.totalCorrect + progress.totalWrong
    val accuracyPct = if (totalAttempts == 0) 0 else (progress.totalCorrect * 100) / totalAttempts

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("progress_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = BiStrings.myProgress(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlueDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Overview Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatHighlightCard(
                    value = "${progress.totalStars}/500",
                    label = BiStrings.starsLabel(language),
                    accent = SunnyGold,
                    modifier = Modifier.weight(1f)
                )
                StatHighlightCard(
                    value = "$accuracyPct%",
                    label = BiStrings.accuracyLabel(language),
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                StatHighlightCard(
                    value = "${progress.bestStreak}",
                    label = BiStrings.streakLabel(language),
                    accent = CoralAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (language == AppLanguage.BANGLA) "বিষয়ভিত্তিক দক্ষতা" else "Subject Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SkyBlueDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            Subject.entries.forEach { subject ->
                val stats = subjectStats[subject] ?: SubjectStatsEntity(subject.name)
                val subTotal = stats.correctCount + stats.wrongCount
                val ratio = if (subTotal == 0) 0f else stats.correctCount.toFloat() / subTotal

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = subject.localizedTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = subject.accentColor
                            )
                            Text(
                                text = "${stats.correctCount} ✓   •   ${stats.wrongCount} ✗",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = subject.accentColor,
                            trackColor = subject.accentColor.copy(alpha = 0.16f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (language == AppLanguage.BANGLA) "৫টি জগতের অগ্রগতি" else "5 Worlds Progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SkyBlueDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            ALL_WORLDS.forEach { world ->
                val done = (world.startLevel..world.endLevel).count { completions[it]?.isCompleted == true }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${world.id}. ${world.localizedName(language)}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = world.accentColor
                            )
                            Text(
                                text = "$done / 100 ★",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { done / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = world.accentColor,
                            trackColor = world.accentColor.copy(alpha = 0.16f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StatHighlightCard(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AchievementsScreen(
    progress: UserProgressEntity,
    unlockedIds: Set<String>,
    language: AppLanguage,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = BiStrings.achievements(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlueDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Trophy showcase header
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3F2B96))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hard_challenge_trophy),
                        contentDescription = "Trophies",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "${unlockedIds.size} / ${ALL_ACHIEVEMENTS.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyGold
                        )
                        Text(
                            text = if (language == AppLanguage.BANGLA) "অর্জিত ট্রফি ও ব্যাজ" else "Trophies & Badges Unlocked",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ALL_ACHIEVEMENTS.forEach { achievement ->
                val isUnlocked = unlockedIds.contains(achievement.id)
                val currentMetric = when (achievement.category) {
                    AchievementCategory.STARS,
                    AchievementCategory.WORLDS -> progress.totalStars
                    AchievementCategory.HARD_CHALLENGES -> progress.hardChallengesCompleted
                    AchievementCategory.STREAK -> progress.bestStreak
                }
                val ratio = (currentMetric.toFloat() / achievement.requiredCount).coerceIn(0f, 1f)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (isUnlocked) SunnyGoldLight else Color.White,
                    border = BorderStroke(1.5.dp, if (isUnlocked) SunnyGold else Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUnlocked) SunnyGold else Color(0xFFE5E7EB)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    !isUnlocked -> Icons.Filled.Lock
                                    achievement.category == AchievementCategory.STREAK -> Icons.Filled.LocalFireDepartment
                                    achievement.category == AchievementCategory.STARS -> Icons.Filled.Star
                                    else -> Icons.Filled.EmojiEvents
                                },
                                contentDescription = null,
                                tint = if (isUnlocked) Color.White else Color(0xFF9CA3AF),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = achievement.localizedTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = achievement.localizedDescription(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (isUnlocked) MintGreen else SkyBluePrimary,
                                trackColor = Color(0xFFE5E7EB)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
