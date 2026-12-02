package com.example.data.questionbank

import android.content.Context
import com.example.engine.LevelScheduler
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.Subject
import org.json.JSONObject
import java.io.InputStream

class QuestionBankRepository(
    private val context: Context? = null
) {
    private val cachedQuestions: List<Question> by lazy {
        loadAllQuestions()
    }

    fun getAllQuestions(): List<Question> = cachedQuestions

    fun getQuestionForLevel(level: Int): Question? =
        cachedQuestions.firstOrNull { it.level == level }

    fun getQuestionsForSubject(subject: Subject): List<Question> =
        cachedQuestions.filter { it.subject == subject }

    fun getPictureQuestions(): List<Question> =
        cachedQuestions.filter { !it.imageId.isNullOrBlank() }

    fun getLogicalAndPatternQuestions(): List<Question> =
        cachedQuestions.filter {
            it.isHardChallenge ||
                it.subject == Subject.MATHEMATICS ||
                !it.imageId.isNullOrBlank()
        }

    private fun loadAllQuestions(): List<Question> {
        val ctx = context ?: return emptyList()
        val assetManager = ctx.assets
        val files = assetManager.list("question_bank")
            ?.filter { it.endsWith(".json") }
            ?.sorted()
            ?: emptyList()

        val all = mutableListOf<Question>()
        for (fileName in files) {
            assetManager.open("question_bank/$fileName").use { stream ->
                all.addAll(parseQuestionsFromStream(stream))
            }
        }
        return all.sortedBy { it.level }
    }

    companion object {
        fun parseQuestionsFromStream(inputStream: InputStream): List<Question> {
            val jsonText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return parseQuestionsFromJson(jsonText)
        }

        fun parseQuestionsFromJson(jsonText: String): List<Question> {
            val root = JSONObject(jsonText)
            val array = root.getJSONArray("questions")
            val result = ArrayList<Question>(array.length())

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val level = obj.getInt("level")
                val subject = Subject.valueOf(obj.getString("subject"))
                val difficulty = Difficulty.valueOf(obj.getString("difficulty"))
                val isHardChallenge = obj.optBoolean(
                    "isHardChallenge",
                    LevelScheduler.isHardChallenge(level)
                )

                val optionsBnArr = obj.getJSONArray("optionsBn")
                val optionsEnArr = obj.getJSONArray("optionsEn")
                val optionsBn = List(optionsBnArr.length()) { idx -> optionsBnArr.getString(idx) }
                val optionsEn = List(optionsEnArr.length()) { idx -> optionsEnArr.getString(idx) }

                val hintBn = if (obj.isNull("hintBn")) null else obj.optString("hintBn").takeIf { it.isNotBlank() }
                val hintEn = if (obj.isNull("hintEn")) null else obj.optString("hintEn").takeIf { it.isNotBlank() }
                val imageId = if (obj.isNull("imageId")) null else obj.optString("imageId").takeIf { it.isNotBlank() }

                result.add(
                    Question(
                        id = obj.getString("id"),
                        level = level,
                        subject = subject,
                        difficulty = difficulty,
                        isHardChallenge = isHardChallenge,
                        questionBn = obj.getString("questionBn"),
                        questionEn = obj.getString("questionEn"),
                        optionsBn = optionsBn,
                        optionsEn = optionsEn,
                        correctIndex = obj.getInt("correctIndex"),
                        explanationBn = obj.getString("explanationBn"),
                        explanationEn = obj.getString("explanationEn"),
                        hintBn = hintBn,
                        hintEn = hintEn,
                        imageId = imageId
                    )
                )
            }
            return result
        }
    }
}
