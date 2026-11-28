package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TakaTrackDatabase
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.ThemeMode
import com.example.data.repository.ExpenseRepository
import com.example.ui.theme.TakaTrackTheme
import com.example.ui.viewmodel.ExpenseTrackerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = TakaTrackDatabase.getInstance(applicationContext)
        val expenseRepository = ExpenseRepository(
            categoryDao = db.categoryDao(),
            transactionDao = db.transactionDao()
        )
        val settingsRepository = SettingsRepository(applicationContext)
        val factory = ExpenseTrackerViewModel.Factory(
            repository = expenseRepository,
            settingsRepository = settingsRepository
        )

        setContent {
            val viewModel: ExpenseTrackerViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val isDark = when (uiState.settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { isDark }
                )
                onDispose {}
            }

            TakaTrackTheme(themeMode = uiState.settings.themeMode) {
                TakaTrackApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}
