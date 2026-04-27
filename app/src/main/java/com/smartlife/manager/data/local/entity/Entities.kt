// ============================================================
// ROOM DATABASE ENTITIES
// Location: data/local/entity/Entities.kt
// These are the actual database table definitions.
// Mappers convert between these and domain models.
// ============================================================
package com.smartlife.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.smartlife.manager.domain.model.*
import java.util.Date

// ─── Type Converters ──────────────────────────────────────
/**
 * Room cannot store Date or List<Date> natively.
 * These converters serialize/deserialize them to Long/String.
 */
class Converters {
    @TypeConverter fun fromDate(date: Date?): Long? = date?.time
    @TypeConverter fun toDate(millis: Long?): Date? = millis?.let { Date(it) }

    @TypeConverter
    fun fromDateList(dates: List<Date>): String =
        dates.joinToString(",") { it.time.toString() }

    @TypeConverter
    fun toDateList(value: String): List<Date> {
        if (value.isBlank()) return emptyList()
        return value.split(",").map { Date(it.trim().toLong()) }
    }
}

// ─── Task Entity ──────────────────────────────────────────
@Entity(tableName = "tasks")
@TypeConverters(Converters::class)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: String = Priority.MEDIUM.name,  // stored as string
    val dueDate: Date? = null,
    val isCompleted: Boolean = false,
    val reminderTime: Date? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

// ─── Habit Entity ─────────────────────────────────────────
@Entity(tableName = "habits")
@TypeConverters(Converters::class)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val frequency: String = HabitFrequency.DAILY.name,
    val color: String = "#6200EE",
    val iconName: String = "star",
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val completedDates: List<Date> = emptyList(),
    val createdAt: Date = Date()
)

// ─── Note Entity ──────────────────────────────────────────
@Entity(tableName = "notes")
@TypeConverters(Converters::class)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val color: String = NoteColor.DEFAULT.name,
    val isPinned: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

// ─── Domain ↔ Entity Mappers ──────────────────────────────

fun TaskEntity.toDomain() = Task(
    id = id, title = title, description = description,
    priority = Priority.valueOf(priority),
    dueDate = dueDate, isCompleted = isCompleted,
    reminderTime = reminderTime, createdAt = createdAt, updatedAt = updatedAt
)

fun Task.toEntity() = TaskEntity(
    id = id, title = title, description = description,
    priority = priority.name,
    dueDate = dueDate, isCompleted = isCompleted,
    reminderTime = reminderTime, createdAt = createdAt, updatedAt = updatedAt
)

fun HabitEntity.toDomain() = Habit(
    id = id, title = title, description = description,
    frequency = HabitFrequency.valueOf(frequency),
    color = color, iconName = iconName,
    currentStreak = currentStreak, longestStreak = longestStreak,
    completedDates = completedDates, createdAt = createdAt
)

fun Habit.toEntity() = HabitEntity(
    id = id, title = title, description = description,
    frequency = frequency.name,
    color = color, iconName = iconName,
    currentStreak = currentStreak, longestStreak = longestStreak,
    completedDates = completedDates, createdAt = createdAt
)

fun NoteEntity.toDomain() = Note(
    id = id, title = title, content = content,
    color = NoteColor.valueOf(color),
    isPinned = isPinned, createdAt = createdAt, updatedAt = updatedAt
)

fun Note.toEntity() = NoteEntity(
    id = id, title = title, content = content,
    color = color.name,
    isPinned = isPinned, createdAt = createdAt, updatedAt = updatedAt
)
