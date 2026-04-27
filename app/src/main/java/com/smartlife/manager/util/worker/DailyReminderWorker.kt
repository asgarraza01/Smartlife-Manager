package com.smartlife.manager.util.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartlife.manager.domain.repository.HabitRepository
import com.smartlife.manager.domain.repository.TaskRepository
import com.smartlife.manager.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar

@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val tasks = taskRepository.getTasksByStatus(false).first()
        val habits = habitRepository.getAllHabits().first()
        val habitsDoneToday = habitRepository.getHabitsCompletedToday().first()

        val pendingTasks = tasks.size
        val pendingHabits = habits.size - habitsDoneToday.size

        if (pendingTasks > 0 || pendingHabits > 0) {
            val message = buildString {
                if (pendingTasks > 0) append("$pendingTasks tasks pending. ")
                if (pendingHabits > 0) append("$pendingHabits habits left for today.")
            }
            notificationHelper.showNotification(
                title = "SmartLife Reminder",
                message = message,
                notificationId = 1001
            )
        }

        return Result.success()
    }
}
