package com.example

import com.example.ui.theme.HomeScreenTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class RoomAtmosphere(val label: String) {
    SUNNY_MORNING("Sunny Morning"),
    GOLDEN_SUNSET("Golden Sunset"),
    RAINY_AFTERNOON("Rainy Afternoon"),
    COZY_NIGHT("Starry Night"),
    SNOWY_WINTER("Snowy Winter"),
    CHERRY_BLOSSOM("Sakura Breeze")
}

enum class WallTheme(val label: String, val topHex: Long, val bottomHex: Long) {
    WARM_OAT("Warm Oat", 0xFFF6E7CE, 0xFFEDD8B8),
    SAGE_PLASTER("Sage Plaster", 0xFFD9E6DC, 0xFFC5D8CA),
    TERRACOTTA_CLAY("Soft Clay", 0xFFF2D6CB, 0xFFE6C0B2),
    TWILIGHT_SLATE("Twilight Slate", 0xFF474966, 0xFF393B54),
    BLUSH_LINEN("Blush Linen", 0xFFF7E2E7, 0xFFECD0D7),
    SKY_CHALK("Sky Chalk", 0xFFDCEBF2, 0xFFC8DCE6)
}

enum class DeskFinish(val label: String, val topHex: Long, val bottomHex: Long) {
    HONEY_OAK("Honey Oak", 0xFFC88F60, 0xFFA97144),
    WALNUT("Dark Walnut", 0xFF7B543D, 0xFF5D3D2B),
    BIRCH("Nordic Birch", 0xFFE6C8A0, 0xFFD2AE82),
    SAGE_PAINTED("Painted Sage", 0xFF8DB39D, 0xFF6F9580),
    ESPRESSO_MATTE("Espresso Matte", 0xFF4A4458, 0xFF363142)
}

enum class RugStyle(val label: String, val baseHex: Long, val accentHex: Long) {
    CREAM_WEAVE("Cream Weave", 0xFFFDF6E3, 0xFFE07A5F),
    SAGE_CHECK("Sage Woven", 0xFFDCEEE5, 0xFF81B29A),
    TERRACOTTA_BOHO("Boho Clay", 0xFFF6D5CB, 0xFFC86349),
    STARRY_NAVY("Starry Navy", 0xFF393E63, 0xFFF2CC8F),
    LAVENDER_KNIT("Lavender Knit", 0xFFE6DCF7, 0xFF8B6FC9)
}

enum class BeverageChoice(val label: String, val liquidHex: Long) {
    MATCHA("Matcha", 0xFF81B29A),
    COFFEE("Espresso", 0xFF5D4037),
    BOBA("Brown Boba", 0xFFD4A373),
    COCOA("Hot Cocoa", 0xFF7B4B3A)
}

enum class DeskPet(val label: String, val primaryHex: Long, val secondaryHex: Long) {
    CALICO_CAT("Calico Cat", 0xFFF3A757, 0xFFD98236),
    SHIBA_PUPPY("Shiba Puppy", 0xFFE8A45C, 0xFFFFF3DC),
    FROGGY_SPIRIT("Froggy Spirit", 0xFF81B29A, 0xFF5A8F76),
    CHUBBY_OWL("Chubby Owl", 0xFF8D7B68, 0xFFDCCBB8),
    RED_PANDA("Red Panda", 0xFFD66A4A, 0xFF3D302E)
}

enum class PetAccessory(val label: String, val unlockLevel: Int) {
    NONE("None", 1),
    COZY_SCARF("Cozy Scarf", 2),
    ROUND_GLASSES("Round Glasses", 4),
    BOW_TIE("Dapper Bow Tie", 6),
    WIZARD_HAT("Wizard Hat", 8),
    ROYAL_CROWN("Golden Crown", 10)
}

