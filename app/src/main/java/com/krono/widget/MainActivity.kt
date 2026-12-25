package com.krono.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                KronoAppScreen()
            }
        }
    }
}

@Composable
fun KronoAppScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentVersion = "2.0"
    var selectedTab by remember { mutableStateOf(0) }

    // Synced State from KronoStore
    var theme by remember { mutableStateOf(KronoStore.getTheme(context)) }
    var companion by remember { mutableStateOf(KronoStore.getCompanion(context)) }
    var goal by remember { mutableStateOf(KronoStore.getGoal(context)) }
    var markedDates by remember { mutableStateOf(KronoStore.getMarkedDates(context)) }
    var quoteIndex by remember { mutableStateOf(0) }

    // Focus Timer State
    var timerDurationMin by remember { mutableStateOf(25) }
    var timeLeftSec by remember { mutableStateOf(25 * 60) }
    var isTimerRunning by remember { mutableStateOf(false) }

    // Auto-Update State
    var updateStatus by remember { mutableStateOf("Tap to check for latest version") }
    var updateUrl by remember { mutableStateOf<String?>(null) }
    var latestVersionFound by remember { mutableStateOf<String?>(null) }

    val today = LocalDate.now()
    val todayKey = today.toString()
    val isTodayDone = markedDates.contains(todayKey)
    val streak = KronoStore.calculateStreak(markedDates)

    // Accent color based on theme
    val accentColor = when (theme) {
        "Sakura" -> Color(0xFFFF6B9E)
        "Lavender" -> Color(0xFFA78BFA)
        "Forest" -> Color(0xFF34D399)
        "NeonPurple" -> Color(0xFFC026D3)
        "CyberGold" -> Color(0xFFF59E0B)
        else -> Color(0xFFEAB308) // Obsidian
    }

    fun syncWidget() {
        scope.launch {
            try {
                KronoWidget().updateAll(context)
            } catch (_: Exception) {}
        }
    }

    fun toggleDate(dateKey: String) {
        markedDates = KronoStore.toggleDate(context, dateKey)
        syncWidget()
    }

    // Timer Countdown Loop
    LaunchedEffect(isTimerRunning, timeLeftSec) {
        if (isTimerRunning && timeLeftSec > 0) {
            delay(1000L)
            timeLeftSec -= 1
        } else if (isTimerRunning && timeLeftSec == 0) {
            isTimerRunning = false
            if (!markedDates.contains(todayKey)) {
                toggleDate(todayKey)
            }
            Toast.makeText(context, "Focus Session Complete! Day Marked!", Toast.LENGTH_LONG).show()
            timeLeftSec = timerDurationMin * 60
        }
    }

    // Auto-check GitHub Releases once on app start
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val jsonStr = URL("https://api.github.com/repos/deepak93058765-ops/Krono-App/releases/latest").readText()
                val json = JSONObject(jsonStr)
                val tag = json.optString("tag_name", "").replace("v", "")
                val htmlUrl = json.optString("html_url", "")
                if (tag.isNotEmpty() && tag != currentVersion) {
                    latestVersionFound = tag
                    updateUrl = htmlUrl
                    updateStatus = "New version v$tag is available!"
                } else {
                    updateStatus = "You are on the latest version (v$currentVersion)"
                }
            } catch (_: Exception) {
                updateStatus = "Version v$currentVersion (Offline / No Release yet)"
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFF0A0A0E),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF13131A)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("🔥", fontSize = 20.sp) },
                    label = { Text("Focus", fontSize = 12.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("🎨", fontSize = 20.sp) },
                    label = { Text("Studio", fontSize = 12.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text(if (updateUrl != null) "🔔" else "⚡", fontSize = 20.sp) },
                    label = { Text("Updates", fontSize = 12.sp) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "KRONO STUDIO",
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = goal.ifBlank { "30 Days Focus" },
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A1A24))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "🔥 $streak d",
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // ================= TAB 1: FOCUS & CALENDAR =================

                // Companion Dialogue Card (Tap for new quote)
                if (companion != "Off") {
                    val quote = KronoStore.getCompanionQuote(companion, streak, quoteIndex)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161620)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { quoteIndex += 1 }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (companion) {
                                    "Teddy" -> "🧸"
                                    "Ayano" -> "♟️"
                                    else -> "🔥"
                                },
                                fontSize = 30.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${companion.uppercase()}  •  Tap for quote",
                                    color = accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = quote,
                                    color = Color(0xFFE5E7EB),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // One-Tap Mark Today Done Button
                Button(
                    onClick = { toggleDate(todayKey) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTodayDone) Color(0xFF1F2937) else accentColor,
                        contentColor = if (isTodayDone) Color.White else Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isTodayDone) "✅ Today Completed (Tap to Undo)" else "⚡ Mark Today Done",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 30-Day Progress Card
                val progress = (markedDates.size.coerceAtMost(30) / 30f)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14141C)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("30-Day Progress", color = Color.Gray, fontSize = 13.sp)
                            Text("${markedDates.size} / 30 days", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accentColor,
                            trackColor = Color(0xFF262634),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Interactive Zero-Lag Calendar
                val yearMonth = YearMonth.now()
                val daysInMonth = yearMonth.lengthOfMonth()
                val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14141C)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "$monthName ${yearMonth.year}",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val rows = (1..daysInMonth).chunked(7)
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { day ->
                                    val dateStr = yearMonth.atDay(day).toString()
                                    val isDone = markedDates.contains(dateStr)
                                    val isToday = day == today.dayOfMonth

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isDone -> accentColor
                                                    isToday -> Color(0xFF2A2A38)
                                                    else -> Color(0xFF1C1C26)
                                                }
                                            )
                                            .border(
                                                width = if (isToday && !isDone) 1.5.dp else 0.dp,
                                                color = if (isToday && !isDone) accentColor else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { toggleDate(dateStr) }
                                    ) {
                                        Text(
                                            text = if (isDone) "✕" else "$day",
                                            color = if (isDone) Color.Black else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                repeat(7 - week.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Built-in Focus Timer (Pomodoro)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14141C)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⏱️ DEEP FOCUS TIMER", color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        val mins = timeLeftSec / 60
                        val secs = timeLeftSec % 60
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 25, 45).forEach { m ->
                                FilterChip(
                                    selected = timerDurationMin == m,
                                    onClick = {
                                        isTimerRunning = false
                                        timerDurationMin = m
                                        timeLeftSec = m * 60
                                    },
                                    label = { Text("${m}m") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { isTimerRunning = !isTimerRunning },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isTimerRunning) "Pause" else "Start Focus", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    isTimerRunning = false
                                    timeLeftSec = timerDurationMin * 60
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reset", color = Color.White)
                            }
                        }
                    }
                }

            } else if (selectedTab == 1) {
                // ================= TAB 2: STUDIO (CUSTOMIZE) =================
                Text("1. Theme Choose Karo", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                val themes = listOf("Sakura", "Lavender", "Obsidian", "Forest", "NeonPurple", "CyberGold")
                themes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { t ->
                            val isSelected = theme == t
                            Button(
                                onClick = {
                                    theme = t
                                                       KronoStore.saveTheme(context, t)
                                    syncWidget()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) accentColor else Color(0xFF1A1A24),
                                    contentColor = if (isSelected) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(t, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("2. Companion (Teddy / Anime)", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                val companions = listOf("Teddy" to "🧸 Teddy", "Ayano" to "♟️ Ayano", "Kai" to "🔥 Kai", "Off" to "✖️ Off")
                companions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (id, label) ->
                            val isSelected = companion == id
                            Button(
                                onClick = {
                                    companion = id
                                    KronoStore.saveCompanion(context, id)
                                    syncWidget()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) accentColor else Color(0xFF1A1A24),
                                    contentColor = if (isSelected) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(label, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("3. Habit Goal", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = goal,
                    onValueChange = {
                        goal = it
                        KronoStore.saveGoal(context, it)
                        syncWidget()
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF2E2E3E),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // One-Tap Pin Widget Button
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val appWidgetManager = AppWidgetManager.getInstance(context)
                            val myProvider = ComponentName(context, KronoWidgetReceiver::class.java)
                            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                                appWidgetManager.requestPinAppWidget(myProvider, null, null)
                            } else {
                                Toast.makeText(context, "Long-press Home Screen -> Widgets -> Krono Widget", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF232332), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("📌 Add Widget to Home Screen", fontWeight = FontWeight.Bold)
                }

            } else {
                // ================= TAB 3: IN-APP AUTO UPDATE =================
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14141C)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🚀", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Krono App v$currentVersion", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(updateStatus, color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(18.dp))

                        if (updateUrl != null) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("⬇️ Download Update v$latestVersionFound", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    updateStatus = "Checking GitHub Releases..."
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val jsonStr = URL("https://api.github.com/repos/deepak93058765-ops/Krono-App/releases/latest").readText()
                                            val json = JSONObject(jsonStr)
                                            val tag = json.optString("tag_name", "").replace("v", "")
                                            val htmlUrl = json.optString("html_url", "")
                                            if (tag.isNotEmpty() && tag != currentVersion) {
                                                latestVersionFound = tag
                                                updateUrl = htmlUrl
                                                updateStatus = "New version v$tag is available!"
                                            } else {
                                                updateStatus = "You are on the latest version (v$currentVersion) ✅"
                                            }
                                        } catch (_: Exception) {
                                            updateStatus = "No new release found yet (Current: v$currentVersion)"
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("🔄 Check for Updates", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

