package com.example

import android.app.Application
import com.example.audio.SoundEffectsManager
import com.example.data.local.AppDatabase
import com.example.data.local.QuizRepository
import com.example.data.questionbank.QuestionBankRepository

class AlifIqApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val quizRepository: QuizRepository by lazy { QuizRepository(database.quizDao()) }
    val questionBankRepository: QuestionBankRepository by lazy { QuestionBankRepository(this) }
    val soundEffectsManager: SoundEffectsManager by lazy { SoundEffectsManager() }
}
