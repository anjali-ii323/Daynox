package com.example.daywell.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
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
        ActivityIconItem("water", "Hydrate", Icons.Rounded.WaterDrop),
        ActivityIconItem("reading", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
        ActivityIconItem("meditation", "Meditation", Icons.Rounded.SelfImprovement),
        ActivityIconItem("sleep", "Sleep", Icons.Rounded.Bedtime),
        ActivityIconItem("journal", "Journal", Icons.Rounded.EditNote),
        ActivityIconItem("nutrition", "Nutrition", Icons.Rounded.Restaurant),
        ActivityIconItem("music", "Music & Art", Icons.Rounded.MusicNote),
        ActivityIconItem("clean", "Cleaning", Icons.Rounded.CleaningServices),
        ActivityIconItem("work", "Focus", Icons.Rounded.Laptop),
        ActivityIconItem("routine", "Routine", Icons.Rounded.CheckCircleOutline)
    )

    fun getIcon(iconId: String): ImageVector {
        return when (iconId) {
            "workout", "fitness" -> Icons.Rounded.FitnessCenter
            "walk", "run", "running" -> Icons.AutoMirrored.Rounded.DirectionsRun
            "water" -> Icons.Rounded.WaterDrop
            "reading", "study" -> Icons.AutoMirrored.Rounded.MenuBook
            "meditation" -> Icons.Rounded.SelfImprovement
            "sleep" -> Icons.Rounded.Bedtime
            "journal" -> Icons.Rounded.EditNote
            "nutrition", "eating" -> Icons.Rounded.Restaurant
            "music", "art" -> Icons.Rounded.MusicNote
            "clean", "cleaning" -> Icons.Rounded.CleaningServices
            "work" -> Icons.Rounded.Laptop
            "routine" -> Icons.Rounded.CheckCircleOutline
            else -> allIcons.find { it.id == iconId }?.icon ?: Icons.Rounded.CheckCircleOutline
        }
    }

    /**
     * Live keyword-to-icon auto-matcher based on title input.
     * Matches lowercase words/prefixes specified in requirements.
     */
    fun resolveHabitIcon(title: String): String {
        val lower = title.lowercase()
        return when {
            // Fitness / Workout ("gym", "workout", "train", "lift", "exercise", "pushup", "squat")
            listOf("gym", "workout", "train", "lift", "exercise", "pushup", "squat").any { lower.contains(it) } -> "fitness"
            // Running / Cardio / Walk ("run", "jog", "walk", "steps", "cardio", "cycle")
            listOf("run", "jog", "walk", "steps", "cardio", "cycle").any { lower.contains(it) } -> "running"
            // Hydration / Water ("water", "hydrate", "drink", "litre", "glass")
            listOf("water", "hydrate", "drink", "litre", "glass").any { lower.contains(it) } -> "water"
            // Reading / Study / Coding ("read", "book", "study", "learn", "code", "dsa", "revise")
            listOf("read", "book", "study", "learn", "code", "dsa", "revise").any { lower.contains(it) } -> "reading"
            // Meditation / Mindfulness / Breath ("meditat", "breathe", "yoga", "calm", "mindful", "pray")
            listOf("meditat", "breathe", "yoga", "calm", "mindful", "pray").any { lower.contains(it) } -> "meditation"
            // Sleep / Wake Up ("sleep", "bed", "wake", "nap", "rest")
            listOf("sleep", "bed", "wake", "nap", "rest").any { lower.contains(it) } -> "sleep"
            // Journaling / Writing / Notes ("journal", "write", "diary", "reflect", "gratitude")
            listOf("journal", "write", "diary", "reflect", "gratitude").any { lower.contains(it) } -> "journal"
            // Healthy Eating / Diet / Nutrition ("eat", "diet", "meal", "protein", "fruit", "salad", "sugar")
            listOf("eat", "diet", "meal", "protein", "fruit", "salad", "sugar").any { lower.contains(it) } -> "nutrition"
            // Music / Practice / Creative ("music", "flute", "guitar", "sing", "draw", "art")
            listOf("music", "flute", "guitar", "sing", "draw", "art").any { lower.contains(it) } -> "music"
            // Clean / Tidy / Chores ("clean", "room", "desk", "wash", "laundry")
            listOf("clean", "room", "desk", "wash", "laundry").any { lower.contains(it) } -> "clean"
            // Default Fallback
            else -> "routine"
        }
    }
}
