package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.example.Constants
import com.example.CozyRepository
import com.example.CozySaveState
import com.example.MainActivity
import com.example.PlantStage
import com.example.R
import com.example.ui.theme.paletteForTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object CozyWidgetUpdater {
    const val EXTRA_WIDGET_ACTION = "cozy_widget_action"
    const val ACTION_START_FOCUS = "start_focus"
    const val ACTION_OPEN_TASKS = "open_tasks"

    const val BROADCAST_WATER_PLUS = "com.aizoid.unityadsdemo.WIDGET_WATER_PLUS"
    const val BROADCAST_PAT_PET = "com.aizoid.unityadsdemo.WIDGET_PAT_PET"
    const val BROADCAST_TOGGLE_HABIT = "com.aizoid.unityadsdemo.WIDGET_TOGGLE_HABIT"
    const val EXTRA_HABIT_ID = "habit_id"

    fun requestPinWidget(context: Context, providerClass: Class<out AppWidgetProvider>): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
        return appWidgetManager.requestPinAppWidget(ComponentName(context, providerClass), null, null)
    }

    fun updateAllWidgets(context: Context, state: CozySaveState) {
        val manager = AppWidgetManager.getInstance(context)

        val focusIds = manager.getAppWidgetIds(ComponentName(context, CozyFocusWidgetProvider::class.java))
        if (focusIds.isNotEmpty()) {
            val views = buildFocusRemoteViews(context, state)
            manager.updateAppWidget(focusIds, views)
        }

        val habitsIds = manager.getAppWidgetIds(ComponentName(context, CozyHabitsWidgetProvider::class.java))
        if (habitsIds.isNotEmpty()) {
            val views = buildHabitsRemoteViews(context, state)
            manager.updateAppWidget(habitsIds, views)
        }

        val miniIds = manager.getAppWidgetIds(ComponentName(context, CozyMiniWidgetProvider::class.java))
        if (miniIds.isNotEmpty()) {
            val views = buildMiniRemoteViews(context, state)
            manager.updateAppWidget(miniIds, views)
        }
    }

    private fun openAppPendingIntent(
        context: Context,
        requestCode: Int,
        actionExtra: String? = null
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (actionExtra != null) {
                putExtra(EXTRA_WIDGET_ACTION, actionExtra)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun widgetBroadcastPendingIntent(
        context: Context,
        requestCode: Int,
        action: String,
        habitId: String? = null
    ): PendingIntent {
        val intent = Intent(context, CozyFocusWidgetProvider::class.java).apply {
            this.action = action
            if (habitId != null) putExtra(EXTRA_HABIT_ID, habitId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildFocusRemoteViews(context: Context, state: CozySaveState): RemoteViews {
        val palette = paletteForTheme(state.homeTheme)
        val views = RemoteViews(context.packageName, R.layout.widget_cozy_focus)

        views.setInt(R.id.widget_focus_bg, "setColorFilter", palette.cardSurface.toArgb())
        views.setInt(R.id.widget_focus_coins_bg, "setColorFilter", palette.tertiarySoft.toArgb())
        views.setInt(R.id.widget_btn_start_focus_bg, "setColorFilter", palette.primary.toArgb())
        views.setInt(R.id.widget_btn_water_plus_bg, "setColorFilter", palette.secondarySoft.toArgb())
        views.setInt(R.id.widget_btn_pat_pet_bg, "setColorFilter", palette.primarySoft.toArgb())

        views.setTextColor(R.id.widget_focus_room_name, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_focus_coins, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_focus_companion, palette.textSecondary.toArgb())
        views.setTextColor(R.id.widget_focus_task, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_btn_start_focus_label, palette.cardSurface.toArgb())
        views.setTextColor(R.id.widget_btn_water_plus_label, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_btn_pat_pet_label, palette.textPrimary.toArgb())

        val today = CozySaveState.todayDateString()
        val todayMins = state.focusMinutesByDate[today] ?: 0
        val plant = PlantStage.fromFocusMinutes(state.totalFocusMinutes)
        val pinned = state.tasks.firstOrNull { it.isPinned }?.title ?: "Tap Start Focus for a calm session"

        views.setTextViewText(R.id.widget_focus_room_name, state.roomName)
        views.setTextViewText(R.id.widget_focus_coins, "${state.cozyCoins}c")
        views.setTextViewText(
            R.id.widget_focus_companion,
            "${state.selectedPet.label} Lv.${state.petLevel} • ${plant.label} • ${todayMins}m today"
        )
        views.setTextViewText(R.id.widget_focus_task, pinned)
        views.setTextViewText(R.id.widget_btn_water_plus_label, "Water ${state.waterGlassesToday}/8")

        views.setOnClickPendingIntent(
            R.id.widget_focus_root,
            openAppPendingIntent(context, 10)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_start_focus,
            openAppPendingIntent(context, 11, ACTION_START_FOCUS)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_water_plus,
            widgetBroadcastPendingIntent(context, 12, BROADCAST_WATER_PLUS)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_pat_pet,
            widgetBroadcastPendingIntent(context, 13, BROADCAST_PAT_PET)
        )
        return views
    }

    private fun buildHabitsRemoteViews(context: Context, state: CozySaveState): RemoteViews {
        val palette = paletteForTheme(state.homeTheme)
        val views = RemoteViews(context.packageName, R.layout.widget_cozy_habits)

        views.setInt(R.id.widget_habits_bg, "setColorFilter", palette.cardSurface.toArgb())
        views.setTextColor(R.id.widget_habits_title, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_habits_water, palette.secondary.toArgb())
        views.setTextColor(R.id.widget_habits_hint, palette.textSecondary.toArgb())

        views.setTextViewText(R.id.widget_habits_water, "Water ${state.waterGlassesToday}/8 +")
        views.setOnClickPendingIntent(
            R.id.widget_habits_water,
            widgetBroadcastPendingIntent(context, 20, BROADCAST_WATER_PLUS)
        )
        views.setOnClickPendingIntent(
            R.id.widget_habits_root,
            openAppPendingIntent(context, 21, ACTION_OPEN_TASKS)
        )

        val rowIds = listOf(
            Triple(R.id.widget_habit_row_0, R.id.widget_habit_label_0, R.id.widget_habit_streak_0),
            Triple(R.id.widget_habit_row_1, R.id.widget_habit_label_1, R.id.widget_habit_streak_1),
            Triple(R.id.widget_habit_row_2, R.id.widget_habit_label_2, R.id.widget_habit_streak_2)
        )

        rowIds.forEachIndexed { idx, (rowId, labelId, streakId) ->
            val habit = state.habits.getOrNull(idx)
            if (habit == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                val checkMark = if (habit.isCompletedToday) "✓" else "○"
                views.setTextViewText(labelId, "$checkMark ${habit.title}")
                views.setTextViewText(streakId, "${habit.streak}d")
                views.setTextColor(
                    labelId,
                    if (habit.isCompletedToday) palette.secondary.toArgb() else palette.textPrimary.toArgb()
                )
                views.setTextColor(streakId, palette.primary.toArgb())
                views.setOnClickPendingIntent(
                    rowId,
                    widgetBroadcastPendingIntent(context, 100 + idx, BROADCAST_TOGGLE_HABIT, habit.id)
                )
            }
        }
        return views
    }

    private fun buildMiniRemoteViews(context: Context, state: CozySaveState): RemoteViews {
        val palette = paletteForTheme(state.homeTheme)
        val views = RemoteViews(context.packageName, R.layout.widget_cozy_mini)

        views.setInt(R.id.widget_mini_bg, "setColorFilter", palette.cardSurface.toArgb())
        views.setInt(R.id.widget_mini_btn_bg, "setColorFilter", palette.primary.toArgb())
        views.setTextColor(R.id.widget_mini_title, palette.textPrimary.toArgb())
        views.setTextColor(R.id.widget_mini_subtitle, palette.textSecondary.toArgb())
        views.setTextColor(R.id.widget_mini_btn_label, palette.cardSurface.toArgb())

        val todayMins = state.focusMinutesByDate[CozySaveState.todayDateString()] ?: 0
        val plant = PlantStage.fromFocusMinutes(state.totalFocusMinutes)

        views.setTextViewText(R.id.widget_mini_title, "${state.cozyCoins}c • ${todayMins}m")
        views.setTextViewText(R.id.widget_mini_subtitle, "${state.selectedPet.label} • ${plant.label}")

        views.setOnClickPendingIntent(R.id.widget_mini_root, openAppPendingIntent(context, 30))
        views.setOnClickPendingIntent(
            R.id.widget_mini_btn_focus,
            openAppPendingIntent(context, 31, ACTION_START_FOCUS)
        )
        return views
    }
}

abstract class BaseCozyWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                val repo = CozyRepository(context.applicationContext)
                val state = repo.saveStateFlow.first()
                CozyWidgetUpdater.updateAllWidgets(context.applicationContext, state)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (
            action == CozyWidgetUpdater.BROADCAST_WATER_PLUS ||
            action == CozyWidgetUpdater.BROADCAST_PAT_PET ||
            action == CozyWidgetUpdater.BROADCAST_TOGGLE_HABIT
        ) {
            val pendingResult = goAsync()
            scope.launch {
                try {
                    val repo = CozyRepository(context.applicationContext)
                    when (action) {
                        CozyWidgetUpdater.BROADCAST_WATER_PLUS -> {
                            repo.updateState { state ->
                                val next = (state.waterGlassesToday + 1).coerceAtMost(8)
                                val hitGoal = state.waterGlassesToday < 8 && next == 8
                                state.copy(
                                    waterGlassesToday = next,
                                    cozyCoins = state.cozyCoins + if (hitGoal) 10 else 0
                                )
                            }
                        }
                        CozyWidgetUpdater.BROADCAST_PAT_PET -> {
                            repo.updateState { state ->
                                state.copy(petFriendshipXp = state.petFriendshipXp + 4)
                            }
                        }
                        CozyWidgetUpdater.BROADCAST_TOGGLE_HABIT -> {
                            val habitId = intent.getStringExtra(CozyWidgetUpdater.EXTRA_HABIT_ID)
                            if (!habitId.isNullOrEmpty()) {
                                repo.updateState { state ->
                                    var earned = false
                                    val updatedHabits = state.habits.map { h ->
                                        if (h.id == habitId) {
                                            val nowDone = !h.isCompletedToday
                                            if (nowDone) earned = true
                                            h.copy(
                                                isCompletedToday = nowDone,
                                                streak = if (nowDone) h.streak + 1 else (h.streak - 1).coerceAtLeast(0)
                                            )
                                        } else h
                                    }
                                    state.copy(
                                        habits = updatedHabits,
                                        cozyCoins = state.cozyCoins + if (earned) Constants.HABIT_COMPLETE_BONUS_COINS else 0
                                    )
                                }
                            }
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }
        super.onReceive(context, intent)
    }
}

class CozyFocusWidgetProvider : BaseCozyWidgetProvider()
class CozyHabitsWidgetProvider : BaseCozyWidgetProvider()
class CozyMiniWidgetProvider : BaseCozyWidgetProvider()