enum class PlantStage(val label: String, val minMinutes: Int) {
    SEED("Seed", 0),
    SPROUT("Sprout", 15),
    LEAFY("Leafy Plant", 45),
    BUDDING("Budding", 90),
    FULL_BLOOM("Full Bloom", 150);

    companion object {
        fun fromFocusMinutes(minutes: Int): PlantStage = when {
            minutes >= FULL_BLOOM.minMinutes -> FULL_BLOOM
            minutes >= BUDDING.minMinutes -> BUDDING
            minutes >= LEAFY.minMinutes -> LEAFY
            minutes >= SPROUT.minMinutes -> SPROUT
            else -> SEED
        }
    }
}

enum class DecorItem(val title: String, val cost: Int, val description: String) {
    MATCHA_MUG("Steaming Mug", 20, "Warm drink beside your desk companion"),
    BOOK_STACK("Stack of Books", 30, "Hardcover reads with a cozy bookmark"),
    MINI_CACTUS("Mini Cactus", 35, "Tiny prickly buddy in a clay pot"),
    DESK_LAMP("Desk Lamp", 45, "Tap on desk to toggle warm amber glow"),
    FAIRY_LIGHTS("Fairy Lights", 60, "Warm twinkling bulbs across the wall"),
    VINYL_PLAYER("Retro Vinyl Player", 80, "Tap on desk to toggle Lo-Fi chords"),
    CANDLE("Flickering Candle", 40, "Tap on desk to toggle cozy flame"),
    TERRARIUM("Glass Terrarium", 55, "Miniature moss ecosystem in glass"),
    CAT_PLUSHIE("Cat Plushie", 50, "Soft stuffed friend on the shelf"),
    MECH_KEYBOARD("Mech Keyboard", 70, "Tactile cream & terracotta keycaps"),
    MINI_AQUARIUM("Mini Aquarium", 95, "Tiny glowing bowl with peaceful fish"),
    HOURGLASS("Sand Hourglass", 45, "Brass timer watching the minutes drift"),
    GLOBE("Vintage Globe", 65, "Miniature desk globe for big dreams"),
    WALL_POSTER("Botanical Poster", 35, "Framed warm art hanging by the window"),
    BONSAI_TREE("Bonsai Tree", 85, "Serene sculpted miniature tree"),
    TEA_KETTLE("Ceramic Kettle", 60, "Pour-over kettle waiting for break time"),
    COZY_CUSHION("Floor Cushion", 40, "Plush reading cushion near your desk"),
    WOODEN_CLOCK("Wall Clock", 50, "Live analog clock ticking softly")
}

enum class TimerPreset(val label: String, val focusMin: Int, val shortMin: Int, val longMin: Int) {
    POMODORO("25/5 Classic", 25, 5, 15),
    RULE_52_17("52/17 Rule", 52, 17, 25),
    ULTRADIAN_90_20("90/20 Deep", 90, 20, 30),
    FLOWTIME("Flowtime", 0, 5, 15),
    CUSTOM("Custom", 30, 5, 15)
}

enum class TimerMode(val label: String) {
    FOCUS("Focus"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break")
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class TaskCategory(val label: String) {
    STUDY("Study"),
    WORK("Work"),
    CREATIVE("Creative"),
    LIFE("Personal")
}

data class Subtask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false
)

data class FocusTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: TaskCategory = TaskCategory.WORK,
    val estimatedPomodoros: Int = 2,
    val completedPomodoros: Int = 0,
    val subtasks: List<Subtask> = emptyList()
)

data class DailyHabit(
    val id: String,
    val title: String,
    val isCompletedToday: Boolean = false,
    val streak: Int = 0
)

data class JournalEntry(
    val date: String,
    val mood: String,
    val gratitude: String
)

enum class AlarmChime(val label: String) {
    COZY_BELL("Cozy Bell"),
    LOFI_ARPEGGIO("Lo-Fi Arp"),
    CRYSTAL_HARP("Crystal Harp"),
    SOFT_MARIMBA("Marimba"),
    ZEN_GONG("Zen Gong")
}

