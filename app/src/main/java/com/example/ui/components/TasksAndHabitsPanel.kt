package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AiCoachState
import com.example.CozySaveState
import com.example.DailyHabit
import com.example.FocusTask
import com.example.TaskCategory
import com.example.TaskPriority
import com.example.ui.theme.LocalCozyPalette

@Composable
fun TasksAndHabitsPanel(
    saveState: CozySaveState,
    aiCoachState: AiCoachState,
    onAddTask: (String, TaskPriority, TaskCategory, Int) -> Unit,
    onToggleTask: (String) -> Unit,
    onPinTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddSubtask: (String, String) -> Unit,
    onToggleSubtask: (String, String) -> Unit,
    onBreakDownTask: (String) -> Unit,
    onUseOfflineBreakdown: (String) -> Unit,
    onScratchpadChange: (String) -> Unit,
    onAddHabit: (String) -> Unit,
    onToggleHabit: (String) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAddWaterGlass: () -> Unit,
    onClaimDailyQuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    var taskInput by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var selectedCategory by remember { mutableStateOf(TaskCategory.WORK) }
    var estimatedPoms by remember { mutableIntStateOf(2) }

    var searchQuery by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf<TaskCategory?>(null) }
    var showScratchpad by remember { mutableStateOf(false) }
    var habitInput by remember { mutableStateOf("") }

    val filteredTasks = remember(saveState.tasks, searchQuery, filterCategory) {
        saveState.tasks.filter { t ->
            val matchCat = filterCategory == null || t.category == filterCategory
            val matchQ = searchQuery.isBlank() || t.title.contains(searchQuery.trim(), ignoreCase = true)
            matchCat && matchQ
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Mystery Quest & Weekly Challenge Banner
        val today = CozySaveState.todayDateString()
        val todayFocus = saveState.focusMinutesByDate[today] ?: 0
        val habitsDoneToday = saveState.habits.count { it.isCompletedToday }
        val questReady = todayFocus >= 10 && habitsDoneToday >= 2
        val questClaimed = saveState.dailyQuestClaimedDate == today

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.tertiarySoft)
                .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Daily quest",
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Daily Quest & Weekly Goal",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = "${saveState.weeklyFocusMinutes}/${saveState.weeklyGoalMinutes}m wk",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary
                )
            }

            LinearProgressIndicator(
                progress = { (saveState.weeklyFocusMinutes.toFloat() / saveState.weeklyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = palette.secondary,
                trackColor = palette.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quest: Focus 10m ($todayFocus/10) & 2 habits ($habitsDoneToday/2)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = onClaimDailyQuest,
                    enabled = questReady && !questClaimed,
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Text(if (questClaimed) "Claimed ✓" else "Claim +25")
                }
            }
        }

        // Focus Tasks Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Focus Tasks",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )

            OutlinedTextField(
                value = taskInput,
                onValueChange = { taskInput = it },
                placeholder = { Text("Add a goal or task...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.border,
                    focusedContainerColor = palette.background,
                    unfocusedContainerColor = palette.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_input_field")
            )

            // Priority, Category & Estimated Pomodoros row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(TaskCategory.entries) { cat ->
                    val sel = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.primarySoft else palette.softSand)
                            .border(1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = palette.textPrimary
                        )
                    }
                }
                items(TaskPriority.entries) { prio ->
                    val sel = prio == selectedPriority
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.secondarySoft else palette.softSand)
                            .border(1.dp, if (sel) palette.secondary else palette.border, RoundedCornerShape(50))
                            .clickable { selectedPriority = prio }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${prio.label} Prio",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Est. Sessions: $estimatedPoms",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { estimatedPoms = (estimatedPoms - 1).coerceAtLeast(1) },
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) { Text("-") }
                    FilledTonalButton(
                        onClick = { estimatedPoms = (estimatedPoms + 1).coerceAtMost(8) },
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) { Text("+") }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val clean = taskInput.trim()
                        if (clean.isNotEmpty()) {
                            onAddTask(clean, selectedPriority, selectedCategory, estimatedPoms)
                            taskInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.cardSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_task_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add task", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Task")
                }

                FilledTonalButton(
                    onClick = {
                        val clean = taskInput.trim()
                        if (clean.isNotEmpty()) {
                            onBreakDownTask(clean)
                        }
                    },
                    enabled = taskInput.isNotBlank() && aiCoachState !is AiCoachState.Loading,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = palette.secondarySoft,
                        contentColor = palette.textPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .heightIn(min = 48.dp)
                        .testTag("ai_break_down_button")
                ) {
                    if (aiCoachState is AiCoachState.Loading) {
                        CircularProgressIndicator(
                            color = palette.secondary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Thinking...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI break down task",
                            tint = palette.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Break Down")
                    }
                }
            }

            if (aiCoachState is AiCoachState.Error) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.primarySoft)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = aiCoachState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                    FilledTonalButton(
                        onClick = { onUseOfflineBreakdown(aiCoachState.goal) },
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Text("Use Cozy 3-Step Template")
                    }
                }
            }

            // Search & Filter Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search tasks...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    val sel = filterCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.primarySoft else palette.softSand)
                            .clickable { filterCategory = null }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("All (${saveState.tasks.size})", style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                    }
                }
                items(TaskCategory.entries) { cat ->
                    val sel = filterCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.primarySoft else palette.softSand)
                            .clickable { filterCategory = if (sel) null else cat }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(cat.label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                Text(
                    text = "No matching tasks yet. Add one or use Break Down!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            } else {
                filteredTasks.forEach { task ->
                    TaskRowItem(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onPin = { onPinTask(task.id) },
                        onDelete = { onDeleteTask(task.id) },
                        onAddSubtask = { subTitle -> onAddSubtask(task.id, subTitle) },
                        onToggleSubtask = { subId -> onToggleSubtask(task.id, subId) }
                    )
                }
            }
        }

        // Brain-Dump Scratchpad Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showScratchpad = !showScratchpad },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = "Scratchpad", tint = palette.primary)
                    Text(
                        text = "Brain-Dump Scratchpad",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Icon(
                    imageVector = if (showScratchpad) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Toggle scratchpad",
                    tint = palette.textSecondary
                )
            }

            AnimatedVisibility(visible = showScratchpad) {
                OutlinedTextField(
                    value = saveState.scratchpadText,
                    onValueChange = onScratchpadChange,
                    placeholder = { Text("Jot down fleeting thoughts without losing focus...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Daily Habits & Water Intake Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardSurface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Daily Habits & Hydration",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )

            // 8-Glass Water Intake Tracker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.secondarySoft)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = "Water intake",
                        tint = palette.secondary
                    )
                    Text(
                        text = "Water: ${saveState.waterGlassesToday}/8 glasses",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                }
                FilledTonalButton(
                    onClick = onAddWaterGlass,
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("add_water_glass_button")
                ) {
                    Text("+1 Glass")
                }
            }

            // Custom Habit Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = habitInput,
                    onValueChange = { habitInput = it },
                    placeholder = { Text("New daily habit...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val clean = habitInput.trim()
                        if (clean.isNotEmpty()) {
                            onAddHabit(clean)
                            habitInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.secondary,
                        contentColor = palette.cardSurface
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Add")
                }
            }

            HorizontalDivider(color = palette.border)

            saveState.habits.forEach { habit ->
                HabitRowItem(
                    habit = habit,
                    onToggle = { onToggleHabit(habit.id) },
                    onDelete = { onDeleteHabit(habit.id) }
                )
            }
        }
    }
}

