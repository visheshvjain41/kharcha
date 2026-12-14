package com.kharcha.app

import android.app.Activity
import android.content.Intent

@androidx.compose.runtime.Composable
internal fun readerIsActive(activity: Activity): Boolean {
    val prefs = activity.preferences()
    val consent = androidx.compose.runtime.remember(prefs) {
        androidx.compose.runtime.mutableStateOf(prefs.getBoolean("consent", false))
    }
    androidx.compose.runtime.DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            consent.value = prefs.getBoolean("consent", false)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        consent.value = prefs.getBoolean("consent", false)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return consent.value && readerConnected.value && activity.allowed().isNotEmpty()
}

internal fun readerAction(activity: Activity): (() -> Unit)? = {
    activity.startActivity(Intent(activity, DebugActivity::class.java))
}
