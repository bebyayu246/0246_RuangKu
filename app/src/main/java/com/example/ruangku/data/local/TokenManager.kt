package com.example.ruangku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(
    name = "ruangku_preferences"
)

class TokenManager(context: Context) {

    private val dataStore =
        context.applicationContext.dataStore

    companion object {

        private val TOKEN_KEY =
            stringPreferencesKey("access_token")

        private val REFRESH_TOKEN_KEY =
            stringPreferencesKey("refresh_token")
    }

    // Mengambil token yang tersimpan
    val getToken: Flow<String?> =
        dataStore.data
            .catch { exception ->

                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->

                preferences[TOKEN_KEY]
            }

    // Mengambil refresh token yang tersimpan
    val getRefreshToken: Flow<String?> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                preferences[REFRESH_TOKEN_KEY]
            }

    // Menyimpan token
    suspend fun saveToken(token: String) {

        dataStore.edit { preferences ->

            preferences[TOKEN_KEY] = token
        }
    }

    // Menyimpan refresh token
    suspend fun saveRefreshToken(refreshToken: String) {
        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    // Menghapus token
    suspend fun clearToken() {

        dataStore.edit { preferences ->

            preferences.remove(TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}