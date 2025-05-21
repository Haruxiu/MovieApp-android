package cvut.fel.zan.movieapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import cvut.fel.zan.movieapp.ui.navigation.AppRouter
import cvut.fel.zan.movieapp.ui.theme.MovieAppTheme
import cvut.fel.zan.movieapp.utils.createNotificationChannel
import cvut.fel.zan.movieapp.utils.scheduleWorkerNotification

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        scheduleWorkerNotification(
            title = "Filmové doporučení",
            content = "Zkontroluj, jestli ti dnes něco neuteklo!"
        )

        setContent {
            MovieAppTheme {
                AppRouter()
            }
        }
    }
}
