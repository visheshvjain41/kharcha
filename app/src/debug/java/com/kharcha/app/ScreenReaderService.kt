package com.kharcha.app

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.mutableStateListOf

internal val readerConnected = androidx.compose.runtime.mutableStateOf(false)

internal data class Capture(val app: String, val body: String)
internal val captures = mutableStateListOf<Capture>()
internal fun Context.allowed() = getString(R.string.verified_packages).split(',').filter { it.isNotBlank() }
internal fun Context.preferences() = getSharedPreferences("reader", Context.MODE_PRIVATE)

class ScreenReaderService : AccessibilityService() {
    private val button = object : AccessibilityButtonController.AccessibilityButtonCallback() {
        override fun onClicked(controller: AccessibilityButtonController) = read(null)
    }
    override fun onServiceConnected() {
        readerConnected.value = true
        accessibilityButtonController.registerAccessibilityButtonCallback(button)
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg in allowed()) read(pkg)
    }
    private fun read(expected: String?) {
        if (!preferences().getBoolean("consent", false) || allowed().isEmpty()) return
        val root = rootInActiveWindow ?: return
        try {
            val pkg = root.packageName?.toString() ?: return
            if (pkg !in allowed() || (expected != null && expected != pkg)) return
            val lines = StringBuilder()
            var visited = 0
            fun visit(node: AccessibilityNodeInfo, depth: Int) {
                visited++
                if (node.packageName?.toString() != pkg || node.isPassword) return
                if (node.isVisibleToUser) {
                    for (value in listOfNotNull(node.text, node.contentDescription).distinct()) {
                        lines.appendLine(value.take((16000 - lines.length).coerceAtLeast(0)))
                    }
                }
                if (depth >= 64) return
                for (index in 0 until node.childCount) {
                    if (visited >= 1500 || lines.length >= 16000) break
                    val child = node.getChild(index) ?: continue
                    try { visit(child, depth + 1) } finally { child.recycle() }
                }
            }
            visit(root, 0)
            val capture = Capture(pkg, lines.toString().trim().ifEmpty { "(No visible text exposed)" })
            if (pkg == "com.application.zomato") recordZomato(capture.body)
            if (captures.firstOrNull() == capture) return
            if (captures.size == 50) captures.removeAt(49)
            captures.add(0, capture)
        } finally { root.recycle() }
    }
    private fun recordZomato(text: String) {
        val order = ZomatoOrderParser.read(text) ?: return
        val today = java.time.LocalDate.now().toEpochDay()
        val prefs = preferences()
        val key = "placed:" + order.id
        if (order.placed && prefs.getLong(key, -1) != today) {
            prefs.edit().putLong(key, today).apply()
        }
        if (prefs.getLong(key, -1) == today && order.paid != null) {
            OrderStore.get(this).insert(order.id, order.paid, order.upi)
        }
    }

    override fun onInterrupt() {}
    override fun onUnbind(intent: android.content.Intent?): Boolean {
        readerConnected.value = false
        return super.onUnbind(intent)
    }
    override fun onDestroy() {
        readerConnected.value = false
        accessibilityButtonController.unregisterAccessibilityButtonCallback(button)
        super.onDestroy()
    }
}
