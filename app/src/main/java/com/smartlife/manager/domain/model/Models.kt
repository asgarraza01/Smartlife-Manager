// ============================================================
// DOMAIN MODELS
// Location: domain/model/Task.kt
// These are pure Kotlin data classes — no Android dependencies.
// They represent the core business entities of the app.
// ============================================================
package com.smartlife.manager.domain.model

import java.util.Date

// ----- Task Model -----
data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Date? = null,
    val isCompleted: Boolean = false,
    val reminderTime: Date? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

/** Priority levels for tasks */
enum class Priority(val label: String, val level: Int) {
    LOW("Low", 0),
    MEDIUM("Medium", 1),
    HIGH("High", 2)
}

// ----- Habit Model -----
data class Habit(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val color: String = "#6200EE",     // hex color for the habit chip
    val iconName: String = "star",      // material icon name
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val completedDates: List<Date> = emptyList(),
    val createdAt: Date = Date()
)

/** How often a habit should be performed */
enum class HabitFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    WEEKDAYS("Weekdays"),
    WEEKENDS("Weekends")
}

// ----- Note Model -----
data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,        // stored as plain text; rich-text markup handled in UI layer
    val color: NoteColor = NoteColor.DEFAULT,
    val isPinned: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

/** Background color options for notes */
enum class NoteColor(val hex: String) {
    DEFAULT("#FFFFFF"),
    YELLOW("#FFF9C4"),
    GREEN("#C8E6C9"),
    BLUE("#BBDEFB"),
    PINK("#F8BBD0"),
    PURPLE("#E1BEE7")
}

// ----- User Model -----
data class User(
    val uid: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val isEmailVerified: Boolean = false
)

// ----- Dashboard Summary Model -----
data class DashboardSummary(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val totalHabits: Int = 0,
    val completedHabitsToday: Int = 0,
    val totalNotes: Int = 0,
    val productivityScore: Int = 0,   // 0-100
    val currentStreak: Int = 0
)
