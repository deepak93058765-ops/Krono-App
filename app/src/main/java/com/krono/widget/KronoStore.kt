package com.krono.widget

import android.content.Context
import java.time.LocalDate

object KronoStore {
    private const val PREF = "krono_prefs"

    fun getTheme(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("theme", "sakura") ?: "sakura"

    fun setTheme(ctx: Context, theme: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("theme", theme).apply()
    }

    fun getCompanion(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("companion", "teddy") ?: "teddy"

    fun setCompanion(ctx: Context, comp: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("companion", comp).apply()
    }

    fun getGoal(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("goal", "21-DAY FOCUS") ?: "21-DAY FOCUS"

    fun setGoal(ctx: Context, goal: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("goal", goal).apply()
    }

    fun getMarkedDates(ctx: Context): MutableSet<String> {
        val set = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getStringSet("dates", emptySet()) ?: emptySet()
        return set.toMutableSet()
    }

    fun toggleDate(ctx: Context, dateKey: String) {
        val dates = getMarkedDates(ctx)
        if (dates.contains(dateKey)) dates.remove(dateKey) else dates.add(dateKey)
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putStringSet("dates", dates).apply()
    }

    fun getStreak(ctx: Context): Int {
        val dates = getMarkedDates(ctx)
        var d = LocalDate.now()
        if (!dates.contains(d.toString())) d = d.minusDays(1)
        var streak = 0
        while (dates.contains(d.toString())) {
            streak++
            d = d.minusDays(1)
        }
        return streak
    }

    fun getCompanionInfo(comp: String, streak: Int): Triple<String, String, String> {
        return when (comp) {
            "strategist" -> Triple(
                "♟️", "AYANO",
                when {
                    streak >= 7 -> "7+ days. System ab tumhare control mein hai."
                    streak >= 3 -> "3 din lagatar. Average log yahi rukte hain."
                    streak >= 1 -> "Shuruat acchi hai. Consistency mat todna."
                    else -> "Aaj ka move pending hai. Tap karke mark karo."
                }
            )
            "shonen" -> Triple(
                "🔥", "KAI",
                when {
                    streak >= 7 -> "7+ DAYS! Tum next level par ho! 🔥"
                    streak >= 3 -> "3 din ki streak! Apni limits todte raho! 💪"
                    streak >= 1 -> "Boom! Day 1 done! Aag laga di! ⚡"
                    else -> "Utho! Aaj ka din bina mark kiye mat chhodo!"
                }
            )
            else -> Triple(
                "🧸", "MOCHI TEDDY",
                when {
                    streak >= 7 -> "1 Week Streak! Tum unstoppable ho! 🎀"
                    streak >= 3 -> "3 days in a row! Bohat proud hoon! 🌸"
                    streak >= 1 -> "Yay! Day 1 complete! Keep going! 💖"
                    else -> "Aaj ka din mark karo, streak banayenge! ✨"
                }
            )
        }
    }
}
