package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AudioMixerPanel
import com.example.ui.components.BreakTimeAdCard
import com.example.ui.components.CozyBannerAdSlot
import com.example.ui.components.CozyRoomCanvas
import com.example.ui.components.SessionCompleteDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.ShopPanel
import com.example.ui.components.StatsJournalPanel
import com.example.ui.components.TasksAndHabitsPanel
import com.example.ui.components.TimerPanel
import com.example.ui.components.formatSeconds
import com.example.ui.theme.CozyDeskTheme
import com.example.ui.theme.HomeScreenTheme
import com.example.ui.theme.LocalCozyPalette
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val widgetActionFlow = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)
        widgetActionFlow.value = intent?.getStringExtra(com.example.widgets.CozyWidgetUpdater.EXTRA_WIDGET_ACTION)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            val pendingWidgetAction by widgetActionFlow.collectAsStateWithLifecycle()
            CozyDeskAppRoot(
                pendingWidgetAction = pendingWidgetAction,
                onConsumeWidgetAction = { widgetActionFlow.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        widgetActionFlow.value = intent.getStringExtra(com.example.widgets.CozyWidgetUpdater.EXTRA_WIDGET_ACTION)
    }
}

@Composable
fun CozyDeskAppRoot(
    pendingWidgetAction: String? = null,
    onConsumeWidgetAction: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    LaunchedEffect(pendingWidgetAction) {
        if (pendingWidgetAction != null) {
            viewModel.handleWidgetLaunchAction(pendingWidgetAction)
            onConsumeWidgetAction()
        }
    }
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    CozyDeskTheme(homeTheme = saveState.homeTheme) {
        CozyDeskScreen(viewModel = viewModel)
    }
}

