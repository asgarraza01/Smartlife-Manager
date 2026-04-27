// ============================================================
// HABIT USE CASES
// Location: domain/usecase/habit/HabitUseCases.kt
// ============================================================
package com.smartlife.manager.domain.usecase.habit

import com.smartlife.manager.domain.model.Habit
import com.smartlife.manager.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

class GetAllHabitsUseCase @Inject constructor(private val repo: HabitRepository) {
    operator fun invoke(): Flow<List<Habit>> = repo.getAllHabits()
}

class AddHabitUseCase @Inject constructor(private val repo: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Result<Long> {
        if (habit.title.isBlank()) return Result.failure(IllegalArgumentException("Habit title cannot be empty"))
        return try { Result.success(repo.insertHabit(habit)) } catch (e: Exception) { Result.failure(e) }
    }
}

class UpdateHabitUseCase @Inject constructor(private val repo: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Result<Unit> {
        return try { repo.updateHabit(habit); Result.success(Unit) } catch (e: Exception) { Result.failure(e) }
    }
}

class DeleteHabitUseCase @Inject constructor(private val repo: HabitRepository) {
    suspend operator fun invoke(habit: Habit) = repo.deleteHabit(habit)
}

class MarkHabitCompletedUseCase @Inject constructor(private val repo: HabitRepository) {
    suspend operator fun invoke(id: Long, date: Date = Date()) = repo.markHabitCompleted(id, date)
}

class UnmarkHabitCompletedUseCase @Inject constructor(private val repo: HabitRepository) {
    suspend operator fun invoke(id: Long, date: Date = Date()) = repo.unmarkHabitCompleted(id, date)
}

class GetHabitsCompletedTodayUseCase @Inject constructor(private val repo: HabitRepository) {
    operator fun invoke(): Flow<List<Habit>> = repo.getHabitsCompletedToday()
}

/** Wrapper for all habit use cases */
data class HabitUseCases(
    val getAllHabits: GetAllHabitsUseCase,
    val addHabit: AddHabitUseCase,
    val updateHabit: UpdateHabitUseCase,
    val deleteHabit: DeleteHabitUseCase,
    val markCompleted: MarkHabitCompletedUseCase,
    val unmarkCompleted: UnmarkHabitCompletedUseCase,
    val getCompletedToday: GetHabitsCompletedTodayUseCase
)
