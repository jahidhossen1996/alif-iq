package com.example.engine

import com.example.model.Question
import com.example.model.QuizMode

data class AnswerEvaluation(
    val isCorrect: Boolean,
    val selectedIndex: Int,
    val correctIndex: Int,
    val starsAdded: Int,
    val newTotalStars: Int,
    val newHighestUnlockedLevel: Int,
    val isHardChallenge: Boolean,
    val unlockedNewWorldId: Int?,
    val completedAllLevels: Boolean
)

object QuizEngine {
    fun evaluateAnswer(
        question: Question,
        selectedIndex: Int,
        mode: QuizMode,
        currentStars: Int,
        currentHighestUnlocked: Int,
        alreadyCompletedInAdventure: Boolean
    ): AnswerEvaluation {
        require(selectedIndex in 0..3) { "Selected option must be 0..3" }
        val isCorrect = selectedIndex == question.correctIndex

        val starsAdded = if (isCorrect && mode == QuizMode.ADVENTURE && !alreadyCompletedInAdventure) {
            1
        } else {
            0
        }

        // Never subtract previously earned stars
        val newTotalStars = maxOf(currentStars, currentStars + starsAdded)

        val newHighestUnlocked = if (isCorrect && mode == QuizMode.ADVENTURE) {
            minOf(
                LevelScheduler.TOTAL_LEVELS,
                maxOf(currentHighestUnlocked, question.level + 1)
            )
        } else {
            currentHighestUnlocked
        }

        val unlockedNewWorldId = if (
            isCorrect &&
            mode == QuizMode.ADVENTURE &&
            !alreadyCompletedInAdventure &&
            question.level in setOf(100, 200, 300, 400)
        ) {
            (question.level / 100) + 1
        } else {
            null
        }

        val completedAll = isCorrect &&
            mode == QuizMode.ADVENTURE &&
            question.level == LevelScheduler.TOTAL_LEVELS

        return AnswerEvaluation(
            isCorrect = isCorrect,
            selectedIndex = selectedIndex,
            correctIndex = question.correctIndex,
            starsAdded = starsAdded,
            newTotalStars = newTotalStars,
            newHighestUnlockedLevel = newHighestUnlocked,
            isHardChallenge = question.isHardChallenge,
            unlockedNewWorldId = unlockedNewWorldId,
            completedAllLevels = completedAll
        )
    }
}
