package cvut.fel.zan.movieapp.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import cvut.fel.zan.movieapp.utils.showNotification

class NotificationWorker (
    private val context: Context,
    workerParams: WorkerParameters,
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "Default title"
        val content = inputData.getString("content") ?: "Default content"

        applicationContext.showNotification(title, content)
        return Result.success()
    }
}