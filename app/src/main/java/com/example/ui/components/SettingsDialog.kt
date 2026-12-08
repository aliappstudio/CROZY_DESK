package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tour
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.Constants
import com.example.CozySaveState
import com.example.ui.theme.HomeScreenTheme
import com.example.ui.theme.LocalCozyPalette

@Composable
fun SettingsDialog(
    saveState: CozySaveState,
    nowMillis: Long,
    onSelectHomeTheme: (HomeScreenTheme) -> Unit,
    onUpdateTimerAutomation: (autoBreak: Boolean, autoFocus: Boolean, longBreakInterval: Int, overtime: Boolean) -> Unit,
    onAdjustWeeklyGoal: (Int) -> Unit,
    onOpenProPlanInShop: () -> Unit,
    onExportSave: () -> Unit,
    onImportSave: () -> Unit,
    onExportCsv: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetData: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalCozyPalette.current
    var confirmReset by remember { mutableStateOf(false) }
    val adSettings = saveState.adSettings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.background,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Text("Cozy Desk Settings", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Home Screen Theme Picker
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Home Screen Theme", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HomeScreenTheme.entries) { theme ->
                            val sel = theme == saveState.homeTheme
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (sel) palette.primarySoft else palette.softSand)
                                    .border(if (sel) 1.5.dp else 1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                                    .clickable { onSelectHomeTheme(theme) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(theme.badgeHex)))
                                Text(theme.label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            }
                        }
                    }
                }

                // Focus & Goal Automation Settings
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Focus & Goals", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    SettingSwitchRow("Auto-start Break", saveState.autoStartBreak) {
                        onUpdateTimerAutomation(it, saveState.autoStartFocus, saveState.longBreakInterval, saveState.overtimeEnabled)
                    }
                    SettingSwitchRow("Auto-start Focus", saveState.autoStartFocus) {
                        onUpdateTimerAutomation(saveState.autoStartBreak, it, saveState.longBreakInterval, saveState.overtimeEnabled)
                    }
                    SettingSwitchRow("Overtime Bonus Mode", saveState.overtimeEnabled) {
                        onUpdateTimerAutomation(saveState.autoStartBreak, saveState.autoStartFocus, saveState.longBreakInterval, it)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Long Break Interval: every ${saveState.longBreakInterval}", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    onUpdateTimerAutomation(
                                        saveState.autoStartBreak,
                                        saveState.autoStartFocus,
                                        (saveState.longBreakInterval - 1).coerceIn(2, 5),
                                        saveState.overtimeEnabled
                                    )
                                },
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) { Text("-") }
                            FilledTonalButton(
                                onClick = {
                                    onUpdateTimerAutomation(
                                        saveState.autoStartBreak,
                                        saveState.autoStartFocus,
                                        (saveState.longBreakInterval + 1).coerceIn(2, 5),
                                        saveState.overtimeEnabled
                                    )
                                },
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) { Text("+") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weekly Goal: ${saveState.weeklyGoalMinutes}m", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { onAdjustWeeklyGoal(-30) },
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) { Text("-30") }
                            FilledTonalButton(
                                onClick = { onAdjustWeeklyGoal(30) },
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) { Text("+30") }
                        }
                    }
                }

                // Pro Plan Status Section (No ad buttons in Settings; unlocks via 10 ads in Shop)
                val isProActive = adSettings.isProActive(nowMillis)
                val remMs = adSettings.remainingProMillis(nowMillis)
                val remHours = (remMs / (1000L * 60L * 60L)).toInt()
                val remMins = ((remMs / (1000L * 60L)) % 60L).toInt()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isProActive) palette.secondarySoft else palette.tertiarySoft)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Pro Plan", tint = palette.primary, modifier = Modifier.size(18.dp))
                        Text("Pro Plan (1-Day Ad-Free)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }

                    if (isProActive) {
                        Text(
                            text = "Active • ${remHours}h ${remMins}m remaining. Ads are disabled.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    } else {
                        Text(
                            text = "Progress: ${adSettings.proPlanAdsWatched}/${Constants.PRO_PLAN_ADS_REQUIRED} ads watched. Watch 10 rewarded ads in Shop to unlock 1 day Ad-Free.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenProPlanInShop()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.textPrimary, contentColor = palette.cardSurface),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_pro_in_shop_button")
                        ) {
                            Text("Go to Shop (${adSettings.proPlanAdsWatched}/${Constants.PRO_PLAN_ADS_REQUIRED})")
                        }
                    }
                }

                // Save Backup, CSV Export & Onboarding Tour
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Backup & Data", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onExportSave,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_save_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = "Export JSON", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("JSON Out")
                        }
                        OutlinedButton(
                            onClick = onImportSave,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("import_save_button")
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = "Import JSON", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("JSON In")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_csv_button")
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = "Export CSV", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CSV Stats")
                        }
                        OutlinedButton(
                            onClick = {
                                onReplayOnboarding()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Tour, contentDescription = "Replay tour", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tour")
                        }
                    }

                    OutlinedButton(
                        onClick = { confirmReset = true },
                        border = BorderStroke(1.dp, palette.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reset_data_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Reset Data", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset All Progress")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = palette.textPrimary)
            }
        }
    )

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = palette.background,
            title = { Text("Reset Cozy Desk?", color = palette.textPrimary) },
            text = { Text("This clears coins, unlocked decor, tasks, stats, and streaks.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetData()
                        onDismiss()
                    }
                ) {
                    Text("Reset", color = palette.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancel", color = palette.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalCozyPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
