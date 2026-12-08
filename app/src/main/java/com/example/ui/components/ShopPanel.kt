package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BeverageChoice
import com.example.Constants
import com.example.CozySaveState
import com.example.DecorItem
import com.example.DeskFinish
import com.example.DeskPet
import com.example.PetAccessory
import com.example.RugStyle
import com.example.WallTheme
import com.example.ui.theme.HomeScreenTheme
import com.example.ui.theme.LocalCozyPalette

private enum class ShopSubTab(val label: String) {
    THEMES_ROOM("Themes & Room"),
    PET_CARE("Pet Care"),
    DECOR("Decor (18)")
}

@Composable
fun ShopPanel(
    saveState: CozySaveState,
    nowMillis: Long,
    isRewardedAdPending: Boolean,
    onWatchShopRewardedAd: () -> Unit,
    onWatchMysteryGiftAd: () -> Unit,
    onWatchProPlanAd: () -> Unit,
    onBuyOrToggleDecor: (DecorItem) -> Unit,
    onSelectHomeTheme: (HomeScreenTheme) -> Unit,
    onSaveRoomName: (String) -> Unit,
    onSelectWallTheme: (WallTheme) -> Unit,
    onSelectDeskFinish: (DeskFinish) -> Unit,
    onSelectRugStyle: (RugStyle) -> Unit,
    onSelectBeverage: (BeverageChoice) -> Unit,
    onSetLightingWarmth: (Float) -> Unit,
    onToggleAutoSyncWeather: (Boolean) -> Unit,
    onToggleSeasonalDecor: (Boolean) -> Unit,
    onSelectPet: (DeskPet) -> Unit,
    onSelectPetAccessory: (PetAccessory) -> Unit,
    onFeedPetTreat: () -> Unit,
    onHeadpatPet: () -> Unit,
    onPlayPetToy: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    var subTab by remember { mutableStateOf(ShopSubTab.THEMES_ROOM) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Coin Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Cozy Studio & Shop",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = "Themes, Pet Care & ${saveState.unlockedDecor.size}/${DecorItem.entries.size} Decor",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.tertiarySoft)
                    .border(1.dp, palette.border, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "Cozy Coins",
                    tint = palette.goldCoin,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${saveState.cozyCoins}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }
        }

        // Rewarded Ad Placements: +50 Coins + Mystery Gift Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onWatchShopRewardedAd,
                enabled = !isRewardedAdPending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.cardSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.1f)
                    .heightIn(min = 48.dp)
                    .testTag("watch_rewarded_ad_button")
            ) {
                if (isRewardedAdPending) {
                    CircularProgressIndicator(
                        color = palette.cardSurface,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Loading...")
                } else {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+${Constants.SHOP_AD_REWARD_COINS} Coins (Ad)")
                }
            }

            FilledTonalButton(
                onClick = onWatchMysteryGiftAd,
                enabled = !isRewardedAdPending,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = palette.secondarySoft,
                    contentColor = palette.textPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("watch_mystery_gift_ad_button")
            ) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mystery Box (Ad)")
            }
        }

        // 1-Day Ad-Free Pro Plan Card (Watch 10 Rewarded Ads)
        val isProActive = saveState.adSettings.isProActive(nowMillis)
        val watched = saveState.adSettings.proPlanAdsWatched
        val remMs = saveState.adSettings.remainingProMillis(nowMillis)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pro Plan (1-Day Ad-Free)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = if (isProActive) "${remHours}h ${remMins}m left" else "$watched/${Constants.PRO_PLAN_ADS_REQUIRED} ads",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary
                )
            }

            LinearProgressIndicator(
                progress = {
                    if (isProActive) 1f
                    else (watched.toFloat() / Constants.PRO_PLAN_ADS_REQUIRED.toFloat()).coerceIn(0f, 1f)
                },
                color = palette.primary,
                trackColor = palette.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            if (isProActive) {
                Text(
                    text = "Pro Plan active! All banner, break, and transition ads are hidden for 24 hours.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            } else {
                Text(
                    text = "Watch ${Constants.PRO_PLAN_ADS_REQUIRED} rewarded ads to unlock 1 full day Ad-Free.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Button(
                    onClick = onWatchProPlanAd,
                    enabled = !isRewardedAdPending,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.textPrimary,
                        contentColor = palette.cardSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("watch_pro_plan_ad_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Ad for Pro ($watched/${Constants.PRO_PLAN_ADS_REQUIRED})")
                }
            }
        }

        // Sub-Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.softSand)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ShopSubTab.entries.forEach { tab ->
                val sel = tab == subTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) palette.cardSurface else palette.softSand)
                        .clickable { subTab = tab }
                        .padding(vertical = 8.dp)
                        .testTag("shop_subtab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = if (sel) palette.primary else palette.textSecondary
                    )
                }
            }
        }

        when (subTab) {
            ShopSubTab.THEMES_ROOM -> ThemesAndRoomSection(
                saveState = saveState,
                onSelectHomeTheme = onSelectHomeTheme,
                onSaveRoomName = onSaveRoomName,
                onSelectWallTheme = onSelectWallTheme,
                onSelectDeskFinish = onSelectDeskFinish,
                onSelectRugStyle = onSelectRugStyle,
                onSelectBeverage = onSelectBeverage,
                onSetLightingWarmth = onSetLightingWarmth,
                onToggleAutoSyncWeather = onToggleAutoSyncWeather,
                onToggleSeasonalDecor = onToggleSeasonalDecor,
                onShowMessage = onShowMessage
            )

            ShopSubTab.PET_CARE -> PetCareSection(
                saveState = saveState,
                onSelectPet = onSelectPet,
                onSelectPetAccessory = onSelectPetAccessory,
                onFeedPetTreat = onFeedPetTreat,
                onHeadpatPet = onHeadpatPet,
                onPlayPetToy = onPlayPetToy
            )

            ShopSubTab.DECOR -> DecorGridSection(
                saveState = saveState,
                onBuyOrToggleDecor = onBuyOrToggleDecor
            )
        }
    }
}

