package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.remote.TMDbApi
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


val networkModule = module {
    single { provideRetrofit() }
    single { provideTMDbApi(get()) }
}

// Helper functions for setting up Retrofit
fun provideRetrofit(): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

fun provideTMDbApi(retrofit: Retrofit): TMDbApi {
    return retrofit.create(TMDbApi::class.java)
}
