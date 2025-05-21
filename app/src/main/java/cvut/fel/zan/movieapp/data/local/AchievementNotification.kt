package cvut.fel.zan.movieapp.data.local

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import java.util.UUID

data class AchievementNotification(
    val id: String = UUID.randomUUID().toString(),
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

class NotificationState {
    private val _notifications = mutableStateListOf<AchievementNotification>()
    val notifications: List<AchievementNotification> = _notifications

    fun showNotification(message: String) {
        if (_notifications.none { it.message == message }) {
            _notifications.add(AchievementNotification(message = message))
        }
    }

    fun addNotification(notification: AchievementNotification) {
        if (_notifications.none { it.message == notification.message }) {
            _notifications.add(notification)
        }
    }

    fun removeNotification(id: String) {
        _notifications.removeAll { it.id == id }
    }

    fun dismissNotification(id: String) {
        _notifications.removeAll { it.id == id }
    }
}
@Composable
fun rememberNotificationState(): NotificationState {
    return remember { NotificationState() }
}

