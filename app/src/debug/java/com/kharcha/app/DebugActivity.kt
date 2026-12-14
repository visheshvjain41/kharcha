package com.kharcha.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.kharcha.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class DebugActivity : ComponentActivity() {
    private var serviceEnabled by mutableStateOf(false)

    override fun onResume() {
        super.onResume()
        val manager = getSystemService(android.view.accessibility.AccessibilityManager::class.java)
        serviceEnabled = manager.getEnabledAccessibilityServiceList(
            android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        ).any { it.resolveInfo.serviceInfo.name == ScreenReaderService::class.java.name &&
                it.resolveInfo.serviceInfo.packageName == packageName }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        setContent {
            var consent by remember { mutableStateOf(preferences().getBoolean("consent", false)) }
            var prompt by remember { mutableStateOf(false) }
            val active = readerIsActive(this)
            val needsSettings = !serviceEnabled && !readerConnected.value
            val setupSteps = stringResource(R.string.reader_setup_steps)
            MaterialTheme {
                LazyColumn(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Kharcha · Reader test", style = MaterialTheme.typography.headlineSmall) }
                    item { Text("Selected packages\n" + allowed().joinToString("\n").ifEmpty { "Run Select-Packages.ps1 and rebuild." }) }
                    item {
                        Text(when {
                            !consent -> "Automatic reading is off. Tap Set up reader to start."
                            active -> "Automatic reading is on. Open Zomato, then return here to see recent screens."
                            needsSettings -> "Enable Kharcha in Accessibility settings to start automatic reading."
                            else -> "Accessibility is enabled. Waiting for Android to connect the reader."
                        })
                    }
                    if (needsSettings) item { Text(setupSteps) }
                    if (!consent || needsSettings) item { Button(onClick = { prompt = true }, enabled = allowed().isNotEmpty()) { Text("Set up reader") } }
                    item { OutlinedButton(onClick = { consent = false; preferences().edit().clear().apply(); captures.clear(); OrderStore.get(this@DebugActivity).clear() }) { Text("Stop reading and delete all data") } }
                    item { Text("Confirmed Zomato orders appear once in Ledger when the reader sees the final paid amount.") }
                    item { Text("Recent screens · ${captures.size}/50") }
                    items(captures) { capture -> Text(capture.app, style = MaterialTheme.typography.titleMedium); Text(capture.body); HorizontalDivider() }
                }
                if (prompt) AlertDialog(onDismissRequest = { prompt = false },
                    title = { Text("Allow local screen reading?") },
                    text = { Text("This debug build reads visible text in the selected apps and holds the last 50 screens in memory on this phone. Nothing is uploaded. You can stop reading and clear the history at any time.\n\n$setupSteps") },
                    confirmButton = { TextButton(onClick = { prompt = false; consent = true; preferences().edit().putBoolean("consent", true).apply(); if (needsSettings) startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text(if (needsSettings) "Accept and open settings" else "Start reading") } },
                    dismissButton = { TextButton(onClick = { prompt = false }) { Text("Not now") } })
            }
        }
    }
}
