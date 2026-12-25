package com.krono.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            var theme by remember { mutableStateOf(KronoStore.getTheme(this)) }
            var comp by remember { mutableStateOf(KronoStore.getCompanion(this)) }
            var goal by remember { mutableStateOf(KronoStore.getGoal(this)) }

            fun syncWidget() {
                scope.launch { KronoWidget().updateAll(this@MainActivity) }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF09090B))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("KRONO STUDIO", color = Color(0xFFEC4899), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Customize Your Widget", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

                Text("1. Theme Choose Karo", color = Color.Gray, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("sakura" to "Sakura", "lavender" to "Lavender").forEach { (k, label) ->
                        Button(
                            onClick = { theme = k; KronoStore.setTheme(this@MainActivity, k); syncWidget() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (theme == k) Color(0xFFEC4899) else Color(0xFF1C1C21)),
                            modifier = Modifier.weight(1f)
                        ) { Text(label) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("obsidian" to "Obsidian", "slate" to "Forest").forEach { (k, label) ->
                        Button(
                            onClick = { theme = k; KronoStore.setTheme(this@MainActivity, k); syncWidget() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (theme == k) Color(0xFFD4AF37) else Color(0xFF1C1C21)),
                            modifier = Modifier.weight(1f)
                        ) { Text(label) }
                    }
                }

                Text("2. Companion (Teddy / Anime)", color = Color.Gray, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("teddy" to "🧸 Teddy", "strategist" to "♟️ Ayano").forEach { (k, label) ->
                        Button(
                            onClick = { comp = k; KronoStore.setCompanion(this@MainActivity, k); syncWidget() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (comp == k) Color(0xFF8B5CF6) else Color(0xFF1C1C21)),
                            modifier = Modifier.weight(1f)
                        ) { Text(label) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("shonen" to "🔥 Kai", "none" to "✖️ Off").forEach { (k, label) ->
                        Button(
                            onClick = { comp = k; KronoStore.setCompanion(this@MainActivity, k); syncWidget() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (comp == k) Color(0xFF8B5CF6) else Color(0xFF1C1C21)),
                            modifier = Modifier.weight(1f)
                        ) { Text(label) }
                    }
                }

                Text("3. Habit Goal", color = Color.Gray, fontSize = 13.sp)
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it; KronoStore.setGoal(this@MainActivity, it); syncWidget() },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Home Screen par lagane ke liye: Phone ke Home Screen par long-press karo -> Widgets -> 'Krono Widget' select karo!",
                        color = Color(0xFFA1A1AA),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
