package com.example.repositoriodeinfo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_TYPE = stringPreferencesKey("user_type")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val userSession: Flow<UserSession?> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[IS_LOGGED_IN] ?: false
        if (isLoggedIn) {
            UserSession(
                id = preferences[USER_ID] ?: 0,
                name = preferences[USER_NAME] ?: "",
                email = preferences[USER_EMAIL] ?: "",
                type = preferences[USER_TYPE] ?: ""
            )
        } else {
            null
        }
    }

    suspend fun saveSession(id: Int, name: String, email: String, type: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID] = id
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
            preferences[USER_TYPE] = type
            preferences[IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

data class UserSession(
    val id: Int,
    val name: String,
    val email: String,
    val type: String
)
