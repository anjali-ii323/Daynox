package com.example.daywell.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

data class ActivityIconItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

object ActivityIcons {
    val allIcons = listOf(
        ActivityIconItem("fitness", "Workout", Icons.Rounded.FitnessCenter),
        ActivityIconItem("running", "Running", Icons.AutoMirrored.Rounded.DirectionsRun),
        ActivityIconItem("walking", "Walking", Icons.AutoMirrored.Rounded.DirectionsWalk),
        ActivityIconItem("cycling", "Cycling", Icons.AutoMirrored.Rounded.DirectionsBike),
        ActivityIconItem("swimming", "Swimming", Icons.Rounded.Pool),
        ActivityIconItem("water", "Hydrate", Icons.Rounded.WaterDrop),
        ActivityIconItem("reading", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
        ActivityIconItem("meditation", "Meditation", Icons.Rounded.Spa),
        ActivityIconItem("yoga", "Yoga", Icons.Rounded.SelfImprovement),
        ActivityIconItem("sleep", "Sleep", Icons.Rounded.Bedtime),
        ActivityIconItem("journal", "Journal", Icons.Rounded.EditNote),
        ActivityIconItem("nutrition", "Nutrition", Icons.Rounded.Restaurant),
        ActivityIconItem("music", "Music", Icons.Rounded.MusicNote),
        ActivityIconItem("clean", "Cleaning", Icons.Rounded.CleaningServices),
        ActivityIconItem("work", "Focus", Icons.Rounded.Laptop),
        ActivityIconItem("coding", "Coding", Icons.Rounded.Code),
        ActivityIconItem("sports", "Sports", Icons.Rounded.SportsSoccer),
        ActivityIconItem("health", "Health", Icons.Rounded.Favorite),
        ActivityIconItem("morning", "Morning", Icons.Rounded.WbSunny),
        ActivityIconItem("routine", "Routine", Icons.Rounded.CheckCircleOutline)
    )

    fun getIcon(iconId: String): ImageVector {
        return when (iconId) {
            "workout", "fitness", "gym" -> Icons.Rounded.FitnessCenter
            "run", "running", "jog" -> Icons.AutoMirrored.Rounded.DirectionsRun
            "walk", "walking", "steps" -> Icons.AutoMirrored.Rounded.DirectionsWalk
            "cycle", "cycling", "bike", "bicycle" -> Icons.AutoMirrored.Rounded.DirectionsBike
            "swim", "swimming", "pool" -> Icons.Rounded.Pool
            "sports", "soccer", "football", "badminton", "cricket", "tennis" -> Icons.Rounded.SportsSoccer
            "coding", "code", "dev", "tech", "program" -> Icons.Rounded.Code
            "water", "hydrate" -> Icons.Rounded.WaterDrop
            "reading", "study", "book", "learn" -> Icons.AutoMirrored.Rounded.MenuBook
            "meditation", "mindful", "breathe" -> Icons.Rounded.Spa
            "yoga", "stretch" -> Icons.Rounded.SelfImprovement
            "sleep", "bed", "rest" -> Icons.Rounded.Bedtime
            "journal", "diary", "write" -> Icons.Rounded.EditNote
            "nutrition", "eating", "food", "diet" -> Icons.Rounded.Restaurant
            "music", "art" -> Icons.Rounded.MusicNote
            "clean", "cleaning", "chore" -> Icons.Rounded.CleaningServices
            "work", "laptop" -> Icons.Rounded.Laptop
            "health", "heart" -> Icons.Rounded.Favorite
            "morning", "sun" -> Icons.Rounded.WbSunny
            "routine" -> Icons.Rounded.CheckCircleOutline
            else -> allIcons.find { it.id == iconId }?.icon ?: Icons.Rounded.CheckCircleOutline
        }
    }

    /**
     * Live keyword-to-icon auto-matcher based on title input.
     * Matches distinct habit keywords to their dedicated icon.
     */
    fun resolveHabitIcon(title: String): String {
        val lower = title.lowercase()
        return when {
            // Cycling / Bicycle ("cycle", "bike", "cycling", "biking", "pedal")
            listOf("cycle", "cycling", "bike", "biking", "bicycle", "pedal").any { lower.contains(it) } -> "cycling"
            // Walking / Steps ("walk", "walking", "steps", "stroll")
            listOf("walk", "walking", "steps", "stroll").any { lower.contains(it) } -> "walking"
            // Running / Jogging ("run", "running", "jog", "jogging", "sprint", "treadmill")
            listOf("run", "running", "jog", "jogging", "sprint", "treadmill").any { lower.contains(it) } -> "running"
            // Swimming ("swim", "swimming", "pool", "lap")
            listOf("swim", "swimming", "pool", "lap").any { lower.contains(it) } -> "swimming"
            // Fitness / Workout ("gym", "workout", "train", "lift", "exercise", "pushup", "squat", "dumbbell", "weights")
            listOf("gym", "workout", "train", "lift", "exercise", "pushup", "squat", "dumbbell", "weights").any { lower.contains(it) } -> "fitness"
            // Yoga / Stretch ("yoga", "stretch", "flexibility", "pilates")
            listOf("yoga", "stretch", "flexibility", "pilates").any { lower.contains(it) } -> "yoga"
            // Sports ("sport", "soccer", "football", "badminton", "tennis", "cricket", "basketball")
            listOf("sport", "soccer", "football", "badminton", "tennis", "cricket", "basketball").any { lower.contains(it) } -> "sports"
            // Coding / Dev ("code", "coding", "dev", "program", "dsa", "leetcode", "python", "kotlin", "java")
            listOf("code", "coding", "dev", "program", "dsa", "leetcode", "python", "kotlin", "java").any { lower.contains(it) } -> "coding"
            // Hydration / Water ("water", "hydrate", "drink", "litre", "glass")
            listOf("water", "hydrate", "drink", "litre", "glass").any { lower.contains(it) } -> "water"
            // Reading / Study ("read", "reading", "book", "study", "studying", "learn", "revise")
            listOf("read", "reading", "book", "study", "studying", "learn", "revise").any { lower.contains(it) } -> "reading"
            // Meditation / Mindfulness ("meditat", "mindful", "breathe", "breathwork", "calm", "pray")
            listOf("meditat", "mindful", "breathe", "breathwork", "calm", "pray").any { lower.contains(it) } -> "meditation"
            // Sleep / Rest ("sleep", "bed", "wake", "nap", "rest")
            listOf("sleep", "bed", "wake", "nap", "rest").any { lower.contains(it) } -> "sleep"
            // Journaling / Writing ("journal", "write", "diary", "reflect", "gratitude")
            listOf("journal", "write", "diary", "reflect", "gratitude").any { lower.contains(it) } -> "journal"
            // Nutrition / Food ("eat", "diet", "meal", "protein", "fruit", "salad", "sugar")
            listOf("eat", "diet", "meal", "protein", "fruit", "salad", "sugar").any { lower.contains(it) } -> "nutrition"
            // Music / Art ("music", "flute", "guitar", "sing", "piano", "draw", "art", "paint")
            listOf("music", "flute", "guitar", "sing", "piano", "draw", "art", "paint").any { lower.contains(it) } -> "music"
            // Clean / Chores ("clean", "room", "desk", "wash", "laundry", "tidy")
            listOf("clean", "room", "desk", "wash", "laundry", "tidy").any { lower.contains(it) } -> "clean"
            // Work / Focus ("work", "laptop", "focus", "office")
            listOf("work", "laptop", "focus", "office").any { lower.contains(it) } -> "work"
            // Health ("health", "heart", "cardio", "bp")
            listOf("health", "heart", "cardio", "bp").any { lower.contains(it) } -> "health"
            // Morning ("morning", "sun", "sunrise")
            listOf("morning", "sun", "sunrise").any { lower.contains(it) } -> "morning"
            else -> "routine"
        }
    }
}
