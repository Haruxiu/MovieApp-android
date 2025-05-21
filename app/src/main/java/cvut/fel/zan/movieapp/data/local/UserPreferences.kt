package cvut.fel.zan.movieapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

object UserPreferencesKeys {
    val NAME = stringPreferencesKey("name")
    val SURNAME = stringPreferencesKey("surname")
    val AVATAR_URI = stringPreferencesKey("avatar_uri")
}

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")
