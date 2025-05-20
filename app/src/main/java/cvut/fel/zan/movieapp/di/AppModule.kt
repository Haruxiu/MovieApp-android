package cvut.fel.zan.movieapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import cvut.fel.zan.movieapp.data.local.AvatarPreferences
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val localModule = module {
    single { AvatarPreferences(get()) }
    single<DataStore<Preferences>> {
        val context: Context = get()
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("user_profile_prefs") }
        )
    }
}

val appModule = listOf(
    networkModule,
    databaseModule,
    repositoryModule,
    viewModelModule,
    localModule
)
