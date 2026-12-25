package com.krono.widget

import android.content.Context
import java.time.LocalDate

object KronoStore {
    private const val PREFS_NAME = "krono_prefs"
    private const val KEY_THEME = "theme"
    private const val KEY_COMPANION = "companion"
    private const val KEY_GOAL = "goal"
    private const val KEY_DATES = "marked_dates"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getTheme(context: Context): String =
        prefs(context).getString(KEY_THEME, "Obsidian") ?: "Obsidian"

    fun saveTheme(context: Context, theme: String) {
        prefs(context).edit().putString(KEY_THEME, theme).apply()
    }

    fun getCompanion(context: Context): String =
        prefs(context).getString(KEY_COMPANION, "Teddy") ?: "Teddy"

    fun saveCompanion(context: Context, companion: String) {
        prefs(context).edit().putString(KEY_COMPANION, companion).apply()
    }

    fun getGoal(context: Context): String =
        prefs(context).getString(KEY_GOAL, "30DAYS FOCUS") ?: "30DAYS FOCUS"

    fun saveGoal(context: Context, goal: String) {
        prefs(context).edit().putString(KEY_GOAL, goal).apply()
    }

    fun getMarkedDates(context: Context): Set<String> {
        val raw = prefs(context).getStringSet(KEY_DATES, emptySet()) ?: emptySet()
        return raw.toSet()
    }

    fun toggleDate(context: Context, dateKey: String): Set<String> {
        val current = getMarkedDates(context).toMutableSet()
        if (current.contains(dateKey)) {
            current.remove(dateKey)
        } else {
            current.add(dateKey)
        }
        prefs(context).edit().putStringSet(KEY_DATES, current).apply()
        return current
    }

    fun calculateStreak(markedDates: Set<String>): Int {
        if (markedDates.isEmpty()) return 0
        var streak = 0
        var checkDate = LocalDate.now()

        // Agar aaj mark nahi hai, toh kal se streak check karo
        if (!markedDates.contains(checkDate.toString())) {
            checkDate = checkDate.minusDays(1)
        }

        while (markedDates.contains(checkDate.toString())) {
            streak++
            checkDate = checkDate.minusDays(1)
        }
        return streak
    }

    fun getCompanionQuote(companion: String, streak: Int, index: Int = 0): String {
        val teddyQuotes = listOf(
            "Yay! Day $streak strong! Keep going! 💖",
            "Ek chhota step roz = bada result! 🧸✨",
            "Proud of you! Aaj ka target miss mat karna!",
            "Consistency hi asli superpower hai. You got this! 🌟",
            "Thoda sa aur focus, phir chill karenge! 🍯",
            "Har ek din count hota hai—aaj bhi jeetna hai! 💪"
        )

        val ayanoQuotes = listOf(
            "Day $streak. Emotions don't build results—consistency does.",
            "Average people wait for motivation. You execute.",
            "Control your habits, or your habits will control you.",
            "Quiet work. Loud results. Keep moving.",
            "A $streak-day streak is just the foundation. Don't slip.",
            "Efficiency over excuses. Mark today and move on."
        )

        val kaiQuotes = listOf(
            "🔥 $streak days on fire! Rukna mana hai!",
            "No excuses! Aaj ka task tod do! ⚡",
            "Level up mode ON! Kal se behtar banna hai!",
            "Pain is temporary, streak is forever! 🚀",
            "Champions roz show up karte hain—let's go! 💥",
            "Momentum ban gaya hai, ab speed double karo! 🔥"
        )

        val list = when (companion) {
            "Ayano" -> ayanoQuotes
            "Kai" -> kaiQuotes
            else -> teddyQuotes
        }
        val safeIndex = ((index % list.size) + list.size) % list.size
        return list[safeIndex]
    }
}
