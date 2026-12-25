package com.krono.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

val DateParamKey = ActionParameters.Key<String>("date_key")

class ToggleDateAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val dateKey = parameters[DateParamKey] ?: return
        KronoStore.toggleDate(context, dateKey)
        KronoWidget().updateAll(context)
    }
}

class KronoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KronoWidget()
}

class KronoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            WidgetUI(context)
        }
    }

    @Composable
    private fun WidgetUI(context: Context) {
        val theme = KronoStore.getTheme(context)
        val comp = KronoStore.getCompanion(context)
        val goal = KronoStore.getGoal(context)
        val marked = KronoStore.getMarkedDates(context)
        val streak = KronoStore.getStreak(context)

        val (bgColor, textColor, accentColor, cardBg) = when (theme) {
            "obsidian" -> listOf(Color(0xFF111114), Color(0xFFF5F5F7), Color(0xFFD4AF37), Color(0xFF1D1D22))
            "slate" -> listOf(Color(0xFF111A17), Color(0xFFEEF2EE), Color(0xFFA3B18A), Color(0xFF1A2823))
            "lavender" -> listOf(Color(0xFFF5F3FF), Color(0xFF2E1065), Color(0xFF8B5CF6), Color(0xFFEDE9FE))
            else -> listOf(Color(0xFFFFF5F7), Color(0xFF4A1D32), Color(0xFFEC4899), Color(0xFFFCE7F3))
        }

        val today = LocalDate.now()
        val ym = YearMonth.from(today)
        val monthTitle = ym.month.getDisplayName(JavaTextStyle.FULL, Locale.ENGLISH) + " ${ym.year}"
        val daysInMonth = ym.lengthOfMonth()
        val firstDayOffset = ym.atDay(1).dayOfWeek.value % 7

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .cornerRadius(22.dp)
                .padding(12.dp)
        ) {
            // Companion Banner
            if (comp != "none") {
                val (emoji, name, quote) = KronoStore.getCompanionInfo(comp, streak)
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = emoji, style = TextStyle(fontSize = 20.sp))
                    Spacer(GlanceModifier.width(8.dp))
                    Column {
                        Text(
                            text = name,
                            style = TextStyle(color = ColorProvider(accentColor), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = quote,
                            style = TextStyle(color = ColorProvider(textColor), fontSize = 11.sp),
                            maxLines = 2
                        )
                    }
                }
                Spacer(GlanceModifier.height(8.dp))
            }

            // Header
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = goal.uppercase(),
                        style = TextStyle(color = ColorProvider(accentColor), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = monthTitle,
                        style = TextStyle(color = ColorProvider(textColor), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "🔥 $streak d",
                    style = TextStyle(color = ColorProvider(accentColor), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(GlanceModifier.height(6.dp))

            // Calendar Grid (up to 6 rows)
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val dateKey = ym.atDay(dayNum).toString()
                            val isMarked = marked.contains(dateKey)
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .height(28.dp)
                                    .padding(horizontal = 2.dp)
                                    .background(if (isMarked) accentColor else cardBg)
                                    .cornerRadius(8.dp)
                                    .clickable(actionRunCallback<ToggleDateAction>(actionParametersOf(DateParamKey to dateKey))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isMarked) "✕" else dayNum.toString(),
                                    style = TextStyle(
                                        color = ColorProvider(if (isMarked) Color.White else textColor),
                                        fontSize = 12.sp,
                                        fontWeight = if (isMarked || dayNum == today.dayOfMonth) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        } else {
                            Spacer(modifier = GlanceModifier.defaultWeight().height(28.dp))
                        }
                    }
                }
            }
        }
    }
}
