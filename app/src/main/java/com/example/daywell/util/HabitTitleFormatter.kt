package com.example.daywell.util

import java.util.Locale

object HabitTitleFormatter {
    private val KNOWN_ACRONYMS = setOf(
        "DSA", "GYM", "API", "UI", "UX", "PR", "AI", "ML", "SQL",
        "IIT", "NEET", "JEE", "UPSC", "AWS", "GCP", "SEO", "CSS", "HTML"
    )

    fun formatTitle(rawName: String): String {
        val trimmed = rawName.trim().replace("\\s+".toRegex(), " ")
        if (trimmed.isEmpty()) return ""
        val words = trimmed.split(" ")
        return words.joinToString(" ") { word ->
            val upper = word.uppercase(Locale.getDefault())
            if (upper in KNOWN_ACRONYMS || (word.length >= 2 && word.all { it.isUpperCase() })) {
                upper
            } else {
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
        }
    }
}
