package ir.miladmedia.sadegi.core.power

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ForceStopQueue {
    private val queue = ArrayDeque<String>()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentPackage = MutableStateFlow<String?>(null)
    val currentPackage: StateFlow<String?> = _currentPackage.asStateFlow()

    fun start(context: Context, packages: List<String>) {
        if (packages.isEmpty()) return
        queue.clear()
        queue.addAll(packages.distinct())
        _isRunning.value = true
        processNext(context)
    }

    fun processNext(context: Context) {
        val next = queue.removeFirstOrNull()
        _currentPackage.value = next
        if (next == null) {
            _isRunning.value = false
            return
        }
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", next, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
        context.startActivity(intent)
    }

    fun cancel() {
        queue.clear()
        _currentPackage.value = null
        _isRunning.value = false
    }
}
