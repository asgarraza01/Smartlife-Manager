// ============================================================
// DOMAIN REPOSITORY INTERFACES
// Location: domain/repository/
// These interfaces define WHAT the data layer must do.
// The actual implementations live in data/repository/.
// ============================================================
package com.smartlife.manager.domain.repository

import com.smartlife.manager.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

// ─── Task Repository ──────────────────────────────────────
interface TaskRepository {
    /** Observe all tasks as a live stream */
    fun getAllTasks(): Flow<List<Task>>

    /** Observe tasks filtered by completion status */
    fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>>

    /** Observe tasks filtered by priority */
    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    /** Get a single task by ID (suspending) */
    suspend fun getTaskById(id: Long): Task?

    /** Insert a new task; returns the new row ID */
    suspend fun insertTask(task: Task): Long

    /** Update an existing task */
    suspend fun updateTask(task: Task)

    /** Delete a task */
    suspend fun deleteTask(task: Task)

    /** Delete a task by ID */
    suspend fun deleteTaskById(id: Long)

    /** Mark a task as completed/incomplete */
    suspend fun toggleTaskCompletion(id: Long, isCompleted: Boolean)

    /** Get tasks due on or before a specific date */
    fun getTasksDueBy(date: Date): Flow<List<Task>>
}

// ─── Habit Repository ─────────────────────────────────────
interface HabitRepository {
    fun getAllHabits(): Flow<List<Habit>>

    suspend fun getHabitById(id: Long): Habit?

    suspend fun insertHabit(habit: Habit): Long

    suspend fun updateHabit(habit: Habit)

    suspend fun deleteHabit(habit: Habit)

    /** Mark a habit as completed for today */
    suspend fun markHabitCompleted(id: Long, date: Date)

    /** Unmark a habit completion for today */
    suspend fun unmarkHabitCompleted(id: Long, date: Date)

    /** Check if habit was completed on a specific date */
    suspend fun isHabitCompletedOnDate(id: Long, date: Date): Boolean

    /** Get habits completed today */
    fun getHabitsCompletedToday(): Flow<List<Habit>>
}

// ─── Note Repository ──────────────────────────────────────
interface NoteRepository {
    fun getAllNotes(): Flow<List<Note>>

    fun getPinnedNotes(): Flow<List<Note>>

    fun searchNotes(query: String): Flow<List<Note>>

    suspend fun getNoteById(id: Long): Note?

    suspend fun insertNote(note: Note): Long

    suspend fun updateNote(note: Note)

    suspend fun deleteNote(note: Note)

    suspend fun deleteNoteById(id: Long)

    suspend fun toggleNotePin(id: Long, isPinned: Boolean)
}

// ─── Auth Repository ──────────────────────────────────────
interface AuthRepository {
    /** Observe authentication state changes */
    val currentUser: Flow<com.smartlife.manager.domain.model.User?>

    /** Returns true if user is currently signed in */
    suspend fun isUserSignedIn(): Boolean

    /** Sign in with email and password */
    suspend fun signInWithEmail(email: String, password: String): Result<User>

    /** Create account with email and password */
    suspend fun signUpWithEmail(email: String, password: String): Result<User>

    /** Sign in with Google credential token */
    suspend fun signInWithGoogle(idToken: String): Result<User>

    /** Sign out the current user */
    suspend fun signOut()

    /** Send password reset email */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
}
