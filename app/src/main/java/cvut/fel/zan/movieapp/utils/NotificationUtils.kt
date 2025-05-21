package cvut.fel.zan.movieapp.utils

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import cvut.fel.zan.movieapp.MainActivity
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.notification.NotificationReceiver
import cvut.fel.zan.movieapp.notification.NotificationWorker
import java.util.concurrent.TimeUnit
import kotlin.random.Random

fun Context.showNotification(
    title: String,
    content: String
) {
    val intent = Intent(this, MainActivity::class.java)

    val pendingIntent = PendingIntent.getActivity(this, 0, intent,
        PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    val notification = NotificationCompat
        .Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.alarm_24px)
        .setContentTitle(title)
        .setContentText(content)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    val notificationManager = applicationContext
        .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.notify(1, notification)
}

const val CHANNEL_ID = "mymol_main_channel"
const val CHANNEL_NAME = "MYMOL main channel"

@RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
fun Context.scheduleNotification(
    title: String,
    content: String
) {
    val intent = Intent(this, NotificationReceiver::class.java).apply {
        putExtra("title", title)
        putExtra("content", content)
    }

    val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_MUTABLE)

    val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val canScheduleAlarm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }

    if (!canScheduleAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        startActivity(settingsIntent)
        return
    }

    try {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + 1000,
            pendingIntent
        )
    } catch (e: SecurityException) {
        e.printStackTrace()
    }
}


fun Context.scheduleWorkerNotification(
    title: String,
    content: String
) {
    val data = workDataOf(
        "title" to title,
        "content" to content
    )

    val request = PeriodicWorkRequestBuilder<NotificationWorker>(
        5, TimeUnit.MINUTES
    )
        .setInputData(data)
        .build()

    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
        periodicNotificationWorker,
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}

@RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
fun Context.scheduleLowRatingNotification(movieTitle: String, rating: Double) {
    val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (!alarmManager.canScheduleExactAlarms()) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            Toast.makeText(this, "Enable exact alarm permission to receive suggestions", Toast.LENGTH_LONG).show()
            return
        }
    }

    val title = "Try These Better Movies!"
    val content = "You rated $movieTitle only $rating stars. Here are some better options:"

    val intent = Intent(this, NotificationReceiver::class.java).apply {
        putExtra("title", title)
        putExtra("content", content)
    }

    val pendingIntent = PendingIntent.getBroadcast(
        this,
        Random.nextInt(),
        intent,
        PendingIntent.FLAG_IMMUTABLE
    )

    try {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + TimeUnit.MINUTES.toMillis(5),
            pendingIntent
        )
    } catch (e: SecurityException) {
        e.printStackTrace()
        Toast.makeText(this, "Exact alarm not allowed", Toast.LENGTH_SHORT).show()
    }
}

const val periodicNotificationWorker = "PeriodicNotificationWorker"