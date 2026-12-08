package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.CozySaveState
import com.example.DecorItem
import com.example.DeskPet
import com.example.PetAccessory
import com.example.PlantStage
import com.example.RoomAtmosphere
import com.example.TimerMode
import com.example.ui.theme.CozyNightSkyBottom
import com.example.ui.theme.CozyNightSkyTop
import com.example.ui.theme.CozyRainSkyBottom
import com.example.ui.theme.CozyRainSkyTop
import com.example.ui.theme.CozySakuraSkyBottom
import com.example.ui.theme.CozySakuraSkyTop
import com.example.ui.theme.CozySnowSkyBottom
import com.example.ui.theme.CozySnowSkyTop
import com.example.ui.theme.CozySunSkyBottom
import com.example.ui.theme.CozySunSkyTop
import com.example.ui.theme.CozySunsetSkyBottom
import com.example.ui.theme.CozySunsetSkyTop
import com.example.ui.theme.LocalCozyPalette
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CozyRoomCanvas(
    saveState: CozySaveState,
    timerMode: TimerMode,
    isTimerRunning: Boolean,
    celebrating: Boolean,
    onAtmosphereChange: (RoomAtmosphere) -> Unit,
    onPetClicked: () -> Unit,
    onToggleLamp: () -> Unit,
    onToggleCandle: () -> Unit,
    onToggleVinyl: () -> Unit,
    onWaterPlant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    val plantStage = PlantStage.fromFocusMinutes(saveState.totalFocusMinutes)
    val coroutineScope = rememberCoroutineScope()
    val petBounce = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "room_ambient")
    val rainProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain"
    )
    val snowProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow"
    )
    val steamDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steam"
    )
    val twinklePhase by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Room Header: Room Name Sign, Plant Watering, Pet Level
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.softSand)
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = saveState.roomName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.secondarySoft)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pets,
                            contentDescription = "Pet level",
                            tint = palette.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Lv.${saveState.petLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            // Plant stage + Daily Water button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (saveState.isPlantWateredToday) palette.secondarySoft else palette.tertiarySoft)
                    .border(1.dp, palette.border, RoundedCornerShape(50))
                    .clickable(enabled = !saveState.isPlantWateredToday) { onWaterPlant() }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("water_plant_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = "Water plant",
                    tint = if (saveState.isPlantWateredToday) palette.secondary else palette.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (saveState.isPlantWateredToday) "${plantStage.label} • +10%" else "Water ${plantStage.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
            }
        }

        // Atmosphere Picker
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(RoomAtmosphere.entries) { option ->
                val selected = option == saveState.atmosphere
                val icon = when (option) {
                    RoomAtmosphere.SUNNY_MORNING -> Icons.Rounded.WbSunny
                    RoomAtmosphere.GOLDEN_SUNSET -> Icons.Rounded.WbTwilight
                    RoomAtmosphere.RAINY_AFTERNOON -> Icons.Rounded.WaterDrop
                    RoomAtmosphere.COZY_NIGHT -> Icons.Rounded.NightsStay
                    RoomAtmosphere.SNOWY_WINTER -> Icons.Rounded.AcUnit
                    RoomAtmosphere.CHERRY_BLOSSOM -> Icons.Rounded.LocalFlorist
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.primarySoft else palette.softSand)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) palette.primary else palette.border,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { onAtmosphereChange(option) }
                        .heightIn(min = 38.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("atmosphere_${option.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = option.label,
                        tint = if (selected) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.textPrimary else palette.textSecondary
                    )
                }
            }
        }

        // Interactive Room Illustration Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, palette.border, RoundedCornerShape(18.dp))
                .pointerInput(saveState.enabledDecor, saveState.lampLit, saveState.candleLit) {
                    detectTapGestures { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val nx = offset.x / w
                        val ny = offset.y / h

                        when {
                            // Lamp region (top-left of desk)
                            nx in 0.04f..0.24f && ny in 0.25f..0.68f && DecorItem.DESK_LAMP in saveState.enabledDecor -> {
                                onToggleLamp()
                            }
                            // Vinyl player region (mid-left desk)
                            nx in 0.22f..0.38f && ny in 0.56f..0.75f && DecorItem.VINYL_PLAYER in saveState.enabledDecor -> {
                                onToggleVinyl()
                            }
                            // Candle region (right-center desk)
                            nx in 0.64f..0.76f && ny in 0.52f..0.72f && DecorItem.CANDLE in saveState.enabledDecor -> {
                                onToggleCandle()
                            }
                            // Otherwise pet/desk interaction
                            else -> {
                                onPetClicked()
                                coroutineScope.launch {
                                    petBounce.snapTo(0f)
                                    petBounce.animateTo(-16f, tween(130))
                                    petBounce.animateTo(0f, tween(220))
                                }
                            }
                        }
                    }
                }
                .testTag("interactive_room_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Wall Gradient & Baseboard
                val wallTop = Color(saveState.wallTheme.topHex)
                val wallBottom = Color(saveState.wallTheme.bottomHex)
                drawRect(brush = Brush.verticalGradient(listOf(wallTop, wallBottom)))

                // Floor & Rug
                val floorTop = h * 0.78f
                drawRect(
                    color = Color(0xFFDFCEB5),
                    topLeft = Offset(0f, floorTop),
                    size = Size(w, h - floorTop)
                )
                drawRug(saveState, w, h, floorTop)

                // Wall Fairy Lights
                if (DecorItem.FAIRY_LIGHTS in saveState.enabledDecor) {
                    drawFairyLights(w, h, twinklePhase)
                }

                // Botanical Poster on Left Wall
                if (DecorItem.WALL_POSTER in saveState.enabledDecor) {
                    drawWallPoster(w, h)
                }

                // Live Wooden Analog Clock
                if (DecorItem.WOODEN_CLOCK in saveState.enabledDecor) {
                    drawWallClock(w, h)
                }

                // Window
                drawCozyWindow(
                    atmosphere = saveState.atmosphere,
                    seasonalDecorEnabled = saveState.seasonalDecorEnabled,
                    rainProgress = rainProgress,
                    snowProgress = snowProgress,
                    twinklePhase = twinklePhase,
                    w = w,
                    h = h
                )

                // Wall Shelf (Upper-right)
                val shelfY = h * 0.30f
                drawRoundRect(
                    color = Color(saveState.deskFinish.bottomHex),
                    topLeft = Offset(w * 0.68f, shelfY),
                    size = Size(w * 0.27f, h * 0.03f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                if (DecorItem.CAT_PLUSHIE in saveState.enabledDecor) {
                    drawCatPlushie(w * 0.74f, shelfY)
                }
                if (DecorItem.TERRARIUM in saveState.enabledDecor) {
                    drawTerrarium(w * 0.85f, shelfY)
                }
                if (DecorItem.GLOBE in saveState.enabledDecor) {
                    drawVintageGlobe(w * 0.91f, shelfY)
                }

                // Cozy Floor Cushion
                if (DecorItem.COZY_CUSHION in saveState.enabledDecor) {
                    drawFloorCushion(w, h)
                }

                // Desk Top & Front Apron
                val deskY = h * 0.68f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(saveState.deskFinish.topHex), Color(saveState.deskFinish.bottomHex))
                    ),
                    topLeft = Offset(w * 0.03f, deskY),
                    size = Size(w * 0.94f, h * 0.14f),
                    cornerRadius = CornerRadius(14f, 14f)
                )

                // Desk Lamp & Warm Glow
                if (DecorItem.DESK_LAMP in saveState.enabledDecor) {
                    drawDeskLamp(w, deskY, saveState.lampLit, saveState.lightingWarmth)
                }

                // Book Stack
                if (DecorItem.BOOK_STACK in saveState.enabledDecor) {
                    drawBookStack(w * 0.17f, deskY)
                }

                // Retro Vinyl Player
                if (DecorItem.VINYL_PLAYER in saveState.enabledDecor) {
                    val spinning = saveState.audioSettings.lofiChordsVolume > 0.02f && !saveState.audioSettings.isMuted
                    drawVinylPlayer(w * 0.27f, deskY, spinning, rainProgress)
                }

                // Mechanical Keyboard
                if (DecorItem.MECH_KEYBOARD in saveState.enabledDecor) {
                    drawMechKeyboard(w * 0.44f, deskY + h * 0.055f)
                }

                // Steaming Beverage Mug
                if (DecorItem.MATCHA_MUG in saveState.enabledDecor) {
                    drawBeverageMug(
                        cx = w * 0.37f,
                        deskY = deskY + h * 0.045f,
                        liquidColor = Color(saveState.beverage.liquidHex),
                        steamDrift = steamDrift
                    )
                }

                // Ceramic Tea Kettle
                if (DecorItem.TEA_KETTLE in saveState.enabledDecor) {
                    drawTeaKettle(w * 0.61f, deskY)
                }

                // Flickering Candle
                if (DecorItem.CANDLE in saveState.enabledDecor) {
                    drawCandle(w * 0.68f, deskY, saveState.candleLit, twinklePhase)
                }

                // Sand Hourglass
                if (DecorItem.HOURGLASS in saveState.enabledDecor) {
                    drawHourglass(w * 0.74f, deskY)
                }

                // Mini Aquarium
                if (DecorItem.MINI_AQUARIUM in saveState.enabledDecor) {
                    drawMiniAquarium(w * 0.79f, deskY, steamDrift)
                }

                // Mini Cactus & Bonsai Tree
                if (DecorItem.MINI_CACTUS in saveState.enabledDecor) {
                    drawMiniCactus(w * 0.84f, deskY)
                }
                if (DecorItem.BONSAI_TREE in saveState.enabledDecor) {
                    drawBonsaiTree(w * 0.64f, deskY)
                }

                // Desk Pet Companion
                drawDeskPet(
                    pet = saveState.selectedPet,
                    accessory = saveState.petAccessory,
                    cx = w * 0.51f,
                    deskY = deskY + petBounce.value,
                    isSleeping = timerMode == TimerMode.FOCUS && isTimerRunning && !celebrating,
                    isCelebrating = celebrating,
                    floatPhase = steamDrift
                )

                // 5-Stage Desk Plant
                drawGrowingPlant(
                    stage = plantStage,
                    cx = w * 0.90f,
                    deskY = deskY
                )

                // Ambient Lighting Warmth Overlay
                val warmthAlpha = ((saveState.lightingWarmth * 0.16f) + if (saveState.lampLit) 0.06f else 0f)
                    .coerceIn(0f, 0.25f)
                drawRect(color = Color(0xFFFFB74D).copy(alpha = warmthAlpha))
            }
        }

        // Interaction hint row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    tint = palette.secondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${saveState.selectedPet.label} • Tap lamp, candle, vinyl, or pet",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
            Text(
                text = "Prestige ${saveState.cozyPrestigeScore}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.primary
            )
        }
    }
}

