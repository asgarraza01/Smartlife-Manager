
package com.smartlife.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.smartlife.manager.ui.navigation.Screen
import com.smartlife.manager.ui.navigation.SmartLifeNavHost
import com.smartlife.manager.ui.theme.SmartLifeTheme
import com.smartlife.manager.util.UserPreferences
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.smartlife.manager.util.worker.DailyReminderWorker
import java.util.concurrent.TimeUnit
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        scheduleDailyReminder()

        enableEdgeToEdge()

        setContent {
            val isDarkMode by userPreferences.isDarkMode.collectAsStateWithLifecycle(
                initialValue = false
            )

            SmartLifeTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                val startDestination = remember {
                    if (firebaseAuth.currentUser != null) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Login.route
                    }
                }

                SmartLifeNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = {
                        lifecycleScope.launch {
                            userPreferences.setDarkMode(!isDarkMode)
                        }
                    }
                )
            }
        }
    }

    private fun scheduleDailyReminder() {
        val workRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
            24, TimeUnit.HOURS
        ).setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun calculateInitialDelay(): Long {
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 9) // Set for 9 AM
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis - System.currentTimeMillis()
    }
}
