package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.AdLoadState
import com.example.Constants
import com.example.SdkStatus
import com.example.TimerMode
import com.example.ui.theme.LocalCozyPalette
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun CozyBannerAdSlot(
    isProActive: Boolean,
    sdkStatus: SdkStatus,
    bannerState: AdLoadState,
    bannerReloadTrigger: Int,
    createBannerListener: () -> BannerView.IListener,
    modifier: Modifier = Modifier
) {
    if (isProActive) return

    val palette = LocalCozyPalette.current
    val context = LocalContext.current
    val activity = remember(context) { context.findAdActivity() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.softSand)
            .border(1.dp, palette.border)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("footer_banner_ad_slot"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "Advertisement",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.border, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (activity != null) {
                val bannerView = remember(activity) {
                    BannerView(
                        activity,
                        Constants.BANNER_PLACEMENT_ID,
                        UnityBannerSize(320, 50)
                    ).apply {
                        listener = createBannerListener()
                    }
                }

                var lastLoadedTrigger by remember { mutableIntStateOf(-1) }
                LaunchedEffect(sdkStatus, bannerReloadTrigger) {
                    if (sdkStatus == SdkStatus.INITIALIZED && bannerReloadTrigger != lastLoadedTrigger) {
                        lastLoadedTrigger = bannerReloadTrigger
                        bannerView.load()
                    }
                }

                DisposableEffect(bannerView) {
                    onDispose { bannerView.destroy() }
                }

                AndroidView(
                    factory = { bannerView },
                    modifier = Modifier.testTag("unity_banner_android_view")
                )
            }

            if (bannerState != AdLoadState.READY) {
                Text(
                    text = "Cozy Sponsor Banner • ${Constants.BANNER_PLACEMENT_ID}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun BreakTimeAdCard(
    timerMode: TimerMode,
    isProActive: Boolean,
    isInterstitialPending: Boolean,
    onWatchBreakAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    val visible = timerMode != TimerMode.FOCUS && !isProActive
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.secondarySoft)
                .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(14.dp)
                .testTag("break_time_ad_card"),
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
                        imageVector = Icons.Rounded.Coffee,
                        contentDescription = "Break time",
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Break-Time Sponsor",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = "Advertisement",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            Text(
                text = "Rest your eyes during your break. Hidden automatically when Focus resumes.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            FilledTonalButton(
                onClick = onWatchBreakAd,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = palette.tertiarySoft,
                    contentColor = palette.textPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("break_time_ad_button")
            ) {
                if (isInterstitialPending) {
                    CircularProgressIndicator(
                        color = palette.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Loading ad...")
                } else {
                    Text("View Break Sponsor (${Constants.INTERSTITIAL_PLACEMENT_ID})")
                }
            }
        }
    }
}

@Composable
fun SessionCompleteDialog(
    minutesFocused: Int,
    coinsEarned: Int,
    xpEarned: Int,
    strictBonusApplied: Boolean,
    canDoubleWithAd: Boolean,
    isRewardedPending: Boolean,
    onWatchDoubleRewardAd: () -> Unit,
    onContinueToBreak: () -> Unit
) {
    val palette = LocalCozyPalette.current
    AlertDialog(
        onDismissRequest = onContinueToBreak,
        containerColor = palette.background,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Session complete",
                    tint = palette.primary
                )
                Text(
                    text = "Cozy Focus Complete!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "You stayed present for $minutesFocused focused minutes. Your desk companion is cheering!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "Coins earned",
                            tint = palette.goldCoin
                        )
                        Text(
                            text = "+$coinsEarned Coins",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "+$xpEarned XP" + if (strictBonusApplied) " (+20% Strict)" else "",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondary
                    )
                }

                if (canDoubleWithAd) {
                    Button(
                        onClick = onWatchDoubleRewardAd,
                        enabled = !isRewardedPending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.cardSurface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("session_double_rewarded_button")
                    ) {
                        if (isRewardedPending) {
                            CircularProgressIndicator(
                                color = palette.cardSurface,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Loading Rewarded Ad...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = "Watch ad",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("2x Double Coins & +20 Pet XP (Watch Ad)")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onContinueToBreak,
                modifier = Modifier.testTag("session_complete_continue_button")
            ) {
                Text("Start Cozy Break", color = palette.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private tailrec fun Context.findAdActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findAdActivity()
    else -> null
}
