package com.nexora.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.CrashReporter
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.NexoraTheme
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.EnStrings
import com.nexora.app.i18n.FaStrings
import com.nexora.app.i18n.LocalStrings
import com.nexora.app.ui.NexoraRoot
import com.nexora.app.ui.Route

class MainActivity : ComponentActivity() {

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private var requestedRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedRoute = routeFromIntent(intent)
        val app = application as NexoraApp
        app.rescheduleAllReminders()
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val previousCrash = CrashReporter.read(this)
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
                    NexoraRoot(
                        container = app.container,
                        settings = settings,
                        requestedRoute = requestedRoute,
                        onRouteConsumed = { requestedRoute = null },
                    )
                    CrashReportDialog(previousCrash, settings.persian) { CrashReporter.clear(this@MainActivity) }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedRoute = routeFromIntent(intent)
    }

    private fun routeFromIntent(intent: Intent?): String? = when (intent?.data?.host) {
        "assistant" -> Route.ASSISTANT
        "tasks" -> Route.TASKS
        "finance" -> Route.FINANCE
        "fitness" -> Route.FITNESS
        else -> null
    }
}

@Composable
private fun CrashReportDialog(report: String?, persian: Boolean, onDismiss: () -> Unit) {
    var visible by remember { mutableStateOf(report != null) }
    if (!visible || report == null) return
    val clipboard = LocalClipboardManager.current
    val close = {
        visible = false
        onDismiss()
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(if (persian) "گزارش خطای قبلی" else "Previous crash report") },
        text = {
            Text(
                report,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = {
                clipboard.setText(AnnotatedString(report))
                close()
            }) { Text(if (persian) "کپی و بستن" else "Copy and close") }
        },
        dismissButton = {
            TextButton(onClick = close) { Text(if (persian) "بستن" else "Close") }
        }
    )
}
