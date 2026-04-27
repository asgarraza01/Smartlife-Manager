// ============================================================
// DASHBOARD SCREEN + VIEWMODEL
// Location: ui/screens/dashboard/
// ============================================================
package com.smartlife.manager.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.manager.domain.model.DashboardSummary
import com.smartlife.manager.domain.model.Task
import com.smartlife.manager.domain.usecase.habit.HabitUseCases
import com.smartlife.manager.domain.usecase.note.NoteUseCases
import com.smartlife.manager.domain.usecase.task.TaskUseCases
import com.smartlife.manager.util.calculateProductivityScore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val summary: DashboardSummary = DashboardSummary(),
    val todayTasks: List<Task> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases,
    private val habitUseCases: HabitUseCases,
    private val noteUseCases: NoteUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            // Combine multiple flows into a single dashboard summary
            combine(
                taskUseCases.getAllTasks(),
                habitUseCases.getAllHabits(),
                habitUseCases.getCompletedToday(),
                noteUseCases.getAllNotes()
            ) { tasks, habits, completedHabitsToday, notes ->

                val completedTasks = tasks.count { it.isCompleted }
                val totalHabits = habits.size
                val completedHabits = completedHabitsToday.size

                // Today's pending tasks (due today or overdue, not completed)
                val today = Date()
                val todayTasks = tasks.filter { task ->
                    !task.isCompleted && task.dueDate?.let { it <= today } ?: false
                }.take(5)

                val score = calculateProductivityScore(
                    completedTasks, tasks.size, completedHabits, totalHabits
                )

                DashboardUiState(
                    isLoading = false,
                    summary = DashboardSummary(
                        totalTasks = tasks.size,
                        completedTasks = completedTasks,
                        pendingTasks = tasks.size - completedTasks,
                        totalHabits = totalHabits,
                        completedHabitsToday = completedHabits,
                        totalNotes = notes.size,
                        productivityScore = score,
                        currentStreak = habits.maxOfOrNull { it.currentStreak } ?: 0
                    ),
                    todayTasks = todayTasks
                )
            }.catch { e ->
                _uiState.value = DashboardUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load dashboard"
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            taskUseCases.toggleCompletion(taskId, isCompleted)
        }
    }
}
