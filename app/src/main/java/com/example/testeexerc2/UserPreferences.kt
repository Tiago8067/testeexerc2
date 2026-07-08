package com.example.testeexerc2

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.datastore by preferencesDataStore(name="settings")

class UserPreferences(private val context: Context) {

    private val TEXT1_KEY = stringPreferencesKey("saved_text1")
    private val SWITCH_KEY = booleanPreferencesKey("saved_switch")
    private val NUMBER_KEY = intPreferencesKey("saved_number")

    fun getText(): Flow<String> {
        return context.datastore.data
            .map{ preferences ->
                preferences [ TEXT1_KEY ] ?: ""
        }
    }

    suspend fun saveText(text: String) {
        context.datastore.edit{preferences ->
            preferences[TEXT1_KEY] = text
        }
    }

    suspend fun saveText2(number: Int) {
        context.datastore.edit{preferences ->
            preferences[NUMBER_KEY] = number
        }
    }

    val data: Flow<UserPrefsState> = context.datastore.data.map { prefs ->
        UserPrefsState(
            text1 = prefs[TEXT1_KEY] ?: "",
            switchOn = prefs[SWITCH_KEY] ?: false,
            number = prefs[NUMBER_KEY] ?: 0
        )
    }

    suspend fun saveAll(text1: String, switchOn: Boolean, number: Int) {
        context.datastore.edit { prefs ->
            prefs[TEXT1_KEY] = text1
            prefs[SWITCH_KEY] = switchOn
            prefs[NUMBER_KEY] = number
        }
    }

    suspend fun saveSwitch(switchOn: Boolean) {
        context.datastore.edit { prefs ->
            prefs[SWITCH_KEY] = switchOn
        }
    }

}

data class UserPrefsState(
    val text1: String,
    val switchOn: Boolean,
    val number: Int
)