@Composable
fun CozyDeskScreen(
    viewModel: MainViewModel
) {
    val palette = LocalCozyPalette.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val timerMode by viewModel.timerMode.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.remainingSeconds.collectAsStateWithLifecycle()
    val elapsedFlowSeconds by viewModel.elapsedFlowSeconds.collectAsStateWithLifecycle()
    val totalSeconds by viewModel.totalSeconds.collectAsStateWithLifecycle()
    val overtimeSeconds by viewModel.overtimeSeconds.collectAsStateWithLifecycle()
    val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val completedSessionsCycle by viewModel.completedSessionsCycle.collectAsStateWithLifecycle()
    val catCelebrating by viewModel.catCelebrating.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val isRewardedPending by viewModel.isRewardedPending.collectAsStateWithLifecycle()
    val isInterstitialPending by viewModel.isInterstitialPending.collectAsStateWithLifecycle()
    val sessionCompleteData by viewModel.sessionCompleteData.collectAsStateWithLifecycle()

    val sdkStatus by viewModel.sdkStatus.collectAsStateWithLifecycle()
    val bannerState by viewModel.bannerState.collectAsStateWithLifecycle()
    val bannerReloadTrigger by viewModel.bannerReloadTrigger.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val isProActive = saveState.adSettings.isProActive(nowMillis)

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showThemeBar by remember { mutableStateOf(false) }
    var isZenMode by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Strict Focus Lock lifecycle observer
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Periodic idle/break check for smart random interstitials (every 4 minutes, never during active focus)
    LaunchedEffect(activity) {
        while (true) {
            delay(240_000L)
            viewModel.onIdleInterstitialTick(activity)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportSaveJson().toByteArray())
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportAnalyticsCsv().toByteArray())
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }
            }.getOrNull()?.let { jsonStr ->
                viewModel.importSaveJson(jsonStr)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    if (isZenMode) {
        BackHandler { isZenMode = false }
        ZenFullscreenOverlay(
            mode = timerMode,
            preset = saveState.timerPreset,
            remainingSeconds = remainingSeconds,
            elapsedFlowSeconds = elapsedFlowSeconds,
            overtimeSeconds = overtimeSeconds,
            isRunning = isTimerRunning,
            pinnedTaskTitle = saveState.tasks.firstOrNull { it.isPinned }?.title,
            onToggleStartPause = viewModel::toggleStartPause,
            onExitZen = { isZenMode = false }
        )
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
            containerColor = palette.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = palette.textPrimary,
                        contentColor = palette.cardSurface,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                CozyBannerAdSlot(
                    isProActive = isProActive,
                    sdkStatus = sdkStatus,
                    bannerState = bannerState,
                    bannerReloadTrigger = bannerReloadTrigger,
                    createBannerListener = viewModel::createBannerListener
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                CozyTopBar(
                    profileLevel = saveState.profileLevel,
                    isProActive = isProActive,
                    cozyCoins = saveState.cozyCoins,
                    isMuted = saveState.audioSettings.isMuted,
                    onToggleThemeBar = { showThemeBar = !showThemeBar },
                    onToggleMute = { viewModel.updateAudio { it.copy(isMuted = !it.isMuted) } },
                    onOpenSettings = { showSettingsDialog = true }
                )

                if (showThemeBar) {
                    HomeThemeQuickStrip(
                        currentTheme = saveState.homeTheme,
                        onSelectTheme = { theme ->
                            viewModel.selectHomeTheme(theme, activity)
                        }
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val isWide = maxWidth >= 720.dp
                    val pinnedTask = saveState.tasks.firstOrNull { it.isPinned }

                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CozyRoomCanvas(
                                    saveState = saveState,
                                    timerMode = timerMode,
                                    isTimerRunning = isTimerRunning,
                                    celebrating = catCelebrating,
                                    onAtmosphereChange = { viewModel.setAtmosphere(it, activity) },
                                    onPetClicked = viewModel::onPetClicked,
                                    onToggleLamp = viewModel::toggleLamp,
                                    onToggleCandle = viewModel::toggleCandle,
                                    onToggleVinyl = viewModel::toggleVinyl,
                                    onWaterPlant = viewModel::waterPlant
                                )
                                BreakTimeAdCard(
                                    timerMode = timerMode,
                                    isProActive = isProActive,
                                    isInterstitialPending = isInterstitialPending,
                                    onWatchBreakAd = {
                                        activity?.let { viewModel.onWatchBreakInterstitialAd(it, "BreakCard") }
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DashboardTabRow(
                                    selectedTab = selectedTab,
                                    onSelectTab = { viewModel.selectTab(it, activity) }
                                )
                                DashboardTabContent(
                                    selectedTab = selectedTab,
                                    saveState = saveState,
                                    nowMillis = nowMillis,
                                    timerMode = timerMode,
                                    remainingSeconds = remainingSeconds,
                                    elapsedFlowSeconds = elapsedFlowSeconds,
                                    totalSeconds = totalSeconds,
                                    overtimeSeconds = overtimeSeconds,
                                    isTimerRunning = isTimerRunning,
                                    completedSessionsCycle = completedSessionsCycle,
                                    pinnedTask = pinnedTask,
                                    aiCoachState = aiCoachState,
                                    isRewardedPending = isRewardedPending,
                                    onEnterZenMode = { isZenMode = true },
                                    viewModel = viewModel,
                                    activity = activity
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CozyRoomCanvas(
                                saveState = saveState,
                                timerMode = timerMode,
                                isTimerRunning = isTimerRunning,
                                celebrating = catCelebrating,
                                onAtmosphereChange = { viewModel.setAtmosphere(it, activity) },
                                onPetClicked = viewModel::onPetClicked,
                                onToggleLamp = viewModel::toggleLamp,
                                onToggleCandle = viewModel::toggleCandle,
                                onToggleVinyl = viewModel::toggleVinyl,
                                onWaterPlant = viewModel::waterPlant
                            )

                            DashboardTabRow(
                                selectedTab = selectedTab,
                                onSelectTab = { viewModel.selectTab(it, activity) }
                            )

                            DashboardTabContent(
                                selectedTab = selectedTab,
                                saveState = saveState,
                                nowMillis = nowMillis,
                                timerMode = timerMode,
                                remainingSeconds = remainingSeconds,
                                elapsedFlowSeconds = elapsedFlowSeconds,
                                totalSeconds = totalSeconds,
                                overtimeSeconds = overtimeSeconds,
                                isTimerRunning = isTimerRunning,
                                completedSessionsCycle = completedSessionsCycle,
                                pinnedTask = pinnedTask,
                                aiCoachState = aiCoachState,
                                isRewardedPending = isRewardedPending,
                                onEnterZenMode = { isZenMode = true },
                                viewModel = viewModel,
                                activity = activity
                            )

                            BreakTimeAdCard(
                                timerMode = timerMode,
                                isProActive = isProActive,
                                isInterstitialPending = isInterstitialPending,
                                onWatchBreakAd = {
                                    activity?.let { viewModel.onWatchBreakInterstitialAd(it, "BreakCard") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    sessionCompleteData?.let { data ->
        SessionCompleteDialog(
            minutesFocused = data.minutesFocused,
            coinsEarned = data.coinsEarned,
            xpEarned = data.xpEarned,
            strictBonusApplied = data.strictBonusApplied,
            canDoubleWithAd = data.canDoubleWithAd,
            isRewardedPending = isRewardedPending,
            onWatchDoubleRewardAd = {
                activity?.let { viewModel.onWatchRewardedAd(it, RewardedPurpose.SESSION_DOUBLE) }
            },
            onContinueToBreak = { viewModel.dismissSessionCompleteAndStartBreak(activity) }
        )
    }

    if (!saveState.onboardingSeen) {
        OnboardingWelcomeDialog(
            onDismiss = { viewModel.markOnboardingSeen(true) }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            saveState = saveState,
            nowMillis = nowMillis,
            onSelectHomeTheme = { viewModel.selectHomeTheme(it, activity) },
            onUpdateTimerAutomation = viewModel::updateTimerAutomation,
            onAdjustWeeklyGoal = viewModel::adjustWeeklyGoal,
            onOpenProPlanInShop = { viewModel.selectTab(DashboardTab.SHOP, activity) },
            onExportSave = { exportJsonLauncher.launch("cozy_desk_save.json") },
            onImportSave = { importJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
            onExportCsv = { exportCsvLauncher.launch("cozy_desk_stats.csv") },
            onReplayOnboarding = { viewModel.markOnboardingSeen(false) },
            onResetData = viewModel::resetAllProgress,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
private fun CozyTopBar(
    profileLevel: Int,
    isProActive: Boolean,
    cozyCoins: Int,
    isMuted: Boolean,
    onToggleThemeBar: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalCozyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = Constants.APP_NAME,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isProActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.primary)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.cardSurface
                        )
                    }
                }
            }
            Text(
                text = "Lv.$profileLevel Sanctuary",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.tertiarySoft)
                    .border(1.dp, palette.border, RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
                    .testTag("top_cozy_coins_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "Cozy Coins",
                        tint = palette.goldCoin,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$cozyCoins",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }

            IconButton(
                onClick = onToggleThemeBar,
                modifier = Modifier.size(48.dp).testTag("top_theme_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Switch home screen theme",
                    tint = palette.primary
                )
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.size(48.dp).testTag("top_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Unmute audio" else "Mute audio",
                    tint = if (isMuted) palette.primary else palette.textPrimary
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp).testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = palette.textPrimary
                )
            }
        }
    }
}

@Composable
private fun HomeThemeQuickStrip(
    currentTheme: HomeScreenTheme,
    onSelectTheme: (HomeScreenTheme) -> Unit
) {
    val palette = LocalCozyPalette.current
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(HomeScreenTheme.entries) { theme ->
            val sel = theme == currentTheme
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) palette.primarySoft else palette.cardSurface)
                    .border(if (sel) 1.5.dp else 1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                    .clickable { onSelectTheme(theme) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("quick_theme_${theme.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(theme.badgeHex)))
                Text(theme.label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
            }
        }
    }
}

@Composable
private fun DashboardTabRow(
    selectedTab: DashboardTab,
    onSelectTab: (DashboardTab) -> Unit
) {
    val palette = LocalCozyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.softSand)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        DashboardTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) palette.cardSurface else palette.softSand)
                    .clickable { onSelectTab(tab) }
                    .minimumInteractiveComponentSize()
                    .padding(vertical = 8.dp)
                    .testTag("tab_${tab.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) palette.primary else palette.textSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun DashboardTabContent(
    selectedTab: DashboardTab,
    saveState: CozySaveState,
    nowMillis: Long,
    timerMode: TimerMode,
    remainingSeconds: Int,
    elapsedFlowSeconds: Int,
    totalSeconds: Int,
    overtimeSeconds: Int,
    isTimerRunning: Boolean,
    completedSessionsCycle: Int,
    pinnedTask: FocusTask?,
    aiCoachState: AiCoachState,
    isRewardedPending: Boolean,
    onEnterZenMode: () -> Unit,
    viewModel: MainViewModel,
    activity: Activity?
) {
    when (selectedTab) {
        DashboardTab.TIMER -> TimerPanel(
            mode = timerMode,
            preset = saveState.timerPreset,
            remainingSeconds = remainingSeconds,
            elapsedFlowSeconds = elapsedFlowSeconds,
            totalSeconds = totalSeconds,
            overtimeSeconds = overtimeSeconds,
            isRunning = isTimerRunning,
            pinnedTask = pinnedTask,
            strictFocusLock = saveState.strictFocusLock,
            customFocusMinutes = saveState.customFocusMinutes,
            completedSessionsCycle = completedSessionsCycle,
            longBreakInterval = saveState.longBreakInterval,
            onSelectPreset = viewModel::selectTimerPreset,
            onSelectMode = viewModel::selectTimerMode,
            onAdjustMinutes = viewModel::adjustTimerMinutes,
            onSetCustomFocusMinutes = viewModel::setCustomFocusMinutes,
            onToggleStrictLock = viewModel::toggleStrictLock,
            onToggleStartPause = viewModel::toggleStartPause,
            onReset = viewModel::resetTimer,
            onSkip = { viewModel.skipTimerPhase(activity) },
            onExtendFiveMinutes = viewModel::extendFiveMinutes,
            onEnterZenMode = onEnterZenMode
        )

        DashboardTab.TASKS -> TasksAndHabitsPanel(
            saveState = saveState,
            aiCoachState = aiCoachState,
            onAddTask = viewModel::addTask,
            onToggleTask = viewModel::toggleTaskCompleted,
            onPinTask = viewModel::pinTask,
            onDeleteTask = viewModel::deleteTask,
            onAddSubtask = viewModel::addSubtask,
            onToggleSubtask = viewModel::toggleSubtask,
            onBreakDownTask = viewModel::breakDownTaskWithAi,
            onUseOfflineBreakdown = viewModel::applyOfflineBreakdown,
            onScratchpadChange = viewModel::updateScratchpad,
            onAddHabit = viewModel::addHabit,
            onToggleHabit = viewModel::toggleHabit,
            onDeleteHabit = viewModel::deleteHabit,
            onAddWaterGlass = viewModel::addWaterGlass,
            onClaimDailyQuest = viewModel::claimDailyQuest
        )

        DashboardTab.SHOP -> ShopPanel(
            saveState = saveState,
            nowMillis = nowMillis,
            isRewardedAdPending = isRewardedPending,
            onWatchShopRewardedAd = {
                activity?.let { viewModel.onWatchRewardedAd(it, RewardedPurpose.SHOP_COINS) }
            },
            onWatchMysteryGiftAd = {
                activity?.let { viewModel.onWatchRewardedAd(it, RewardedPurpose.MYSTERY_GIFT) }
            },
            onWatchProPlanAd = {
                activity?.let { viewModel.onWatchRewardedAd(it, RewardedPurpose.PRO_PLAN) }
            },
            onBuyOrToggleDecor = viewModel::buyOrToggleDecor,
            onSelectHomeTheme = { viewModel.selectHomeTheme(it, activity) },
            onSaveRoomName = viewModel::saveRoomName,
            onSelectWallTheme = viewModel::selectWallTheme,
            onSelectDeskFinish = viewModel::selectDeskFinish,
            onSelectRugStyle = viewModel::selectRugStyle,
            onSelectBeverage = viewModel::selectBeverage,
            onSetLightingWarmth = viewModel::setLightingWarmth,
            onToggleAutoSyncWeather = viewModel::toggleAutoSyncWeather,
            onToggleSeasonalDecor = viewModel::toggleSeasonalDecor,
            onSelectPet = viewModel::selectPet,
            onSelectPetAccessory = viewModel::selectPetAccessory,
            onFeedPetTreat = viewModel::feedPetTreat,
            onHeadpatPet = viewModel::headpatPet,
            onPlayPetToy = viewModel::playPetToy,
            onShowMessage = viewModel::showToast
        )

        DashboardTab.MIXER -> AudioMixerPanel(
            audioSettings = saveState.audioSettings,
            onApplyPreset = viewModel::applyAudioPreset,
            onUpdateAudio = viewModel::updateAudio,
            onTestChime = viewModel::testChime
        )

        DashboardTab.STATS -> StatsJournalPanel(
            saveState = saveState,
            onSaveJournalEntry = viewModel::saveJournalEntry
        )
    }
}

@Composable
private fun ZenFullscreenOverlay(
    mode: TimerMode,
    preset: TimerPreset,
    remainingSeconds: Int,
    elapsedFlowSeconds: Int,
    overtimeSeconds: Int,
    isRunning: Boolean,
    pinnedTaskTitle: String?,
    onToggleStartPause: () -> Unit,
    onExitZen: () -> Unit
) {
    val palette = LocalCozyPalette.current
    val sec = when {
        preset == TimerPreset.FLOWTIME && mode == TimerMode.FOCUS -> elapsedFlowSeconds
        overtimeSeconds > 0 -> overtimeSeconds
        else -> remainingSeconds
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onExitZen,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp)
                .size(48.dp)
                .testTag("exit_zen_mode_button")
        ) {
            Icon(Icons.Rounded.FullscreenExit, contentDescription = "Exit Zen Mode", tint = palette.textPrimary)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Rounded.Spa, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(36.dp))
            Text(mode.label, style = MaterialTheme.typography.titleLarge, color = palette.secondary)
            Text(
                text = if (overtimeSeconds > 0) "+${formatSeconds(sec)}" else formatSeconds(sec),
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary
            )
            if (pinnedTaskTitle != null) {
                Text(
                    text = pinnedTaskTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onToggleStartPause,
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.cardSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Icon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isRunning) "Pause Focus" else "Resume Focus")
            }
        }
    }
}

@Composable
private fun OnboardingWelcomeDialog(onDismiss: () -> Unit) {
    val palette = LocalCozyPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.background,
        title = { Text("Welcome to Cozy Desk!", color = palette.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• Pick your favorite Home Screen Theme from the Palette icon anytime.", color = palette.textSecondary)
                Text("• Start focus sessions to grow your desk plant, earn Cozy Coins, and level up your pet.", color = palette.textSecondary)
                Text("• Tap the lamp, candle, vinyl player, or pet right inside the room!", color = palette.textSecondary)
                Text("• Mix 8 procedural ambient sounds and break down big tasks with Gemini.", color = palette.textSecondary)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("onboarding_done_button")) {
                Text("Let's Focus!", color = palette.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