private fun DrawScope.drawRug(saveState: CozySaveState, w: Float, h: Float, floorTop: Float) {
    val rugLeft = w * 0.14f
    val rugW = w * 0.72f
    drawRoundRect(
        color = Color(saveState.rugStyle.baseHex),
        topLeft = Offset(rugLeft, floorTop + h * 0.04f),
        size = Size(rugW, h * 0.16f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = Color(saveState.rugStyle.accentHex).copy(alpha = 0.45f),
        topLeft = Offset(rugLeft + 12f, floorTop + h * 0.07f),
        size = Size(rugW - 24f, h * 0.10f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawFairyLights(w: Float, h: Float, twinkle: Float) {
    val wirePath = Path().apply {
        moveTo(0f, h * 0.05f)
        quadraticTo(w * 0.25f, h * 0.13f, w * 0.5f, h * 0.06f)
        quadraticTo(w * 0.75f, h * 0.13f, w, h * 0.05f)
    }
    drawPath(wirePath, color = Color(0xFF5D4037), style = Stroke(width = 2.5f))
    val bulbs = listOf(0.08f, 0.18f, 0.28f, 0.40f, 0.52f, 0.64f, 0.76f, 0.88f)
    bulbs.forEachIndexed { idx, xFrac ->
        val bx = w * xFrac
        val by = h * (if (idx % 2 == 0) 0.095f else 0.075f)
        val alpha = if (idx % 2 == 0) twinkle else (1.35f - twinkle).coerceIn(0.35f, 1f)
        drawCircle(color = Color(0xFFFFD54F).copy(alpha = alpha * 0.35f), radius = 14f, center = Offset(bx, by))
        drawCircle(color = Color(0xFFFFF3C4).copy(alpha = alpha), radius = 5f, center = Offset(bx, by))
    }
}

private fun DrawScope.drawWallPoster(w: Float, h: Float) {
    val px = w * 0.10f
    val py = h * 0.16f
    drawRoundRect(
        color = Color(0xFF7B543D),
        topLeft = Offset(px, py),
        size = Size(w * 0.13f, h * 0.26f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFFFDF6E3),
        topLeft = Offset(px + 5f, py + 5f),
        size = Size(w * 0.13f - 10f, h * 0.26f - 10f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawCircle(
        color = Color(0xFF81B29A),
        radius = w * 0.032f,
        center = Offset(px + w * 0.065f, py + h * 0.11f)
    )
    drawCircle(
        color = Color(0xFFE07A5F),
        radius = w * 0.015f,
        center = Offset(px + w * 0.065f, py + h * 0.18f)
    )
}

private fun DrawScope.drawWallClock(w: Float, h: Float) {
    val cx = w * 0.85f
    val cy = h * 0.17f
    val r = h * 0.075f
    drawCircle(color = Color(0xFF7B543D), radius = r + 4f, center = Offset(cx, cy))
    drawCircle(color = Color(0xFFFFFBF0), radius = r, center = Offset(cx, cy))
    val cal = Calendar.getInstance()
    val hour = cal.get(Calendar.HOUR) % 12
    val min = cal.get(Calendar.MINUTE)
    val hourAngle = ((hour + min / 60f) * 30f - 90f) * (PI / 180.0)
    val minAngle = (min * 6f - 90f) * (PI / 180.0)
    drawLine(
        color = Color(0xFF3D405B),
        start = Offset(cx, cy),
        end = Offset(cx + cos(hourAngle).toFloat() * r * 0.55f, cy + sin(hourAngle).toFloat() * r * 0.55f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFE07A5F),
        start = Offset(cx, cy),
        end = Offset(cx + cos(minAngle).toFloat() * r * 0.78f, cy + sin(minAngle).toFloat() * r * 0.78f),
        strokeWidth = 2f,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFF3D405B), radius = 3f, center = Offset(cx, cy))
}

private fun DrawScope.drawCozyWindow(
    atmosphere: RoomAtmosphere,
    seasonalDecorEnabled: Boolean,
    rainProgress: Float,
    snowProgress: Float,
    twinklePhase: Float,
    w: Float,
    h: Float
) {
    val winLeft = w * 0.31f
    val winTop = h * 0.12f
    val winW = w * 0.34f
    val winH = h * 0.44f

    val (skyTop, skyBottom) = when (atmosphere) {
        RoomAtmosphere.SUNNY_MORNING -> CozySunSkyTop to CozySunSkyBottom
        RoomAtmosphere.GOLDEN_SUNSET -> CozySunsetSkyTop to CozySunsetSkyBottom
        RoomAtmosphere.RAINY_AFTERNOON -> CozyRainSkyTop to CozyRainSkyBottom
        RoomAtmosphere.COZY_NIGHT -> CozyNightSkyTop to CozyNightSkyBottom
        RoomAtmosphere.SNOWY_WINTER -> CozySnowSkyTop to CozySnowSkyBottom
        RoomAtmosphere.CHERRY_BLOSSOM -> CozySakuraSkyTop to CozySakuraSkyBottom
    }

    drawRoundRect(
        color = Color(0xFF7D5A44),
        topLeft = Offset(winLeft - 6f, winTop - 6f),
        size = Size(winW + 12f, winH + 12f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(10f, 10f)
    )

    when (atmosphere) {
        RoomAtmosphere.SUNNY_MORNING -> {
            drawCircle(
                color = Color(0xFFFFE082),
                radius = winW * 0.13f,
                center = Offset(winLeft + winW * 0.74f, winTop + winH * 0.28f)
            )
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = winW * 0.10f, center = Offset(winLeft + winW * 0.25f, winTop + winH * 0.34f))
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = winW * 0.12f, center = Offset(winLeft + winW * 0.34f, winTop + winH * 0.31f))
        }
        RoomAtmosphere.GOLDEN_SUNSET -> {
            drawCircle(
                color = Color(0xFFFFCA6C),
                radius = winW * 0.17f,
                center = Offset(winLeft + winW * 0.50f, winTop + winH * 0.65f)
            )
        }
        RoomAtmosphere.RAINY_AFTERNOON -> {
            for (i in 0..14) {
                val x = winLeft + ((i * 29) % 100) / 100f * winW
                val yOffset = ((rainProgress + i * 0.14f) % 1f) * winH
                val y1 = winTop + yOffset
                val y2 = (y1 + 14f).coerceAtMost(winTop + winH)
                drawLine(
                    color = Color(0xFFE3F2FD).copy(alpha = 0.72f),
                    start = Offset(x, y1),
                    end = Offset((x - 4f).coerceAtLeast(winLeft), y2),
                    strokeWidth = 2f
                )
            }
        }
        RoomAtmosphere.COZY_NIGHT -> {
            drawCircle(
                color = Color(0xFFFDF0B8),
                radius = winW * 0.11f,
                center = Offset(winLeft + winW * 0.75f, winTop + winH * 0.26f)
            )
            listOf(
                0.20f to 0.22f,
                0.42f to 0.18f,
                0.56f to 0.36f,
                0.28f to 0.48f,
                0.68f to 0.54f
            ).forEach { (sx, sy) ->
                drawCircle(
                    color = Color(0xFFFFF8D6).copy(alpha = twinklePhase),
                    radius = 2.6f,
                    center = Offset(winLeft + winW * sx, winTop + winH * sy)
                )
            }
        }
        RoomAtmosphere.SNOWY_WINTER -> {
            for (i in 0..15) {
                val x = winLeft + ((i * 37) % 94 + 3) / 100f * winW
                val y = winTop + ((snowProgress + i * 0.11f) % 1f) * winH
                drawCircle(
                    color = Color.White.copy(alpha = 0.88f),
                    radius = 2.8f,
                    center = Offset(x, y)
                )
            }
        }
        RoomAtmosphere.CHERRY_BLOSSOM -> {
            for (i in 0..12) {
                val x = winLeft + ((i * 41 + (snowProgress * 40f).toInt()) % 92 + 4) / 100f * winW
                val y = winTop + ((snowProgress + i * 0.13f) % 1f) * winH
                drawOval(
                    color = Color(0xFFFF80AB).copy(alpha = 0.85f),
                    topLeft = Offset(x, y),
                    size = Size(6f, 4f)
                )
            }
        }
    }

    // Window Crossbars
    drawLine(
        color = Color(0xFF7D5A44),
        start = Offset(winLeft + winW / 2f, winTop),
        end = Offset(winLeft + winW / 2f, winTop + winH),
        strokeWidth = 4f
    )
    drawLine(
        color = Color(0xFF7D5A44),
        start = Offset(winLeft, winTop + winH / 2f),
        end = Offset(winLeft + winW, winTop + winH / 2f),
        strokeWidth = 4f
    )

    // Seasonal Bunting across top of window
    if (seasonalDecorEnabled) {
        val flagCount = 5
        val flagW = winW / flagCount
        val colors = listOf(Color(0xFFE07A5F), Color(0xFF81B29A), Color(0xFFF2CC8F))
        for (i in 0 until flagCount) {
            val fx = winLeft + i * flagW
            val flag = Path().apply {
                moveTo(fx, winTop)
                lineTo(fx + flagW, winTop)
                lineTo(fx + flagW * 0.5f, winTop + 14f)
                close()
            }
            drawPath(flag, color = colors[i % colors.size])
        }
    }
}

private fun DrawScope.drawDeskLamp(w: Float, deskY: Float, isLit: Boolean, warmth: Float) {
    val baseX = w * 0.11f
    if (isLit) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFE082).copy(alpha = 0.28f + warmth * 0.18f), Color.Transparent),
                center = Offset(baseX + 20f, deskY - 60f),
                radius = 125f
            ),
            radius = 125f,
            center = Offset(baseX + 20f, deskY - 60f)
        )
    }
    drawRoundRect(
        color = Color(0xFF3D405B),
        topLeft = Offset(baseX - 14f, deskY - 8f),
        size = Size(28f, 8f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawLine(
        color = Color(0xFF5D4037),
        start = Offset(baseX, deskY - 8f),
        end = Offset(baseX - 8f, deskY - 56f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF5D4037),
        start = Offset(baseX - 8f, deskY - 56f),
        end = Offset(baseX + 18f, deskY - 72f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    val shade = Path().apply {
        moveTo(baseX + 8f, deskY - 82f)
        lineTo(baseX + 34f, deskY - 66f)
        lineTo(baseX + 16f, deskY - 52f)
        lineTo(baseX + 2f, deskY - 68f)
        close()
    }
    drawPath(shade, color = if (isLit) Color(0xFFE07A5F) else Color(0xFF7B7E96))
}

private fun DrawScope.drawBookStack(x: Float, deskY: Float) {
    drawRoundRect(color = Color(0xFF81B29A), topLeft = Offset(x, deskY - 12f), size = Size(44f, 12f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(color = Color(0xFFE07A5F), topLeft = Offset(x + 3f, deskY - 23f), size = Size(38f, 11f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(color = Color(0xFFF2CC8F), topLeft = Offset(x + 6f, deskY - 32f), size = Size(32f, 9f), cornerRadius = CornerRadius(3f, 3f))
}

private fun DrawScope.drawVinylPlayer(x: Float, deskY: Float, spinning: Boolean, anim: Float) {
    drawRoundRect(color = Color(0xFF8D5B4C), topLeft = Offset(x, deskY - 16f), size = Size(46f, 16f), cornerRadius = CornerRadius(6f, 6f))
    drawCircle(color = Color(0xFF232530), radius = 14f, center = Offset(x + 20f, deskY - 16f))
    drawCircle(color = Color(0xFFE07A5F), radius = 4.5f, center = Offset(x + 20f, deskY - 16f))
    val armEnd = if (spinning) Offset(x + 25f + anim * 2f, deskY - 16f) else Offset(x + 38f, deskY - 20f)
    drawLine(color = Color(0xFFD7CCC8), start = Offset(x + 39f, deskY - 28f), end = armEnd, strokeWidth = 2.5f)
}

private fun DrawScope.drawMechKeyboard(cx: Float, y: Float) {
    drawRoundRect(color = Color(0xFFF4EBD3), topLeft = Offset(cx - 42f, y), size = Size(84f, 20f), cornerRadius = CornerRadius(6f, 6f))
    for (row in 0..1) {
        for (col in 0..6) {
            val keyColor = if ((row == 0 && col == 0) || (row == 1 && col == 6)) Color(0xFFE07A5F) else Color(0xFFFFFBF0)
            drawRoundRect(
                color = keyColor,
                topLeft = Offset(cx - 37f + col * 11f, y + 4f + row * 7f),
                size = Size(8f, 5f),
                cornerRadius = CornerRadius(1.5f, 1.5f)
            )
        }
    }
}

private fun DrawScope.drawBeverageMug(cx: Float, deskY: Float, liquidColor: Color, steamDrift: Float) {
    drawRoundRect(color = Color(0xFFFFFBF0), topLeft = Offset(cx - 12f, deskY - 20f), size = Size(24f, 20f), cornerRadius = CornerRadius(5f, 5f))
    drawOval(color = liquidColor, topLeft = Offset(cx - 10f, deskY - 20f), size = Size(20f, 6f))
    drawArc(
        color = Color(0xFFFFFBF0),
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx + 8f, deskY - 16f),
        size = Size(9f, 11f),
        style = Stroke(width = 3f)
    )
    // Steam
    val sx = cx - 4f + steamDrift * 5f
    drawArc(
        color = Color.White.copy(alpha = 0.65f),
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(sx, deskY - 36f - steamDrift * 6f),
        size = Size(6f, 10f),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawCandle(cx: Float, deskY: Float, isLit: Boolean, twinkle: Float) {
    drawRoundRect(color = Color(0xFFFDF6E3), topLeft = Offset(cx - 7f, deskY - 22f), size = Size(14f, 22f), cornerRadius = CornerRadius(3f, 3f))
    drawLine(color = Color(0xFF3D405B), start = Offset(cx, deskY - 22f), end = Offset(cx, deskY - 27f), strokeWidth = 2f)
    if (isLit) {
        drawCircle(color = Color(0xFFFFD54F).copy(alpha = 0.35f * twinkle), radius = 16f, center = Offset(cx, deskY - 31f))
        drawOval(color = Color(0xFFFF9800), topLeft = Offset(cx - 4f, deskY - 37f), size = Size(8f, 12f))
        drawOval(color = Color(0xFFFFF59D), topLeft = Offset(cx - 2f, deskY - 34f), size = Size(4f, 7f))
    }
}

private fun DrawScope.drawCatPlushie(cx: Float, shelfY: Float) {
    drawCircle(color = Color(0xFFF3A757), radius = 11f, center = Offset(cx, shelfY - 10f))
    drawCircle(color = Color(0xFF3D405B), radius = 1.6f, center = Offset(cx - 4f, shelfY - 11f))
    drawCircle(color = Color(0xFF3D405B), radius = 1.6f, center = Offset(cx + 4f, shelfY - 11f))
}

private fun DrawScope.drawTerrarium(cx: Float, shelfY: Float) {
    drawCircle(color = Color(0xFFE0F2F1).copy(alpha = 0.7f), radius = 13f, center = Offset(cx, shelfY - 13f))
    drawCircle(color = Color(0xFF81B29A), radius = 7f, center = Offset(cx, shelfY - 8f))
}

private fun DrawScope.drawVintageGlobe(cx: Float, shelfY: Float) {
    drawCircle(color = Color(0xFF81B29A), radius = 11f, center = Offset(cx, shelfY - 14f))
    drawLine(color = Color(0xFF7B543D), start = Offset(cx, shelfY - 3f), end = Offset(cx, shelfY), strokeWidth = 3f)
}

private fun DrawScope.drawFloorCushion(w: Float, h: Float) {
    drawOval(color = Color(0xFFE07A5F), topLeft = Offset(w * 0.04f, h * 0.81f), size = Size(w * 0.14f, h * 0.11f))
}

private fun DrawScope.drawTeaKettle(cx: Float, deskY: Float) {
    drawRoundRect(color = Color(0xFF3D405B), topLeft = Offset(cx - 11f, deskY - 19f), size = Size(22f, 19f), cornerRadius = CornerRadius(6f, 6f))
    drawLine(color = Color(0xFF3D405B), start = Offset(cx - 11f, deskY - 8f), end = Offset(cx - 19f, deskY - 16f), strokeWidth = 3f)
}

private fun DrawScope.drawHourglass(cx: Float, deskY: Float) {
    drawLine(color = Color(0xFFD99126), start = Offset(cx - 7f, deskY - 22f), end = Offset(cx + 7f, deskY - 22f), strokeWidth = 3f)
    drawLine(color = Color(0xFFD99126), start = Offset(cx - 7f, deskY - 1f), end = Offset(cx + 7f, deskY - 1f), strokeWidth = 3f)
    val glass = Path().apply {
        moveTo(cx - 6f, deskY - 21f)
        lineTo(cx + 6f, deskY - 21f)
        lineTo(cx - 6f, deskY - 2f)
        lineTo(cx + 6f, deskY - 2f)
        close()
    }
    drawPath(glass, color = Color(0xFFF2CC8F))
}

private fun DrawScope.drawMiniAquarium(cx: Float, deskY: Float, anim: Float) {
    drawCircle(color = Color(0xFF80DEEA).copy(alpha = 0.55f), radius = 14f, center = Offset(cx, deskY - 14f))
    val fishX = cx - 5f + anim * 10f
    drawOval(color = Color(0xFFFF7043), topLeft = Offset(fishX, deskY - 15f), size = Size(7f, 4f))
}

private fun DrawScope.drawMiniCactus(cx: Float, deskY: Float) {
    drawRoundRect(color = Color(0xFFE07A5F), topLeft = Offset(cx - 8f, deskY - 12f), size = Size(16f, 12f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(color = Color(0xFF5F8D6B), topLeft = Offset(cx - 5f, deskY - 28f), size = Size(10f, 18f), cornerRadius = CornerRadius(6f, 6f))
}

private fun DrawScope.drawBonsaiTree(cx: Float, deskY: Float) {
    drawRoundRect(color = Color(0xFF5D4037), topLeft = Offset(cx - 12f, deskY - 9f), size = Size(24f, 9f), cornerRadius = CornerRadius(3f, 3f))
    drawLine(color = Color(0xFF7B543D), start = Offset(cx, deskY - 9f), end = Offset(cx - 4f, deskY - 24f), strokeWidth = 4f)
    drawCircle(color = Color(0xFF6B9F78), radius = 11f, center = Offset(cx - 5f, deskY - 29f))
    drawCircle(color = Color(0xFF81B29A), radius = 9f, center = Offset(cx + 5f, deskY - 26f))
}

private fun DrawScope.drawGrowingPlant(stage: PlantStage, cx: Float, deskY: Float) {
    drawRoundRect(
        color = Color(0xFFE07A5F),
        topLeft = Offset(cx - 14f, deskY - 22f),
        size = Size(28f, 22f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = Color(0xFFC86349),
        topLeft = Offset(cx - 16f, deskY - 26f),
        size = Size(32f, 6f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    if (stage == PlantStage.SEED) {
        drawCircle(color = Color(0xFF81B29A), radius = 4f, center = Offset(cx, deskY - 28f))
        return
    }
    val stemHeight = when (stage) {
        PlantStage.SEED -> 6f
        PlantStage.SPROUT -> 22f
        PlantStage.LEAFY -> 36f
        PlantStage.BUDDING -> 46f
        PlantStage.FULL_BLOOM -> 54f
    }
    drawLine(
        color = Color(0xFF5F8D6B),
        start = Offset(cx, deskY - 26f),
        end = Offset(cx, deskY - 26f - stemHeight),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    drawOval(color = Color(0xFF81B29A), topLeft = Offset(cx - 15f, deskY - 40f), size = Size(14f, 8f))
    drawOval(color = Color(0xFF81B29A), topLeft = Offset(cx + 1f, deskY - 46f), size = Size(14f, 8f))
    if (stage.ordinal >= PlantStage.LEAFY.ordinal) {
        drawOval(color = Color(0xFF5F8D6B), topLeft = Offset(cx - 16f, deskY - 58f), size = Size(15f, 8f))
        drawOval(color = Color(0xFF5F8D6B), topLeft = Offset(cx + 1f, deskY - 62f), size = Size(15f, 8f))
    }
    if (stage == PlantStage.BUDDING || stage == PlantStage.FULL_BLOOM) {
        val flowerCenter = Offset(cx, deskY - 26f - stemHeight)
        if (stage == PlantStage.FULL_BLOOM) {
            for (i in 0 until 6) {
                val a = (i * 60.0) * PI / 180.0
                drawCircle(
                    color = Color(0xFFF6D5CB),
                    radius = 7f,
                    center = Offset(flowerCenter.x + cos(a).toFloat() * 8f, flowerCenter.y + sin(a).toFloat() * 8f)
                )
            }
            drawCircle(color = Color(0xFFF2CC8F), radius = 6f, center = flowerCenter)
        } else {
            drawCircle(color = Color(0xFFE07A5F), radius = 6f, center = flowerCenter)
        }
    }
}

private fun DrawScope.drawDeskPet(
    pet: DeskPet,
    accessory: PetAccessory,
    cx: Float,
    deskY: Float,
    isSleeping: Boolean,
    isCelebrating: Boolean,
    floatPhase: Float
) {
    val bodyColor = Color(pet.primaryHex)
    val accentColor = Color(pet.secondaryHex)
    val headCy = deskY - 26f
    val headR = 17f

    // Body
    drawOval(
        color = bodyColor,
        topLeft = Offset(cx - 24f, deskY - 24f),
        size = Size(48f, 24f)
    )
    // Ears
    when (pet) {
        DeskPet.FROGGY_SPIRIT -> {
            drawCircle(color = bodyColor, radius = 6f, center = Offset(cx - 10f, headCy - 14f))
            drawCircle(color = bodyColor, radius = 6f, center = Offset(cx + 10f, headCy - 14f))
        }
        DeskPet.SHIBA_PUPPY, DeskPet.CHUBBY_OWL, DeskPet.CALICO_CAT, DeskPet.RED_PANDA -> {
            val leftEar = Path().apply {
                moveTo(cx - 15f, headCy - 6f)
                lineTo(cx - 19f, headCy - 23f)
                lineTo(cx - 5f, headCy - 14f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + 15f, headCy - 6f)
                lineTo(cx + 19f, headCy - 23f)
                lineTo(cx + 5f, headCy - 14f)
                close()
            }
            drawPath(leftEar, color = bodyColor)
            drawPath(rightEar, color = bodyColor)
        }
    }

    // Head
    drawCircle(color = bodyColor, radius = headR, center = Offset(cx, headCy))
    // Belly/Muzzle Patch
    drawOval(
        color = accentColor,
        topLeft = Offset(cx - 11f, headCy + 1f),
        size = Size(22f, 12f)
    )

    // Eyes
    if (isSleeping) {
        drawLine(color = Color(0xFF3D405B), start = Offset(cx - 9f, headCy - 2f), end = Offset(cx - 3f, headCy - 2f), strokeWidth = 2.5f)
        drawLine(color = Color(0xFF3D405B), start = Offset(cx + 3f, headCy - 2f), end = Offset(cx + 9f, headCy - 2f), strokeWidth = 2.5f)
        // Floating Zzz circles
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 3.5f, center = Offset(cx + 22f, headCy - 16f - floatPhase * 12f))
        drawCircle(color = Color.White.copy(alpha = 0.65f), radius = 5f, center = Offset(cx + 31f, headCy - 27f - floatPhase * 16f))
    } else {
        drawCircle(color = Color(0xFF3D405B), radius = 2.6f, center = Offset(cx - 6f, headCy - 3f))
        drawCircle(color = Color(0xFF3D405B), radius = 2.6f, center = Offset(cx + 6f, headCy - 3f))
        drawCircle(color = Color(0xFFFF8A80).copy(alpha = 0.65f), radius = 3f, center = Offset(cx - 10f, headCy + 2f))
        drawCircle(color = Color(0xFFFF8A80).copy(alpha = 0.65f), radius = 3f, center = Offset(cx + 10f, headCy + 2f))
    }

    // Accessory overlay
    when (accessory) {
        PetAccessory.NONE -> Unit
        PetAccessory.COZY_SCARF -> {
            drawRoundRect(
                color = Color(0xFFE07A5F),
                topLeft = Offset(cx - 14f, headCy + 11f),
                size = Size(28f, 6f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        PetAccessory.ROUND_GLASSES -> {
            drawCircle(color = Color(0xFF3D405B), radius = 5.5f, center = Offset(cx - 6f, headCy - 3f), style = Stroke(2f))
            drawCircle(color = Color(0xFF3D405B), radius = 5.5f, center = Offset(cx + 6f, headCy - 3f), style = Stroke(2f))
        }
        PetAccessory.BOW_TIE -> {
            drawCircle(color = Color(0xFFE07A5F), radius = 4f, center = Offset(cx - 4f, headCy + 14f))
            drawCircle(color = Color(0xFFE07A5F), radius = 4f, center = Offset(cx + 4f, headCy + 14f))
        }
        PetAccessory.WIZARD_HAT -> {
            val hat = Path().apply {
                moveTo(cx - 15f, headCy - 14f)
                lineTo(cx, headCy - 35f)
                lineTo(cx + 15f, headCy - 14f)
                close()
            }
            drawPath(hat, color = Color(0xFF5C4B8A))
        }
        PetAccessory.ROYAL_CROWN -> {
            val crown = Path().apply {
                moveTo(cx - 10f, headCy - 15f)
                lineTo(cx - 10f, headCy - 25f)
                lineTo(cx - 3f, headCy - 19f)
                lineTo(cx, headCy - 27f)
                lineTo(cx + 3f, headCy - 19f)
                lineTo(cx + 10f, headCy - 25f)
                lineTo(cx + 10f, headCy - 15f)
                close()
            }
            drawPath(crown, color = Color(0xFFF4B942))
        }
    }

    if (isCelebrating) {
        drawCircle(color = Color(0xFFE07A5F), radius = 5f, center = Offset(cx - 22f, headCy - 24f - floatPhase * 12f))
        drawCircle(color = Color(0xFFE07A5F), radius = 5f, center = Offset(cx + 22f, headCy - 20f - floatPhase * 14f))
    }
}
