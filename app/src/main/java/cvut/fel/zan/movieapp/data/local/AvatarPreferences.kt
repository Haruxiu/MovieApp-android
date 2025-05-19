package cvut.fel.zan.movieapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class AvatarPreferences(private val context: Context) {

    companion object {
        private val AVATAR_URI_KEY = stringPreferencesKey("avatar_uri")
    }

    val avatarUriFlow: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[AVATAR_URI_KEY]
        }

    suspend fun saveAvatarUri(uri: String) {
        context.dataStore.edit { preferences ->
            preferences[AVATAR_URI_KEY] = uri
        }
    }

    suspend fun clearAvatarUri() {
        context.dataStore.edit { preferences ->
            preferences.remove(AVATAR_URI_KEY)
        }
    }
}
