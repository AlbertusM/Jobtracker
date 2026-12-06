package com.jobtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jobtracker.ui.dashboard.DashboardScreen
import com.jobtracker.ui.dashboard.DashboardViewModel
import com.jobtracker.ui.dashboard.DashboardViewModelFactory
import com.jobtracker.ui.theme.JobTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as JobTrackerApp

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

            val dashboardViewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModelFactory(app.repository)
            )

            JobTrackerTheme(darkTheme = isDarkTheme) {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    onApplicationClick = { _ ->
                        // Wired to ApplicationDetailSheet in Phase 2
                    }
                )
            }
        }
    }
}