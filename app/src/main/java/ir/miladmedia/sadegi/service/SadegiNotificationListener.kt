package ir.miladmedia.sadegi.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SadegiNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

class SadegiNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (isUltraSavingEnabled && sbn.packageName !in essentialPackages && sbn.isClearable) {
            cancelNotification(sbn.key)
            return
        }
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        val items = try {
            activeNotifications?.mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                if (title.isBlank() && text.isBlank()) return@mapNotNull null
                SadegiNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    postTime = sbn.postTime
                )
            }.orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        }
        _notifications.value = items
    }

    companion object {
        @Volatile
        var isUltraSavingEnabled: Boolean = false

        @Volatile
        var essentialPackages: Set<String> = emptySet()

        private val _notifications = MutableStateFlow<List<SadegiNotification>>(emptyList())
        val notifications: StateFlow<List<SadegiNotification>> = _notifications.asStateFlow()
    }
}
