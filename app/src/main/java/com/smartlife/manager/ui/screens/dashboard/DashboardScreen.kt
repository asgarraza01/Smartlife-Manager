// ============================================================
// DASHBOARD SCREEN
// Location: ui/screens/dashboard/DashboardScreen.kt
// ============================================================
package com.smartlife.manager.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartlife.manager.ui.components.*
import com.smartlife.manager.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val greeting = remember { getGreeting() }
    val todayDate = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = todayDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->

        if (uiState.isLoading) {
            LoadingScreen()
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Productivity Score + Streak ──────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Productivity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (uiState.summary.productivityScore > 50) StreakOrange else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${uiState.summary.currentStreak} day streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.summary.productivityScore > 50) StreakOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    ProductivityRing(score = uiState.summary.productivityScore)
                }
            }

            // ── Stat Cards ───────────────────────────────────
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    item {
                        StatCard(
                            title = "Tasks",
                            value = "${uiState.summary.completedTasks}/${uiState.summary.totalTasks}",
                            subtitle = "${uiState.summary.pendingTasks} pending",
                            icon = Icons.Default.CheckCircleOutline,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                    item {
                        StatCard(
                            title = "Habits",
                            value = "${uiState.summary.completedHabitsToday}/${uiState.summary.totalHabits}",
                            subtitle = "done today",
                            icon = Icons.Default.Loop,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                    item {
                        StatCard(
                            title = "Notes",
                            value = "${uiState.summary.totalNotes}",
                            subtitle = "total saved",
                            icon = Icons.Default.StickyNote2,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                }
            }

            // ── Quick Actions ─────────────────────────────────
            item {
                SectionHeader(title = "Quick Actions")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.AddTask,
                        label = "Tasks",
                        onClick = onNavigateToTasks,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        icon = Icons.Default.Loop,
                        label = "Habits",
                        onClick = onNavigateToHabits,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        icon = Icons.Default.Note,
                        label = "Notes",
                        onClick = onNavigateToNotes,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Today's Tasks ────────────────────────────────
            if (uiState.todayTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Due Today",
                        actionLabel = "See all",
                        onAction = onNavigateToTasks
                    )
                }
                items(uiState.todayTasks) { task ->
                    TaskCard(
                        task = task,
                        onToggleComplete = {
                            viewModel.toggleTaskCompletion(task.id, !task.isCompleted)
                        },
                        onClick = onNavigateToTasks,
                        onDelete = {}  // Deletion handled in Task screen
                    )
                }
            } else {
                item {
                    SectionHeader(title = "Today")
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "All clear for today! 🎉",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning ☀️"
        in 12..16 -> "Good afternoon 👋"
        in 17..20 -> "Good evening 🌆"
        else -> "Good night 🌙"
    }
}
