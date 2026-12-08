package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.AlarmChime
import com.example.AudioSettings
import com.example.ui.theme.LocalCozyPalette
import kotlin.math.roundToInt

enum class AudioPreset(val label: String) {
    RAINY_STUDY("Rainy Study"),
    COZY_CAFE("Cozy Cafe"),
    NIGHT_LOFI("Night Lo-Fi"),
    DEEP_FOCUS("Deep Focus"),
    SILENT("Clear")
}

@Composable
fun AudioMixerPanel(
    audioSettings: AudioSettings,
    onApplyPreset: (AudioPreset) -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onTestChime: (AlarmChime) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCozyPalette.current
    val anyActive = !audioSettings.isMuted && (
        audioSettings.rainVolume > 0.01f ||
            audioSettings.thunderVolume > 0.01f ||
            audioSettings.fireplaceVolume > 0.01f ||
            audioSettings.cafeVolume > 0.01f ||
            audioSettings.birdsVolume > 0.01f ||
            audioSettings.brownNoiseVolume > 0.01f ||
            audioSettings.lofiChordsVolume > 0.01f ||
            audioSettings.keyboardAsmrVolume > 0.01f
        )

    val eqAnim = rememberInfiniteTransition(label = "eq")
    val barPulse by eqAnim.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "8-Channel Sound Studio",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    if (anyActive) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(16.dp)
                        ) {
                            listOf(0.8f, 1.0f, 0.6f).forEachIndexed { idx, mult ->
                                val h = (14f * mult * if (idx % 2 == 0) barPulse else (1.35f - barPulse).coerceIn(0.3f, 1f)).dp
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(h)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(palette.secondary)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Offline procedural AudioTrack synthesis",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }

            IconButton(
                onClick = { onUpdateAudio { it.copy(isMuted = !it.isMuted) } },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("audio_mute_button")
            ) {
                Icon(
                    imageVector = if (audioSettings.isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = if (audioSettings.isMuted) "Unmute audio" else "Mute audio",
                    tint = if (audioSettings.isMuted) palette.primary else palette.textPrimary
                )
            }
        }

        // One-click Audio Presets
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(AudioPreset.entries) { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.softSand)
                        .border(1.dp, palette.border, RoundedCornerShape(50))
                        .clickable { onApplyPreset(preset) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("audio_preset_${preset.name.lowercase()}")
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
            }
        }

        // 8 Sound Channel Sliders
        MixerChannelSlider(
            title = "Soft Rain",
            icon = Icons.Rounded.WaterDrop,
            volume = audioSettings.rainVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(rainVolume = v) } },
            testTag = "rain_volume_slider"
        )
        MixerChannelSlider(
            title = "Thunderstorm",
            icon = Icons.Rounded.Bolt,
            volume = audioSettings.thunderVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(thunderVolume = v) } },
            testTag = "thunder_volume_slider"
        )
        MixerChannelSlider(
            title = "Fireplace Crackle",
            icon = Icons.Rounded.LocalFireDepartment,
            volume = audioSettings.fireplaceVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(fireplaceVolume = v) } },
            testTag = "fireplace_volume_slider"
        )
        MixerChannelSlider(
            title = "Cozy Cafe",
            icon = Icons.Rounded.LocalCafe,
            volume = audioSettings.cafeVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(cafeVolume = v) } },
            testTag = "cafe_volume_slider"
        )
        MixerChannelSlider(
            title = "Forest Birds",
            icon = Icons.Rounded.Forest,
            volume = audioSettings.birdsVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(birdsVolume = v) } },
            testTag = "birds_volume_slider"
        )
        MixerChannelSlider(
            title = "Deep Brown Noise",
            icon = Icons.Rounded.GraphicEq,
            volume = audioSettings.brownNoiseVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(brownNoiseVolume = v) } },
            testTag = "brown_volume_slider"
        )
        MixerChannelSlider(
            title = "Lo-Fi Warm Chords",
            icon = Icons.Rounded.MusicNote,
            volume = audioSettings.lofiChordsVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(lofiChordsVolume = v) } },
            testTag = "lofi_volume_slider"
        )
        MixerChannelSlider(
            title = "Mech Keyboard ASMR",
            icon = Icons.Rounded.Keyboard,
            volume = audioSettings.keyboardAsmrVolume,
            onVolumeChange = { v -> onUpdateAudio { it.copy(keyboardAsmrVolume = v) } },
            testTag = "keyboard_volume_slider"
        )

        // Alarm Chime Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.softSand)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Session Alarm Chime",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AlarmChime.entries) { chime ->
                    val selected = chime == audioSettings.selectedChime
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) palette.primarySoft else palette.cardSurface)
                            .border(1.dp, if (selected) palette.primary else palette.border, RoundedCornerShape(50))
                            .clickable {
                                onUpdateAudio { it.copy(selectedChime = chime) }
                                onTestChime(chime)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chime.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = palette.textPrimary
                        )
                    }
                }
            }
            FilledTonalButton(
                onClick = { onTestChime(audioSettings.selectedChime) },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = palette.tertiarySoft,
                    contentColor = palette.textPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("test_chime_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Test chime",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preview ${audioSettings.selectedChime.label}")
            }
        }
    }
}

@Composable
private fun MixerChannelSlider(
    title: String,
    icon: ImageVector,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    testTag: String
) {
    val palette = LocalCozyPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.softSand)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (volume > 0.01f) palette.secondary else palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
            }
            Text(
                text = "${(volume * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
        }
        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = palette.primary,
                activeTrackColor = palette.secondary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
