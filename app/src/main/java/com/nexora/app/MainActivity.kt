package com.nexora.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.NexoraTheme
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.EnStrings
import com.nexora.app.i18n.FaStrings
import com.nexora.app.i18n.LocalStrings
import com.nexora.app.ui.NexoraRoot

class MainActivity : ComponentActivity() {

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as NexoraApp
        app.rescheduleAllReminders()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            val strings: AppStrings = if (settings.persian) FaStrings else EnStrings
            val darkTheme = when (settings.themeMode) {
                "light" -> false
                "system" -> isSystemInDarkTheme()
                else -> true
            }
            NexoraTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(
                    LocalStrings provides strings,
                    LocalLayoutDirection provides if (settings.persian) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    NexoraRoot(app.container, settings)
                }
            }
        }
    }
}
