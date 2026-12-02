package com.example.model

object BiStrings {
    fun appTitle(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) "আলিফের আইকিউ টেস্ট" else "Alif's IQ Test"

    fun tagline(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) "ভাবো • শেখো • খেলো • বড় হও" else "Think • Learn • Play • Grow"

    fun mascotGreeting(lang: AppLanguage, stars: Int, level: Int): String =
        if (lang == AppLanguage.BANGLA) {
            "হ্যালো বন্ধু! আমি আলিফ। আজ ধাপ $level খেলতে চলো! তোমার কাছে $stars টি তারা আছে।"
        } else {
            "Hi friend! I'm Alif. Ready for Level $level? You have $stars stars!"
        }

    fun playNow(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "এখনই খেলো" else "Play Now"
    fun continueGame(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "খেলা চালিয়ে যাও" else "Continue Game"
    fun adventureMap(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "অ্যাডভেঞ্চার ম্যাপ" else "Adventure Map"
    fun practiceZone(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "অনুশীলন জোন" else "Practice Zone"
    fun myProgress(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "আমার অগ্রগতি" else "My Progress"
    fun achievements(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "অর্জন ও ট্রফি" else "Achievements"
    fun settings(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "সেটিংস" else "Settings"
    fun parentDashboard(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "অভিভাবক ড্যাশবোর্ড" else "Parent Dashboard"

    fun levelLabel(lang: AppLanguage, level: Int) =
        if (lang == AppLanguage.BANGLA) "ধাপ $level" else "Level $level"

    fun hardChallengeBadge(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) "কঠিন চ্যালেঞ্জ!" else "HARD CHALLENGE!"

    fun hintButton(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "ইঙ্গিত দেখো" else "Show Hint"
    fun explanationTitle(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "কেন এটি সঠিক?" else "Why is this right?"
    fun correctFeedback(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "দারুণ! +১ তারা পেয়েছ!" else "Awesome! +1 Star Earned!"
    fun replayCorrectFeedback(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "চমৎকার! সঠিক উত্তর!" else "Great job! Correct answer!"
    fun wrongFeedback(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "উফ! চিন্তা নেই, সঠিক উত্তরটি শিখে নাও!" else "Oops! Let's learn the right answer!"
    fun nextLevel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "পরবর্তী ধাপ" else "Next Level"
    fun tryAgain(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "আবার চেষ্টা করো" else "Try Again"
    fun backToMap(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "ম্যাপে ফিরে যাও" else "Back to Map"
    fun nextQuestion(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "পরের প্রশ্ন" else "Next Question"

    fun worldUnlockedTitle(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) "নতুন জগৎ আনলক হয়েছে!" else "New World Unlocked!"

    fun languageLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "ভাষা নির্বাচন" else "App Language"
    fun soundEffectsLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "সাউন্ড ও হাততালি" else "Sound Effects & Applause"
    fun dailyReminderLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "দৈনিক খেলার রিমাইন্ডার" else "Daily Play Reminder"
    fun breakReminderLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "চোখের বিশ্রামের বিরতি" else "Play-Break Reminder"
    fun minutesLabel(lang: AppLanguage, min: Int) = if (lang == AppLanguage.BANGLA) "$min মিনিট পর পর" else "Every $min mins"

    fun breakTitle(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "বিশ্রামের সময়!" else "Time for a Little Break!"
    fun breakMessage(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) {
            "তুমি অনেকক্ষণ মন দিয়ে খেলেছ! এখন চোখ একটু বিশ্রাম দাও, পানি খাও এবং হাত-পা প্রসারিত করো।"
        } else {
            "You've been thinking hard! Rest your eyes, drink some water, and do a big stretch!"
        }
    fun breakResume(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "আমি বিশ্রাম নিয়েছি, চলো খেলি" else "I Rested, Let's Continue!"

    fun starsLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "তারা" else "Stars"
    fun streakLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "ধারাবাহিক সঠিক" else "Streak"
    fun accuracyLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "সঠিকতার হার" else "Accuracy"
    fun unlockedLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "আনলকড" else "Unlocked"
    fun lockedLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "তালাবদ্ধ" else "Locked"
    fun completedLabel(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "সম্পন্ন" else "Completed"

    fun candyTrailTitle(lang: AppLanguage) =
        if (lang == AppLanguage.BANGLA) "লেভেল যাত্রা (১ – ৫০০)" else "Level Journey (1 – 500)"

    fun doneBadge(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "শেষ ✓" else "Done ✓"
    fun playNowBadge(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "খেলো!" else "PLAY"
    fun unfinishedBadge(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "বাকি" else "Open"
    fun hardShortBadge(lang: AppLanguage) = if (lang == AppLanguage.BANGLA) "কঠিন" else "HARD"
    fun jumpToCurrentLevel(lang: AppLanguage, level: Int) =
        if (lang == AppLanguage.BANGLA) "বর্তমান ধাপ $level" else "Go to Lv $level"
}
