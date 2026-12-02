package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.AppLanguage
import com.example.ui.components.PlayBreakReminderDialog
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdventureMapScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoryGameScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PracticeZoneScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AlifIqTheme

const val ROUTE_HOME = "home"
const val ROUTE_MAP = "map"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_PRACTICE = "practice"
const val ROUTE_MEMORY = "memory"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_ACHIEVEMENTS = "achievements"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_PARENT = "parent"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlifIqApp()
        }
    }
}

@Composable
fun AlifIqApp(viewModel: MainViewModel = viewModel()) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val levelCompletions by viewModel.levelCompletions.collectAsStateWithLifecycle()
    val subjectStats by viewModel.subjectStats.collectAsStateWithLifecycle()
    val unlockedAchievements by viewModel.unlockedAchievements.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val showBreakReminder by viewModel.showBreakReminder.collectAsStateWithLifecycle()

    val language = AppLanguage.fromCode(settings.languageCode)
    val navController = rememberNavController()

    AlifIqTheme(isBangla = language == AppLanguage.BANGLA) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                enterTransition = { fadeIn() + slideInHorizontally { it / 6 } },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() + slideOutHorizontally { it / 6 } }
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        progress = progress,
                        completions = levelCompletions,
                        language = language,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onPlayNow = {
                            viewModel.startAdventureAtLevel(progress.highestUnlockedLevel)
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onContinueGame = {
                            viewModel.startAdventureAtLevel(progress.highestUnlockedLevel)
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onSelectLevel = { level ->
                            viewModel.startAdventureAtLevel(level)
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onOpenAdventureMap = { navController.navigate(ROUTE_MAP) },
                        onOpenPracticeZone = { navController.navigate(ROUTE_PRACTICE) },
                        onOpenProgress = { navController.navigate(ROUTE_PROGRESS) },
                        onOpenAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) },
                        onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                        onOpenParentDashboard = { navController.navigate(ROUTE_PARENT) }
                    )
                }

                composable(ROUTE_MAP) {
                    AdventureMapScreen(
                        progress = progress,
                        completions = levelCompletions,
                        language = language,
                        onSelectLevel = { level ->
                            viewModel.startAdventureAtLevel(level)
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_QUIZ) {
                    QuizScreen(
                        quizState = quizState,
                        totalStars = progress.totalStars,
                        language = language,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSelectOption = { idx -> viewModel.submitAnswer(idx) },
                        onRevealHint = { viewModel.revealHint() },
                        onNextAdventureLevel = { viewModel.advanceToNextAdventureLevel() },
                        onRetryAdventure = { viewModel.retryAdventureLevel() },
                        onRetryPractice = { viewModel.retryPracticeWrongAttempt() },
                        onNextPracticeQuestion = { viewModel.advanceToNextPracticeQuestion() },
                        onDismissWorldUnlock = { viewModel.dismissWorldUnlockOverlay() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_PRACTICE) {
                    PracticeZoneScreen(
                        language = language,
                        onPracticeSubject = { subject ->
                            viewModel.startPracticeSubject(subject)
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onStartMemoryGame = { navController.navigate(ROUTE_MEMORY) },
                        onStartPatternMatching = {
                            viewModel.startPracticeLogicAndPatterns()
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onStartLogicalReasoning = {
                            viewModel.startPracticeLogicAndPatterns()
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onStartPicturePuzzles = {
                            viewModel.startPracticePicturePuzzles()
                            navController.navigate(ROUTE_QUIZ)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_MEMORY) {
                    MemoryGameScreen(
                        language = language,
                        onWinGame = { viewModel.playStarSound() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_PROGRESS) {
                    ProgressScreen(
                        progress = progress,
                        completions = levelCompletions,
                        subjectStats = subjectStats,
                        language = language,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_ACHIEVEMENTS) {
                    AchievementsScreen(
                        progress = progress,
                        unlockedIds = unlockedAchievements,
                        language = language,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        language = language,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang) },
                        onToggleSound = { enabled -> viewModel.setSoundEnabled(enabled) },
                        onToggleDailyReminder = { enabled -> viewModel.setDailyReminder(enabled) },
                        onSelectBreakMinutes = { min -> viewModel.setBreakReminderMinutes(min) },
                        onPreviewBreakReminder = { viewModel.triggerBreakReminderForPreview() },
                        onOpenParentDashboard = { navController.navigate(ROUTE_PARENT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_PARENT) {
                    ParentDashboardScreen(
                        progress = progress,
                        subjectStats = subjectStats,
                        settings = settings,
                        language = language,
                        onResetProgress = { viewModel.resetAllProgress() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            PlayBreakReminderDialog(
                visible = showBreakReminder,
                language = language,
                onDismiss = { viewModel.dismissBreakReminder() }
            )
        }
    }
}
