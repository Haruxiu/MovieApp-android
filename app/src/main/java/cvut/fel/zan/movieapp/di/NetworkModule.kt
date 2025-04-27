package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.remote.MoviesWebApi
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


val networkModule = module {
    single { provideRetrofit() }
    single { provideMoviesWebApi(get()) }
}

// Helper functions for setting up Retrofit
fun provideRetrofit(): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://api.example.com/")  // Base URL of your API
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

fun provideMoviesWebApi(retrofit: Retrofit): MoviesWebApi {
    return retrofit.create(MoviesWebApi::class.java)
}
