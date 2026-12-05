package com.roomieo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.navigation.RoomieoNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkModeOverride by MockSafetySettingsRepository.instance.isDarkMode.collectAsState()
            val useDarkTheme = darkModeOverride ?: isSystemInDarkTheme()

            RoomieoTheme(darkTheme = useDarkTheme) {
                RoomieoNavGraph()
            }
        }
    }
}
