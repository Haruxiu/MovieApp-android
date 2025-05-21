package cvut.fel.zan.movieapp

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import cvut.fel.zan.movieapp.di.appModule
import cvut.fel.zan.movieapp.utils.createNotificationChannel

class MovieApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MovieApp)
            modules(appModule)
        }

        createNotificationChannel(this)

    }
}


