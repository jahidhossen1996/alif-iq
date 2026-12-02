package com.example.engine

import com.example.model.ALL_WORLDS
import com.example.model.Difficulty
import com.example.model.Subject
import com.example.model.WorldInfo

object LevelScheduler {
    const val TOTAL_LEVELS = 500
    const val HARD_CHALLENGE_INTERVAL = 6

    fun isHardChallenge(level: Int): Boolean {
        require(level in 1..TOTAL_LEVELS) { "Level must be between 1 and $TOTAL_LEVELS, got $level" }
        return level % HARD_CHALLENGE_INTERVAL == 0
    }

    fun subjectForLevel(level: Int): Subject {
        require(level in 1..TOTAL_LEVELS) { "Level must be between 1 and $TOTAL_LEVELS, got $level" }
        val subjects = Subject.entries
        return if (isHardChallenge(level)) {
            val hardIndex = (level / HARD_CHALLENGE_INTERVAL) - 1
            subjects[hardIndex % subjects.size]
        } else {
            val regularIndex = level - 1 - (level / HARD_CHALLENGE_INTERVAL)
            subjects[regularIndex % subjects.size]
        }
    }

    fun worldForLevel(level: Int): WorldInfo {
        require(level in 1..TOTAL_LEVELS) { "Level must be between 1 and $TOTAL_LEVELS, got $level" }
        return ALL_WORLDS.first { level in it.startLevel..it.endLevel }
    }

    fun difficultyForLevel(level: Int): Difficulty {
        require(level in 1..TOTAL_LEVELS) { "Level must be between 1 and $TOTAL_LEVELS, got $level" }
        if (isHardChallenge(level)) return Difficulty.HARD
        return when (level) {
            in 1..150 -> Difficulty.EASY
            in 151..350 -> Difficulty.MEDIUM
            else -> Difficulty.CHALLENGING
        }
    }

    fun totalRegularLevels(): Int = (1..TOTAL_LEVELS).count { !isHardChallenge(it) }

    fun totalHardChallengeLevels(): Int = (1..TOTAL_LEVELS).count { isHardChallenge(it) }
}
