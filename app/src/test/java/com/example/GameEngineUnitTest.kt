package com.example

import com.example.engine.LevelScheduler
import com.example.engine.QuizEngine
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuizMode
import com.example.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

    private fun sampleQuestion(
        level: Int,
        subject: Subject = LevelScheduler.subjectForLevel(level),
        correctIndex: Int = 1
    ): Question {
        return Question(
            id = "Q_$level",
            level = level,
            subject = subject,
            difficulty = LevelScheduler.difficultyForLevel(level),
            isHardChallenge = LevelScheduler.isHardChallenge(level),
            questionBn = "প্রশ্ন $level",
            questionEn = "Question $level",
            optionsBn = listOf("ক", "খ", "গ", "ঘ"),
            optionsEn = listOf("A", "B", "C", "D"),
            correctIndex = correctIndex,
            explanationBn = "ব্যাখ্যা $level",
            explanationEn = "Explanation $level"
        )
    }

    @Test
    fun levelSchedulerHas417RegularAnd83HardChallengeLevels() {
        assertEquals(500, LevelScheduler.TOTAL_LEVELS)
        assertEquals(417, LevelScheduler.totalRegularLevels())
        assertEquals(83, LevelScheduler.totalHardChallengeLevels())

        for (level in 1..500) {
            if (level % 6 == 0) {
                assertTrue("Level $level should be a Hard Challenge", LevelScheduler.isHardChallenge(level))
            } else {
                assertFalse("Level $level should be regular", LevelScheduler.isHardChallenge(level))
            }
        }
    }

    @Test
    fun levelSchedulerRotatesSubjectsForRegularAndHardChallenges() {
        // Regular sequence: levels 1, 2, 3, 4, 5, 7 -> BANGLA, MATH, ENGLISH, GK, BANGLA, MATH
        assertEquals(Subject.BANGLA, LevelScheduler.subjectForLevel(1))
        assertEquals(Subject.MATHEMATICS, LevelScheduler.subjectForLevel(2))
        assertEquals(Subject.ENGLISH, LevelScheduler.subjectForLevel(3))
        assertEquals(Subject.GENERAL_KNOWLEDGE, LevelScheduler.subjectForLevel(4))
        assertEquals(Subject.BANGLA, LevelScheduler.subjectForLevel(5))
        assertEquals(Subject.MATHEMATICS, LevelScheduler.subjectForLevel(7))

        // Hard challenges: levels 6, 12, 18, 24, 30 -> BANGLA, MATH, ENGLISH, GK, BANGLA
        assertEquals(Subject.BANGLA, LevelScheduler.subjectForLevel(6))
        assertEquals(Subject.MATHEMATICS, LevelScheduler.subjectForLevel(12))
        assertEquals(Subject.ENGLISH, LevelScheduler.subjectForLevel(18))
        assertEquals(Subject.GENERAL_KNOWLEDGE, LevelScheduler.subjectForLevel(24))
        assertEquals(Subject.BANGLA, LevelScheduler.subjectForLevel(30))
    }

    @Test
    fun levelSchedulerMapsFiveWorldsAndDifficultyBoundaries() {
        assertEquals(1, LevelScheduler.worldForLevel(1).id)
        assertEquals(1, LevelScheduler.worldForLevel(100).id)
        assertEquals(2, LevelScheduler.worldForLevel(101).id)
        assertEquals(2, LevelScheduler.worldForLevel(200).id)
        assertEquals(3, LevelScheduler.worldForLevel(201).id)
        assertEquals(3, LevelScheduler.worldForLevel(300).id)
        assertEquals(4, LevelScheduler.worldForLevel(301).id)
        assertEquals(4, LevelScheduler.worldForLevel(400).id)
        assertEquals(5, LevelScheduler.worldForLevel(401).id)
        assertEquals(5, LevelScheduler.worldForLevel(500).id)

        assertEquals(Difficulty.EASY, LevelScheduler.difficultyForLevel(1))
        assertEquals(Difficulty.MEDIUM, LevelScheduler.difficultyForLevel(151))
        assertEquals(Difficulty.CHALLENGING, LevelScheduler.difficultyForLevel(353))
        assertEquals(Difficulty.HARD, LevelScheduler.difficultyForLevel(6))
        assertEquals(Difficulty.HARD, LevelScheduler.difficultyForLevel(498))
    }

    @Test
    fun adventureCorrectFirstTimeAddsOneStarAndUnlocksNextLevel() {
        val q = sampleQuestion(level = 5, correctIndex = 2)
        val eval = QuizEngine.evaluateAnswer(
            question = q,
            selectedIndex = 2,
            mode = QuizMode.ADVENTURE,
            currentStars = 4,
            currentHighestUnlocked = 5,
            alreadyCompletedInAdventure = false
        )

        assertTrue(eval.isCorrect)
        assertEquals(1, eval.starsAdded)
        assertEquals(5, eval.newTotalStars)
        assertEquals(6, eval.newHighestUnlockedLevel)
        assertNull(eval.unlockedNewWorldId)
        assertFalse(eval.completedAllLevels)
    }

    @Test
    fun adventureReplayDoesNotDoubleCountStars() {
        val q = sampleQuestion(level = 5, correctIndex = 2)
        val eval = QuizEngine.evaluateAnswer(
            question = q,
            selectedIndex = 2,
            mode = QuizMode.ADVENTURE,
            currentStars = 10,
            currentHighestUnlocked = 11,
            alreadyCompletedInAdventure = true
        )

        assertTrue(eval.isCorrect)
        assertEquals(0, eval.starsAdded)
        assertEquals(10, eval.newTotalStars)
        assertEquals(11, eval.newHighestUnlockedLevel)
    }

    @Test
    fun wrongAnswerNeverSubtractsStarsOrAdvancesLevel() {
        val q = sampleQuestion(level = 12, correctIndex = 1)
        val eval = QuizEngine.evaluateAnswer(
            question = q,
            selectedIndex = 0,
            mode = QuizMode.ADVENTURE,
            currentStars = 11,
            currentHighestUnlocked = 12,
            alreadyCompletedInAdventure = false
        )

        assertFalse(eval.isCorrect)
        assertEquals(0, eval.starsAdded)
        assertEquals(11, eval.newTotalStars)
        assertEquals(12, eval.newHighestUnlockedLevel)
        assertTrue(eval.isHardChallenge)
    }

    @Test
    fun worldUnlockAndFinal500CompletionFlagsTriggerProperly() {
        val q100 = sampleQuestion(level = 100, correctIndex = 0)
        val eval100 = QuizEngine.evaluateAnswer(
            question = q100,
            selectedIndex = 0,
            mode = QuizMode.ADVENTURE,
            currentStars = 99,
            currentHighestUnlocked = 100,
            alreadyCompletedInAdventure = false
        )
        assertEquals(2, eval100.unlockedNewWorldId)
        assertEquals(101, eval100.newHighestUnlockedLevel)
        assertFalse(eval100.completedAllLevels)

        val q500 = sampleQuestion(level = 500, correctIndex = 3)
        val eval500 = QuizEngine.evaluateAnswer(
            question = q500,
            selectedIndex = 3,
            mode = QuizMode.ADVENTURE,
            currentStars = 499,
            currentHighestUnlocked = 500,
            alreadyCompletedInAdventure = false
        )
        assertEquals(500, eval500.newTotalStars)
        assertEquals(500, eval500.newHighestUnlockedLevel)
        assertTrue(eval500.completedAllLevels)
    }

    @Test
    fun practiceModeNeverModifiesAdventureStarsOrUnlockedLevel() {
        val q = sampleQuestion(level = 25, correctIndex = 1)
        val eval = QuizEngine.evaluateAnswer(
            question = q,
            selectedIndex = 1,
            mode = QuizMode.PRACTICE,
            currentStars = 7,
            currentHighestUnlocked = 8,
            alreadyCompletedInAdventure = false
        )
        assertTrue(eval.isCorrect)
        assertEquals(0, eval.starsAdded)
        assertEquals(7, eval.newTotalStars)
        assertEquals(8, eval.newHighestUnlockedLevel)
    }
}