data class AudioSettings(
    val rainVolume: Float = 0f,
    val thunderVolume: Float = 0f,
    val fireplaceVolume: Float = 0f,
    val cafeVolume: Float = 0f,
    val birdsVolume: Float = 0f,
    val brownNoiseVolume: Float = 0f,
    val lofiChordsVolume: Float = 0f,
    val keyboardAsmrVolume: Float = 0f,
    val selectedChime: AlarmChime = AlarmChime.COZY_BELL,
    val isMuted: Boolean = false
)

data class AdSettings(
    val randomInterstitialEnabled: Boolean = true,
    val interstitialProbability: Int = 45,
    val interstitialCooldownSec: Int = 90,
    val proPlanAdsWatched: Int = 0,
    val proPlanExpiresAtMs: Long = 0L
) {
    fun isProActive(nowMs: Long = System.currentTimeMillis()): Boolean = proPlanExpiresAtMs > nowMs

    fun remainingProMillis(nowMs: Long = System.currentTimeMillis()): Long =
        (proPlanExpiresAtMs - nowMs).coerceAtLeast(0L)
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: (CozySaveState) -> Boolean
)

val COZY_ACHIEVEMENTS: List<AchievementDef> = listOf(
    AchievementDef("first_focus", "First Spark", "Complete 1 focus session") { it.totalSessionsCompleted >= 1 },
    AchievementDef("focus_60", "Hourglass Hero", "Reach 60 total focus minutes") { it.totalFocusMinutes >= 60 },
    AchievementDef("focus_300", "Deep Diver", "Reach 300 total focus minutes") { it.totalFocusMinutes >= 300 },
    AchievementDef("focus_1000", "Grand Master", "Reach 1,000 total focus minutes") { it.totalFocusMinutes >= 1000 },
    AchievementDef("coins_200", "Coin Collector", "Hold 200+ Cozy Coins") { it.cozyCoins >= 200 },
    AchievementDef("decor_5", "Interior Stylist", "Unlock 5 room decor items") { it.unlockedDecor.size >= 5 },
    AchievementDef("decor_12", "Cozy Curator", "Unlock 12 room decor items") { it.unlockedDecor.size >= 12 },
    AchievementDef("decor_all", "Maximalist Sanctuary", "Unlock all 18 decor items") { it.unlockedDecor.size >= DecorItem.entries.size },
    AchievementDef("pet_lv3", "Best Buds", "Reach Pet Friendship Level 3") { it.petLevel >= 3 },
    AchievementDef("pet_lv10", "Soul Companion", "Reach Pet Friendship Level 10") { it.petLevel >= 10 },
    AchievementDef("plant_bloom", "Green Thumb", "Grow your plant to Full Bloom") { PlantStage.fromFocusMinutes(it.totalFocusMinutes) == PlantStage.FULL_BLOOM },
    AchievementDef("water_plant", "Hydrated Sprout", "Water your desk plant") { it.lastPlantWateredDate.isNotEmpty() },
    AchievementDef("water_8", "Hydration Pro", "Drink 8 glasses of water in a day") { it.waterGlassesToday >= 8 },
    AchievementDef("habit_streak_3", "Habit Builder", "Reach a 3-day habit streak") { it.habits.any { h -> h.streak >= 3 } },
    AchievementDef("journal_1", "Mindful Note", "Write a gratitude journal entry") { it.journalEntries.isNotEmpty() },
    AchievementDef("xp_lv10", "Seasoned Scholar", "Reach Profile Level 10") { it.profileLevel >= 10 }
)

