package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BanglaColor
import com.example.ui.theme.EnglishColor
import com.example.ui.theme.GkColor
import com.example.ui.theme.MathColor
import com.example.ui.theme.World1Color
import com.example.ui.theme.World2Color
import com.example.ui.theme.World3Color
import com.example.ui.theme.World4Color
import com.example.ui.theme.World5Color

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    BANGLA("bn");

    companion object {
        fun fromCode(code: String): AppLanguage =
            if (code == "bn") BANGLA else ENGLISH
    }
}

enum class Subject(
    val titleEn: String,
    val titleBn: String,
    val accentColor: Color
) {
    BANGLA("Bangla", "বাংলা", BanglaColor),
    MATHEMATICS("Mathematics", "গণিত", MathColor),
    ENGLISH("English", "ইংরেজি", EnglishColor),
    GENERAL_KNOWLEDGE("General Knowledge", "সাধারণ জ্ঞান", GkColor);

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) titleBn else titleEn
}

enum class Difficulty(val titleEn: String, val titleBn: String) {
    EASY("Easy", "সহজ"),
    MEDIUM("Medium", "মাঝারি"),
    CHALLENGING("Challenging", "চ্যালেঞ্জিং"),
    HARD("Hard Challenge", "কঠিন চ্যালেঞ্জ");

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) titleBn else titleEn
}

data class WorldInfo(
    val id: Int,
    val nameEn: String,
    val nameBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentColor: Color
) {
    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) nameBn else nameEn

    fun localizedSubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) subtitleBn else subtitleEn
}

val ALL_WORLDS = listOf(
    WorldInfo(
        id = 1,
        nameEn = "Beginner",
        nameBn = "শুরুর জগৎ",
        subtitleEn = "Meadow of Discovery",
        subtitleBn = "আবিষ্কারের সবুজ মাঠ",
        startLevel = 1,
        endLevel = 100,
        accentColor = World1Color
    ),
    WorldInfo(
        id = 2,
        nameEn = "Explorer",
        nameBn = "অভিযাত্রী",
        subtitleEn = "Ocean of Curiosity",
        subtitleBn = "কৌতূহলের নীল সাগর",
        startLevel = 101,
        endLevel = 200,
        accentColor = World2Color
    ),
    WorldInfo(
        id = 3,
        nameEn = "Smart Kids",
        nameBn = "বুদ্ধিমান শিশু",
        subtitleEn = "Golden Sun Peaks",
        subtitleBn = "সোনালি সূর্যের পাহাড়",
        startLevel = 201,
        endLevel = 300,
        accentColor = World3Color
    ),
    WorldInfo(
        id = 4,
        nameEn = "Genius Zone",
        nameBn = "মেধাবী অঞ্চল",
        subtitleEn = "Starlight Observatory",
        subtitleBn = "তারার রাজ্যের মানমন্দির",
        startLevel = 301,
        endLevel = 400,
        accentColor = World4Color
    ),
    WorldInfo(
        id = 5,
        nameEn = "Master Brain",
        nameBn = "মাস্টার ব্রেইন",
        subtitleEn = "Sky Academy Castle",
        subtitleBn = "আকাশ প্রাসাদ একাডেমি",
        startLevel = 401,
        endLevel = 500,
        accentColor = World5Color
    )
)

data class Question(
    val id: String,
    val level: Int,
    val subject: Subject,
    val difficulty: Difficulty,
    val isHardChallenge: Boolean,
    val questionBn: String,
    val questionEn: String,
    val optionsBn: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationBn: String,
    val explanationEn: String,
    val hintBn: String? = null,
    val hintEn: String? = null,
    val imageId: String? = null
) {
    fun localizedQuestion(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) questionBn else questionEn

    fun localizedOptions(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.BANGLA) optionsBn else optionsEn

    fun localizedExplanation(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) explanationBn else explanationEn

    fun localizedHint(lang: AppLanguage): String? =
        if (lang == AppLanguage.BANGLA) hintBn else hintEn
}

enum class QuizMode {
    ADVENTURE,
    PRACTICE
}

data class AchievementDefinition(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val requiredCount: Int,
    val category: AchievementCategory
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) titleBn else titleEn

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA) descriptionBn else descriptionEn
}

enum class AchievementCategory {
    STARS,
    HARD_CHALLENGES,
    WORLDS,
    STREAK
}

