package com.reportacampus.app.data.repository

import com.reportacampus.app.data.local.TokenStore
import com.reportacampus.app.data.model.LoginRequest
import com.reportacampus.app.data.model.RegisterRequest
import com.reportacampus.app.data.remote.ApiService
import com.reportacampus.app.data.remote.apiCall

// Login, registro y cerrar sesion
class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore,
) {

    suspend fun login(email: String, password: String) {
        val response = apiCall { api.login(LoginRequest(email.trim(), password)) }
        tokenStore.save(response.token, response.user)
    }

    suspend fun register(name: String, email: String, password: String, confirmation: String) {
        val response = apiCall {
            api.register(RegisterRequest(name.trim(), email.trim(), password, confirmation))
        }
        tokenStore.save(response.token, response.user)
    }

    suspend fun logout() {
        // aunque falle la peticion (sin internet, por ejemplo) se borra la sesion del telefono
        try {
            apiCall { api.logout() }
        } catch (_: Exception) {
        }
        tokenStore.clear()
    }
}
