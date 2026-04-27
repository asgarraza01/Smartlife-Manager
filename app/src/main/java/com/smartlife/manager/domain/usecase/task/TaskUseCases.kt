// ============================================================
// TASK USE CASES
// Location: domain/usecase/task/TaskUseCases.kt
// Each use case is a single class with one responsibility.
// ViewModels call these instead of repositories directly.
// ============================================================
package com.smartlife.manager.domain.usecase.task

import com.smartlife.manager.domain.model.Priority
import com.smartlife.manager.domain.model.Task
import com.smartlife.manager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

/** Retrieves all tasks as a live Flow */
class GetAllTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(): Flow<List<Task>> = repository.getAllTasks()
}

/** Retrieves tasks filtered by completion status */
class GetTasksByStatusUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(isCompleted: Boolean): Flow<List<Task>> =
        repository.getTasksByStatus(isCompleted)
}

/** Retrieves tasks filtered by priority */
class GetTasksByPriorityUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(priority: Priority): Flow<List<Task>> =
        repository.getTasksByPriority(priority)
}

/** Inserts a new task with validation */
class AddTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Long> {
        // Validate title is not blank
        if (task.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Task title cannot be empty"))
        }
        return try {
            val id = repository.insertTask(task)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/** Updates an existing task */
class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Unit> {
        if (task.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Task title cannot be empty"))
        }
        return try {
            repository.updateTask(task.copy(updatedAt = Date()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/** Deletes a task */
class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = repository.deleteTask(task)
    suspend operator fun invoke(id: Long) = repository.deleteTaskById(id)
}

/** Toggles a task's completion state */
class ToggleTaskCompletionUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(id: Long, isCompleted: Boolean) =
        repository.toggleTaskCompletion(id, isCompleted)
}

/** Retrieves tasks due by a specific date */
class GetTasksDueByUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(date: Date): Flow<List<Task>> = repository.getTasksDueBy(date)
}

/** Convenience wrapper holding all task use cases (injected as one object) */
data class TaskUseCases(
    val getAllTasks: GetAllTasksUseCase,
    val getTasksByStatus: GetTasksByStatusUseCase,
    val getTasksByPriority: GetTasksByPriorityUseCase,
    val addTask: AddTaskUseCase,
    val updateTask: UpdateTaskUseCase,
    val deleteTask: DeleteTaskUseCase,
    val toggleCompletion: ToggleTaskCompletionUseCase,
    val getTasksDueBy: GetTasksDueByUseCase
)
