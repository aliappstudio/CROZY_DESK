package com.example

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.components.AudioPreset
import com.example.ui.theme.HomeScreenTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.UUID

enum class DashboardTab(val label: String) {
    TIMER("Timer"),
    TASKS("Tasks"),
    SHOP("Shop"),
    MIXER("Audio"),
    STATS("Stats")
}

data class SessionCompleteData(
    val minutesFocused: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val strictBonusApplied: Boolean,
    val canDoubleWithAd: Boolean
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CozyRepository(application)
    private val unityAdsManager = UnityAdsManager(application)
    private val audioEngine = CozyAudioEngine()
    private val aiFocusCoach = AiFocusCoach()

    val saveState: StateFlow<CozySaveState> = repository.saveStateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CozySaveState()
    )

    val sdkStatus: StateFlow<SdkStatus> = unityAdsManager.sdkStatus
    val rewardedState: StateFlow<AdLoadState> = unityAdsManager.rewardedState
    val interstitialState: StateFlow<AdLoadState> = unityAdsManager.interstitialState
    val bannerState: StateFlow<AdLoadState> = unityAdsManager.bannerState
    val bannerReloadTrigger: StateFlow<Int> = unityAdsManager.bannerReloadTrigger
    val rawErrorText: StateFlow<String?> = unityAdsManager.rawErrorText
    val adLogs: StateFlow<List<AdLogEntry>> = unityAdsManager.adLogs

    fun createBannerListener() = unityAdsManager.createBannerListener()

    private val _selectedTab = MutableStateFlow(DashboardTab.TIMER)
    val selectedTab: StateFlow<DashboardTab> = _selectedTab.asStateFlow()

    private val _timerMode = MutableStateFlow(TimerMode.FOCUS)
    val timerMode: StateFlow<TimerMode> = _timerMode.asStateFlow()

    private val _totalSeconds = MutableStateFlow(25 * 60)
    val totalSeconds: StateFlow<Int> = _totalSeconds.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(25 * 60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _elapsedFlowSeconds = MutableStateFlow(0)
    val elapsedFlowSeconds: StateFlow<Int> = _elapsedFlowSeconds.asStateFlow()

    private val _overtimeSeconds = MutableStateFlow(0)
    val overtimeSeconds: StateFlow<Int> = _overtimeSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _completedSessionsCycle = MutableStateFlow(0)
    val completedSessionsCycle: StateFlow<Int> = _completedSessionsCycle.asStateFlow()

    private val _catCelebrating = MutableStateFlow(false)
    val catCelebrating: StateFlow<Boolean> = _catCelebrating.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachState>(AiCoachState.Idle)
    val aiCoachState: StateFlow<AiCoachState> = _aiCoachState.asStateFlow()

    private val _isRewardedPending = MutableStateFlow(false)
    val isRewardedPending: StateFlow<Boolean> = _isRewardedPending.asStateFlow()

    private val _isInterstitialPending = MutableStateFlow(false)
    val isInterstitialPending: StateFlow<Boolean> = _isInterstitialPending.asStateFlow()

    private val _sessionCompleteData = MutableStateFlow<SessionCompleteData?>(null)
    val sessionCompleteData: StateFlow<SessionCompleteData?> = _sessionCompleteData.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var timerJob: Job? = null
    private var strictLockViolated = false
    private var lastSessionCoinsForDouble = 0

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    init {
        unityAdsManager.initialize()

        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }

        viewModelScope.launch {
            saveState.collect { state ->
                audioEngine.updateSettings(state.audioSettings)
                if (state.autoSyncWeather) {
                    val synced = syncedAtmosphereForHour()
                    if (state.atmosphere != synced) {
                        repository.updateState { it.copy(atmosphere = synced) }
                    }
                }
            }
        }

        viewModelScope.launch {
            unityAdsManager.userEvents.collect { event ->
                when (event) {
                    is AdsUserEvent.Message -> _snackbarMessages.tryEmit(event.text)
                    is AdsUserEvent.RewardEarned -> handleRewardedAdComplete(event)
                }
            }
        }
    }

    private suspend fun handleRewardedAdComplete(event: AdsUserEvent.RewardEarned) {
        when (event.purpose) {
            RewardedPurpose.SHOP_COINS -> {
                repository.updateState { it.copy(cozyCoins = it.cozyCoins + event.coins) }
                _snackbarMessages.tryEmit(event.message)
            }

            RewardedPurpose.SESSION_DOUBLE -> {
                val bonus = lastSessionCoinsForDouble.coerceAtLeast(10)
                repository.updateState {
                    it.copy(
                        cozyCoins = it.cozyCoins + bonus,
                        petFriendshipXp = it.petFriendshipXp + 20
                    )
                }
                _sessionCompleteData.value = _sessionCompleteData.value?.copy(canDoubleWithAd = false)
                _snackbarMessages.tryEmit("Doubled! +$bonus Cozy Coins & +20 Pet XP.")
            }

            RewardedPurpose.MYSTERY_GIFT -> {
                var rewardMsg = ""
                repository.updateState { state ->
                    val locked = DecorItem.entries.filter { it !in state.unlockedDecor }
                    if (locked.isNotEmpty()) {
                        val gift = locked.random()
                        rewardMsg = "Mystery Box unlocked ${gift.title}!"
                        state.copy(
                            unlockedDecor = state.unlockedDecor + gift,
                            enabledDecor = state.enabledDecor + gift
                        )
                    } else {
                        rewardMsg = "All decor owned! +3 Pet Treats & +${Constants.MYSTERY_BOX_BONUS_COINS} Coins!"
                        state.copy(
                            petTreats = state.petTreats + 3,
                            cozyCoins = state.cozyCoins + Constants.MYSTERY_BOX_BONUS_COINS
                        )
                    }
                }
                _snackbarMessages.tryEmit(rewardMsg)
            }

            RewardedPurpose.PRO_PLAN -> {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                var proUnlocked = false
                var watchedCount = 0
                repository.updateState { state ->
                    val next = state.adSettings.proPlanAdsWatched + 1
                    if (next >= Constants.PRO_PLAN_ADS_REQUIRED) {
                        proUnlocked = true
                        watchedCount = Constants.PRO_PLAN_ADS_REQUIRED
                        state.copy(
                            adSettings = state.adSettings.copy(
                                proPlanAdsWatched = 0,
                                proPlanExpiresAtMs = now + Constants.PRO_PLAN_DURATION_MS
                            )
                        )
                    } else {
                        watchedCount = next
                        state.copy(
                            adSettings = state.adSettings.copy(proPlanAdsWatched = next)
                        )
                    }
                }
                _snackbarMessages.tryEmit(
                    if (proUnlocked) "Pro Plan unlocked for 1 Day (24h)! Ad-Free active."
                    else "Pro Plan progress: $watchedCount/${Constants.PRO_PLAN_ADS_REQUIRED} ads watched!"
                )
            }
        }
    }

    private fun isFocusActive(): Boolean = _timerMode.value == TimerMode.FOCUS && _isTimerRunning.value

    fun showToast(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    fun handleWidgetLaunchAction(action: String?) {
        when (action) {
            com.example.widgets.CozyWidgetUpdater.ACTION_START_FOCUS -> {
                _selectedTab.value = DashboardTab.TIMER
                if (!_isTimerRunning.value || _timerMode.value != TimerMode.FOCUS) {
                    selectTimerMode(TimerMode.FOCUS)
                    toggleStartPause()
                }
            }
            com.example.widgets.CozyWidgetUpdater.ACTION_OPEN_TASKS -> {
                _selectedTab.value = DashboardTab.TASKS
            }
        }
    }

    fun selectTab(tab: DashboardTab, activity: Activity?) {
        audioEngine.playSoftPop()
        if (_selectedTab.value != tab) {
            _selectedTab.value = tab
            unityAdsManager.tryTriggerSmartInterstitial(
                activity = activity,
                reason = "Tab:${tab.label}",
                adSettings = saveState.value.adSettings,
                isFocusActive = isFocusActive()
            )
        }
    }

    fun selectHomeTheme(theme: HomeScreenTheme, activity: Activity?) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(homeTheme = theme) }
            _snackbarMessages.tryEmit("Theme switched to ${theme.label}")
        }
        unityAdsManager.tryTriggerSmartInterstitial(
            activity = activity,
            reason = "Theme:${theme.label}",
            adSettings = saveState.value.adSettings,
            isFocusActive = isFocusActive()
        )
    }

    fun cycleHomeTheme(activity: Activity?) {
        val all = HomeScreenTheme.entries
        val next = all[(all.indexOf(saveState.value.homeTheme) + 1) % all.size]
        selectHomeTheme(next, activity)
    }

    fun setAtmosphere(atmosphere: RoomAtmosphere, activity: Activity?) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(atmosphere = atmosphere, autoSyncWeather = false) }
        }
        unityAdsManager.tryTriggerSmartInterstitial(
            activity = activity,
            reason = "Weather:${atmosphere.label}",
            adSettings = saveState.value.adSettings,
            isFocusActive = isFocusActive()
        )
    }

    fun onIdleInterstitialTick(activity: Activity?) {
        unityAdsManager.tryTriggerSmartInterstitial(
            activity = activity,
            reason = "IdleInterval",
            adSettings = saveState.value.adSettings,
            isFocusActive = isFocusActive()
        )
    }

    // Room interactions & customization
    fun onPetClicked() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(petFriendshipXp = it.petFriendshipXp + 4) }
        }
    }

    fun toggleLamp() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(lampLit = !it.lampLit) }
        }
    }

    fun toggleCandle() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(candleLit = !it.candleLit) }
        }
    }

    fun toggleVinyl() {
        audioEngine.playSoftPop()
        updateAudio { s ->
            val next = if (s.lofiChordsVolume > 0.02f) 0f else 0.55f
            s.copy(lofiChordsVolume = next, isMuted = false)
        }
    }

    fun waterPlant() {
        audioEngine.playSoftPop()
        val today = CozySaveState.todayDateString()
        viewModelScope.launch {
            var wateredNow = false
            repository.updateState { state ->
                if (state.lastPlantWateredDate != today) {
                    wateredNow = true
                    state.copy(
                        lastPlantWateredDate = today,
                        petFriendshipXp = state.petFriendshipXp + 10
                    )
                } else state
            }
            if (wateredNow) {
                _snackbarMessages.tryEmit("Plant watered! +10% coin boost active today.")
            }
        }
    }

    fun saveRoomName(name: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(roomName = name.take(24)) }
        }
    }

    fun selectWallTheme(wall: WallTheme) = updateRoomField { it.copy(wallTheme = wall) }
    fun selectDeskFinish(desk: DeskFinish) = updateRoomField { it.copy(deskFinish = desk) }
    fun selectRugStyle(rug: RugStyle) = updateRoomField { it.copy(rugStyle = rug) }
    fun selectBeverage(bev: BeverageChoice) = updateRoomField { it.copy(beverage = bev) }
    fun setLightingWarmth(warmth: Float) {
        viewModelScope.launch { repository.updateState { it.copy(lightingWarmth = warmth.coerceIn(0f, 1f)) } }
    }
    fun toggleAutoSyncWeather(enabled: Boolean) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState {
                it.copy(
                    autoSyncWeather = enabled,
                    atmosphere = if (enabled) syncedAtmosphereForHour() else it.atmosphere
                )
            }
        }
    }
    fun toggleSeasonalDecor(enabled: Boolean) = updateRoomField { it.copy(seasonalDecorEnabled = enabled) }

    fun selectPet(pet: DeskPet) = updateRoomField { it.copy(selectedPet = pet) }
    fun selectPetAccessory(acc: PetAccessory) = updateRoomField { it.copy(petAccessory = acc) }

    fun feedPetTreat() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            var fed = false
            repository.updateState { state ->
                if (state.petTreats > 0) {
                    fed = true
                    state.copy(petTreats = state.petTreats - 1, petFriendshipXp = state.petFriendshipXp + 25)
                } else state
            }
            if (fed) _snackbarMessages.tryEmit("${saveState.value.selectedPet.label} loved the treat! +25 Pet XP")
        }
    }

    fun headpatPet() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(petFriendshipXp = it.petFriendshipXp + 8) }
            _snackbarMessages.tryEmit("Warm purrs! +8 Pet XP")
        }
    }

    fun playPetToy() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(petFriendshipXp = it.petFriendshipXp + 10) }
            _snackbarMessages.tryEmit("Playtime boost! +10 Pet XP")
        }
    }

    private fun updateRoomField(transform: (CozySaveState) -> CozySaveState) {
        audioEngine.playSoftPop()
        viewModelScope.launch { repository.updateState(transform) }
    }

    private fun syncedAtmosphereForHour(): RoomAtmosphere {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..11 -> RoomAtmosphere.SUNNY_MORNING
            in 12..16 -> RoomAtmosphere.RAINY_AFTERNOON
            in 17..19 -> RoomAtmosphere.GOLDEN_SUNSET
            else -> RoomAtmosphere.COZY_NIGHT
        }
    }

    // Timer Engine
    fun selectTimerPreset(preset: TimerPreset) {
        audioEngine.playSoftPop()
        timerJob?.cancel()
        _isTimerRunning.value = false
        _overtimeSeconds.value = 0
        _elapsedFlowSeconds.value = 0
        viewModelScope.launch {
            repository.updateState { it.copy(timerPreset = preset) }
        }
        val mode = _timerMode.value
        val mins = minutesFor(preset, mode, saveState.value)
        _totalSeconds.value = mins * 60
        _remainingSeconds.value = mins * 60
    }

    fun selectTimerMode(mode: TimerMode) {
        audioEngine.playSoftPop()
        timerJob?.cancel()
        _isTimerRunning.value = false
        _overtimeSeconds.value = 0
        _elapsedFlowSeconds.value = 0
        _timerMode.value = mode
        val mins = minutesFor(saveState.value.timerPreset, mode, saveState.value)
        _totalSeconds.value = mins * 60
        _remainingSeconds.value = mins * 60
    }

    fun setCustomFocusMinutes(minutes: Int) {
        if (_isTimerRunning.value) return
        val safe = minutes.coerceIn(1, 180)
        _totalSeconds.value = safe * 60
        _remainingSeconds.value = safe * 60
        viewModelScope.launch {
            repository.updateState { it.copy(customFocusMinutes = safe) }
        }
    }

    fun adjustTimerMinutes(delta: Int) {
        if (_isTimerRunning.value) return
        audioEngine.playSoftPop()
        val state = saveState.value
        val mode = _timerMode.value
        val currentMins = (_totalSeconds.value / 60).coerceAtLeast(1)
        val nextMins = (currentMins + delta).coerceIn(1, 180)
        _totalSeconds.value = nextMins * 60
        _remainingSeconds.value = nextMins * 60
        viewModelScope.launch {
            repository.updateState { s ->
                when (mode) {
                    TimerMode.FOCUS -> s.copy(timerPreset = TimerPreset.CUSTOM, customFocusMinutes = nextMins)
                    TimerMode.SHORT_BREAK -> s.copy(customShortBreakMinutes = nextMins)
                    TimerMode.LONG_BREAK -> s.copy(customLongBreakMinutes = nextMins)
                }
            }
        }
    }

    fun extendFiveMinutes() {
        audioEngine.playSoftPop()
        _totalSeconds.value += 300
        _remainingSeconds.value += 300
        _snackbarMessages.tryEmit("+5 minutes added.")
    }

    fun toggleStrictLock(enabled: Boolean) {
        audioEngine.playSoftPop()
        viewModelScope.launch { repository.updateState { it.copy(strictFocusLock = enabled) } }
    }

    fun onAppBackgrounded() {
        if (saveState.value.strictFocusLock && isFocusActive()) {
            strictLockViolated = true
            _snackbarMessages.tryEmit("Come back to your desk! Strict Lock +20% bonus paused.")
        }
    }

    fun toggleStartPause() {
        audioEngine.playSoftPop()
        if (_isTimerRunning.value) {
            timerJob?.cancel()
            _isTimerRunning.value = false
        } else {
            if (_timerMode.value == TimerMode.FOCUS) {
                strictLockViolated = false
            }
            startTicker()
        }
    }

    fun resetTimer() {
        audioEngine.playSoftPop()
        timerJob?.cancel()
        _isTimerRunning.value = false
        _overtimeSeconds.value = 0
        _elapsedFlowSeconds.value = 0
        val mins = minutesFor(saveState.value.timerPreset, _timerMode.value, saveState.value)
        _totalSeconds.value = mins * 60
        _remainingSeconds.value = mins * 60
    }

    fun skipTimerPhase(activity: Activity?) {
        audioEngine.playSoftPop()
        timerJob?.cancel()
        _isTimerRunning.value = false
        _overtimeSeconds.value = 0
        val nextMode = when (_timerMode.value) {
            TimerMode.FOCUS -> TimerMode.SHORT_BREAK
            TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK -> TimerMode.FOCUS
        }
        selectTimerMode(nextMode)
        unityAdsManager.tryTriggerSmartInterstitial(
            activity = activity,
            reason = "SkipTimer",
            adSettings = saveState.value.adSettings,
            isFocusActive = false
        )
    }

    private fun startTicker() {
        timerJob?.cancel()
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            val isFlowFocus = saveState.value.timerPreset == TimerPreset.FLOWTIME && _timerMode.value == TimerMode.FOCUS
            if (isFlowFocus) {
                while (isActive) {
                    delay(1_000L)
                    _elapsedFlowSeconds.value += 1
                    if (_elapsedFlowSeconds.value % 600 == 0) {
                        awardFlowtimeMilestone()
                    }
                }
            } else {
                while (isActive && _remainingSeconds.value > 0) {
                    delay(1_000L)
                    _remainingSeconds.value = (_remainingSeconds.value - 1).coerceAtLeast(0)
                }
                if (_remainingSeconds.value == 0) {
                    handleTimerFinished()
                    if (saveState.value.overtimeEnabled && _timerMode.value == TimerMode.FOCUS) {
                        while (isActive) {
                            delay(1_000L)
                            _overtimeSeconds.value += 1
                        }
                    }
                }
            }
        }
    }

    private suspend fun awardFlowtimeMilestone() {
        val today = CozySaveState.todayDateString()
        repository.updateState { s ->
            val prevToday = s.focusMinutesByDate[today] ?: 0
            s.copy(
                cozyCoins = s.cozyCoins + 5,
                totalFocusMinutes = s.totalFocusMinutes + 10,
                xp = s.xp + 20,
                petFriendshipXp = s.petFriendshipXp + 10,
                focusMinutesByDate = s.focusMinutesByDate + (today to (prevToday + 10))
            )
        }
        audioEngine.playCompletionChime()
        _snackbarMessages.tryEmit("Flowtime 10m milestone! +5 Coins & +20 XP")
    }

    private suspend fun handleTimerFinished() {
        audioEngine.playCompletionChime()
        val state = saveState.value
        val finishedMode = _timerMode.value

        if (finishedMode == TimerMode.FOCUS) {
            if (!state.overtimeEnabled) _isTimerRunning.value = false
            val earnedMinutes = (_totalSeconds.value / 60).coerceAtLeast(1)
            val waterMult = if (state.isPlantWateredToday) 1.1f else 1.0f
            val strictBonusApplied = state.strictFocusLock && !strictLockViolated
            val strictMult = if (strictBonusApplied) 1.2f else 1.0f
            val coinsEarned = (earnedMinutes * waterMult * strictMult).toInt().coerceAtLeast(1)
            val xpEarned = earnedMinutes * 2
            val today = CozySaveState.todayDateString()

            lastSessionCoinsForDouble = coinsEarned

            repository.updateState { s ->
                val pinned = s.tasks.firstOrNull { it.isPinned }
                val updatedTasks = if (pinned != null) {
                    s.tasks.map {
                        if (it.id == pinned.id) it.copy(completedPomodoros = it.completedPomodoros + 1) else it
                    }
                } else s.tasks

                val cat = pinned?.category ?: TaskCategory.WORK
                val prevToday = s.focusMinutesByDate[today] ?: 0
                val prevCat = s.categoryMinutes[cat] ?: 0

                s.copy(
                    cozyCoins = s.cozyCoins + coinsEarned,
                    totalFocusMinutes = s.totalFocusMinutes + earnedMinutes,
                    totalSessionsCompleted = s.totalSessionsCompleted + 1,
                    xp = s.xp + xpEarned,
                    petFriendshipXp = s.petFriendshipXp + 15,
                    tasks = updatedTasks,
                    focusMinutesByDate = s.focusMinutesByDate + (today to (prevToday + earnedMinutes)),
                    categoryMinutes = s.categoryMinutes + (cat to (prevCat + earnedMinutes))
                )
            }

            _completedSessionsCycle.value += 1
            _catCelebrating.value = true
            launchCelebrationReset()

            _sessionCompleteData.value = SessionCompleteData(
                minutesFocused = earnedMinutes,
                coinsEarned = coinsEarned,
                xpEarned = xpEarned,
                strictBonusApplied = strictBonusApplied,
                canDoubleWithAd = true
            )
        } else {
            _isTimerRunning.value = false
            _snackbarMessages.tryEmit("Break finished! Ready for a cozy focus session.")
            selectTimerMode(TimerMode.FOCUS)
            if (state.autoStartFocus) startTicker()
        }
    }

    fun dismissSessionCompleteAndStartBreak(activity: Activity?) {
        timerJob?.cancel()
        _isTimerRunning.value = false
        val overtimeBonusCoins = _overtimeSeconds.value / 60
        _overtimeSeconds.value = 0
        _sessionCompleteData.value = null

        if (overtimeBonusCoins > 0) {
            viewModelScope.launch {
                repository.updateState {
                    it.copy(
                        cozyCoins = it.cozyCoins + overtimeBonusCoins,
                        totalFocusMinutes = it.totalFocusMinutes + overtimeBonusCoins
                    )
                }
                _snackbarMessages.tryEmit("+$overtimeBonusCoins Overtime bonus coins!")
            }
        }

        val state = saveState.value
        val nextBreak = if (_completedSessionsCycle.value % state.longBreakInterval == 0) {
            TimerMode.LONG_BREAK
        } else {
            TimerMode.SHORT_BREAK
        }
        selectTimerMode(nextBreak)
        if (state.autoStartBreak) startTicker()

        unityAdsManager.tryTriggerSmartInterstitial(
            activity = activity,
            reason = "SessionComplete",
            adSettings = state.adSettings,
            isFocusActive = false
        )
    }

    private fun launchCelebrationReset() {
        viewModelScope.launch {
            delay(4_500L)
            _catCelebrating.value = false
        }
    }

    private fun minutesFor(preset: TimerPreset, mode: TimerMode, state: CozySaveState): Int {
        if (preset == TimerPreset.CUSTOM || mode != TimerMode.FOCUS) {
            return when (mode) {
                TimerMode.FOCUS -> state.customFocusMinutes
                TimerMode.SHORT_BREAK -> state.customShortBreakMinutes
                TimerMode.LONG_BREAK -> state.customLongBreakMinutes
            }
        }
        return when (mode) {
            TimerMode.FOCUS -> preset.focusMin.coerceAtLeast(1)
            TimerMode.SHORT_BREAK -> preset.shortMin
            TimerMode.LONG_BREAK -> preset.longMin
        }
    }

    // Tasks, Subtasks, Scratchpad, Habits, Hydration, Quests
    fun addTask(title: String, priority: TaskPriority, category: TaskCategory, estPomodoros: Int) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                val newTask = FocusTask(
                    title = title,
                    isPinned = state.tasks.none { it.isPinned },
                    priority = priority,
                    category = category,
                    estimatedPomodoros = estPomodoros
                )
                state.copy(tasks = listOf(newTask) + state.tasks)
            }
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            var rewarded = false
            repository.updateState { state ->
                val updated = state.tasks.map { task ->
                    if (task.id == taskId) {
                        if (!task.isCompleted) rewarded = true
                        task.copy(isCompleted = !task.isCompleted)
                    } else task
                }
                state.copy(
                    tasks = updated,
                    cozyCoins = state.cozyCoins + if (rewarded) Constants.TASK_COMPLETE_BONUS_COINS else 0,
                    xp = state.xp + if (rewarded) 15 else 0
                )
            }
            if (rewarded) _snackbarMessages.tryEmit("Task done! +${Constants.TASK_COMPLETE_BONUS_COINS} Coins & +15 XP.")
        }
    }

    fun pinTask(taskId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                state.copy(tasks = state.tasks.map { it.copy(isPinned = it.id == taskId && !it.isPinned) })
            }
        }
    }

    fun deleteTask(taskId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                state.copy(tasks = state.tasks.filterNot { it.id == taskId })
            }
        }
    }

    fun addSubtask(taskId: String, title: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                state.copy(
                    tasks = state.tasks.map { t ->
                        if (t.id == taskId) t.copy(subtasks = t.subtasks + Subtask(title = title)) else t
                    }
                )
            }
        }
    }

    fun toggleSubtask(taskId: String, subtaskId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                state.copy(
                    tasks = state.tasks.map { t ->
                        if (t.id == taskId) {
                            t.copy(subtasks = t.subtasks.map { s -> if (s.id == subtaskId) s.copy(isDone = !s.isDone) else s })
                        } else t
                    }
                )
            }
        }
    }

    fun breakDownTaskWithAi(goal: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            _aiCoachState.value = AiCoachState.Loading
            val result = aiFocusCoach.breakDownGoal(goal)
            _aiCoachState.value = result
            if (result is AiCoachState.Success) {
                repository.updateState { state ->
                    val hasPinned = state.tasks.any { it.isPinned }
                    val newTasks = result.steps.mapIndexed { idx, step ->
                        FocusTask(title = step, isPinned = !hasPinned && idx == 0)
                    }
                    state.copy(tasks = newTasks + state.tasks)
                }
                _snackbarMessages.tryEmit("Added ${result.steps.size} cozy micro-steps from Gemini!")
            }
        }
    }

    fun applyOfflineBreakdown(goal: String) {
        audioEngine.playSoftPop()
        val steps = aiFocusCoach.offlineTemplateSteps(goal)
        _aiCoachState.value = AiCoachState.Idle
        viewModelScope.launch {
            repository.updateState { state ->
                val hasPinned = state.tasks.any { it.isPinned }
                val newTasks = steps.mapIndexed { idx, step ->
                    FocusTask(title = step, isPinned = !hasPinned && idx == 0)
                }
                state.copy(tasks = newTasks + state.tasks)
            }
            _snackbarMessages.tryEmit("Added 3 cozy micro-steps!")
        }
    }

    fun updateScratchpad(text: String) {
        viewModelScope.launch {
            repository.updateState { it.copy(scratchpadText = text) }
        }
    }

    fun addHabit(title: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { state ->
                state.copy(habits = state.habits + DailyHabit(id = UUID.randomUUID().toString(), title = title))
            }
        }
    }

    fun toggleHabit(habitId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            var earned = false
            repository.updateState { state ->
                val updatedHabits = state.habits.map { habit ->
                    if (habit.id == habitId) {
                        val nowDone = !habit.isCompletedToday
                        if (nowDone) earned = true
                        habit.copy(
                            isCompletedToday = nowDone,
                            streak = if (nowDone) habit.streak + 1 else (habit.streak - 1).coerceAtLeast(0)
                        )
                    } else habit
                }
                state.copy(
                    habits = updatedHabits,
                    cozyCoins = state.cozyCoins + if (earned) Constants.HABIT_COMPLETE_BONUS_COINS else 0
                )
            }
            if (earned) _snackbarMessages.tryEmit("Habit checked! +${Constants.HABIT_COMPLETE_BONUS_COINS} Cozy Coins.")
        }
    }

    fun deleteHabit(habitId: String) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState { it.copy(habits = it.habits.filterNot { h -> h.id == habitId }) }
        }
    }

    fun addWaterGlass() {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            var hitGoal = false
            repository.updateState { state ->
                val next = (state.waterGlassesToday + 1).coerceAtMost(8)
                if (state.waterGlassesToday < 8 && next == 8) hitGoal = true
                state.copy(
                    waterGlassesToday = next,
                    cozyCoins = state.cozyCoins + if (hitGoal) 10 else 0
                )
            }
            if (hitGoal) _snackbarMessages.tryEmit("8/8 glasses hydrated! +10 Cozy Coins")
        }
    }

    fun claimDailyQuest() {
        audioEngine.playSoftPop()
        val today = CozySaveState.todayDateString()
        viewModelScope.launch {
            repository.updateState { state ->
                if (state.dailyQuestClaimedDate == today) state
                else state.copy(
                    dailyQuestClaimedDate = today,
                    cozyCoins = state.cozyCoins + 25,
                    petTreats = state.petTreats + 1
                )
            }
            _snackbarMessages.tryEmit("Daily Quest claimed! +25 Coins & +1 Pet Treat!")
        }
    }

    fun saveJournalEntry(mood: String, gratitude: String) {
        audioEngine.playSoftPop()
        val today = CozySaveState.todayDateString()
        viewModelScope.launch {
            repository.updateState { state ->
                val entry = JournalEntry(date = today, mood = mood, gratitude = gratitude)
                state.copy(
                    journalEntries = listOf(entry) + state.journalEntries,
                    cozyCoins = state.cozyCoins + 5,
                    xp = state.xp + 15
                )
            }
            _snackbarMessages.tryEmit("Journal saved! +5 Coins & +15 XP")
        }
    }

    fun buyOrToggleDecor(item: DecorItem) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            var toastMsg: String? = null
            repository.updateState { state ->
                if (item in state.unlockedDecor) {
                    val nextEnabled = if (item in state.enabledDecor) state.enabledDecor - item else state.enabledDecor + item
                    state.copy(enabledDecor = nextEnabled)
                } else if (state.cozyCoins >= item.cost) {
                    toastMsg = "Unlocked ${item.title}!"
                    state.copy(
                        cozyCoins = state.cozyCoins - item.cost,
                        unlockedDecor = state.unlockedDecor + item,
                        enabledDecor = state.enabledDecor + item
                    )
                } else {
                    toastMsg = "Need ${item.cost - state.cozyCoins} more Cozy Coins."
                    state
                }
            }
            toastMsg?.let { _snackbarMessages.tryEmit(it) }
        }
    }

    // Audio
    fun applyAudioPreset(preset: AudioPreset) {
        audioEngine.playSoftPop()
        val next = when (preset) {
            AudioPreset.RAINY_STUDY -> AudioSettings(rainVolume = 0.65f, thunderVolume = 0.25f, lofiChordsVolume = 0.45f, selectedChime = saveState.value.audioSettings.selectedChime)
            AudioPreset.COZY_CAFE -> AudioSettings(cafeVolume = 0.60f, rainVolume = 0.20f, keyboardAsmrVolume = 0.35f, selectedChime = saveState.value.audioSettings.selectedChime)
            AudioPreset.NIGHT_LOFI -> AudioSettings(fireplaceVolume = 0.55f, lofiChordsVolume = 0.60f, selectedChime = saveState.value.audioSettings.selectedChime)
            AudioPreset.DEEP_FOCUS -> AudioSettings(brownNoiseVolume = 0.65f, selectedChime = saveState.value.audioSettings.selectedChime)
            AudioPreset.SILENT -> AudioSettings(selectedChime = saveState.value.audioSettings.selectedChime)
        }
        updateAudio { next }
    }

    fun updateAudio(transform: (AudioSettings) -> AudioSettings) {
        viewModelScope.launch {
            repository.updateState { it.copy(audioSettings = transform(it.audioSettings)) }
        }
    }

    fun testChime(chime: AlarmChime = saveState.value.audioSettings.selectedChime) {
        audioEngine.playCompletionChime(chime)
    }

    // Settings, Automation, Onboarding & Supporter
    fun updateTimerAutomation(autoBreak: Boolean, autoFocus: Boolean, longBreakInterval: Int, overtime: Boolean) {
        viewModelScope.launch {
            repository.updateState {
                it.copy(
                    autoStartBreak = autoBreak,
                    autoStartFocus = autoFocus,
                    longBreakInterval = longBreakInterval.coerceIn(2, 5),
                    overtimeEnabled = overtime
                )
            }
        }
    }

    fun adjustWeeklyGoal(delta: Int) {
        audioEngine.playSoftPop()
        viewModelScope.launch {
            repository.updateState {
                it.copy(weeklyGoalMinutes = (it.weeklyGoalMinutes + delta).coerceIn(30, 3000))
            }
        }
    }

    fun updateAdSettings(transform: (AdSettings) -> AdSettings) {
        viewModelScope.launch {
            repository.updateState { it.copy(adSettings = transform(it.adSettings)) }
        }
    }

    fun markOnboardingSeen(seen: Boolean = true) {
        viewModelScope.launch {
            repository.updateState { it.copy(onboardingSeen = seen) }
        }
    }

    fun exportSaveJson(): String = CozyJsonCodec.toJsonString(saveState.value)
    fun exportAnalyticsCsv(): String = CozyJsonCodec.toCsvAnalyticsString(saveState.value)

    fun importSaveJson(rawJson: String) {
        viewModelScope.launch {
            runCatching { repository.importJson(rawJson) }
                .onSuccess { _snackbarMessages.tryEmit("Cozy Desk save imported!") }
                .onFailure { _snackbarMessages.tryEmit("Invalid save JSON file.") }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAll()
            resetTimer()
            _snackbarMessages.tryEmit("All Cozy Desk progress reset.")
        }
    }

    // Unity Ads Actions
    fun reloadAds() = unityAdsManager.reloadAll()

    fun onWatchRewardedAd(activity: Activity, purpose: RewardedPurpose) {
        if (_isRewardedPending.value) return
        if (rewardedState.value == AdLoadState.SHOWING || interstitialState.value == AdLoadState.SHOWING) return

        if (rewardedState.value == AdLoadState.READY) {
            unityAdsManager.showRewarded(activity, purpose)
            return
        }

        _isRewardedPending.value = true
        if (rewardedState.value == AdLoadState.IDLE || rewardedState.value == AdLoadState.FAILED) {
            unityAdsManager.loadRewarded()
        }

        viewModelScope.launch {
            try {
                val ready = withTimeoutOrNull(30_000L) {
                    rewardedState.first { it == AdLoadState.READY }
                }
                if (ready != null && !activity.isFinishing && !activity.isDestroyed) {
                    unityAdsManager.showRewarded(activity, purpose)
                } else if (ready == null) {
                    _snackbarMessages.tryEmit("No rewarded ad available right now, please try again")
                }
            } finally {
                _isRewardedPending.value = false
            }
        }
    }

    fun onWatchBreakInterstitialAd(activity: Activity, reason: String = "BreakCard") {
        if (_isInterstitialPending.value) return
        if (interstitialState.value == AdLoadState.SHOWING || rewardedState.value == AdLoadState.SHOWING) return

        if (interstitialState.value == AdLoadState.READY) {
            unityAdsManager.showInterstitial(activity, reason)
            return
        }

        _isInterstitialPending.value = true
        if (interstitialState.value == AdLoadState.IDLE || interstitialState.value == AdLoadState.FAILED) {
            unityAdsManager.loadInterstitial()
        }

        viewModelScope.launch {
            try {
                val ready = withTimeoutOrNull(30_000L) {
                    interstitialState.first { it == AdLoadState.READY }
                }
                if (ready != null && !activity.isFinishing && !activity.isDestroyed) {
                    unityAdsManager.showInterstitial(activity, reason)
                } else if (ready == null) {
                    _snackbarMessages.tryEmit("No interstitial ad available right now, please try again")
                }
            } finally {
                _isInterstitialPending.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
