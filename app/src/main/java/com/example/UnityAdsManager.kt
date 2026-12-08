package com.example

import android.app.Activity
import android.content.Context
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class SdkStatus {
    IDLE,
    INITIALIZING,
    INITIALIZED,
    FAILED
}

enum class AdLoadState {
    IDLE,
    LOADING,
    READY,
    SHOWING,
    FAILED
}

enum class RewardedPurpose {
    SHOP_COINS,
    SESSION_DOUBLE,
    MYSTERY_GIFT,
    PRO_PLAN
}

data class AdLogEntry(
    val timestamp: String,
    val placement: String,
    val detail: String
)

sealed interface AdsUserEvent {
    data class Message(val text: String) : AdsUserEvent
    data class RewardEarned(
        val purpose: RewardedPurpose,
        val coins: Int,
        val message: String
    ) : AdsUserEvent
}

class UnityAdsManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _sdkStatus = MutableStateFlow(SdkStatus.IDLE)
    val sdkStatus: StateFlow<SdkStatus> = _sdkStatus.asStateFlow()

    private val _rewardedState = MutableStateFlow(AdLoadState.IDLE)
    val rewardedState: StateFlow<AdLoadState> = _rewardedState.asStateFlow()

    private val _interstitialState = MutableStateFlow(AdLoadState.IDLE)
    val interstitialState: StateFlow<AdLoadState> = _interstitialState.asStateFlow()

    private val _bannerState = MutableStateFlow(AdLoadState.IDLE)
    val bannerState: StateFlow<AdLoadState> = _bannerState.asStateFlow()

    private val _bannerReloadTrigger = MutableStateFlow(0)
    val bannerReloadTrigger: StateFlow<Int> = _bannerReloadTrigger.asStateFlow()

    private val _rawErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _rawErrorText = MutableStateFlow<String?>(null)
    val rawErrorText: StateFlow<String?> = _rawErrorText.asStateFlow()

    private val _adLogs = MutableStateFlow<List<AdLogEntry>>(emptyList())
    val adLogs: StateFlow<List<AdLogEntry>> = _adLogs.asStateFlow()

    private val _userEvents = MutableSharedFlow<AdsUserEvent>(extraBufferCapacity = 16)
    val userEvents: SharedFlow<AdsUserEvent> = _userEvents.asSharedFlow()

    private var rewardedRetryJob: Job? = null
    private var interstitialRetryJob: Job? = null
    private var bannerRetryJob: Job? = null

    private var pendingRewardedPurpose: RewardedPurpose = RewardedPurpose.SHOP_COINS
    private var lastInterstitialShownMs: Long = 0L

    private fun appendLog(placement: String, detail: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        _adLogs.value = (listOf(AdLogEntry(time, placement, detail)) + _adLogs.value).take(30)
    }

    private fun setSlotError(slot: String, errorText: String) {
        val updated = _rawErrors.value.toMutableMap().apply { put(slot, errorText) }
        _rawErrors.value = updated
        _rawErrorText.value = updated.values.joinToString("\n")
    }

    private fun clearSlotError(slot: String) {
        if (!_rawErrors.value.containsKey(slot)) return
        val updated = _rawErrors.value.toMutableMap().apply { remove(slot) }
        _rawErrors.value = updated
        _rawErrorText.value = if (updated.isEmpty()) null else updated.values.joinToString("\n")
    }

    fun initialize() {
        if (_sdkStatus.value == SdkStatus.INITIALIZING || _sdkStatus.value == SdkStatus.INITIALIZED) {
            return
        }
        _sdkStatus.value = SdkStatus.INITIALIZING
        appendLog("SDK", "Initializing Game ID ${Constants.UNITY_GAME_ID}")

        UnityAds.initialize(
            appContext,
            Constants.UNITY_GAME_ID,
            Constants.TEST_MODE,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    scope.launch {
                        _sdkStatus.value = SdkStatus.INITIALIZED
                        clearSlotError("Init")
                        appendLog("SDK", "Initialized")
                        loadRewarded()
                        loadInterstitial()
                        requestBannerLoad()
                    }
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError?,
                    message: String?
                ) {
                    scope.launch {
                        _sdkStatus.value = SdkStatus.FAILED
                        val msg = "Init [${error?.name ?: "UNKNOWN"}]: ${message ?: ""}"
                        setSlotError("Init", msg)
                        appendLog("SDK", msg)
                    }
                }
            }
        )
    }

    fun reloadAll() {
        appendLog("SDK", "Manual reload triggered")
        if (_sdkStatus.value != SdkStatus.INITIALIZED) {
            _sdkStatus.value = SdkStatus.IDLE
            initialize()
            return
        }
        loadRewarded()
        loadInterstitial()
        requestBannerLoad()
    }

    fun requestBannerLoad() {
        if (_sdkStatus.value != SdkStatus.INITIALIZED) return
        bannerRetryJob?.cancel()
        _bannerState.value = AdLoadState.LOADING
        _bannerReloadTrigger.value += 1
    }

    fun createBannerListener(): BannerView.IListener {
        return object : BannerView.IListener {
            override fun onBannerLoaded(bannerAdView: BannerView?) {
                scope.launch {
                    _bannerState.value = AdLoadState.READY
                    clearSlotError("Banner")
                    appendLog(Constants.BANNER_PLACEMENT_ID, "Banner loaded")
                }
            }

            override fun onBannerShown(bannerAdView: BannerView?) = Unit

            override fun onBannerClick(bannerAdView: BannerView?) {
                scope.launch { appendLog(Constants.BANNER_PLACEMENT_ID, "Banner clicked") }
            }

            override fun onBannerFailedToLoad(
                bannerAdView: BannerView?,
                errorInfo: BannerErrorInfo?
            ) {
                scope.launch {
                    _bannerState.value = AdLoadState.FAILED
                    val msg = "Banner [${Constants.BANNER_PLACEMENT_ID}] [${errorInfo?.errorCode?.name ?: "UNKNOWN"}]: ${errorInfo?.errorMessage ?: ""}"
                    setSlotError("Banner", msg)
                    appendLog(Constants.BANNER_PLACEMENT_ID, "Load failed: ${errorInfo?.errorCode?.name ?: "UNKNOWN"}")
                    scheduleBannerRetry()
                }
            }

            override fun onBannerLeftApplication(bannerAdView: BannerView?) = Unit
        }
    }

    private fun scheduleBannerRetry() {
        bannerRetryJob?.cancel()
        bannerRetryJob = scope.launch {
            delay(5_000L)
            if (_sdkStatus.value == SdkStatus.INITIALIZED && _bannerState.value != AdLoadState.READY) {
                requestBannerLoad()
            }
        }
    }

    fun loadRewarded() {
        if (_sdkStatus.value != SdkStatus.INITIALIZED) {
            if (_sdkStatus.value == SdkStatus.IDLE || _sdkStatus.value == SdkStatus.FAILED) {
                initialize()
            }
            return
        }
        if (_rewardedState.value == AdLoadState.SHOWING) return
        rewardedRetryJob?.cancel()
        _rewardedState.value = AdLoadState.LOADING

        UnityAds.load(Constants.REWARDED_PLACEMENT_ID, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String?) {
                scope.launch {
                    _rewardedState.value = AdLoadState.READY
                    clearSlotError("Rewarded")
                    appendLog(Constants.REWARDED_PLACEMENT_ID, "Rewarded READY")
                }
            }

            override fun onUnityAdsFailedToLoad(
                placementId: String?,
                error: UnityAds.UnityAdsLoadError?,
                message: String?
            ) {
                scope.launch {
                    _rewardedState.value = AdLoadState.FAILED
                    val msg = "Load [$placementId] [${error?.name ?: "UNKNOWN"}]: ${message ?: ""}"
                    setSlotError("Rewarded", msg)
                    appendLog(Constants.REWARDED_PLACEMENT_ID, "Load failed: ${error?.name ?: "UNKNOWN"}")
                    scheduleRewardedRetry()
                }
            }
        })
    }

    fun loadInterstitial() {
        if (_sdkStatus.value != SdkStatus.INITIALIZED) {
            if (_sdkStatus.value == SdkStatus.IDLE || _sdkStatus.value == SdkStatus.FAILED) {
                initialize()
            }
            return
        }
        if (_interstitialState.value == AdLoadState.SHOWING) return
        interstitialRetryJob?.cancel()
        _interstitialState.value = AdLoadState.LOADING

        UnityAds.load(Constants.INTERSTITIAL_PLACEMENT_ID, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String?) {
                scope.launch {
                    _interstitialState.value = AdLoadState.READY
                    clearSlotError("Interstitial")
                    appendLog(Constants.INTERSTITIAL_PLACEMENT_ID, "Interstitial READY")
                }
            }

            override fun onUnityAdsFailedToLoad(
                placementId: String?,
                error: UnityAds.UnityAdsLoadError?,
                message: String?
            ) {
                scope.launch {
                    _interstitialState.value = AdLoadState.FAILED
                    val msg = "Load [$placementId] [${error?.name ?: "UNKNOWN"}]: ${message ?: ""}"
                    setSlotError("Interstitial", msg)
                    appendLog(Constants.INTERSTITIAL_PLACEMENT_ID, "Load failed: ${error?.name ?: "UNKNOWN"}")
                    scheduleInterstitialRetry()
                }
            }
        })
    }

    private fun scheduleRewardedRetry() {
        rewardedRetryJob?.cancel()
        rewardedRetryJob = scope.launch {
            delay(5_000L)
            if (_sdkStatus.value == SdkStatus.INITIALIZED && _rewardedState.value != AdLoadState.READY) {
                loadRewarded()
            }
        }
    }

    private fun scheduleInterstitialRetry() {
        interstitialRetryJob?.cancel()
        interstitialRetryJob = scope.launch {
            delay(5_000L)
            if (_sdkStatus.value == SdkStatus.INITIALIZED && _interstitialState.value != AdLoadState.READY) {
                loadInterstitial()
            }
        }
    }

    fun showRewarded(activity: Activity, purpose: RewardedPurpose = RewardedPurpose.SHOP_COINS) {
        pendingRewardedPurpose = purpose
        _rewardedState.value = AdLoadState.SHOWING
        appendLog(Constants.REWARDED_PLACEMENT_ID, "Showing (${purpose.name})")
        UnityAds.show(
            activity,
            Constants.REWARDED_PLACEMENT_ID,
            UnityAdsShowOptions(),
            createShowListener(isInterstitial = false)
        )
    }

    fun showInterstitial(activity: Activity, reason: String = "Manual") {
        lastInterstitialShownMs = System.currentTimeMillis()
        _interstitialState.value = AdLoadState.SHOWING
        appendLog(Constants.INTERSTITIAL_PLACEMENT_ID, "Showing ($reason)")
        UnityAds.show(
            activity,
            Constants.INTERSTITIAL_PLACEMENT_ID,
            UnityAdsShowOptions(),
            createShowListener(isInterstitial = true)
        )
    }

    fun tryTriggerSmartInterstitial(
        activity: Activity?,
        reason: String,
        adSettings: AdSettings,
        isFocusActive: Boolean
    ): Boolean {
        if (activity == null || activity.isFinishing || activity.isDestroyed) return false
        if (adSettings.isProActive() || !adSettings.randomInterstitialEnabled) return false
        if (isFocusActive) {
            appendLog(Constants.INTERSTITIAL_PLACEMENT_ID, "Skipped ($reason): Focus active")
            return false
        }
        if (_interstitialState.value == AdLoadState.SHOWING || _rewardedState.value == AdLoadState.SHOWING) {
            return false
        }

        val elapsedSec = (System.currentTimeMillis() - lastInterstitialShownMs) / 1000L
        if (lastInterstitialShownMs > 0L && elapsedSec < adSettings.interstitialCooldownSec) {
            appendLog(
                Constants.INTERSTITIAL_PLACEMENT_ID,
                "Cooldown ${adSettings.interstitialCooldownSec - elapsedSec}s ($reason)"
            )
            return false
        }

        val roll = Random.nextInt(1, 101)
        if (roll > adSettings.interstitialProbability) {
            appendLog(
                Constants.INTERSTITIAL_PLACEMENT_ID,
                "Skipped roll $roll > ${adSettings.interstitialProbability}% ($reason)"
            )
            return false
        }

        if (_interstitialState.value != AdLoadState.READY) {
            appendLog(Constants.INTERSTITIAL_PLACEMENT_ID, "Not ready ($reason) -> reloading")
            loadInterstitial()
            return false
        }

        showInterstitial(activity, reason)
        return true
    }

    private fun createShowListener(isInterstitial: Boolean): IUnityAdsShowListener {
        return object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                placementId: String?,
                error: UnityAds.UnityAdsShowError?,
                message: String?
            ) {
                scope.launch {
                    val slot = if (isInterstitial) "Interstitial" else "Rewarded"
                    val errMsg = "Show [$placementId] [${error?.name ?: "UNKNOWN"}]: ${message ?: ""}"
                    setSlotError(slot, errMsg)
                    appendLog(placementId ?: slot, "Show failed: ${error?.name ?: "UNKNOWN"}")
                    _userEvents.tryEmit(
                        AdsUserEvent.Message("Ad unavailable [${error?.name ?: "UNKNOWN"}]: ${message ?: ""}")
                    )
                    resetAndLoadNext(isInterstitial)
                }
            }

            override fun onUnityAdsShowStart(placementId: String?) {
                scope.launch {
                    appendLog(placementId ?: "Ad", "Impression started")
                }
            }

            override fun onUnityAdsShowClick(placementId: String?) {
                scope.launch {
                    appendLog(placementId ?: "Ad", "Ad clicked")
                }
            }

            override fun onUnityAdsShowComplete(
                placementId: String?,
                state: UnityAds.UnityAdsShowCompletionState?
            ) {
                scope.launch {
                    appendLog(placementId ?: "Ad", "Completed: ${state?.name ?: "UNKNOWN"}")
                    if (!isInterstitial) {
                        if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                            when (pendingRewardedPurpose) {
                                RewardedPurpose.SHOP_COINS -> {
                                    _userEvents.tryEmit(
                                        AdsUserEvent.RewardEarned(
                                            purpose = RewardedPurpose.SHOP_COINS,
                                            coins = Constants.SHOP_AD_REWARD_COINS,
                                            message = "Earned +${Constants.SHOP_AD_REWARD_COINS} Cozy Coins!"
                                        )
                                    )
                                }
                                RewardedPurpose.SESSION_DOUBLE -> {
                                    _userEvents.tryEmit(
                                        AdsUserEvent.RewardEarned(
                                            purpose = RewardedPurpose.SESSION_DOUBLE,
                                            coins = 0,
                                            message = "2x Session Coins & +20 Pet XP!"
                                        )
                                    )
                                }
                                RewardedPurpose.MYSTERY_GIFT -> {
                                    _userEvents.tryEmit(
                                        AdsUserEvent.RewardEarned(
                                            purpose = RewardedPurpose.MYSTERY_GIFT,
                                            coins = 0,
                                            message = "Mystery Gift Box opened!"
                                        )
                                    )
                                }
                                RewardedPurpose.PRO_PLAN -> {
                                    _userEvents.tryEmit(
                                        AdsUserEvent.RewardEarned(
                                            purpose = RewardedPurpose.PRO_PLAN,
                                            coins = 0,
                                            message = "Pro Plan progress updated!"
                                        )
                                    )
                                }
                            }
                        } else if (state == UnityAds.UnityAdsShowCompletionState.SKIPPED) {
                            _userEvents.tryEmit(
                                AdsUserEvent.Message("Ad skipped. Finish the short ad to earn your reward.")
                            )
                        }
                    }
                    resetAndLoadNext(isInterstitial)
                }
            }
        }
    }

    private fun resetAndLoadNext(isInterstitial: Boolean) {
        if (isInterstitial) {
            _interstitialState.value = AdLoadState.IDLE
            loadInterstitial()
        } else {
            _rewardedState.value = AdLoadState.IDLE
            loadRewarded()
        }
    }
}
