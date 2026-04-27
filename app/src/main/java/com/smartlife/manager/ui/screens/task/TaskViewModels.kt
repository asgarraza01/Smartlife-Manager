// ============================================================
// TASK VIEWMODEL
// Location: ui/screens/task/TaskViewModel.kt
// ============================================================
package com.smartlife.manager.ui.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.manager.domain.model.Priority
import com.smartlife.manager.domain.model.Task
import com.smartlife.manager.domain.usecase.task.TaskUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class TaskUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val filterStatus: FilterStatus = FilterStatus.ALL,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

enum class FilterStatus(val label: String) {
    ALL("All"), PENDING("Pending"), COMPLETED("Completed")
}

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private val _filterStatus = MutableStateFlow(FilterStatus.ALL)

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            _filterStatus.flatMapLatest { filter ->
                when (filter) {
                    FilterStatus.ALL -> taskUseCases.getAllTasks()
                    FilterStatus.PENDING -> taskUseCases.getTasksByStatus(false)
                    FilterStatus.COMPLETED -> taskUseCases.getTasksByStatus(true)
                }
            }.catch { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }.collect { tasks ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tasks = tasks,
                    filterStatus = _filterStatus.value
                )
            }
        }
    }

    fun setFilter(filter: FilterStatus) {
        _filterStatus.value = filter
        _uiState.value = _uiState.value.copy(filterStatus = filter)
    }

    fun toggleCompletion(task: Task) {
        viewModelScope.launch {
            taskUseCases.toggleCompletion(task.id, !task.isCompleted)
            val msg = if (!task.isCompleted) "Task completed ✓" else "Task marked incomplete"
            _uiState.value = _uiState.value.copy(snackbarMessage = msg)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskUseCases.deleteTask(task)
            _uiState.value = _uiState.value.copy(snackbarMessage = "Task deleted")
        }
    }

    fun clearSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }
}

// ============================================================
// ADD/EDIT TASK VIEWMODEL
// Location: ui/screens/task/AddEditTaskViewModel.kt
// ============================================================

data class AddEditTaskUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Date? = null,
    val reminderTime: Date? = null,
    val isCompleted: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
    val isEditMode: Boolean = false
)

@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditTaskUiState())
    val uiState: StateFlow<AddEditTaskUiState> = _uiState.asStateFlow()

    fun loadTask(taskId: Long) {
        if (taskId == -1L) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val task = taskUseCases.getAllTasks().first()
                .find { it.id == taskId }
            task?.let {
                _uiState.value = AddEditTaskUiState(
                    title = it.title,
                    description = it.description,
                    priority = it.priority,
                    dueDate = it.dueDate,
                    reminderTime = it.reminderTime,
                    isCompleted = it.isCompleted,
                    isEditMode = true,
                    isLoading = false
                )
            } ?: run {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun updateTitle(title: String) { _uiState.value = _uiState.value.copy(title = title) }
    fun updateDescription(desc: String) { _uiState.value = _uiState.value.copy(description = desc) }
    fun updatePriority(p: Priority) { _uiState.value = _uiState.value.copy(priority = p) }
    fun updateDueDate(date: Date?) { _uiState.value = _uiState.value.copy(dueDate = date) }
    fun updateReminderTime(time: Date?) { _uiState.value = _uiState.value.copy(reminderTime = time) }
    fun clearError() { _uiState.value = _uiState.value.copy(errorMessage = null) }

    fun saveTask(taskId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val state = _uiState.value
            val task = Task(
                id = if (taskId != -1L) taskId else 0,
                title = state.title,
                description = state.description,
                priority = state.priority,
                dueDate = state.dueDate,
                reminderTime = state.reminderTime,
                isCompleted = state.isCompleted
            )
            val result = if (taskId != -1L) {
                taskUseCases.updateTask(task)
            } else {
                taskUseCases.addTask(task).map { }
            }
            result.fold(
                onSuccess = { _uiState.value = _uiState.value.copy(isSaved = true, isLoading = false) },
                onFailure = { _uiState.value = _uiState.value.copy(errorMessage = it.message, isLoading = false) }
            )
        }
    }
}
