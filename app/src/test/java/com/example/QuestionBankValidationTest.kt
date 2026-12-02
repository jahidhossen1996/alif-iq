package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.questionbank.QuestionBankRepository
import com.example.engine.LevelScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuestionBankValidationTest {

    @Test
    fun all500QuestionsAreLoadedUniqueAndMatchScheduler() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = QuestionBankRepository(context)
        val questions = repo.getAllQuestions()

        assertEquals("Expected exactly 500 questions in question bank", 500, questions.size)

        val seenIds = mutableMapOf<String, Int>()
        val seenEn = mutableMapOf<String, Int>()
        val seenBn = mutableMapOf<String, Int>()
        val seenLevels = mutableSetOf<Int>()
        val errors = mutableListOf<String>()

        for (q in questions) {
            seenIds.putIfAbsent(q.id, q.level)?.let { prev ->
                errors.add("Duplicate ID ${q.id} at level ${q.level} (prev $prev)")
            }
            if (!seenLevels.add(q.level)) {
                errors.add("Duplicate level ${q.level}")
            }
            if (q.level !in 1..500) {
                errors.add("Level out of range: ${q.level}")
            }

            val normEn = q.questionEn.trim().lowercase()
            val normBn = q.questionBn.trim()
            seenEn.putIfAbsent(normEn, q.level)?.let { prev ->
                errors.add("Duplicate EN at level ${q.level} (prev $prev): ${q.questionEn}")
            }
            seenBn.putIfAbsent(normBn, q.level)?.let { prev ->
                errors.add("Duplicate BN at level ${q.level} (prev $prev): ${q.questionBn}")
            }

            val expectedSubject = LevelScheduler.subjectForLevel(q.level)
            if (q.subject != expectedSubject) {
                errors.add("Subject mismatch at level ${q.level}: expected $expectedSubject got ${q.subject}")
            }
            val expectedHard = LevelScheduler.isHardChallenge(q.level)
            if (q.isHardChallenge != expectedHard) {
                errors.add("Hard challenge mismatch at level ${q.level}: expected $expectedHard got ${q.isHardChallenge}")
            }
            val expectedDiff = LevelScheduler.difficultyForLevel(q.level)
            if (q.difficulty != expectedDiff) {
                errors.add("Difficulty mismatch at level ${q.level}: expected $expectedDiff got ${q.difficulty}")
            }

            if (q.optionsBn.size != 4 || q.optionsEn.size != 4) {
                errors.add("Options count mismatch at level ${q.level}")
            }
            if (q.optionsBn.map { it.trim() }.toSet().size != 4) {
                errors.add("Duplicate BN options at level ${q.level}: ${q.optionsBn}")
            }
            if (q.optionsEn.map { it.trim().lowercase() }.toSet().size != 4) {
                errors.add("Duplicate EN options at level ${q.level}: ${q.optionsEn}")
            }
            if (q.correctIndex !in 0..3) {
                errors.add("Invalid correctIndex at level ${q.level}: ${q.correctIndex}")
            }
            if (q.explanationBn.isBlank() || q.explanationEn.isBlank()) {
                errors.add("Blank explanation at level ${q.level}")
            }
        }

        if (seenLevels != (1..500).toSet()) {
            val missing = (1..500).toSet() - seenLevels
            errors.add("Missing levels: $missing")
        }

        assertTrue("Question bank validation errors:\n${errors.joinToString("\n")}", errors.isEmpty())
    }
}
