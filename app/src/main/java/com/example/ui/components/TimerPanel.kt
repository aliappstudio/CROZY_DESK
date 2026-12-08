package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.FocusTask
import com.example.TimerMode
import com.example.TimerPreset
import com.example.ui.theme.LocalCozyPalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun TimerPanel(
    mode: TimerMode,
    preset: TimerPreset,
    remainingSeconds: Int,
    elapsedFlowSeconds: Int,
    totalSeconds: Int,
    overtimeSeconds: Int,
    isRunning: Boolean,
    pinnedTask: FocusTask?,
    strictFocusLock: Boolean,
    customFocusMinutes: Int,
    completedSessionsCycle: Int,
    longBreakInterval: Int,
    onSelectPreset: (TimerPreset) -> Unit,
    onSelectMode: (TimerMode) -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onSetCustomFocusMinutes: (Int) -> Unit,
    onToggleStrictLock: (Boolean) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit,
    onExtendFiveMinutes: () -> Unit,
    onEnterZenMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    val isFlowFocus = preset == TimerPreset.FLOWTIME && mode == TimerMode.FOCUS

    val rawProgress = when {
        isFlowFocus -> ((elapsedFlowSeconds % 600) / 600f).coerceIn(0f, 1f)
        totalSeconds > 0 -> (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "timer_progress"
    )

    val displaySeconds = when {
        isFlowFocus -> elapsedFlowSeconds
        overtimeSeconds > 0 -> overtimeSeconds
        else -> remainingSeconds
    }
    val displayText = if (overtimeSeconds > 0) "+${formatSeconds(displaySeconds)}" else formatSeconds(displaySeconds)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Preset Chips Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(TimerPreset.entries) { p ->
                val selected = p == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.primarySoft else palette.softSand)
                        .border(1.dp, if (selected) palette.primary else palette.border, RoundedCornerShape(50))
                        .clickable { onSelectPreset(p) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("preset_${p.name.lowercase()}")
                ) {
                    Text(
                        text = p.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.primary else palette.textSecondary
                    )
                }
            }
        }

        // Mode Tabs (Focus / Short Break / Long Break)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.softSand)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TimerMode.entries.forEach { tabMode ->
                val selected = tabMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) palette.cardSurface else palette.softSand)
                        .clickable { onSelectMode(tabMode) }
                        .minimumInteractiveComponentSize()
                        .padding(vertical = 8.dp)
                        .testTag("timer_mode_${tabMode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabMode.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.primary else palette.textSecondary
                    )
                }
            }
        }

        // Circular Progress Ring + Time + Zen Button
        Box(
            modifier = Modifier.size(196.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 13.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)

                drawArc(
                    color = palette.softSand,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                val activeColor = when {
                    overtimeSeconds > 0 -> palette.tertiary
                    mode == TimerMode.FOCUS -> palette.primary
                    else -> palette.secondary
                }
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.displayLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.testTag("timer_countdown_text")
                )
                Text(
                    text = when {
                        overtimeSeconds > 0 -> "Overtime Bonus Active"
                        isFlowFocus -> "Flowtime • 1 coin / 10m"
                        else -> "Session ${(completedSessionsCycle % longBreakInterval) + 1}/$longBreakInterval"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            IconButton(
                onClick = onEnterZenMode,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("enter_zen_mode_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fullscreen,
                    contentDescription = "Enter Zen Fullscreen Mode",
                    tint = palette.textSecondary
                )
            }
        }

        // Custom Duration Slider (when Custom preset selected)
        if (preset == TimerPreset.CUSTOM && mode == TimerMode.FOCUS && !isRunning) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Custom Focus Length",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "${customFocusMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
                Slider(
                    value = customFocusMinutes.toFloat(),
                    onValueChange = { onSetCustomFocusMinutes(it.roundToInt().coerceIn(1, 180)) },
                    valueRange = 1f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.primary
                    ),
                    modifier = Modifier.testTag("custom_focus_slider")
                )
            }
        }

        // Minute Adjustments + +5m extend
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isFlowFocus) {
                FilledTonalIconButton(
                    onClick = { onAdjustMinutes(-1) },
                    enabled = !isRunning,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = palette.softSand,
                        contentColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("timer_minus_button")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease 1 minute")
                }

                Text(
                    text = "${totalSeconds / 60} min",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )

                FilledTonalIconButton(
                    onClick = { onAdjustMinutes(1) },
                    enabled = !isRunning,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = palette.softSand,
                        contentColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("timer_plus_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase 1 minute")
                }

                OutlinedButton(
                    onClick = onExtendFiveMinutes,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("timer_plus5_button")
                ) {
                    Text("+5m", color = palette.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Controls: Start/Pause, Reset, Skip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onToggleStartPause,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) palette.secondary else palette.primary,
                    contentColor = palette.cardSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("timer_start_pause_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isRunning) "Pause timer" else "Start timer"
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isRunning) "Pause" else "Start")
            }

            FilledTonalIconButton(
                onClick = onReset,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = palette.softSand,
                    contentColor = palette.textPrimary
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("timer_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer")
            }

            FilledTonalIconButton(
                onClick = onSkip,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = palette.softSand,
                    contentColor = palette.textPrimary
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("timer_skip_button")
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Skip phase")
            }
        }

        // Strict Focus Lock Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.softSand)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Strict Focus Lock",
                    tint = if (strictFocusLock) palette.primary else palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Strict Lock (+20% Coins if you stay)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary
                )
            }
            Switch(
                checked = strictFocusLock,
                onCheckedChange = onToggleStrictLock,
                modifier = Modifier.testTag("strict_focus_lock_switch")
            )
        }

        // Pinned Task Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.tertiarySoft)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag("pinned_task_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = "Pinned task",
                tint = palette.primary,
                modifier = Modifier.size(16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pinnedTask?.title ?: "Pin a task in Tasks to focus on it",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (pinnedTask != null) palette.textPrimary else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (pinnedTask != null) {
                    Text(
                        text = "${pinnedTask.category.label} • ${pinnedTask.completedPomodoros}/${pinnedTask.estimatedPomodoros} sessions",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Break-Time Wellness: 4-7-8 Breathing Guide & 20-20-20 Eye Rest
        AnimatedVisibility(visible = mode != TimerMode.FOCUS) {
            BreakWellnessCard()
        }
    }
}

@Composable
private fun BreakWellnessCard() {
    val palette = LocalCozyPalette.current
    var breathingActive by remember { mutableStateOf(false) }
    var cycleStep by remember { mutableIntStateOf(0) } // 0: Inhale 4s, 1: Hold 7s, 2: Exhale 8s
    var secondsLeft by remember { mutableIntStateOf(4) }

    LaunchedEffect(breathingActive) {
        if (!breathingActive) {
            cycleStep = 0
            secondsLeft = 4
            return@LaunchedEffect
        }
        while (breathingActive) {
            val (stepDur, nextStep) = when (cycleStep) {
                0 -> 4 to 1
                1 -> 7 to 2
                else -> 8 to 0
            }
            for (s in stepDur downTo 1) {
                if (!breathingActive) break
                secondsLeft = s
                delay(1_000L)
            }
            cycleStep = nextStep
        }
    }

    val targetScale = when {
        !breathingActive -> 0.65f
        cycleStep == 0 -> 1f
        cycleStep == 1 -> 1f
        else -> 0.55f
    }
    val circleScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "breath_scale"
    )
    val breathLabel = when {
        !breathingActive -> "4-7-8 Breathing Guide"
        cycleStep == 0 -> "Inhale gently... (${secondsLeft}s)"
        cycleStep == 1 -> "Hold softly... (${secondsLeft}s)"
        else -> "Exhale slowly... (${secondsLeft}s)"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.secondarySoft)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size((32f * circleScale).dp)
                            .clip(CircleShape)
                            .background(palette.secondary.copy(alpha = 0.45f))
                    )
                    Icon(
                        imageVector = Icons.Rounded.Air,
                        contentDescription = "Breathing",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = breathLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "20-20-20 Rule: Look 20ft away & roll your shoulders",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }

            FilledTonalButton(
                onClick = { breathingActive = !breathingActive },
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Text(if (breathingActive) "Stop" else "Breathe")
            }
        }
    }
}

fun formatSeconds(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
