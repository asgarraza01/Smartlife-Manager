// ============================================================
// REPOSITORY IMPLEMENTATIONS
// Location: data/repository/RepositoryImpls.kt
// These classes implement the domain repository interfaces
// using Room DAOs. Hilt injects them at runtime.
// ============================================================
package com.smartlife.manager.data.repository

import com.smartlife.manager.data.local.dao.HabitDao
import com.smartlife.manager.data.local.dao.NoteDao
import com.smartlife.manager.data.local.dao.TaskDao
import com.smartlife.manager.data.local.entity.*
import com.smartlife.manager.domain.model.*
import com.smartlife.manager.domain.repository.HabitRepository
import com.smartlife.manager.domain.repository.NoteRepository
import com.smartlife.manager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

// ─── Task Repository Implementation ──────────────────────
@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> =
        dao.getAllTasks().map { list -> list.map { it.toDomain() } }

    override fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>> =
        dao.getTasksByStatus(isCompleted).map { list -> list.map { it.toDomain() } }

    override fun getTasksByPriority(priority: Priority): Flow<List<Task>> =
        dao.getTasksByPriority(priority.name).map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(id: Long): Task? =
        dao.getTaskById(id)?.toDomain()

    override suspend fun insertTask(task: Task): Long =
        dao.insertTask(task.toEntity())

    override suspend fun updateTask(task: Task) =
        dao.updateTask(task.toEntity())

    override suspend fun deleteTask(task: Task) =
        dao.deleteTask(task.toEntity())

    override suspend fun deleteTaskById(id: Long) =
        dao.deleteTaskById(id)

    override suspend fun toggleTaskCompletion(id: Long, isCompleted: Boolean) =
        dao.toggleTaskCompletion(id, isCompleted)

    override fun getTasksDueBy(date: Date): Flow<List<Task>> =
        dao.getTasksDueBy(date).map { list -> list.map { it.toDomain() } }
}

// ─── Habit Repository Implementation ─────────────────────
@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val dao: HabitDao
) : HabitRepository {

    override fun getAllHabits(): Flow<List<Habit>> =
        dao.getAllHabits().map { list -> list.map { it.toDomain() } }

    override suspend fun getHabitById(id: Long): Habit? =
        dao.getHabitById(id)?.toDomain()

    override suspend fun insertHabit(habit: Habit): Long =
        dao.insertHabit(habit.toEntity())

    override suspend fun updateHabit(habit: Habit) =
        dao.updateHabit(habit.toEntity())

    override suspend fun deleteHabit(habit: Habit) =
        dao.deleteHabit(habit.toEntity())

    override suspend fun markHabitCompleted(id: Long, date: Date) {
        val habit = dao.getHabitById(id) ?: return
        val domain = habit.toDomain()

        // Add the date if not already present today
        val normalizedDate = date.startOfDay()
        val alreadyCompleted = domain.completedDates.any { it.startOfDay() == normalizedDate }
        if (alreadyCompleted) return

        val newDates = domain.completedDates + normalizedDate
        val newStreak = calculateStreak(newDates)
        val newLongest = maxOf(domain.longestStreak, newStreak)

        dao.updateHabit(
            domain.copy(
                completedDates = newDates,
                currentStreak = newStreak,
                longestStreak = newLongest
            ).toEntity()
        )
    }

    override suspend fun unmarkHabitCompleted(id: Long, date: Date) {
        val habit = dao.getHabitById(id) ?: return
        val domain = habit.toDomain()
        val normalizedDate = date.startOfDay()
        val newDates = domain.completedDates.filter { it.startOfDay() != normalizedDate }
        val newStreak = calculateStreak(newDates)
        dao.updateHabit(domain.copy(completedDates = newDates, currentStreak = newStreak).toEntity())
    }

    override suspend fun isHabitCompletedOnDate(id: Long, date: Date): Boolean {
        val habit = dao.getHabitById(id) ?: return false
        val normalizedDate = date.startOfDay()
        return habit.completedDates.any { it.startOfDay() == normalizedDate }
    }

    override fun getHabitsCompletedToday(): Flow<List<Habit>> {
        val today = Date().startOfDay()
        return getAllHabits().map { habits ->
            habits.filter { habit ->
                habit.completedDates.any { it.startOfDay() == today }
            }
        }
    }

    /** Calculates the current streak (consecutive days ending today or yesterday) */
    private fun calculateStreak(dates: List<Date>): Int {
        if (dates.isEmpty()) return 0
        val sortedDates = dates.map { it.startOfDay() }.distinct().sortedDescending()
        val today = Date().startOfDay()
        var streak = 0
        var checkDate = today

        for (date in sortedDates) {
            if (date == checkDate) {
                streak++
                checkDate = checkDate.previousDay()
            } else {
                break
            }
        }
        return streak
    }

    private fun Date.startOfDay(): Date {
        val cal = Calendar.getInstance()
        cal.time = this
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    private fun Date.previousDay(): Date {
        val cal = Calendar.getInstance()
        cal.time = this
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return cal.time
    }
}

// ─── Note Repository Implementation ──────────────────────
@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao
) : NoteRepository {

    override fun getAllNotes(): Flow<List<Note>> =
        dao.getAllNotes().map { list -> list.map { it.toDomain() } }

    override fun getPinnedNotes(): Flow<List<Note>> =
        dao.getPinnedNotes().map { list -> list.map { it.toDomain() } }

    override fun searchNotes(query: String): Flow<List<Note>> =
        dao.searchNotes(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): Note? =
        dao.getNoteById(id)?.toDomain()

    override suspend fun insertNote(note: Note): Long =
        dao.insertNote(note.toEntity())

    override suspend fun updateNote(note: Note) =
        dao.updateNote(note.toEntity())

    override suspend fun deleteNote(note: Note) =
        dao.deleteNote(note.toEntity())

    override suspend fun deleteNoteById(id: Long) =
        dao.deleteNoteById(id)

    override suspend fun toggleNotePin(id: Long, isPinned: Boolean) =
        dao.toggleNotePin(id, isPinned)
}
