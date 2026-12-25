package com.krono.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

private val DATE_KEY_PARAM = ActionParameters.Key<String>("date_key")

class KronoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val theme = KronoStore.getTheme(context)
        val companion = KronoStore.getCompanion(context)
        val goal = KronoStore.getGoal(context)
        val markedDates = KronoStore.getMarkedDates(context)
        val streak = KronoStore.calculateStreak(markedDates)

        provideContent {
            KronoWidgetContent(
                theme = theme,
                companion = companion,
                goal = goal,
                markedDates = markedDates,
                streak = streak
            )
        }
    }
}

@Composable
private fun KronoWidgetContent(
    theme: String,
    companion: String,
    goal: String,
    markedDates: Set<String>,
    streak: Int
) {
    val accent = when (theme) {
        "Sakura" -> Color(0xFFFF6B9E)
        "Lavender" -> Color(0xFFA78BFA)
        "Forest" -> Color(0xFF34D399)
        "NeonPurple" -> Color(0xFFC026D3)
        "CyberGold" -> Color(0xFFF59E0B)
        else -> Color(0xFFEAB308) // Obsidian
    }

    val bgColor = when (theme) {
        "Sakura" -> Color(0xFF1A1015)
        "Lavender" -> Color(0xFF14111E)
        "Forest" -> Color(0xFF0E1814)
        "NeonPurple" -> Color(0xFF160B1E)
        "CyberGold" -> Color(0xFF18140B)
        else -> Color(0xFF121216)
    }

    val cellBg = Color(0xFF22222C)
    val today = LocalDate.now()
    val yearMonth = YearMonth.now()
    val daysInMonth = yearMonth.lengthOfMonth()
    val monthTitle = "${yearMonth.month.getDisplayName(JavaTextStyle.FULL, Locale.getDefault())} ${yearMonth.year}"

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(bgColor))
            .cornerRadius(20.dp)
            .padding(12.dp)
    ) {
        // Companion Banner (Tap to open Krono App)
        if (companion != "Off") {
            val emoji = when (companion) {
                "Teddy" -> "🧸"
                "Ayano" -> "♟️"
                else -> "🔥"
            }
            val quote = KronoStore.getCompanionQuote(companion, streak, today.dayOfMonth)
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ColorProvider(Color(0xFF1D1D26)))
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = emoji, style = TextStyle(fontSize = 18.sp))
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column {
                    Text(
                        text = companion.uppercase(),
                        style = TextStyle(
                            color = ColorProvider(accent),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = quote,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFE5E7EB)),
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
        }

        // Goal & Streak Header (Tap to open Krono App)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = goal.ifBlank { "30DAYS FOCUS" }.uppercase(),
                    style = TextStyle(
                        color = ColorProvider(accent),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = monthTitle,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = "🔥 $streak d",
                style = TextStyle(
                    color = ColorProvider(accent),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // Calendar Grid (7 columns)
        val weeks = (1..daysInMonth).chunked(7)
        weeks.forEach { week ->
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                week.forEach { day ->
                    val dateKey = yearMonth.atDay(day).toString()
                    val isDone = markedDates.contains(dateKey)
                    val isToday = day == today.dayOfMonth

                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .padding(2.dp)
                            .height(26.dp)
                            .background(
                                ColorProvider(
                                    when {
                                        isDone -> accent
                                        isToday -> Color(0xFF323244)
                                        else -> cellBg
                                    }
                                )
                            )
                            .cornerRadius(6.dp)
                            .clickable(
                                actionRunCallback<ToggleDateAction>(
                                    actionParametersOf(DATE_KEY_PARAM to dateKey)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDone) "✕" else "$day",
                            style = TextStyle(
                                color = ColorProvider(if (isDone) Color.Black else Color.White),
                                fontSize = 11.sp,
                                fontWeight = if (isDone || isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                }
                repeat(7 - week.size) {
                    Spacer(modifier = GlanceModifier.defaultWeight())
                }
            }
        }
    }
}

class ToggleDateAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val dateKey = parameters[DATE_KEY_PARAM] ?: return
        KronoStore.toggleDate(context, dateKey)
        // Sirf isi widget ko fast update karo
        KronoWidget().update(context, glanceId)
    }
}

class KronoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KronoWidget()
}