@Composable
private fun TaskRowItem(
    task: FocusTask,
    onToggle: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleSubtask: (String) -> Unit
) {
    val palette = LocalCozyPalette.current
    var expanded by remember { mutableStateOf(false) }
    var subInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (task.isPinned) palette.tertiarySoft else palette.softSand)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("task_item_${task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = "Toggle task completed",
                    tint = if (task.isCompleted) palette.secondary else palette.textPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { expanded = !expanded }
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (task.isCompleted) palette.textSecondary else palette.textPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${task.category.label} • ${task.priority.label} • ${task.completedPomodoros}/${task.estimatedPomodoros} poms",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            IconButton(onClick = onPin, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = "Pin active task",
                    tint = if (task.isPinned) palette.primary else palette.textSecondary
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = palette.textSecondary
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                task.subtasks.forEach { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSubtask(sub.id) }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (sub.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Subtask",
                            tint = if (sub.isDone) palette.secondary else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = sub.title,
                            style = MaterialTheme.typography.labelMedium,
                            textDecoration = if (sub.isDone) TextDecoration.LineThrough else null,
                            color = palette.textPrimary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = subInput,
                        onValueChange = { subInput = it },
                        placeholder = { Text("Add subtask...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = {
                            val clean = subInput.trim()
                            if (clean.isNotEmpty()) {
                                onAddSubtask(clean)
                                subInput = ""
                            }
                        },
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Text("+")
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitRowItem(
    habit: DailyHabit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalCozyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (habit.isCompletedToday) palette.secondarySoft else palette.softSand)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("habit_item_${habit.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = if (habit.isCompletedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = "Toggle habit",
                tint = if (habit.isCompletedToday) palette.secondary else palette.textPrimary
            )
        }
        Text(
            text = habit.title,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.tertiarySoft)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Streak",
                tint = palette.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${habit.streak}d",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(42.dp)) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete habit",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
