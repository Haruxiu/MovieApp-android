package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.local.AvatarPreferences
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val localModule = module {
    single { AvatarPreferences(get()) }

}

val appModule = listOf(
    networkModule,
    databaseModule,
    repositoryModule,
    viewModelModule,
    localModule
)
