package ir.miladmedia.sadegi.service

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import ir.miladmedia.sadegi.core.power.ForceStopQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SadegiAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var lastProcessedPackage: String? = null
    private var clickedForceStop = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!ForceStopQueue.isRunning.value) return
        val targetPkg = ForceStopQueue.currentPackage.value ?: return
        val root = rootInActiveWindow ?: return

        if (lastProcessedPackage != targetPkg) {
            lastProcessedPackage = targetPkg
            clickedForceStop = false
        }

        if (!clickedForceStop) {
            val forceStopNode = findClickableNodeByText(
                root,
                listOf("Force stop", "توقف اجباری", "توقف برنامه", "بستن اجباری")
            ) ?: findClickableNodeByViewId(
                root,
                listOf(
                    "com.android.settings:id/right_button",
                    "com.miui.securitycenter:id/btn_force_stop"
                )
            )

            if (forceStopNode != null && forceStopNode.isEnabled) {
                clickedForceStop = true
                forceStopNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            } else {
                advanceQueueAfterDelay()
            }
        } else {
            val confirmNode = findClickableNodeByText(
                root,
                listOf("OK", "Force stop", "تأیید", "باشه", "توقف اجباری")
            ) ?: findClickableNodeByViewId(root, listOf("android:id/button1"))

            if (confirmNode != null && confirmNode.isEnabled) {
                confirmNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                advanceQueueAfterDelay()
            }
        }
    }

    private fun advanceQueueAfterDelay() {
        serviceScope.launch {
            delay(350L)
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(250L)
            ForceStopQueue.processNext(applicationContext)
        }
    }

    private fun findClickableNodeByText(
        root: AccessibilityNodeInfo,
        labels: List<String>
    ): AccessibilityNodeInfo? {
        for (label in labels) {
            val matches = root.findAccessibilityNodeInfosByText(label)
            for (node in matches) {
                val clickable = findClickableAncestor(node)
                if (clickable != null) return clickable
            }
        }
        return null
    }

    private fun findClickableNodeByViewId(
        root: AccessibilityNodeInfo,
        viewIds: List<String>
    ): AccessibilityNodeInfo? {
        for (id in viewIds) {
            val matches = root.findAccessibilityNodeInfosByViewId(id)
            for (node in matches) {
                val clickable = findClickableAncestor(node)
                if (clickable != null) return clickable
            }
        }
        return null
    }

    private fun findClickableAncestor(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var current = node
        while (current != null) {
            if (current.isClickable) return current
            current = current.parent
        }
        return null
    }

    override fun onInterrupt() {
        ForceStopQueue.cancel()
    }

    fun lockScreen(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        } else {
            false
        }
    }

    companion object {
        @Volatile
        var instance: SadegiAccessibilityService? = null
            private set
    }
}