@Composable
private fun ThemesAndRoomSection(
    saveState: CozySaveState,
    onSelectHomeTheme: (HomeScreenTheme) -> Unit,
    onSaveRoomName: (String) -> Unit,
    onSelectWallTheme: (WallTheme) -> Unit,
    onSelectDeskFinish: (DeskFinish) -> Unit,
    onSelectRugStyle: (RugStyle) -> Unit,
    onSelectBeverage: (BeverageChoice) -> Unit,
    onSetLightingWarmth: (Float) -> Unit,
    onToggleAutoSyncWeather: (Boolean) -> Unit,
    onToggleSeasonalDecor: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalCozyPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var roomNameInput by remember(saveState.roomName) { mutableStateOf(saveState.roomName) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Home Screen Theme Switcher (6 Themes)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.softSand)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Palette, contentDescription = "Home screen themes", tint = palette.primary, modifier = Modifier.size(18.dp))
                Text("Home Screen Theme", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HomeScreenTheme.entries) { theme ->
                    val sel = theme == saveState.homeTheme
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) palette.cardSurface else palette.background)
                            .border(if (sel) 2.dp else 1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                            .clickable { onSelectHomeTheme(theme) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("home_theme_${theme.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(theme.badgeHex))
                        )
                        Text(
                            text = theme.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        // Room Name Sign
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = roomNameInput,
                onValueChange = { roomNameInput = it },
                label = { Text("Room Name Sign") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { if (roomNameInput.isNotBlank()) onSaveRoomName(roomNameInput.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.secondary, contentColor = palette.cardSurface),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save")
            }
        }

        // Wall Paint, Desk Finish, Rug Style, Beverage
        ChipPickerRow("Wall Paint", WallTheme.entries, saveState.wallTheme, { it.label }, onSelectWallTheme)
        ChipPickerRow("Desk Finish", DeskFinish.entries, saveState.deskFinish, { it.label }, onSelectDeskFinish)
        ChipPickerRow("Floor Rug", RugStyle.entries, saveState.rugStyle, { it.label }, onSelectRugStyle)
        ChipPickerRow("Desk Beverage", BeverageChoice.entries, saveState.beverage, { it.label }, onSelectBeverage)

        // Lighting Warmth Slider & Weather Sync / Seasonal Toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.softSand)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Ambient Lighting Warmth", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
            Slider(
                value = saveState.lightingWarmth,
                onValueChange = onSetLightingWarmth,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(thumbColor = palette.primary, activeTrackColor = palette.tertiary)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Auto-sync window to local clock", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                Switch(checked = saveState.autoSyncWeather, onCheckedChange = onToggleAutoSyncWeather)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Seasonal window bunting", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                Switch(checked = saveState.seasonalDecorEnabled, onCheckedChange = onToggleSeasonalDecor)
            }
        }

        // Home Screen Widgets Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.secondarySoft)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Home Screen Widgets",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Text(
                text = "Add Cozy Desk widgets to your phone's home screen—they match your chosen theme automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val ok = com.example.widgets.CozyWidgetUpdater.requestPinWidget(
                            context,
                            com.example.widgets.CozyFocusWidgetProvider::class.java
                        )
                        if (!ok) onShowMessage("Long-press your home screen -> Widgets -> Cozy Desk to add.")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("pin_focus_widget_button")
                ) {
                    Text("Focus 4x2", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = {
                        val ok = com.example.widgets.CozyWidgetUpdater.requestPinWidget(
                            context,
                            com.example.widgets.CozyHabitsWidgetProvider::class.java
                        )
                        if (!ok) onShowMessage("Long-press your home screen -> Widgets -> Cozy Desk to add.")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("pin_habits_widget_button")
                ) {
                    Text("Habits 4x2", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = {
                        val ok = com.example.widgets.CozyWidgetUpdater.requestPinWidget(
                            context,
                            com.example.widgets.CozyMiniWidgetProvider::class.java
                        )
                        if (!ok) onShowMessage("Long-press your home screen -> Widgets -> Cozy Desk to add.")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("pin_mini_widget_button")
                ) {
                    Text("Mini 2x1", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun <T> ChipPickerRow(
    title: String,
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalCozyPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(items) { item ->
                val isSel = item == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSel) palette.primarySoft else palette.softSand)
                        .border(1.dp, if (isSel) palette.primary else palette.border, RoundedCornerShape(50))
                        .clickable { onSelect(item) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = labelOf(item),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PetCareSection(
    saveState: CozySaveState,
    onSelectPet: (DeskPet) -> Unit,
    onSelectPetAccessory: (PetAccessory) -> Unit,
    onFeedPetTreat: () -> Unit,
    onHeadpatPet: () -> Unit,
    onPlayPetToy: () -> Unit
) {
    val palette = LocalCozyPalette.current
    val level = saveState.petLevel
    val levelProgress = ((saveState.petFriendshipXp % 60) / 60f).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Pets, contentDescription = null, tint = palette.secondary)
                    Text("${saveState.selectedPet.label} • Lv.$level", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
                Text("Treats: ${saveState.petTreats}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.primary)
            }
            LinearProgressIndicator(
                progress = { if (level >= 10) 1f else levelProgress },
                color = palette.primary,
                trackColor = palette.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onFeedPetTreat,
                    enabled = saveState.petTreats > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Rounded.Cookie, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Feed")
                }
                FilledTonalButton(
                    onClick = onHeadpatPet,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pat")
                }
                FilledTonalButton(
                    onClick = onPlayPetToy,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Rounded.Toys, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Play")
                }
            }
        }

        ChipPickerRow("Choose Companion", DeskPet.entries, saveState.selectedPet, { it.label }, onSelectPet)

        Text("Pet Accessories (Unlocked by Friendship Level)", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(PetAccessory.entries) { acc ->
                val unlocked = level >= acc.unlockLevel
                val sel = acc == saveState.petAccessory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                sel -> palette.primarySoft
                                unlocked -> palette.softSand
                                else -> palette.background
                            }
                        )
                        .border(1.dp, if (sel) palette.primary else palette.border, RoundedCornerShape(50))
                        .clickable(enabled = unlocked) { onSelectPetAccessory(acc) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (unlocked) acc.label else "${acc.label} (Lv.${acc.unlockLevel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) palette.textPrimary else palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DecorGridSection(
    saveState: CozySaveState,
    onBuyOrToggleDecor: (DecorItem) -> Unit
) {
    val palette = LocalCozyPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DecorItem.entries.forEach { item ->
            val unlocked = item in saveState.unlockedDecor
            val enabled = item in saveState.enabledDecor
            val canAfford = saveState.cozyCoins >= item.cost

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (enabled) palette.secondarySoft else palette.softSand)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(12.dp)
                    .testTag("shop_item_${item.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }

                if (unlocked) {
                    FilledTonalButton(
                        onClick = { onBuyOrToggleDecor(item) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (enabled) palette.secondary else palette.cardSurface,
                            contentColor = if (enabled) palette.cardSurface else palette.textPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        if (enabled) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Placed")
                        } else {
                            Text("Place")
                        }
                    }
                } else {
                    Button(
                        onClick = { onBuyOrToggleDecor(item) },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.textPrimary,
                            contentColor = palette.cardSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("${item.cost}c")
                    }
                }
            }
        }
    }
}
