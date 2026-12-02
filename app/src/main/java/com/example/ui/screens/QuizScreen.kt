package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ActiveQuizState
import com.example.R
import com.example.engine.LevelScheduler
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.QuizMode
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FlyingAirplaneLevelHeader
import com.example.ui.components.QuestionIllustrationCanvas
import com.example.ui.components.WorldUnlockDialog
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.GentleRed
import com.example.ui.theme.GentleRedBg
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight

@Composable
fun QuizScreen(
    quizState: ActiveQuizState,
    totalStars: Int,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onRevealHint: () -> Unit,
    onNextAdventureLevel: () -> Unit,
    onRetryAdventure: () -> Unit,
    onRetryPractice: () -> Unit,
    onNextPracticeQuestion: () -> Unit,
    onDismissWorldUnlock: () -> Unit,
    onBack: () -> Unit
) {
    val question = quizState.currentQuestion ?: return
    val world = LevelScheduler.worldForLevel(question.level)
    val evaluation = quizState.evaluation
    val isHard = question.isHardChallenge

    val backgroundBrush = if (isHard) {
        Brush.verticalGradient(listOf(Color(0xFF231942), CosmicIndigo, Color(0xFF3E1F47)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE3F2FD), CreamBackground, Color(0xFFFFF8E1)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Nav Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isHard) Color.White else DeepNavyText
                        )
                    }
                    if (quizState.mode == QuizMode.PRACTICE) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) quizState.practiceTitleBn else quizState.practiceTitleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isHard) CosmicGold else SkyBlueDark,
                            maxLines = 2
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleLanguage)
                            .testTag("quiz_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = BiStrings.languageLabel(language),
                                tint = SkyBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == AppLanguage.BANGLA) "বাংলা" else "EN",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyBlueDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AnimatedStarCounterPill(
                        stars = totalStars,
                        bounceTrigger = evaluation?.starsAdded == 1,
                        language = language
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Flying Airplane directly above Level Number!
            FlyingAirplaneLevelHeader(
                level = question.level,
                world = world,
                isHardChallenge = isHard,
                language = language
            )

            // Distinct Hard Challenge Banner
            if (isHard) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CosmicViolet,
                    border = BorderStroke(2.dp, CosmicGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hard_challenge_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hard_challenge_trophy),
                            contentDescription = BiStrings.hardChallengeBadge(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = CosmicGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = BiStrings.hardChallengeBadge(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CosmicGold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.BANGLA) {
                                    "প্রতি ৬ষ্ঠ ধাপে বিশেষ ব্রেইন চ্যালেঞ্জ!"
                                } else {
                                    "Special 6th-level Brain Challenge!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Smooth transition between questions
            AnimatedContent(
                targetState = question.id,
                label = "question_transition"
            ) { _ ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Question Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = question.subject.accentColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = question.subject.localizedTitle(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = question.subject.accentColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                val hintText = question.localizedHint(language)
                                if (!hintText.isNullOrBlank() && evaluation == null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SunnyGoldLight,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable(onClick = onRevealHint)
                                            .testTag("hint_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lightbulb,
                                                contentDescription = BiStrings.hintButton(language),
                                                tint = Color(0xFFB45309),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = BiStrings.hintButton(language),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF92400E),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (!question.imageId.isNullOrBlank()) {
                                QuestionIllustrationCanvas(imageId = question.imageId)
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Text(
                                text = question.localizedQuestion(language),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavyText,
                                modifier = Modifier.testTag("question_text")
                            )

                            AnimatedVisibility(visible = quizState.showHint && !question.localizedHint(language).isNullOrBlank()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = SunnyGoldLight
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = question.localizedHint(language).orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF78350F),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4 Large Rounded Answer Buttons
                    val optionLabels = if (language == AppLanguage.BANGLA) {
                        listOf("ক", "খ", "গ", "ঘ")
                    } else {
                        listOf("A", "B", "C", "D")
                    }
                    val options = question.localizedOptions(language)

                    options.forEachIndexed { idx, optionText ->
                        val isSelected = quizState.selectedOptionIndex == idx
                        val isCorrectOption = idx == question.correctIndex

                        val containerColor = when {
                            evaluation == null -> Color.White
                            isCorrectOption -> SuccessGreenBg
                            isSelected && !evaluation.isCorrect -> GentleRedBg
                            else -> Color.White.copy(alpha = 0.78f)
                        }
                        val borderColor = when {
                            evaluation == null -> Color(0xFFD0E4FF)
                            isCorrectOption -> SuccessGreen
                            isSelected && !evaluation.isCorrect -> GentleRed
                            else -> Color(0xFFE5E7EB)
                        }
                        val badgeColor = when {
                            evaluation != null && isCorrectOption -> SuccessGreen
                            evaluation != null && isSelected && !evaluation.isCorrect -> GentleRed
                            else -> question.subject.accentColor
                        }
                        val btnScale by animateFloatAsState(
                            targetValue = if (evaluation != null && isCorrectOption) 1.02f else 1f,
                            animationSpec = spring(dampingRatio = 0.5f),
                            label = "opt_scale_$idx"
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .scale(btnScale)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    enabled = evaluation == null || (quizState.mode == QuizMode.PRACTICE && !evaluation.isCorrect)
                                ) { onSelectOption(idx) }
                                .testTag("answer_option_$idx"),
                            shape = RoundedCornerShape(20.dp),
                            color = containerColor,
                            border = BorderStroke(2.dp, borderColor),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepNavyText,
                                    modifier = Modifier.weight(1f)
                                )
                                if (evaluation != null && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Correct",
                                        tint = SuccessGreen
                                    )
                                } else if (evaluation != null && isSelected && !evaluation.isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = "Wrong",
                                        tint = GentleRed
                                    )
                                }
                            }
                        }
                    }

                    // Educational Feedback & Action Card
                    AnimatedVisibility(visible = evaluation != null) {
                        evaluation?.let { eval ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .testTag("feedback_card"),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (eval.isCorrect) SuccessGreenBg else GentleRedBg
                                ),
                                border = BorderStroke(
                                    2.dp,
                                    if (eval.isCorrect) SuccessGreen else GentleRed
                                )
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (eval.isCorrect) Icons.Filled.Star else Icons.Filled.WarningAmber,
                                            contentDescription = null,
                                            tint = if (eval.isCorrect) SunnyGold else GentleRed,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = when {
                                                eval.isCorrect && eval.starsAdded > 0 -> BiStrings.correctFeedback(language)
                                                eval.isCorrect -> BiStrings.replayCorrectFeedback(language)
                                                else -> BiStrings.wrongFeedback(language)
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (eval.isCorrect) SuccessGreen else GentleRed
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = BiStrings.explanationTitle(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepNavyText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = question.localizedExplanation(language),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = DeepNavyText
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    if (quizState.mode == QuizMode.ADVENTURE) {
                                        if (eval.isCorrect) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Max),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = onBack,
                                                    shape = RoundedCornerShape(16.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .heightIn(min = 52.dp)
                                                ) {
                                                    Text(
                                                        text = BiStrings.backToMap(language),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                                if (question.level < 500) {
                                                    Button(
                                                        onClick = onNextAdventureLevel,
                                                        shape = RoundedCornerShape(16.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight()
                                                            .heightIn(min = 52.dp)
                                                            .testTag("next_level_button")
                                                    ) {
                                                        Text(
                                                            text = BiStrings.nextLevel(language),
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 2
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                                    }
                                                }
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Max),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = onBack,
                                                    shape = RoundedCornerShape(16.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .heightIn(min = 52.dp)
                                                ) {
                                                    Text(
                                                        text = BiStrings.backToMap(language),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                                Button(
                                                    onClick = onRetryAdventure,
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .heightIn(min = 52.dp)
                                                        .testTag("retry_level_button")
                                                ) {
                                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = BiStrings.tryAgain(language),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Max),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (!eval.isCorrect) {
                                                OutlinedButton(
                                                    onClick = onRetryPractice,
                                                    shape = RoundedCornerShape(16.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .heightIn(min = 52.dp)
                                                ) {
                                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = BiStrings.tryAgain(language),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = onNextPracticeQuestion,
                                                shape = RoundedCornerShape(16.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .heightIn(min = 52.dp)
                                                    .testTag("next_practice_button")
                                            ) {
                                                Text(
                                                    text = BiStrings.nextQuestion(language),
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Joyful Confetti Overlay on Correct Answer!
        ConfettiBurstOverlay(visible = quizState.showConfetti)

        // World Unlock Celebration Modal
        WorldUnlockDialog(
            worldId = quizState.unlockedWorldId,
            completedAll500 = quizState.completedAll500,
            language = language,
            onDismiss = onDismissWorldUnlock
        )
    }
}
