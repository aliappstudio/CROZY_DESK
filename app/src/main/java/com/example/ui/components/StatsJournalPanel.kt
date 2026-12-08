package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.COZY_ACHIEVEMENTS
import com.example.CozySaveState
import com.example.TaskCategory
import com.example.ui.theme.LocalCozyPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatsJournalPanel(
    saveState: CozySaveState,
    onSaveJournalEntry: (mood: String, gratitude: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    val moods = remember { listOf("Calm", "Focused", "Grateful", "Cozy", "Energized") }
    var selectedMood by remember { mutableStateOf("Calm") }
    var gratitudeInput by remember { mutableStateOf("") }

    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dayFmt = remember { SimpleDateFormat("EE", Locale.US) }

    val last7Days = remember(saveState.focusMinutesByDate) {
        val cal = Calendar.getInstance()
        (6 downTo 0).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            val key = fmt.format(c.time)
            val label = dayFmt.format(c.time).take(2)
            label to (saveState.focusMinutesByDate[key] ?: 0)
        }
    }
    val max7 = (last7Days.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    val last30Days = remember(saveState.focusMinutesByDate) {
        val cal = Calendar.getInstance()
        (29 downTo 0).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            val key = fmt.format(c.time)
            saveState.focusMinutesByDate[key] ?: 0
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Level & Overview Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Insights, contentDescription = null, tint = palette.primary)
                    Text("Focus Profile • Level ${saveState.profileLevel}", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                }
                Text("${saveState.xp} XP", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.secondary)
            }

            LinearProgressIndicator(
                progress = { ((saveState.xp % 100) / 100f).coerceIn(0f, 1f) },
                color = palette.primary,
                trackColor = palette.softSand,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("Minutes", "${saveState.totalFocusMinutes}", Modifier.weight(1f))
                StatPill("Sessions", "${saveState.totalSessionsCompleted}", Modifier.weight(1f))
                StatPill("Prestige", "${saveState.cozyPrestigeScore}", Modifier.weight(1f))
            }

            // 7-Day Focus Bar Chart
            Text("Last 7 Days Focus", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.softSand)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                last7Days.forEach { (label, mins) ->
                    val frac = (mins.toFloat() / max7).coerceIn(0.08f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height((58f * frac).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (mins > 0) palette.primary else palette.border)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }

            // 30-Day Activity Heatmap (3 rows x 10 cols)
            Text("30-Day Activity Heatmap", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.softSand)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 10) {
                            val mins = last30Days[row * 10 + col]
                            val cellColor = when {
                                mins >= 60 -> palette.secondary
                                mins >= 25 -> palette.secondary.copy(alpha = 0.65f)
                                mins > 0 -> palette.secondary.copy(alpha = 0.35f)
                                else -> palette.cardSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(cellColor)
                                    .border(0.5.dp, palette.border, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            // Category Breakdown
            Text("Category Breakdown", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            val totalCat = saveState.categoryMinutes.values.sum().coerceAtLeast(1)
            TaskCategory.entries.forEach { cat ->
                val mins = saveState.categoryMinutes[cat] ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(cat.label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.weight(0.28f))
                    LinearProgressIndicator(
                        progress = { (mins.toFloat() / totalCat).coerceIn(0f, 1f) },
                        color = palette.primary,
                        trackColor = palette.softSand,
                        modifier = Modifier
                            .weight(0.54f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text("${mins}m", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.weight(0.18f))
                }
            }
        }

        // Mood & Gratitude Journal Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = palette.primary)
                Text("Mood & Gratitude Journal", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(moods) { mood ->
                    val sel = mood == selectedMood
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.primarySoft else palette.softSand)
                            .border(1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                            .clickable { selectedMood = mood }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(mood, style = MaterialTheme.typography.labelSmall, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                    }
                }
            }

            OutlinedTextField(
                value = gratitudeInput,
                onValueChange = { gratitudeInput = it },
                placeholder = { Text("One cozy thing you're grateful for today...") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val clean = gratitudeInput.trim()
                    if (clean.isNotEmpty()) {
                        onSaveJournalEntry(selectedMood, clean)
                        gratitudeInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.secondary, contentColor = palette.cardSurface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_journal_button")
            ) {
                Text("Save Journal Entry")
            }

            saveState.journalEntries.take(4).forEach { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.softSand)
                        .padding(10.dp)
                ) {
                    Text("${entry.date} • ${entry.mood}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.primary)
                    Text(entry.gratitude, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                }
            }
        }

        // 16 Cozy Achievements Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val unlockedCount = COZY_ACHIEVEMENTS.count { it.isUnlocked(saveState) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.goldCoin)
                Text("Achievements ($unlockedCount/${COZY_ACHIEVEMENTS.size})", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }

            COZY_ACHIEVEMENTS.forEach { ach ->
                val done = ach.isUnlocked(saveState)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (done) palette.secondarySoft else palette.softSand)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(ach.description, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Text(
                        text = if (done) "Unlocked ✓" else "Locked",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (done) palette.secondary else palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalCozyPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.softSand)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}
