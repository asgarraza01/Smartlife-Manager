
package com.smartlife.manager.ui.screens.habit

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.smartlife.manager.domain.model.Habit
import com.smartlife.manager.domain.model.HabitFrequency
import com.smartlife.manager.domain.usecase.habit.HabitUseCases
import com.smartlife.manager.ui.components.*
import com.smartlife.manager.ui.theme.StreakOrange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class HabitUiState(
    val isLoading: Boolean = true,
    val habits: List<Habit> = emptyList(),
    val completedTodayIds: Set<Long> = emptySet(),
    val snackbarMessage: String? = null
)

data class AddHabitFormState(
    val title: String = "",
    val description: String = "",
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val color: String = "#007BFF", // Updated to logo blue
    val isVisible: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val habitUseCases: HabitUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(AddHabitFormState())
    val formState: StateFlow<AddHabitFormState> = _formState.asStateFlow()

    init {
        loadHabits()
    }

    private fun loadHabits() {
        viewModelScope.launch {
            combine(
                habitUseCases.getAllHabits(),
                habitUseCases.getCompletedToday()
            ) { habits, completedToday ->
                HabitUiState(
                    isLoading = false,
                    habits = habits,
                    completedTodayIds = completedToday.map { it.id }.toSet()
                )
            }.catch { e ->
                _uiState.value = _uiState.value.copy(isLoading = false)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleHabitCompletion(habit: Habit) {
        viewModelScope.launch {
            val isCompleted = _uiState.value.completedTodayIds.contains(habit.id)
            if (isCompleted) {
                habitUseCases.unmarkCompleted(habit.id)
            } else {
                habitUseCases.markCompleted(habit.id)
                _uiState.value = _uiState.value.copy(
                    snackbarMessage = "🔥 ${habit.title} completed!"
                )
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitUseCases.deleteHabit(habit)
            _uiState.value = _uiState.value.copy(snackbarMessage = "Habit deleted")
        }
    }
    fun showAddForm() { _formState.value = AddHabitFormState(isVisible = true) }
    fun hideAddForm() { _formState.value = AddHabitFormState(isVisible = false) }
    fun updateTitle(t: String) { _formState.value = _formState.value.copy(title = t) }
    fun updateDescription(d: String) { _formState.value = _formState.value.copy(description = d) }
    fun updateFrequency(f: HabitFrequency) { _formState.value = _formState.value.copy(frequency = f) }
    fun updateColor(c: String) { _formState.value = _formState.value.copy(color = c) }

    fun saveHabit() {
        val form = _formState.value
        if (form.title.isBlank()) {
            _formState.value = form.copy(errorMessage = "Habit name cannot be empty")
            return
        }
        viewModelScope.launch {
            val result = habitUseCases.addHabit(
                Habit(
                    title = form.title,
                    description = form.description,
                    frequency = form.frequency,
                    color = form.color
                )
            )
            result.fold(
                onSuccess = {
                    _formState.value = AddHabitFormState(isVisible = false)
                    _uiState.value = _uiState.value.copy(snackbarMessage = "Habit added!")
                },
                onFailure = { e ->
                    _formState.value = form.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun clearSnackbar() { _uiState.value = _uiState.value.copy(snackbarMessage = null) }
}

private val habitColors = listOf(
    "#007BFF", "#4CAF50", "#0D253F", "#FF9800",
    "#E91E63", "#2196F3", "#00BCD4", "#795548"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(
    onNavigateBack: () -> Unit,
    viewModel: HabitViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habits", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::showAddForm,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("New Habit") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            if (uiState.habits.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            null,
                            tint = StreakOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${uiState.completedTodayIds.size} of ${uiState.habits.size} habits done today",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.weight(1f))
                        LinearProgressIndicator(
                            progress = {
                                if (uiState.habits.isEmpty()) 0f
                                else uiState.completedTodayIds.size.toFloat() / uiState.habits.size
                            },
                            modifier = Modifier.width(80.dp),
                            color = StreakOrange
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                LoadingScreen()
            } else if (uiState.habits.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Loop,
                    title = "No habits yet",
                    subtitle = "Build positive habits and track your streaks",
                    actionLabel = "Add Habit",
                    onAction = viewModel::showAddForm
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.habits, key = { it.id }) { habit ->
                        AnimatedVisibility(
                            visible = true,
                            enter = slideInVertically() + fadeIn()
                        ) {
                            HabitCard(
                                habit = habit,
                                isCompletedToday = uiState.completedTodayIds.contains(habit.id),
                                onToggle = { viewModel.toggleHabitCompletion(habit) },
                                onDelete = { viewModel.deleteHabit(habit) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (formState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = viewModel::hideAddForm,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "New Habit",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = formState.title,
                    onValueChange = viewModel::updateTitle,
                    label = { Text("Habit Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true,
                    isError = formState.errorMessage != null
                )

                OutlinedTextField(
                    value = formState.description,
                    onValueChange = viewModel::updateDescription,
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    maxLines = 2
                )

                Text("Frequency", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitFrequency.entries.forEach { freq ->
                        FilterChip(
                            selected = formState.frequency == freq,
                            onClick = { viewModel.updateFrequency(freq) },
                            label = { Text(freq.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    habitColors.forEach { colorHex ->
                        val color = remember(colorHex) {
                            try { Color(android.graphics.Color.parseColor(colorHex)) }
                            catch (e: Exception) { Color.Gray }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { viewModel.updateColor(colorHex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (formState.color == colorHex) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                formState.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = viewModel::saveHabit,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Create Habit", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