val ALL_ACHIEVEMENTS = listOf(
    AchievementDefinition(
        id = "first_star",
        titleEn = "First Spark",
        titleBn = "প্রথম ঝলক",
        descriptionEn = "Earn your very first star!",
        descriptionBn = "তোমার প্রথম তারা অর্জন করো!",
        requiredCount = 1,
        category = AchievementCategory.STARS
    ),
    AchievementDefinition(
        id = "stars_10",
        titleEn = "Rising Star",
        titleBn = "উদীয়মান তারা",
        descriptionEn = "Collect 10 stars in Adventure Mode.",
        descriptionBn = "অ্যাডভেঞ্চার মোডে ১০টি তারা সংগ্রহ করো।",
        requiredCount = 10,
        category = AchievementCategory.STARS
    ),
    AchievementDefinition(
        id = "stars_50",
        titleEn = "Curious Explorer",
        titleBn = "কৌতূহলী অভিযাত্রী",
        descriptionEn = "Collect 50 stars across levels.",
        descriptionBn = "মোট ৫০টি তারা অর্জন করো।",
        requiredCount = 50,
        category = AchievementCategory.STARS
    ),
    AchievementDefinition(
        id = "stars_100",
        titleEn = "Beginner Champion",
        titleBn = "শুরুর জগতের চ্যাম্পিয়ন",
        descriptionEn = "Complete World 1 (100 stars).",
        descriptionBn = "প্রথম জগৎ (১০০টি তারা) সম্পূর্ণ করো।",
        requiredCount = 100,
        category = AchievementCategory.WORLDS
    ),
    AchievementDefinition(
        id = "stars_200",
        titleEn = "Ocean Voyager",
        titleBn = "সাগর পাড়ি দেওয়া নায়ক",
        descriptionEn = "Complete World 2 (200 stars).",
        descriptionBn = "দ্বিতীয় জগৎ (২০০টি তারা) সম্পূর্ণ করো।",
        requiredCount = 200,
        category = AchievementCategory.WORLDS
    ),
    AchievementDefinition(
        id = "stars_300",
        titleEn = "Smart Kid Trophy",
        titleBn = "বুদ্ধিমান শিশু ট্রফি",
        descriptionEn = "Complete World 3 (300 stars).",
        descriptionBn = "তৃতীয় জগৎ (৩০০টি তারা) সম্পূর্ণ করো।",
        requiredCount = 300,
        category = AchievementCategory.WORLDS
    ),
    AchievementDefinition(
        id = "stars_400",
        titleEn = "Genius Crown",
        titleBn = "মেধাবী মুকুট",
        descriptionEn = "Complete World 4 (400 stars).",
        descriptionBn = "চতুর্থ জগৎ (৪০০টি তারা) সম্পূর্ণ করো।",
        requiredCount = 400,
        category = AchievementCategory.WORLDS
    ),
    AchievementDefinition(
        id = "stars_500",
        titleEn = "Master Brain Legend",
        titleBn = "মাস্টার ব্রেইন কিংবদন্তি",
        descriptionEn = "Complete all 500 levels!",
        descriptionBn = "সব ৫০০টি ধাপ জয় করো!",
        requiredCount = 500,
        category = AchievementCategory.WORLDS
    ),
    AchievementDefinition(
        id = "hard_1",
        titleEn = "Brave Challenger",
        titleBn = "সাহসী চ্যালেঞ্জার",
        descriptionEn = "Win your first Hard Challenge level.",
        descriptionBn = "তোমার প্রথম কঠিন চ্যালেঞ্জ জয় করো।",
        requiredCount = 1,
        category = AchievementCategory.HARD_CHALLENGES
    ),
    AchievementDefinition(
        id = "hard_15",
        titleEn = "Puzzle Hero",
        titleBn = "ধাঁধার বীর",
        descriptionEn = "Beat 15 Hard Challenge levels.",
        descriptionBn = "১৫টি কঠিন চ্যালেঞ্জ ধাপ জয় করো।",
        requiredCount = 15,
        category = AchievementCategory.HARD_CHALLENGES
    ),
    AchievementDefinition(
        id = "streak_5",
        titleEn = "Five in a Row",
        titleBn = "টানা পাঁচটি সঠিক",
        descriptionEn = "Answer 5 questions right in a row.",
        descriptionBn = "পরপর ৫টি প্রশ্নের সঠিক উত্তর দাও।",
        requiredCount = 5,
        category = AchievementCategory.STREAK
    ),
    AchievementDefinition(
        id = "streak_15",
        titleEn = "Unstoppable Mind",
        titleBn = "অপ্রতিরোধ্য মেধা",
        descriptionEn = "Reach a streak of 15 correct answers.",
        descriptionBn = "টানা ১৫টি সঠিক উত্তরের রেকর্ড গড়ো।",
        requiredCount = 15,
        category = AchievementCategory.STREAK
    )
)
