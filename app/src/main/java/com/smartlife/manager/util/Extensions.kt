// ============================================================
// UTILITY EXTENSIONS & HELPERS
// Location: util/Extensions.kt
// ============================================================
package com.smartlife.manager.util

import java.text.SimpleDateFormat
import java.util.*

// ─── Date Formatting ──────────────────────────────────────
fun Date.toDisplayDate(): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(this)
}

fun Date.toDisplayDateTime(): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    return sdf.format(this)
}

fun Date.toShortDate(): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    return sdf.format(this)
}

fun Date.isToday(): Boolean {
    val today = Calendar.getInstance()
    val cal = Calendar.getInstance().also { it.time = this }
    return today.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
}

fun Date.isTomorrow(): Boolean {
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    val thisCal = Calendar.getInstance().also { it.time = this }
    return cal.get(Calendar.YEAR) == thisCal.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == thisCal.get(Calendar.DAY_OF_YEAR)
}

fun Date.isPast(): Boolean = this.before(Date())

fun Date.friendlyDue(): String = when {
    isToday() -> "Today"
    isTomorrow() -> "Tomorrow"
    isPast() -> "Overdue"
    else -> toShortDate()
}

// ─── Productivity Score ───────────────────────────────────
/**
 * Calculate a productivity score (0–100) from tasks and habits.
 * Formula: weighted average of task completion + habit completion
 */
fun calculateProductivityScore(
    completedTasks: Int,
    totalTasks: Int,
    completedHabits: Int,
    totalHabits: Int
): Int {
    if (totalTasks == 0 && totalHabits == 0) return 0
    val taskScore = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks) * 100 else 0f
    val habitScore = if (totalHabits > 0) (completedHabits.toFloat() / totalHabits) * 100 else 0f
    val weight = if (totalTasks > 0 && totalHabits > 0) 0.5f else 1f
    return ((taskScore * weight) + (habitScore * weight)).toInt().coerceIn(0, 100)
}

// ─── UI State Helper ─────────────────────────────────────
/**
 * Generic sealed class representing screen states.
 * ViewModels expose these; Composables observe and render accordingly.
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
}
