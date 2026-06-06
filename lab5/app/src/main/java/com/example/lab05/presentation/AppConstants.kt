package com.example.lab05.presentation

object AppConstants {
    const val AI_BASE_URL = "https://router.huggingface.co/v1/chat/completions"
    const val AI_MODEL = "openai/gpt-oss-120b:groq"

    const val DATABASE_NAME = "trail_quest_fitness_db"

    const val NOTIFICATION_CHANNEL_ID = "trail_quest_channel"
    const val NOTIFICATION_CHANNEL_NAME = "Trail Quest Tracker"
    const val FOREGROUND_NOTIFICATION_ID = 1001

    const val STEP_GOAL = 10000
    const val CALORIE_PER_STEP = 0.04
    const val SCORE_STEP_DIVISOR = 100

    const val WEAR_MESSAGE_PATH = "/trail_quest_update"

    const val EXTRA_STEPS = "extra_steps"
    const val EXTRA_CALORIES = "extra_calories"
    const val EXTRA_SCORE = "extra_score"

    fun badgeFor(steps: Int): String {
        return when {
            steps >= 10000 -> "Summit Hero"
            steps >= 7500 -> "Ridge Runner"
            steps >= 5000 -> "Forest Scout"
            steps >= 2000 -> "Path Finder"
            else -> "Base Camper"
        }
    }

    fun quoteFor(steps: Int): String {
        return when {
            steps >= 10000 -> "Summit reached. Nice finish."
            steps >= 7500 -> "Almost there, keep the rhythm."
            steps >= 5000 -> "Halfway energy unlocked."
            steps >= 2000 -> "Good pace. The trail is warming up."
            else -> "Start small, stack wins."
        }
    }
}
