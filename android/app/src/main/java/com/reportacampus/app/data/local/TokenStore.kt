package com.reportacampus.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.reportacampus.app.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesion")

data class Session(
    val token: String,
    val role: String,
    val name: String,
) {
    val isAdmin: Boolean get() = role == "admin"
}

// Guarda el token, el rol y el nombre del usuario en el telefono (DataStore)
class TokenStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("token")
    private val roleKey = stringPreferencesKey("role")
    private val nameKey = stringPreferencesKey("name")

    // null cuando no hay sesion
    val session: Flow<Session?> = context.dataStore.data.map { prefs ->
        val token = prefs[tokenKey]
        if (token.isNullOrBlank()) {
            null
        } else {
            Session(token, prefs[roleKey] ?: "alumno", prefs[nameKey] ?: "")
        }
    }

    suspend fun token(): String? = session.first()?.token

    suspend fun save(token: String, user: User) {
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[roleKey] = user.role
            prefs[nameKey] = user.name
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
