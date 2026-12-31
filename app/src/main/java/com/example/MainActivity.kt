package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalPreferences
import com.example.data.PreferencesStore
import com.example.data.ThemeMode
import com.example.ui.MainApp
import com.example.ui.theme.TakaChallengeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferencesStore = remember { PreferencesStore(applicationContext) }
            val prefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = LocalPreferences()
            )
            val scope = rememberCoroutineScope()
            val systemDark = isSystemInDarkTheme()
            val useDark = when (prefs.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemDark
            }

            TakaChallengeTheme(darkTheme = useDark) {
                MainApp(
                    preferencesStore = preferencesStore,
                    language = prefs.language,
                    isDarkTheme = useDark,
                    onSelectLanguageFromAuth = { lang ->
                        scope.launch { preferencesStore.setLanguage(lang) }
                    },
                    onToggleThemeFromAuth = {
                        val next = if (useDark) ThemeMode.LIGHT else ThemeMode.DARK
                        scope.launch { preferencesStore.setThemeMode(next) }
                    }
                )
            }
        }
    }
}
