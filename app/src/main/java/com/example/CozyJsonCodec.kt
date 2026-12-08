package com.example

import com.example.ui.theme.HomeScreenTheme
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object CozyJsonCodec {

    fun toJsonString(state: CozySaveState): String {
        val root = JSONObject()
        root.put("cozyCoins", state.cozyCoins)
        root.put("totalFocusMinutes", state.totalFocusMinutes)
        root.put("totalSessionsCompleted", state.totalSessionsCompleted)
        root.put("xp", state.xp)
        root.put("homeTheme", state.homeTheme.name)
        root.put("roomName", state.roomName)
        root.put("atmosphere", state.atmosphere.name)
        root.put("autoSyncWeather", state.autoSyncWeather)
        root.put("wallTheme", state.wallTheme.name)
        root.put("deskFinish", state.deskFinish.name)
        root.put("rugStyle", state.rugStyle.name)
        root.put("beverage", state.beverage.name)
        root.put("lampLit", state.lampLit)
        root.put("candleLit", state.candleLit)
        root.put("lightingWarmth", state.lightingWarmth.toDouble())
        root.put("seasonalDecorEnabled", state.seasonalDecorEnabled)
        root.put("selectedPet", state.selectedPet.name)
        root.put("petAccessory", state.petAccessory.name)
        root.put("petFriendshipXp", state.petFriendshipXp)
        root.put("petTreats", state.petTreats)
        root.put("lastPlantWateredDate", state.lastPlantWateredDate)
        root.put("unlockedDecor", JSONArray(state.unlockedDecor.map { it.name }))
        root.put("enabledDecor", JSONArray(state.enabledDecor.map { it.name }))
        root.put("scratchpadText", state.scratchpadText)
        root.put("lastHabitDate", state.lastHabitDate)
        root.put("waterGlassesToday", state.waterGlassesToday)
        root.put("dailyQuestClaimedDate", state.dailyQuestClaimedDate)
        root.put("weeklyGoalMinutes", state.weeklyGoalMinutes)
        root.put("timerPreset", state.timerPreset.name)
        root.put("customFocusMinutes", state.customFocusMinutes)
        root.put("customShortBreakMinutes", state.customShortBreakMinutes)
        root.put("customLongBreakMinutes", state.customLongBreakMinutes)
        root.put("autoStartBreak", state.autoStartBreak)
        root.put("autoStartFocus", state.autoStartFocus)
        root.put("longBreakInterval", state.longBreakInterval)
        root.put("strictFocusLock", state.strictFocusLock)
        root.put("overtimeEnabled", state.overtimeEnabled)
        root.put("onboardingSeen", state.onboardingSeen)

        val dateMapObj = JSONObject()
        state.focusMinutesByDate.forEach { (k, v) -> dateMapObj.put(k, v) }
        root.put("focusMinutesByDate", dateMapObj)

        val catMapObj = JSONObject()
        state.categoryMinutes.forEach { (k, v) -> catMapObj.put(k.name, v) }
        root.put("categoryMinutes", catMapObj)

        root.put("audioSettings", JSONObject().apply {
            put("rainVolume", state.audioSettings.rainVolume.toDouble())
            put("thunderVolume", state.audioSettings.thunderVolume.toDouble())
            put("fireplaceVolume", state.audioSettings.fireplaceVolume.toDouble())
            put("cafeVolume", state.audioSettings.cafeVolume.toDouble())
            put("birdsVolume", state.audioSettings.birdsVolume.toDouble())
            put("brownNoiseVolume", state.audioSettings.brownNoiseVolume.toDouble())
            put("lofiChordsVolume", state.audioSettings.lofiChordsVolume.toDouble())
            put("keyboardAsmrVolume", state.audioSettings.keyboardAsmrVolume.toDouble())
            put("selectedChime", state.audioSettings.selectedChime.name)
            put("isMuted", state.audioSettings.isMuted)
        })

        root.put("adSettings", JSONObject().apply {
            put("randomInterstitialEnabled", state.adSettings.randomInterstitialEnabled)
            put("interstitialProbability", state.adSettings.interstitialProbability)
            put("interstitialCooldownSec", state.adSettings.interstitialCooldownSec)
            put("proPlanAdsWatched", state.adSettings.proPlanAdsWatched)
            put("proPlanExpiresAtMs", state.adSettings.proPlanExpiresAtMs)
        })

        val tasksArray = JSONArray()
        state.tasks.forEach { t ->
            tasksArray.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("isCompleted", t.isCompleted)
                put("isPinned", t.isPinned)
                put("priority", t.priority.name)
                put("category", t.category.name)
                put("estimatedPomodoros", t.estimatedPomodoros)
                put("completedPomodoros", t.completedPomodoros)
                val subArr = JSONArray()
                t.subtasks.forEach { s ->
                    subArr.put(JSONObject().apply {
                        put("id", s.id)
                        put("title", s.title)
                        put("isDone", s.isDone)
                    })
                }
                put("subtasks", subArr)
            })
        }
        root.put("tasks", tasksArray)

        val habitsArray = JSONArray()
        state.habits.forEach { h ->
            habitsArray.put(JSONObject().apply {
                put("id", h.id)
                put("title", h.title)
                put("isCompletedToday", h.isCompletedToday)
                put("streak", h.streak)
            })
        }
        root.put("habits", habitsArray)

        val journalArray = JSONArray()
        state.journalEntries.forEach { j ->
            journalArray.put(JSONObject().apply {
                put("date", j.date)
                put("mood", j.mood)
                put("gratitude", j.gratitude)
            })
        }
        root.put("journalEntries", journalArray)

        return root.toString(2)
    }

    fun fromJsonString(jsonStr: String): CozySaveState {
        val root = JSONObject(jsonStr)

        fun <T : Enum<T>> enumOr(key: String, default: T, parse: (String) -> T): T =
            runCatching { parse(root.optString(key, default.name)) }.getOrDefault(default)

        fun parseDecor(key: String, fallback: Set<DecorItem>): Set<DecorItem> {
            val arr = root.optJSONArray(key) ?: return fallback
            val out = mutableSetOf<DecorItem>()
            for (i in 0 until arr.length()) {
                runCatching { DecorItem.valueOf(arr.getString(i)) }.getOrNull()?.let { out.add(it) }
            }
            return out
        }

        val tasksArr = root.optJSONArray("tasks")
        val tasks = if (tasksArr != null) {
            buildList {
                for (i in 0 until tasksArr.length()) {
                    val obj = tasksArr.getJSONObject(i)
                    val title = obj.optString("title", "").trim()
                    if (title.isNotEmpty()) {
                        val subArr = obj.optJSONArray("subtasks")
                        val subs = if (subArr != null) {
                            buildList {
                                for (k in 0 until subArr.length()) {
                                    val s = subArr.getJSONObject(k)
                                    val st = s.optString("title", "").trim()
                                    if (st.isNotEmpty()) {
                                        add(
                                            Subtask(
                                                id = s.optString("id", UUID.randomUUID().toString()),
                                                title = st,
                                                isDone = s.optBoolean("isDone", false)
                                            )
                                        )
                                    }
                                }
                            }
                        } else emptyList()

                        add(
                            FocusTask(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                title = title,
                                isCompleted = obj.optBoolean("isCompleted", false),
                                isPinned = obj.optBoolean("isPinned", false),
                                priority = runCatching { TaskPriority.valueOf(obj.optString("priority", "MEDIUM")) }
                                    .getOrDefault(TaskPriority.MEDIUM),
                                category = runCatching { TaskCategory.valueOf(obj.optString("category", "WORK")) }
                                    .getOrDefault(TaskCategory.WORK),
                                estimatedPomodoros = obj.optInt("estimatedPomodoros", 2).coerceIn(1, 12),
                                completedPomodoros = obj.optInt("completedPomodoros", 0).coerceAtLeast(0),
                                subtasks = subs
                            )
                        )
                    }
                }
            }
        } else CozySaveState.defaultTasks()

        val habitsArr = root.optJSONArray("habits")
        val habits = if (habitsArr != null && habitsArr.length() > 0) {
            buildList {
                for (i in 0 until habitsArr.length()) {
                    val obj = habitsArr.getJSONObject(i)
                    val title = obj.optString("title", "").trim()
                    if (title.isNotEmpty()) {
                        add(
                            DailyHabit(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                title = title,
                                isCompletedToday = obj.optBoolean("isCompletedToday", false),
                                streak = obj.optInt("streak", 0).coerceAtLeast(0)
                            )
                        )
                    }
                }
            }
        } else CozySaveState.defaultHabits()

        val journalArr = root.optJSONArray("journalEntries")
        val journalEntries = if (journalArr != null) {
            buildList {
                for (i in 0 until journalArr.length()) {
                    val obj = journalArr.getJSONObject(i)
                    add(
                        JournalEntry(
                            date = obj.optString("date", CozySaveState.todayDateString()),
                            mood = obj.optString("mood", "Calm"),
                            gratitude = obj.optString("gratitude", "")
                        )
                    )
                }
            }
        } else emptyList()

        val focusMapObj = root.optJSONObject("focusMinutesByDate")
        val focusMap = buildMap {
            if (focusMapObj != null) {
                val keys = focusMapObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, focusMapObj.optInt(k, 0).coerceAtLeast(0))
                }
            }
        }

        val catMapObj = root.optJSONObject("categoryMinutes")
        val catMap = buildMap {
            if (catMapObj != null) {
                TaskCategory.entries.forEach { cat ->
                    val v = catMapObj.optInt(cat.name, 0)
                    if (v > 0) put(cat, v)
                }
            }
        }

        val aObj = root.optJSONObject("audioSettings")
        val audio = AudioSettings(
            rainVolume = aObj?.optDouble("rainVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            thunderVolume = aObj?.optDouble("thunderVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            fireplaceVolume = aObj?.optDouble("fireplaceVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            cafeVolume = aObj?.optDouble("cafeVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            birdsVolume = aObj?.optDouble("birdsVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            brownNoiseVolume = aObj?.optDouble("brownNoiseVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            lofiChordsVolume = aObj?.optDouble("lofiChordsVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            keyboardAsmrVolume = aObj?.optDouble("keyboardAsmrVolume", 0.0)?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            selectedChime = runCatching {
                AlarmChime.valueOf(aObj?.optString("selectedChime", AlarmChime.COZY_BELL.name) ?: AlarmChime.COZY_BELL.name)
            }.getOrDefault(AlarmChime.COZY_BELL),
            isMuted = aObj?.optBoolean("isMuted", false) ?: false
        )

        val adObj = root.optJSONObject("adSettings")
        val adSettings = AdSettings(
            randomInterstitialEnabled = adObj?.optBoolean("randomInterstitialEnabled", true) ?: true,
            interstitialProbability = adObj?.optInt("interstitialProbability", 45)?.coerceIn(10, 100) ?: 45,
            interstitialCooldownSec = adObj?.optInt("interstitialCooldownSec", 90)?.coerceIn(15, 300) ?: 90,
            proPlanAdsWatched = adObj?.optInt("proPlanAdsWatched", 0)?.coerceIn(0, Constants.PRO_PLAN_ADS_REQUIRED - 1) ?: 0,
            proPlanExpiresAtMs = adObj?.optLong("proPlanExpiresAtMs", 0L)?.coerceAtLeast(0L) ?: 0L
        )

        return CozySaveState(
            cozyCoins = root.optInt("cozyCoins", 60).coerceAtLeast(0),
            totalFocusMinutes = root.optInt("totalFocusMinutes", 0).coerceAtLeast(0),
            totalSessionsCompleted = root.optInt("totalSessionsCompleted", 0).coerceAtLeast(0),
            xp = root.optInt("xp", 0).coerceAtLeast(0),
            homeTheme = enumOr("homeTheme", HomeScreenTheme.CLASSIC_CREAM) { HomeScreenTheme.valueOf(it) },
            roomName = root.optString("roomName", "Cozy Nook").ifBlank { "Cozy Nook" },
            atmosphere = enumOr("atmosphere", RoomAtmosphere.SUNNY_MORNING) { RoomAtmosphere.valueOf(it) },
            autoSyncWeather = root.optBoolean("autoSyncWeather", false),
            wallTheme = enumOr("wallTheme", WallTheme.WARM_OAT) { WallTheme.valueOf(it) },
            deskFinish = enumOr("deskFinish", DeskFinish.HONEY_OAK) { DeskFinish.valueOf(it) },
            rugStyle = enumOr("rugStyle", RugStyle.CREAM_WEAVE) { RugStyle.valueOf(it) },
            beverage = enumOr("beverage", BeverageChoice.MATCHA) { BeverageChoice.valueOf(it) },
            lampLit = root.optBoolean("lampLit", true),
            candleLit = root.optBoolean("candleLit", true),
            lightingWarmth = root.optDouble("lightingWarmth", 0.55).toFloat().coerceIn(0f, 1f),
            seasonalDecorEnabled = root.optBoolean("seasonalDecorEnabled", true),
            selectedPet = enumOr("selectedPet", DeskPet.CALICO_CAT) { DeskPet.valueOf(it) },
            petAccessory = enumOr("petAccessory", PetAccessory.NONE) { PetAccessory.valueOf(it) },
            petFriendshipXp = root.optInt("petFriendshipXp", 0).coerceAtLeast(0),
            petTreats = root.optInt("petTreats", 2).coerceAtLeast(0),
            lastPlantWateredDate = root.optString("lastPlantWateredDate", ""),
            unlockedDecor = parseDecor("unlockedDecor", setOf(DecorItem.MATCHA_MUG, DecorItem.DESK_LAMP)),
            enabledDecor = parseDecor("enabledDecor", setOf(DecorItem.MATCHA_MUG, DecorItem.DESK_LAMP)),
            tasks = tasks,
            scratchpadText = root.optString("scratchpadText", ""),
            habits = habits,
            lastHabitDate = root.optString("lastHabitDate", CozySaveState.todayDateString()),
            waterGlassesToday = root.optInt("waterGlassesToday", 0).coerceAtLeast(0),
            dailyQuestClaimedDate = root.optString("dailyQuestClaimedDate", ""),
            weeklyGoalMinutes = root.optInt("weeklyGoalMinutes", 300).coerceIn(30, 3000),
            focusMinutesByDate = focusMap,
            categoryMinutes = catMap,
            journalEntries = journalEntries,
            audioSettings = audio,
            adSettings = adSettings,
            timerPreset = enumOr("timerPreset", TimerPreset.POMODORO) { TimerPreset.valueOf(it) },
            customFocusMinutes = root.optInt("customFocusMinutes", 25).coerceIn(1, 180),
            customShortBreakMinutes = root.optInt("customShortBreakMinutes", 5).coerceIn(1, 60),
            customLongBreakMinutes = root.optInt("customLongBreakMinutes", 15).coerceIn(1, 90),
            autoStartBreak = root.optBoolean("autoStartBreak", false),
            autoStartFocus = root.optBoolean("autoStartFocus", false),
            longBreakInterval = root.optInt("longBreakInterval", 4).coerceIn(2, 5),
            strictFocusLock = root.optBoolean("strictFocusLock", false),
            overtimeEnabled = root.optBoolean("overtimeEnabled", true),
            onboardingSeen = root.optBoolean("onboardingSeen", false)
        )
    }

    fun toCsvAnalyticsString(state: CozySaveState): String {
        val sb = StringBuilder()
        sb.appendLine("Date,FocusMinutes")
        state.focusMinutesByDate.toSortedMap().forEach { (date, mins) ->
            sb.appendLine("$date,$mins")
        }
        sb.appendLine()
        sb.appendLine("MoodJournalDate,Mood,Gratitude")
        state.journalEntries.forEach { j ->
            val safeGratitude = j.gratitude.replace("\"", "\"\"")
            sb.appendLine("${j.date},${j.mood},\"$safeGratitude\"")
        }
        return sb.toString()
    }
}
