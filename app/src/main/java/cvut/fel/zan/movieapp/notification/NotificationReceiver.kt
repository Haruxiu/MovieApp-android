package cvut.fel.zan.movieapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import cvut.fel.zan.movieapp.utils.showNotification

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Title"
        val content = intent.getStringExtra("content") ?: "Content"

        context.showNotification(
            title = title,
            content = content
        )
    }
}