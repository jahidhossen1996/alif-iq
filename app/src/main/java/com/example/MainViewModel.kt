package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettingsEntity
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.SubjectStatsEntity
import com.example.data.local.UserProgressEntity
import com.example.engine.AnswerEvaluation
import com.example.model.AppLanguage
import com.example.model.Question
import com.example.model.QuizMode
import com.example.model.Subject
import com.example.notifications.DailyReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveQuizState(
    val mode: QuizMode = QuizMode.ADVENTURE,
    val practiceTitleEn: String = "",
    val practiceTitleBn: String = "",
    val questionQueue: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val evaluation: AnswerEvaluation? = null,
    val showHint: Boolean = false,
    val showConfetti: Boolean = false,
    val unlockedWorldId: Int? = null,
    val completedAll500: Boolean = false,
    val sessionCorrectCount: Int = 0
) {
    val currentQuestion: Question?
        get() = questionQueue.getOrNull(currentIndex)
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AlifIqApplication
    private val quizRepo = app.quizRepository
    private val questionBank = app.questionBankRepository
    private val soundManager = app.soundEffectsManager

    val progress: StateFlow<UserProgressEntity> = quizRepo.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProgressEntity()
    )

    val levelCompletions: StateFlow<Map<Int, LevelCompletionEntity>> =
        quizRepo.levelCompletionsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val subjectStats: StateFlow<Map<Subject, SubjectStatsEntity>> =
        quizRepo.subjectStatsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Subject.entries.associateWith { SubjectStatsEntity(it.name) }
        )

    val unlockedAchievements: StateFlow<Set<String>> =
        quizRepo.unlockedAchievementsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val settings: StateFlow<AppSettingsEntity> = quizRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettingsEntity()
    )

    private val _quizState = MutableStateFlow(ActiveQuizState())
    val quizState: StateFlow<ActiveQuizState> = _quizState.asStateFlow()

    private val _showBreakReminder = MutableStateFlow(false)
    val showBreakReminder: StateFlow<Boolean> = _showBreakReminder.asStateFlow()

    private var activeSessionSeconds = 0L

    init {
        viewModelScope.launch {
            quizRepo.ensureInitialized()
        }
        viewModelScope.launch {
            settings.collect { currentSettings ->
                soundManager.isEnabled = currentSettings.soundEnabled
            }
        }
        startPlayBreakTimer()
    }

    private fun startPlayBreakTimer() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                if (!_showBreakReminder.value) {
                    activeSessionSeconds++
                    if (activeSessionSeconds % 30L == 0L) {
                        quizRepo.addPlayTimeSeconds(30L)
                    }
                    val limitMinutes = settings.value.breakReminderMinutes.coerceIn(20, 30)
                    if (activeSessionSeconds >= limitMinutes * 60L) {
                        _showBreakReminder.value = true
                    }
                }
            }
        }
    }

    fun dismissBreakReminder() {
        activeSessionSeconds = 0L
        _showBreakReminder.value = false
    }

    fun triggerBreakReminderForPreview() {
        _showBreakReminder.value = true
    }

    fun getAllQuestions(): List<Question> = questionBank.getAllQuestions()

    fun startAdventureAtLevel(level: Int) {
        val targetLevel = level.coerceIn(1, 500)
        val question = questionBank.getQuestionForLevel(targetLevel) ?: return
        _quizState.value = ActiveQuizState(
            mode = QuizMode.ADVENTURE,
            questionQueue = listOf(question),
            currentIndex = 0
        )
    }

    fun startPracticeSubject(subject: Subject) {
        val list = questionBank.getQuestionsForSubject(subject).shuffled()
        _quizState.value = ActiveQuizState(
            mode = QuizMode.PRACTICE,
            practiceTitleEn = "${subject.titleEn} Practice",
            practiceTitleBn = "${subject.titleBn} অনুশীলন",
            questionQueue = list,
            currentIndex = 0
        )
    }

    fun startPracticePicturePuzzles() {
        val list = questionBank.getPictureQuestions().shuffled()
        _quizState.value = ActiveQuizState(
            mode = QuizMode.PRACTICE,
            practiceTitleEn = "Picture Puzzles",
            practiceTitleBn = "ছবির ধাঁধা",
            questionQueue = list,
            currentIndex = 0
        )
    }

    fun startPracticeLogicAndPatterns() {
        val list = questionBank.getLogicalAndPatternQuestions().shuffled()
        _quizState.value = ActiveQuizState(
            mode = QuizMode.PRACTICE,
            practiceTitleEn = "Logic & Patterns",
            practiceTitleBn = "যুক্তি ও প্যাটার্ন",
            questionQueue = list,
            currentIndex = 0
        )
    }

    fun revealHint() {
        _quizState.update { it.copy(showHint = true) }
    }

    fun submitAnswer(selectedIndex: Int) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        // In Adventure Mode, only one answer per attempt is allowed
        if (state.mode == QuizMode.ADVENTURE && state.evaluation != null) return
        // In Practice Mode, if already answered correctly, lock until next
        if (state.mode == QuizMode.PRACTICE && state.evaluation?.isCorrect == true) return

        viewModelScope.launch {
            val eval = quizRepo.recordAnswer(
                question = question,
                selectedIndex = selectedIndex,
                mode = state.mode
            )

            if (eval.isCorrect) {
                if (question.isHardChallenge) {
                    soundManager.playHardChallengeFanfare()
                } else {
                    soundManager.playApplauseAndCheer()
                }
            } else {
                soundManager.playGentleWrong()
            }

            _quizState.update { current ->
                current.copy(
                    selectedOptionIndex = selectedIndex,
                    evaluation = eval,
                    showConfetti = eval.isCorrect,
                    unlockedWorldId = eval.unlockedNewWorldId,
                    completedAll500 = eval.completedAllLevels,
                    sessionCorrectCount = current.sessionCorrectCount + if (eval.isCorrect) 1 else 0
                )
            }
        }
    }

    fun retryAdventureLevel() {
        val question = _quizState.value.currentQuestion ?: return
        _quizState.value = ActiveQuizState(
            mode = QuizMode.ADVENTURE,
            questionQueue = listOf(question),
            currentIndex = 0
        )
    }

    fun retryPracticeWrongAttempt() {
        _quizState.update {
            it.copy(
                selectedOptionIndex = null,
                evaluation = null,
                showConfetti = false
            )
        }
    }

    fun advanceToNextAdventureLevel() {
        val currentLevel = _quizState.value.currentQuestion?.level ?: 1
        val nextLevel = (currentLevel + 1).coerceAtMost(500)
        startAdventureAtLevel(nextLevel)
    }

    fun advanceToNextPracticeQuestion() {
        _quizState.update { current ->
            val nextIdx = if (current.currentIndex + 1 < current.questionQueue.size) {
                current.currentIndex + 1
            } else {
                0
            }
            current.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                evaluation = null,
                showHint = false,
                showConfetti = false
            )
        }
    }

    fun dismissWorldUnlockOverlay() {
        _quizState.update { it.copy(unlockedWorldId = null, completedAll500 = false) }
    }

    fun playStarSound() {
        soundManager.playStarPop()
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            quizRepo.updateLanguage(language)
            val s = settings.value
            if (s.dailyReminderEnabled) {
                DailyReminderScheduler.scheduleDailyReminder(
                    app,
                    enabled = true,
                    hour = s.reminderHour,
                    minute = s.reminderMinute,
                    languageCode = language.code
                )
            }
        }
    }

    fun toggleLanguage() {
        val current = AppLanguage.fromCode(settings.value.languageCode)
        val next = if (current == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
        setLanguage(next)
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            quizRepo.updateSoundEnabled(enabled)
        }
    }

    fun setDailyReminder(enabled: Boolean, hour: Int = settings.value.reminderHour, minute: Int = settings.value.reminderMinute) {
        viewModelScope.launch {
            quizRepo.updateDailyReminder(enabled, hour, minute)
            DailyReminderScheduler.scheduleDailyReminder(
                app,
                enabled = enabled,
                hour = hour,
                minute = minute,
                languageCode = settings.value.languageCode
            )
        }
    }

    fun setBreakReminderMinutes(minutes: Int) {
        viewModelScope.launch {
            quizRepo.updateBreakReminderMinutes(minutes)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            quizRepo.resetProgress()
        }
    }
}
