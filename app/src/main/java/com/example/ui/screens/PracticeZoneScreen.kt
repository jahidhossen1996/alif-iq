package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.Subject
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldDark

@Composable
fun PracticeZoneScreen(
    language: AppLanguage,
    onPracticeSubject: (Subject) -> Unit,
    onStartMemoryGame: () -> Unit,
    onStartPatternMatching: () -> Unit,
    onStartLogicalReasoning: () -> Unit,
    onStartPicturePuzzles: () -> Unit,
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("practice_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = BiStrings.practiceZone(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlueDark
                )
            }

            Text(
                text = if (language == AppLanguage.BANGLA) {
                    "ভুল হলেও চিন্তা নেই—এখানে যতবার খুশি অনুশীলন করো!"
                } else {
                    "Retry freely and sharpen your brain with subjects & puzzles!"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (language == AppLanguage.BANGLA) "মজার ব্রেইন গেমস ও ধাঁধা" else "Brain Games & Puzzles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SkyBlueDark,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            PracticeCard(
                title = if (language == AppLanguage.BANGLA) "মেমোরি ম্যাচ গেম" else "Memory Match Game",
                subtitle = if (language == AppLanguage.BANGLA) "কার্ড উল্টে জোড়া মিলিয়ে স্মৃতিশক্তি বাড়াও" else "Flip cards and match bilingual pairs",
                icon = Icons.Filled.GridView,
                accent = CoralAccent,
                onClick = onStartMemoryGame,
                testTag = "practice_memory_game"
            )
            Spacer(modifier = Modifier.height(10.dp))

            PracticeCard(
                title = if (language == AppLanguage.BANGLA) "ছবির ধাঁধা (Picture Puzzles)" else "Picture Puzzles",
                subtitle = if (language == AppLanguage.BANGLA) "ঘড়ি, ভগ্নাংশ, আকৃতি ও ছবি দেখে উত্তর দাও" else "Visual clocks, fractions, shapes & diagrams",
                icon = Icons.Filled.Image,
                accent = SkyBluePrimary,
                onClick = onStartPicturePuzzles,
                testTag = "practice_picture_puzzles"
            )
            Spacer(modifier = Modifier.height(10.dp))

            PracticeCard(
                title = if (language == AppLanguage.BANGLA) "প্যাটার্ন ম্যাচিং" else "Pattern Matching",
                subtitle = if (language == AppLanguage.BANGLA) "আকৃতি ও সংখ্যার ধারা বুঝে পরেরটি খোঁজো" else "Find the next shape, color, or number in sequence",
                icon = Icons.Filled.Pattern,
                accent = MintGreen,
                onClick = onStartPatternMatching,
                testTag = "practice_pattern_matching"
            )
            Spacer(modifier = Modifier.height(10.dp))

            PracticeCard(
                title = if (language == AppLanguage.BANGLA) "যৌক্তিক চিন্তা (Logical Reasoning)" else "Logical Reasoning",
                subtitle = if (language == AppLanguage.BANGLA) "চতুর ধাঁধা ও যুক্তির চ্যালেঞ্জ সমাধান করো" else "Solve clever riddles and deduction challenges",
                icon = Icons.Filled.Psychology,
                accent = SunnyGoldDark,
                onClick = onStartLogicalReasoning,
                testTag = "practice_logic"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (language == AppLanguage.BANGLA) "বিষয়ভিত্তিক অনুশীলন" else "Subject Practice",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SkyBlueDark,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            val subjectIcons = mapOf(
                Subject.BANGLA to Icons.AutoMirrored.Filled.MenuBook,
                Subject.MATHEMATICS to Icons.Filled.Calculate,
                Subject.ENGLISH to Icons.Filled.Translate,
                Subject.GENERAL_KNOWLEDGE to Icons.Filled.Public
            )

            Subject.entries.forEach { subject ->
                PracticeCard(
                    title = subject.localizedTitle(language),
                    subtitle = if (language == AppLanguage.BANGLA) "অসীম অনুশীলন ও ব্যাখ্যা" else "Unlimited retries & instant explanations",
                    icon = subjectIcons[subject] ?: Icons.Filled.Public,
                    accent = subject.accentColor,
                    onClick = { onPracticeSubject(subject) },
                    testTag = "practice_subject_${subject.name.lowercase()}"
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PracticeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