data class CozySaveState(
    val cozyCoins: Int = 60,
    val totalFocusMinutes: Int = 0,
    val totalSessionsCompleted: Int = 0,
    val xp: Int = 0,
    val homeTheme: HomeScreenTheme = HomeScreenTheme.CLASSIC_CREAM,
    val roomName: String = "Cozy Nook",
    val atmosphere: RoomAtmosphere = RoomAtmosphere.SUNNY_MORNING,
    val autoSyncWeather: Boolean = false,
    val wallTheme: WallTheme = WallTheme.WARM_OAT,
    val deskFinish: DeskFinish = DeskFinish.HONEY_OAK,
    val rugStyle: RugStyle = RugStyle.CREAM_WEAVE,
    val beverage: BeverageChoice = BeverageChoice.MATCHA,
    val lampLit: Boolean = true,
    val candleLit: Boolean = true,
    val lightingWarmth: Float = 0.55f,
    val seasonalDecorEnabled: Boolean = true,
    val selectedPet: DeskPet = DeskPet.CALICO_CAT,
    val petAccessory: PetAccessory = PetAccessory.NONE,
    val petFriendshipXp: Int = 0,
    val petTreats: Int = 2,
    val lastPlantWateredDate: String = "",
    val unlockedDecor: Set<DecorItem> = setOf(DecorItem.MATCHA_MUG, DecorItem.DESK_LAMP),
    val enabledDecor: Set<DecorItem> = setOf(DecorItem.MATCHA_MUG, DecorItem.DESK_LAMP),
    val tasks: List<FocusTask> = defaultTasks(),
    val scratchpadText: String = "",
    val habits: List<DailyHabit> = defaultHabits(),
    val lastHabitDate: String = todayDateString(),
    val waterGlassesToday: Int = 0,
    val dailyQuestClaimedDate: String = "",
    val weeklyGoalMinutes: Int = 300,
    val focusMinutesByDate: Map<String, Int> = emptyMap(),
    val categoryMinutes: Map<TaskCategory, Int> = emptyMap(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val audioSettings: AudioSettings = AudioSettings(),
    val adSettings: AdSettings = AdSettings(),
    val timerPreset: TimerPreset = TimerPreset.POMODORO,
    val customFocusMinutes: Int = 25,
    val customShortBreakMinutes: Int = 5,
    val customLongBreakMinutes: Int = 15,
    val autoStartBreak: Boolean = false,
    val autoStartFocus: Boolean = false,
    val longBreakInterval: Int = 4,
    val strictFocusLock: Boolean = false,
    val overtimeEnabled: Boolean = true,
    val onboardingSeen: Boolean = false
) {
    val profileLevel: Int get() = ((xp / 100) + 1).coerceIn(1, 50)
    val petLevel: Int get() = ((petFriendshipXp / 60) + 1).coerceIn(1, 10)
    val cozyPrestigeScore: Int get() = (unlockedDecor.size * 25) + (petLevel * 40) + (totalFocusMinutes / 5)
    val isPlantWateredToday: Boolean get() = lastPlantWateredDate == todayDateString()

    val weeklyFocusMinutes: Int
        get() {
            val cal = Calendar.getInstance()
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            var sum = 0
            for (i in 0 until 7) {
                val c = cal.clone() as Calendar
                c.add(Calendar.DAY_OF_YEAR, -i)
                sum += focusMinutesByDate[fmt.format(c.time)] ?: 0
            }
            return sum
        }

    companion object {
        fun todayDateString(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun defaultTasks(): List<FocusTask> = listOf(
            FocusTask(
                id = "welcome-task-1",
                title = "Complete your first Cozy Focus session",
                isCompleted = false,
                isPinned = true,
                priority = TaskPriority.MEDIUM,
                category = TaskCategory.STUDY,
                estimatedPomodoros = 1
            )
        )

        fun defaultHabits(): List<DailyHabit> = listOf(
            DailyHabit("water", "Drink Water", false, 0),
            DailyHabit("stretch", "Stretch Break", false, 0),
            DailyHabit("no_phone", "No Phone Check", false, 0),
            DailyHabit("tidy_desk", "Tidy Study Desk", false, 0)
        )
    }
}
